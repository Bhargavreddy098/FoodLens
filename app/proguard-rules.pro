# FoodLens R8 / ProGuard rules

# Preserve readable stack traces for debugging
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve runtime annotations and generic signatures (Retrofit, Moshi, Firestore, Room)
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations

# Keep @Keep annotated classes and members (e.g. FirestoreModels)
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}

# Moshi generated adapters & DTOs
-keep class com.example.data.remote.** { *; }
-keepclassmembers class * {
    @com.squareup.moshi.Json *;
    @com.squareup.moshi.JsonClass *;
}
-keep class **JsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}

# Retrofit service interfaces
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-keep interface com.example.data.remote.OpenFoodFactsApi { *; }

# Room entities and database
-keep class com.example.core.database.** { *; }

# Firestore models & reflection helpers
-keep class com.example.domain.model.** { *; }

# Silence harmless optional dependency warnings during R8 minification
-dontwarn javax.annotation.**
-dontwarn okhttp3.internal.platform.**
-dontwarn retrofit2.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
