package com.example.calllocation

import android.telecom.Call
import android.telecom.CallScreeningService
import android.telephony.TelephonyManager
import android.util.Log
import java.util.Locale

class LocationScreeningService : CallScreeningService() {
    override fun onScreenCall(details: Call.Details) {
        val incoming = details.callDirection == Call.Details.DIRECTION_INCOMING
        val raw = details.handle?.schemeSpecificPart
        Log.i(TAG, "onScreenCall: direction=${details.callDirection}, incoming=$incoming, numberPresent=${!raw.isNullOrBlank()}")

        // Answer the system callback immediately; never delay or block call setup.
        try {
            respondToCall(details, CallResponse.Builder().build())
        } catch (e: Exception) {
            Log.e(TAG, "respondToCall failed", e)
        }

        if (!incoming) return

        Thread({
            try {
                if (raw.isNullOrBlank()) {
                    Log.w(TAG, "Incoming call did not provide a phone number")
                    Overlay.show(this, "来电号码不可用")
                    return@Thread
                }
                val telephony = getSystemService(TELEPHONY_SERVICE) as TelephonyManager
                val region = telephony.simCountryIso.uppercase(Locale.ROOT).ifEmpty { "CN" }
                val location = Locator.describe(raw, region, this) ?: "未找到归属地"
                Log.i(TAG, "Incoming number lookup result: $location")
                Overlay.show(this, location)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to process incoming call", e)
                Overlay.show(this, "归属地显示失败，请检查悬浮窗权限")
            }
        }, "call-location-lookup").start()
    }

    companion object {
        private const val TAG = "CallLocationService"
    }
}
