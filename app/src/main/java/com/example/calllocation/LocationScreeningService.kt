package com.example.calllocation

import android.telecom.Call
import android.telecom.CallScreeningService
import android.telephony.TelephonyManager
import java.util.Locale

class LocationScreeningService : CallScreeningService() {
    override fun onScreenCall(details: Call.Details) {
        if (details.callDirection == Call.Details.DIRECTION_INCOMING) {
            val raw = details.handle?.schemeSpecificPart
            if (!raw.isNullOrBlank()) {
                val region = (getSystemService(TELEPHONY_SERVICE) as TelephonyManager)
                    .simCountryIso.uppercase(Locale.ROOT).ifEmpty { "CN" }
                val location = Locator.describe(raw, region, this) ?: "未找到归属地"
                Overlay.show(this, location)
            }
        }
        // Do not reject, silence, or otherwise alter the call.
        respondToCall(details, CallResponse.Builder().build())
    }
}
