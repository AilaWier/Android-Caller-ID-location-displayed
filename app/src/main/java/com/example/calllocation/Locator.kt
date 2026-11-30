package com.example.calllocation

import android.content.Context
import android.util.Log
import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale

/**
 * Offline Chinese mobile-number attribution lookup.
 *
 * phone.dat format is documented by https://github.com/hiwjd/phonedata:
 * 8-byte header, NUL-terminated records, then 9-byte little-endian index entries.
 */
object Locator {
    private const val TAG = "CallLocationLocator"
    private const val ASSET_NAME = "phone.dat"
    private const val HEADER_SIZE = 8
    private const val INDEX_ENTRY_SIZE = 9

    private val phoneUtil = PhoneNumberUtil.getInstance()
    @Volatile private var database: ByteArray? = null
    @Volatile private var firstIndexOffset: Int = -1

    fun describe(raw: String, region: String, context: Context): String? {
        val input = raw.trim()
        if (input.isEmpty()) return null

        // Incoming calls may provide national-format Chinese numbers without +86.
        // Do not interpret an 11-digit mainland mobile number using the SIM's region.
        val digits = input.filter(Char::isDigit)
        val normalized = if (input.startsWith("00")) "+" + input.drop(2) else input
        val parseRegion = when {
            normalized.startsWith("+") -> region.uppercase(Locale.ROOT).ifBlank { "CN" }
            digits.length == 11 && digits.startsWith("1") -> "CN"
            else -> region.uppercase(Locale.ROOT).ifBlank { "CN" }
        }

        val parsed = try {
            phoneUtil.parse(normalized, parseRegion)
        } catch (e: NumberParseException) {
            Log.w(TAG, "Number parse failed: inputLength=${input.length}, digitCount=${digits.length}, explicitInternational=${normalized.startsWith("+")}, region=$parseRegion, error=${e.errorType}")
            return null
        }

        // The bundled database covers mainland Chinese mobile-number prefixes only.
        val parsedRegion = phoneUtil.getRegionCodeForNumber(parsed)
        if (parsed.countryCode != 86 || parsedRegion != "CN") {
            Log.i(TAG, "Unsupported number region: countryCode=${parsed.countryCode}, parsedRegion=$parsedRegion, inputLength=${input.length}, digitCount=${digits.length}")
            return null
        }
        val nationalNumber = phoneUtil.getNationalSignificantNumber(parsed)
        if (nationalNumber.length != 11 || !nationalNumber.all(Char::isDigit)) {
            Log.w(TAG, "Unexpected Chinese national number shape: length=${nationalNumber.length}")
            return null
        }
        return lookup(nationalNumber, context)
    }

    @Synchronized
    private fun loadDatabase(context: Context): ByteArray? {
        database?.let { return it }
        return try {
            val bytes = context.assets.open(ASSET_NAME).use { it.readBytes() }
            if (bytes.size < HEADER_SIZE || bytes.size <= readIntLE(bytes, 4)) {
                Log.e(TAG, "Database header invalid: size=${bytes.size}")
                return null
            }
            firstIndexOffset = readIntLE(bytes, 4)
            if (firstIndexOffset < HEADER_SIZE || (bytes.size - firstIndexOffset) % INDEX_ENTRY_SIZE != 0) {
                Log.e(TAG, "Database index invalid: size=${bytes.size}, indexOffset=$firstIndexOffset")
                firstIndexOffset = -1
                return null
            }
            Log.i(TAG, "Database loaded: size=${bytes.size}, indexOffset=$firstIndexOffset")
            database = bytes
            bytes
        } catch (e: IOException) {
            Log.e(TAG, "Database asset could not be opened", e)
            null
        }
    }

    private fun lookup(nationalNumber: String, context: Context): String? {
        val bytes = loadDatabase(context) ?: return null
        val first = firstIndexOffset
        val count = (bytes.size - first) / INDEX_ENTRY_SIZE
        val target = nationalNumber.substring(0, 7).toIntOrNull() ?: return null
        var low = 0
        var high = count - 1

        while (low <= high) {
            val mid = low + (high - low) / 2
            val entry = first + mid * INDEX_ENTRY_SIZE
            val prefix = readIntLE(bytes, entry)
            when {
                prefix < target -> low = mid + 1
                prefix > target -> high = mid - 1
                else -> {
                    val recordOffset = readIntLE(bytes, entry + 4)
                    if (recordOffset < HEADER_SIZE || recordOffset >= first) return null
                    var end = recordOffset
                    while (end < first && bytes[end] != 0.toByte()) end++
                    if (end >= first) return null
                    val fields = String(bytes, recordOffset, end - recordOffset, Charsets.UTF_8).split('|')
                    if (fields.size < 4) return null
                    val province = fields[0].trim()
                    val city = fields[1].trim()
                    val carrier = carrierName(bytes[entry + 8].toInt() and 0xff)
                    val place = when {
                        province.isBlank() && city.isBlank() -> null
                        city.isBlank() || city == province -> province
                        else -> "$province $city"
                    } ?: return null
                    return if (carrier == null) place else "$place · $carrier"
                }
            }
        }
        Log.i(TAG, "No database entry matched a valid Chinese mobile prefix")
        return null
    }

    private fun readIntLE(bytes: ByteArray, offset: Int): Int {
        if (offset < 0 || offset + 4 > bytes.size) return -1
        return ByteBuffer.wrap(bytes, offset, 4).order(ByteOrder.LITTLE_ENDIAN).int
    }

    private fun carrierName(code: Int): String? = when (code) {
        1 -> "中国移动"
        2 -> "中国联通"
        3 -> "中国电信"
        4 -> "中国电信虚拟运营商"
        5 -> "中国联通虚拟运营商"
        6 -> "中国移动虚拟运营商"
        7 -> "中国广电"
        8 -> "中国广电虚拟运营商"
        else -> null
    }
}
