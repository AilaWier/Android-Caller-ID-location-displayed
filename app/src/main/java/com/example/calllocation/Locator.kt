package com.example.calllocation

import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import com.google.i18n.phonenumbers.geocoding.PhoneNumberOfflineGeocoder
import java.util.Locale

object Locator {
    private val util = PhoneNumberUtil.getInstance()
    private val geocoder = PhoneNumberOfflineGeocoder.getInstance()
    fun describe(raw: String, region: String): String? = try {
        val number = util.parse(raw, region)
        geocoder.getDescriptionForNumber(number, Locale.SIMPLIFIED_CHINESE).ifBlank { null }
    } catch (e: NumberParseException) {
        null
    }
}
