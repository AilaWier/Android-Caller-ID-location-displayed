package com.example.calllocation

import android.telecom.Call
import android.telecom.CallScreeningService
import android.telephony.TelephonyManager

class LocationScreeningService : CallScreeningService() {
    override fun onScreenCall(details: Call.Details) {
        if (details.callDirection == Call.Details.DIRECTION_INCOMING) {
            val raw = details.handle?.schemeSpecificPart
            if (!raw.isNullOrBlank()) {
                val region = (getSystemService(TELEPHONY_SERVICE) as TelephonyManager)
                    .simCountryIso.uppercase().ifEmpty { "CN" }
                Overlay.show(this, Locator.describe(raw, region) ?: "未知归属地")
            }
        }
        respondToCall(details, CallResponse.Builder().build())
    }
}
