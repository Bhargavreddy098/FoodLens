package com.example

import com.example.core.utilities.BarcodeValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BarcodeValidatorTest {

    @Test
    fun `valid EAN-13 with leading zero preserves leading zero`() {
        val result = BarcodeValidator.validate("0049000028911")
        assertTrue(result.isValid)
        assertEquals("0049000028911", result.normalizedBarcode)
        assertEquals(BarcodeValidator.BarcodeFormat.EAN_13, result.format)
    }

    @Test
    fun `valid EAN-13 Indian barcode passes`() {
        val result = BarcodeValidator.validate("8901058852424")
        assertTrue(result.isValid)
        assertEquals(BarcodeValidator.BarcodeFormat.EAN_13, result.format)
    }

    @Test
    fun `valid UPC-A passes and preserves leading zero`() {
        val result = BarcodeValidator.validate("036000291452")
        assertTrue(result.isValid)
        assertEquals("036000291452", result.normalizedBarcode)
        assertEquals(BarcodeValidator.BarcodeFormat.UPC_A, result.format)
    }

    @Test
    fun `valid EAN-8 passes`() {
        val result = BarcodeValidator.validate("96385074")
        assertTrue(result.isValid)
        assertEquals(BarcodeValidator.BarcodeFormat.EAN_8, result.format)
    }

    @Test
    fun `invalid check digit fails`() {
        val result = BarcodeValidator.validate("0049000028912")
        assertFalse(result.isValid)
    }

    @Test
    fun `non-digit characters fail`() {
        val result = BarcodeValidator.validate("00490000ABC11")
        assertFalse(result.isValid)
    }

    @Test
    fun `whitespace and dashes normalized`() {
        val result = BarcodeValidator.validate(" 0049-0000-28911 ")
        assertTrue(result.isValid)
        assertEquals("0049000028911", result.normalizedBarcode)
    }
}
