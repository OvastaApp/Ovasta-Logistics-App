package com.ovasta.logisticsapp.presentation.auth.login

import com.ovasta.logisticsapp.presentation.auth.login.presentation.loginPhoneDigits
import kotlin.test.Test
import kotlin.test.assertEquals

class LoginPhoneDigitsTest {

    @Test
    fun keepsTheTenthAndEleventhDigits() {
        assertEquals("0101234567", loginPhoneDigits("0101234567"))
        assertEquals("01012345678", loginPhoneDigits("01012345678"))
    }

    @Test
    fun trimsToElevenDigitsInsteadOfRefusing() {
        assertEquals("01012345678", loginPhoneDigits("010123456789"))
    }

    @Test
    fun keepsDigitsOnly() {
        assertEquals("01012345678", loginPhoneDigits("010 1234-5678"))
        assertEquals("", loginPhoneDigits("+*#"))
    }

    @Test
    fun readsArabicIndicDigitsAsWestern() {
        assertEquals("01012345678", loginPhoneDigits("٠١٠١٢٣٤٥٦٧٨"))
        assertEquals("01012345678", loginPhoneDigits("۰۱۰۱۲۳۴۵۶۷۸"))
    }
}
