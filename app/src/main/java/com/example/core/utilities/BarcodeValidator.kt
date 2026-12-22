package com.example.core.utilities

/**
 * Validates packaged food barcodes (EAN-8, UPC-E, UPC-A, EAN-13, GTIN-14)
 * while strictly preserving leading zeros as Strings.
 */
object BarcodeValidator {

    data class ValidationResult(
        val isValid: Boolean,
        val normalizedBarcode: String,
        val format: BarcodeFormat? = null,
        val errorMessage: String? = null
    )

    enum class BarcodeFormat {
        EAN_8,
        UPC_E,
        UPC_A,
        EAN_13,
        GTIN_14
    }

    fun normalize(raw: String): String = raw.trim().filter { !it.isWhitespace() && it != '-' }

    fun validate(raw: String): ValidationResult {
        val cleaned = normalize(raw)
        if (cleaned.isEmpty()) {
            return ValidationResult(false, cleaned, errorMessage = "Enter a barcode number.")
        }
        if (!cleaned.all { it.isDigit() }) {
            return ValidationResult(false, cleaned, errorMessage = "Barcodes must contain only digits.")
        }
        return when (cleaned.length) {
            8 -> {
                if (hasValidMod10CheckDigit(cleaned)) {
                    ValidationResult(true, cleaned, BarcodeFormat.EAN_8)
                } else if (hasValidUpceCheckDigit(cleaned)) {
                    ValidationResult(true, cleaned, BarcodeFormat.UPC_E)
                } else {
                    ValidationResult(false, cleaned, errorMessage = "Invalid 8-digit barcode check digit.")
                }
            }
            12 -> {
                if (hasValidMod10CheckDigit(cleaned)) {
                    ValidationResult(true, cleaned, BarcodeFormat.UPC_A)
                } else {
                    ValidationResult(false, cleaned, errorMessage = "Invalid UPC-A check digit.")
                }
            }
            13 -> {
                if (hasValidMod10CheckDigit(cleaned)) {
                    ValidationResult(true, cleaned, BarcodeFormat.EAN_13)
                } else {
                    ValidationResult(false, cleaned, errorMessage = "Invalid EAN-13 check digit.")
                }
            }
            14 -> {
                if (hasValidMod10CheckDigit(cleaned)) {
                    ValidationResult(true, cleaned, BarcodeFormat.GTIN_14)
                } else {
                    ValidationResult(false, cleaned, errorMessage = "Invalid GTIN-14 check digit.")
                }
            }
            else -> ValidationResult(
                isValid = false,
                normalizedBarcode = cleaned,
                errorMessage = "Supported formats are EAN-8, UPC-E, UPC-A, and EAN-13."
            )
        }
    }

    /**
     * Standard GS1 Modulo-10 check digit calculation for EAN-8, UPC-A, EAN-13, GTIN-14.
     * Iterates right-to-left (excluding check digit) alternating weights 3 and 1.
     */
    fun hasValidMod10CheckDigit(digits: String): Boolean {
        if (digits.length < 2 || !digits.all { it.isDigit() }) return false
        val body = digits.dropLast(1)
        val expectedCheck = digits.last().digitToInt()
        var sum = 0
        var weight = 3
        for (i in body.length - 1 downTo 0) {
            sum += body[i].digitToInt() * weight
            weight = if (weight == 3) 1 else 3
        }
        val computedCheck = (10 - (sum % 10)) % 10
        return computedCheck == expectedCheck
    }

    /**
     * Expands an 8-digit UPC-E barcode (number system 0 or 1 + 6 digits + check digit)
     * to its 12-digit UPC-A representation and verifies the check digit.
     */
    fun expandUpceToUpca(upce: String): String? {
        if (upce.length != 8 || !upce.all { it.isDigit() }) return null
        val ns = upce[0]
        if (ns != '0' && ns != '1') return null
        val d1 = upce[1]
        val d2 = upce[2]
        val d3 = upce[3]
        val d4 = upce[4]
        val d5 = upce[5]
        val d6 = upce[6]
        val check = upce[7]
        val manufacturerAndProduct = when (d6) {
            '0', '1', '2' -> "$d1$d2${d6}0000$d3$d4$d5"
            '3' -> "$d1$d2$d3" + "00000" + "$d4$d5"
            '4' -> "$d1$d2$d3$d4" + "00000" + "$d5"
            else -> "$d1$d2$d3$d4$d5" + "0000" + "$d6"
        }
        return "$ns$manufacturerAndProduct$check"
    }

    fun hasValidUpceCheckDigit(upce: String): Boolean {
        val expanded = expandUpceToUpca(upce) ?: return false
        return hasValidMod10CheckDigit(expanded)
    }
}
