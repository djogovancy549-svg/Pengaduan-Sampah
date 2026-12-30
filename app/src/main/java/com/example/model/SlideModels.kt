package com.example.model

import androidx.annotation.DrawableRes
import com.example.R

enum class SlideBackgroundMode(val label: String) {
    FADE("Fade"),
    SLIDE("Geser")
}

data class OnboardingSlide(
    val index: Int,
    @DrawableRes val imageRes: Int,
    val badge: String,
    val title: String,
    val body: String,
    val isDarkImage: Boolean
)

object SapuSlides {
    // 4 cohesive sanitation & environment slides from the user's attached artwork
    val items: List<OnboardingSlide> = listOf(
        OnboardingSlide(
            index = 0,
            imageRes = R.drawable.slide_bg_geo,
            badge = "Amanah",
            title = "Setiap Laporan Adalah Amanah",
            body = "Di balik setiap aduan ada warga yang menunggu lingkungannya bersih. Catat dan pantau bersama Bidang PLP Nagekeo.",
            isDarkImage = true
        ),
        OnboardingSlide(
            index = 1,
            imageRes = R.drawable.slide_bg_hero,
            badge = "Armada",
            title = "Pahlawan Kebersihan Siap Bergerak",
            body = "Sertakan foto dan titik koordinat GPS agar petugas kebersihan menemukan lokasi pengaduan dengan tepat.",
            isDarkImage = false
        ),
        OnboardingSlide(
            index = 2,
            imageRes = R.drawable.slide_bg_jaga_alam,
            badge = "Jaga Alam",
            title = "Jaga Alam Kita Dengan Baik",
            body = "Kebersihan kota lahir dari kerja bersama. Pilah sampah rumah tangga dan laporkan tumpukan liar.",
            isDarkImage = false
        ),
        OnboardingSlide(
            index = 3,
            imageRes = R.drawable.slide_bg_clean,
            badge = "Tertib",
            title = "Data Tertib, Lingkungan Bersih",
            body = "Tiga jalur layanan sesuai status wajib retribusi: Sudah Bayar, Belum Bayar, dan Belum Terdaftar.",
            isDarkImage = false
        )
    )
}
