package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ReportEntity
import com.example.model.ComplainantTier
import com.example.model.ReportSyncStatus
import com.example.model.UserProfile
import com.example.ui.components.SyncStatusBadge
import com.example.ui.components.TierBadge
import com.example.ui.components.style
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.MintHighlight
import com.example.util.SapuConstants
import kotlinx.coroutines.delay

@Composable
fun HomeDashboardScreen(
    profile: UserProfile,
    reports: List<ReportEntity>,
    onSwitchTier: (ComplainantTier) -> Unit,
    onCreateReportClick: () -> Unit,
    onOpenHistoryClick: () -> Unit,
    onOpenReportDetail: (ReportEntity) -> Unit,
    onOpenSlideGallery: () -> Unit,
    onOpenDrawer: () -> Unit,
    onEditProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val sentCount = reports.count { it.syncState == ReportSyncStatus.TERKIRIM }
    val pendingCount = reports.count { it.syncState == ReportSyncStatus.MENUNGGU_KIRIM }
    val failedCount = reports.count { it.syncState == ReportSyncStatus.GAGAL_KIRIM }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Banner using attached geometric green background
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.slide_bg_geo),
                            contentDescription = "Latar geometris LaporBersih Nagekeo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Color(0xD9072A24),
                                            Color(0xA60B3D35),
                                            Color(0xD9082C26)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        onClick = onOpenDrawer,
                                        shape = CircleShape,
                                        color = Color(0x40FFFFFF),
                                        modifier = Modifier.testTag("home_open_drawer_button")
                                    ) {
                                        Box(
                                            modifier = Modifier.size(40.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Menu,
                                                contentDescription = "Buka panel samping",
                                                tint = Color.White,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(0x33FFFFFF)
                                    ) {
                                        Text(
                                            text = SapuConstants.formatWitaClock(nowMillis),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldAccent,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        onClick = onEditProfile,
                                        shape = CircleShape,
                                        color = GoldAccent,
                                        modifier = Modifier.testTag("home_edit_profile_button")
                                    ) {
                                        Box(
                                            modifier = Modifier.size(38.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = "Edit profil pengadu",
                                                tint = EmeraldDeep,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Surface(
                                        onClick = onOpenSlideGallery,
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xCC06A77D),
                                        modifier = Modifier.testTag("open_slide_gallery_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Slideshow,
                                                contentDescription = "Buka Mode Slide",
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Slide",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Halo, ${profile.fullName.ifBlank { "Warga Nagekeo" }}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = MintHighlight,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "${profile.kelurahan.ifBlank { "Kabupaten Nagekeo" }} • ${profile.phone.ifBlank { "Belum ada HP" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xE0FFFFFF)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TierBadge(tier = profile.tier)
                                Text(
                                    text = "#NagekeoBersih",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MintHighlight,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Three Complainant Tier Switcher Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Tipe Pengadu (3 Jalur Retribusi)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ComplainantTier.entries.forEach { tier ->
                            val selected = profile.tier == tier
                            val style = tier.style()
                            Surface(
                                onClick = { onSwitchTier(tier) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) style.container else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) style.accent else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier.testTag("home_tier_chip_${tier.gasCode}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = style.icon,
                                        contentDescription = tier.fullLabel,
                                        tint = style.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = tier.shortLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) style.onContainer else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Kode: ${tier.gasCode}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Tier-Specific Guidance Card
            item {
                TierGuidanceCard(tier = profile.tier)
            }

            // Primary Action CTA
            item {
                Button(
                    onClick = onCreateReportClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("home_create_report_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddCircle,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Kirim Pengaduan Sampah",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Summary Counters (Videotron style)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMiniCard(
                        label = "Terkirim",
                        value = sentCount.toString(),
                        icon = Icons.Rounded.CloudDone,
                        accent = Color(0xFF06A77D),
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniCard(
                        label = "Antrean",
                        value = pendingCount.toString(),
                        icon = Icons.Rounded.CloudQueue,
                        accent = Color(0xFFD99000),
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniCard(
                        label = "Gagal",
                        value = failedCount.toString(),
                        icon = Icons.Rounded.CloudOff,
                        accent = Color(0xFFE63946),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Visual Campaign Banner using attached Hero Illustration
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenSlideGallery() }
                        .testTag("home_campaign_banner"),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.slide_bg_hero),
                            contentDescription = "Pahlawan Kebersihan Nagekeo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(78.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "Edukasi & Galeri Layanan",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Lihat 4 latar slide kampanye kebersihan Kabupaten Nagekeo.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Buka Galeri",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Recent Reports Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pengaduan Terbaru",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (reports.isNotEmpty()) {
                        Text(
                            text = "Lihat Semua",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier
                                .clickable { onOpenHistoryClick() }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                .testTag("home_see_all_reports")
                        )
                    }
                }
            }

            if (reports.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.slide_bg_jaga_alam),
                                contentDescription = "Jaga alam kita dengan baik",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Text(
                                text = "Belum ada pengaduan dikirim",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Ketuk tombol Kirim Pengaduan Sampah untuk melaporkan titik sampah beserta foto dan GPS.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(reports.take(3), key = { it.localId }) { report ->
                    RecentReportRow(
                        report = report,
                        onClick = { onOpenReportDetail(report) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TierGuidanceCard(tier: ComplainantTier) {
    val style = tier.style()
    var expandedChecklist by remember(tier) { mutableStateOf(tier == ComplainantTier.BELUM_TERDAFTAR) }

    val (icon, title, message) = when (tier) {
        ComplainantTier.LUNAS -> Triple(
            Icons.Rounded.VerifiedUser,
            "Status Lunas • Layanan Prioritas",
            "Nama & No. HP dicocokkan otomatis ke INDEX_Wajib Retribusi dan tab Pembayaran pada server GAS. Laporan Anda langsung masuk daftar pengangkutan prioritas."
        )
        ComplainantTier.BELUM_BAYAR -> Triple(
            Icons.Rounded.WarningAmber,
            "Pengingat Retribusi Bulan Berjalan",
            "Aduan Anda tetap kami catat dan tindak lanjuti. Untuk kelancaran operasional armada PLP Nagekeo, mohon segera lunasi retribusi bulan berjalan."
        )
        ComplainantTier.BELUM_TERDAFTAR -> Triple(
            Icons.Rounded.Info,
            "Panduan Warga Belum Terdaftar",
            "Anda dapat melaporkan tumpukan sampah fasilitas umum. Ingin pengangkutan rutin di depan rumah? Daftarkan diri sebagai Wajib Retribusi."
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = style.container),
        border = BorderStroke(1.dp, style.accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(style.accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = style.accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tier.fullLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = style.accent
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = style.onContainer
                    )
                }
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = style.onContainer
            )

            if (tier != ComplainantTier.LUNAS) {
                Surface(
                    onClick = { expandedChecklist = !expandedChecklist },
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.65f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (tier == ComplainantTier.BELUM_TERDAFTAR) {
                                "Lihat syarat daftar Wajib Retribusi"
                            } else {
                                "Info verifikasi pembayaran retribusi"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = style.onContainer
                        )
                        Icon(
                            imageVector = if (expandedChecklist) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = style.onContainer
                        )
                    }
                }
                AnimatedVisibility(visible = expandedChecklist) {
                    val steps = if (tier == ComplainantTier.BELUM_TERDAFTAR) {
                        listOf(
                            "Siapkan fotokopi/foto KTP (NIK) penanggung jawab rumah/usaha.",
                            "Catat alamat lengkap dan Kelurahan/Desa di Kabupaten Nagekeo.",
                            "Cantumkan nomor HP/WhatsApp aktif untuk pencocokan otomatis di LaporBersih.",
                            "Datangi Kantor Bidang PLP Kabupaten Nagekeo untuk penetapan tarif retribusi."
                        )
                    } else {
                        listOf(
                            "Pastikan nama lengkap & nomor HP sama dengan data saat pendaftaran.",
                            "Sistem otomatis membaca data status pembayaran retribusi Anda.",
                            "Setelah pembayaran dicatat petugas, status berubah otomatis menjadi 'lunas'."
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        steps.forEachIndexed { idx, text ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AssignmentTurnedIn,
                                    contentDescription = null,
                                    tint = style.accent,
                                    modifier = Modifier.size(15.dp).padding(top = 2.dp)
                                )
                                Text(
                                    text = "${idx + 1}. $text",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = style.onContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMiniCard(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RecentReportRow(
    report: ReportEntity,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(report.tier.style().container),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Campaign,
                    contentDescription = null,
                    tint = report.tier.style().accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = report.laporan,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${report.kelurahan.ifBlank { report.alamat }} • ${SapuConstants.formatWitaDateTime(report.createdAtMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            SyncStatusBadge(status = report.syncState)
        }
    }
}
