package com.example.feature.scanner

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.util.Log
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.FlashOff
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.core.designsystem.MintAccent
import com.example.core.designsystem.pressScale
import com.example.core.designsystem.rememberReducedMotion
import com.example.core.utilities.BarcodeValidator
import com.example.feature.home.ManualBarcodeDialog
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

private const val TAG = "BarcodeScanner"

private enum class ScannerMode(val label: String, val hint: String) {
    BARCODE("Barcode", "Line up the barcode inside the box"),
    LABEL("Food label", "Hold steady over the nutrition box"),
    PHOTO("From photo", "Pick a clear photo of the barcode")
}

/**
 * Stitch Screen 2: Barcode & Label Scanner.
 * Full dark-mode camera HUD with emerald corner brackets, mode switcher, and friendly plain text.
 */
@Composable
fun BarcodeScannerScreen(
    onBarcodeDetected: (String) -> Unit,
    onClose: () -> Unit,
    onOpenLabelScanner: (() -> Unit)? = null
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionRequested by remember { mutableStateOf(false) }
    var torchEnabled by remember { mutableStateOf(false) }
    var cameraRef by remember { mutableStateOf<Camera?>(null) }
    var showManualDialog by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var selectedMode by remember { mutableStateOf(ScannerMode.BARCODE) }
    val scanLocked = remember { AtomicBoolean(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        permissionRequested = true
    }

    val barcodeScanner = remember {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_UPC_A,
                Barcode.FORMAT_UPC_E
            )
            .build()
        BarcodeScanning.getClient(options)
    }

    val handleDetectedRaw = remember(onBarcodeDetected) {
        { raw: String ->
            val cleaned = BarcodeValidator.normalize(raw)
            val validation = BarcodeValidator.validate(cleaned)
            if (validation.isValid && scanLocked.compareAndSet(false, true)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onBarcodeDetected(validation.normalizedBarcode)
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val image = InputImage.fromFilePath(context, uri)
                barcodeScanner.process(image)
                    .addOnSuccessListener { barcodes ->
                        val firstRaw = barcodes.firstNotNullOfOrNull { it.rawValue }
                        if (firstRaw != null) {
                            handleDetectedRaw(firstRaw)
                        } else {
                            statusMessage = "We didn't spot a barcode in that photo."
                        }
                    }
                    .addOnFailureListener {
                        statusMessage = "We couldn't read that photo. Try a clearer one."
                    }
            } catch (e: Exception) {
                Log.w(TAG, "Gallery scan failed", e)
                statusMessage = "We couldn't open that photo."
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission && !permissionRequested) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            barcodeScanner.close()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070A08))
    ) {
        if (hasCameraPermission) {
            CameraPreviewWithAnalyzer(
                barcodeScanner = barcodeScanner,
                scanLocked = scanLocked,
                lifecycleOwner = lifecycleOwner,
                onCameraReady = { cam -> cameraRef = cam },
                onBarcode = handleDetectedRaw
            )
            ScannerOverlayFrame()
        } else {
            // Permission fallback UI
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CameraAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(modifier = Modifier.height(22.dp))
                Text(
                    text = "Allow camera access",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "FoodLens uses your camera on your phone to scan barcodes. No photos are uploaded.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(26.dp))
                Button(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("scanner_allow_camera_button")
                ) {
                    Text("Turn on camera")
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    },
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("scanner_open_settings_button")
                ) {
                    Text("Open phone settings")
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { showManualDialog = true },
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.Outlined.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Type barcode instead")
                }
            }
        }

        // Top Camera HUD matching Stitch BarcodeScanner.html
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF121815).copy(alpha = 0.85f),
                border = BorderStroke(1.dp, Color(0xFF232D28))
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("scanner_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = Color(0xFFF3F5F4),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (hasCameraPermission) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF121815).copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, Color(0xFF232D28))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val reducedMotion = rememberReducedMotion()
                        val dotTransition = rememberInfiniteTransition(label = "readyDotPulse")
                        val dotAlpha by dotTransition.animateFloat(
                            initialValue = 1f,
                            targetValue = 0.35f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "readyDotAlpha"
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .graphicsLayer { alpha = if (reducedMotion) 1f else dotAlpha }
                                .clip(CircleShape)
                                .background(MintAccent)
                        )
                        Text(
                            text = "Ready to scan",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFF3F5F4)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF121815).copy(alpha = 0.85f),
                        border = BorderStroke(
                            1.dp,
                            if (torchEnabled) MintAccent.copy(alpha = 0.7f) else Color(0xFF232D28)
                        )
                    ) {
                        IconButton(
                            onClick = {
                                val next = !torchEnabled
                                torchEnabled = next
                                cameraRef?.cameraControl?.enableTorch(next)
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("scanner_torch_button")
                        ) {
                            Icon(
                                imageVector = if (torchEnabled) Icons.Outlined.FlashOn else Icons.Outlined.FlashOff,
                                contentDescription = "Toggle flashlight",
                                tint = if (torchEnabled) MintAccent else Color(0xFFF3F5F4),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF121815).copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, Color(0xFF232D28))
                    ) {
                        IconButton(
                            onClick = { showManualDialog = true },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Keyboard,
                                contentDescription = "Type barcode",
                                tint = Color(0xFFF3F5F4),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Bottom controls: Hint + 3-Mode Switcher + Frosted Action Card
        if (hasCameraPermission) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = statusMessage ?: selectedMode.hint,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFF3F5F4).copy(alpha = 0.92f),
                    textAlign = TextAlign.Center
                )

                // 3-Mode Segmented Switcher matching Stitch
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF121815).copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, Color(0xFF232D28))
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val reducedMotion = rememberReducedMotion()
                        ScannerMode.entries.forEach { mode ->
                            val selected = selectedMode == mode
                            val modeBg by animateColorAsState(
                                targetValue = if (selected) MintAccent else Color.Transparent,
                                animationSpec = if (reducedMotion) tween(0) else tween(200),
                                label = "scanModeBg_${mode.name}"
                            )
                            val modeFg by animateColorAsState(
                                targetValue = if (selected) Color(0xFF022C22) else Color(0xFF9CA8A2),
                                animationSpec = if (reducedMotion) tween(0) else tween(200),
                                label = "scanModeFg_${mode.name}"
                            )
                            val modeInteraction = remember { MutableInteractionSource() }
                            Surface(
                                shape = CircleShape,
                                color = modeBg,
                                modifier = Modifier
                                    .pressScale(modeInteraction, pressedScale = 0.93f)
                                    .clickable(
                                        interactionSource = modeInteraction,
                                        indication = null
                                    ) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedMode = mode
                                        statusMessage = null
                                        if (mode == ScannerMode.PHOTO) {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        } else if (mode == ScannerMode.LABEL && onOpenLabelScanner != null) {
                                            onOpenLabelScanner()
                                        }
                                    }
                            ) {
                                Text(
                                    text = mode.label,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = modeFg
                                )
                            }
                        }
                    }
                }

                // Bottom Frosted Action Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF121815).copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, Color(0xFF232D28)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val galleryInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            interactionSource = galleryInteraction,
                            shape = CircleShape,
                            color = Color(0xFF19211D),
                            border = BorderStroke(1.dp, Color(0xFF232D28)),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .pressScale(galleryInteraction, pressedScale = 0.95f)
                                .testTag("scanner_gallery_button")
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Outlined.PhotoLibrary,
                                    contentDescription = null,
                                    tint = Color(0xFFF3F5F4),
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Pick photo",
                                    color = Color(0xFFF3F5F4),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        val manualInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showManualDialog = true
                            },
                            interactionSource = manualInteraction,
                            shape = CircleShape,
                            color = MintAccent,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .pressScale(manualInteraction, pressedScale = 0.95f)
                                .testTag("scanner_manual_button")
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Type barcode",
                                    color = Color(0xFF022C22),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = Color(0xFF022C22),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showManualDialog) {
        ManualBarcodeDialog(
            onDismiss = { showManualDialog = false },
            onSubmit = { barcode ->
                showManualDialog = false
                if (scanLocked.compareAndSet(false, true)) {
                    onBarcodeDetected(barcode)
                }
            }
        )
    }
}

@OptIn(ExperimentalGetImage::class)
@Composable
private fun CameraPreviewWithAnalyzer(
    barcodeScanner: com.google.mlkit.vision.barcode.BarcodeScanner,
    scanLocked: AtomicBoolean,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    onCameraReady: (Camera) -> Unit,
    onBarcode: (String) -> Unit
) {
    val executor = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(Unit) {
        onDispose { executor.shutdown() }
    }

    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                scaleType = PreviewView.ScaleType.FILL_CENTER
                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                cameraProviderFuture.addListener({
                    try {
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.surfaceProvider = surfaceProvider
                        }
                        val analysis = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()
                        analysis.setAnalyzer(executor) { imageProxy: ImageProxy ->
                            if (scanLocked.get()) {
                                imageProxy.close()
                                return@setAnalyzer
                            }
                            val mediaImage = imageProxy.image
                            if (mediaImage != null) {
                                val input = InputImage.fromMediaImage(
                                    mediaImage,
                                    imageProxy.imageInfo.rotationDegrees
                                )
                                barcodeScanner.process(input)
                                    .addOnSuccessListener { barcodes ->
                                        val first = barcodes.firstNotNullOfOrNull { it.rawValue }
                                        if (first != null) onBarcode(first)
                                    }
                                    .addOnCompleteListener {
                                        imageProxy.close()
                                    }
                            } else {
                                imageProxy.close()
                            }
                        }
                        cameraProvider.unbindAll()
                        val camera = cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            analysis
                        )
                        onCameraReady(camera)
                    } catch (e: Exception) {
                        Log.e(TAG, "CameraX binding failed", e)
                    }
                }, ContextCompat.getMainExecutor(ctx))
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun ScannerOverlayFrame() {
    val infiniteTransition = rememberInfiniteTransition(label = "scannerAnim")
    val lineProgress by infiniteTransition.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.86f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLineY"
    )
    val bracketAlpha by infiniteTransition.animateFloat(
        initialValue = 0.82f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bracketPulse"
    )

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    ) {
        val frameWidth = size.width * 0.72f
        val frameHeight = frameWidth * 0.64f
        val left = (size.width - frameWidth) / 2f
        val top = (size.height - frameHeight) / 2f - 52.dp.toPx()

        drawRect(color = Color(0xFF070A08).copy(alpha = 0.56f))

        drawRoundRect(
            color = Color.Transparent,
            topLeft = Offset(left, top),
            size = Size(frameWidth, frameHeight),
            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
            blendMode = BlendMode.Clear
        )

        val scanY = top + frameHeight * lineProgress
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    MintAccent.copy(alpha = 0.9f),
                    MintAccent,
                    MintAccent.copy(alpha = 0.9f),
                    Color.Transparent
                ),
                startX = left + 16.dp.toPx(),
                endX = left + frameWidth - 16.dp.toPx()
            ),
            start = Offset(left + 16.dp.toPx(), scanY),
            end = Offset(left + frameWidth - 16.dp.toPx(), scanY),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )

        val cornerLen = 28.dp.toPx()
        val strokeW = 3.dp.toPx()
        val tickColor = MintAccent.copy(alpha = bracketAlpha)
        // Top-left
        drawLine(tickColor, Offset(left, top + cornerLen), Offset(left, top), strokeW, StrokeCap.Round)
        drawLine(tickColor, Offset(left, top), Offset(left + cornerLen, top), strokeW, StrokeCap.Round)
        // Top-right
        drawLine(tickColor, Offset(left + frameWidth - cornerLen, top), Offset(left + frameWidth, top), strokeW, StrokeCap.Round)
        drawLine(tickColor, Offset(left + frameWidth, top), Offset(left + frameWidth, top + cornerLen), strokeW, StrokeCap.Round)
        // Bottom-left
        drawLine(tickColor, Offset(left, top + frameHeight - cornerLen), Offset(left, top + frameHeight), strokeW, StrokeCap.Round)
        drawLine(tickColor, Offset(left, top + frameHeight), Offset(left + cornerLen, top + frameHeight), strokeW, StrokeCap.Round)
        // Bottom-right
        drawLine(tickColor, Offset(left + frameWidth - cornerLen, top + frameHeight), Offset(left + frameWidth, top + frameHeight), strokeW, StrokeCap.Round)
        drawLine(tickColor, Offset(left + frameWidth, top + frameHeight - cornerLen), Offset(left + frameWidth, top + frameHeight), strokeW, StrokeCap.Round)
    }
}
