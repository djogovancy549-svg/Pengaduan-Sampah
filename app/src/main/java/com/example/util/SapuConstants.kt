package com.example.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object SapuConstants {
    val WITA_TZ: TimeZone = TimeZone.getTimeZone("Asia/Makassar")

    val WASTE_TYPES = listOf(
        "Sampah Rumah Tangga",
        "Tumpukan Liar",
        "Organik",
        "Plastik",
        "Kertas / Kardus",
        "Kaca / Logam",
        "Sisa Pasar / Usaha"
    )

    val KELURAHAN_NAGEKEO = listOf(
        "Danga",
        "Lape",
        "Mbay I",
        "Mbay II",
        "Towak",
        "Nggolonio",
        "Aeramo",
        "Marapokot",
        "Nagesapadhi",
        "Dhawe",
        "Boawae",
        "Olakile",
        "Ratongamobo",
        "Nangaroro",
        "Mauponggo",
        "Wolowae",
        "Keo Tengah"
    )

    fun formatWitaDateTime(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm 'WITA'", Locale("id", "ID"))
        sdf.timeZone = WITA_TZ
        return sdf.format(Date(millis))
    }

    fun formatWitaClock(millis: Long): String {
        val sdf = SimpleDateFormat("HH:mm:ss 'WITA'", Locale("id", "ID"))
        sdf.timeZone = WITA_TZ
        return sdf.format(Date(millis))
    }

    fun isValidIndonesianPhone(raw: String): Boolean {
        val digits = raw.filter { it.isDigit() }
        return digits.length in 9..15
    }
}
