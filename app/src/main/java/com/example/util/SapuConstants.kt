package com.example.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object SapuConstants {
    val WITA_TZ: TimeZone = TimeZone.getTimeZone("Asia/Makassar")

    // Live Google Apps Script Web App deployment provided by the user
    const val DEFAULT_GAS_URL =
        "https://script.google.com/macros/s/AKfycbxQbdkLoob6A2X6YYtYHYaESYjPWLJaZEE0p9RKdH8Ah0xKvV2CpF_PY5WhACg4IRwL/exec"

    val WASTE_TYPES = listOf(
        "Sampah Rumah Tangga",
        "Tumpukan Liar",
        "Organik",
        "Plastik",
        "Kertas / Kardus",
        "Kaca / Logam",
        "Sisa Pasar / Usaha"
    )

    // Kelurahan & Desa across Kabupaten Nagekeo (all 7 Kecamatan); users can also type freely
    val KELURAHAN_NAGEKEO = listOf(
        // Kec. Aesesa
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
        "Labolewa",
        "Nangadhero",
        "Olaia",
        "Tedamude",
        "Waekokak",
        "Nggolombay",
        "Tonggurambang",
        "Alorawe",
        // Kec. Aesesa Selatan
        "Rendubutowe",
        "Renduwawo",
        "Renduteno",
        "Renduola",
        "Langedhawe",
        "Wajomara",
        "Tengatiba",
        // Kec. Boawae
        "Boawae",
        "Olakile",
        "Ratongamobo",
        "Natanage",
        "Nageoga",
        "Mulakoli",
        "Raja",
        "Raja Timur",
        "Rigi",
        "Wolopogo",
        "Leguderu",
        "Kelimado",
        "Wea Au",
        // Kec. Nangaroro
        "Nangaroro",
        "Kodaute",
        "Nataute",
        "Bidoa",
        "Degalea",
        "Kotakeo",
        "Pagomogo",
        "Podenura",
        "Riti",
        "Tonggo",
        "Woedoa",
        "Woewutu",
        // Kec. Mauponggo
        "Mauponggo",
        "Kotagana",
        "Lajawajo",
        "Lokalaba",
        "Maukeli",
        "Salalejo",
        "Sawu",
        "Selalejo Timur",
        "Uluwae",
        "Wolokisa",
        "Wolotelu",
        // Kec. Keo Tengah
        "Keo Tengah",
        "Keli",
        "Koting",
        "Ladolima",
        "Lewangera",
        "Mbaenuamuri",
        "Ngera",
        "Pautola",
        "Udiworowatu",
        "Wajo",
        // Kec. Wolowae
        "Wolowae",
        "Anakoli",
        "Tendakinde",
        "Tendatoto",
        "Totomala"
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
