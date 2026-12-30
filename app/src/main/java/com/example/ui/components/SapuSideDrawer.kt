package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.UserProfile
import com.example.ui.MainTab
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.MintHighlight

@Composable
fun SapuDrawerContent(
    profile: UserProfile,
    currentTab: MainTab,
    reportCount: Int,
    onSelectTab: (MainTab) -> Unit,
    onOpenEditProfile: () -> Unit,
    onOpenSlideGallery: () -> Unit,
    onLogout: () -> Unit
) {
    val initials = profile.fullName
        .trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .map { it.first().uppercaseChar() }
        .joinToString("")
        .ifBlank { "W" }

    ModalDrawerSheet(
        modifier = Modifier.width(304.dp),
        drawerContainerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Emerald geometric profile header
            Box(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(id = R.drawable.slide_bg_geo),
                    contentDescription = "Latar profil bilah samping",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xD9072A24),
                                    Color(0xE60B3D35)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(MintHighlight),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = EmeraldDeep
                            )
                        }

                        Surface(
                            onClick = onOpenEditProfile,
                            shape = RoundedCornerShape(50),
                            color = GoldAccent,
                            modifier = Modifier.testTag("drawer_edit_profile_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Edit Profil",
                                    tint = EmeraldDeep,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Edit Profil",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldDeep
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = profile.fullName.ifBlank { "Warga Pengadu" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Phone,
                                contentDescription = null,
                                tint = MintHighlight,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = profile.phone.ifBlank { "Nomor HP belum diisi" },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xE0FFFFFF)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = MintHighlight,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = listOf(profile.addressDetail, profile.kelurahan)
                                    .filter { it.isNotBlank() }
                                    .joinToString(", ")
                                    .ifBlank { "Kabupaten Nagekeo" },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xD9FFFFFF),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    TierBadge(tier = profile.tier, compact = true)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "MENU UTAMA",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
            )

            val itemColors = NavigationDrawerItemDefaults.colors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedIconColor = EmeraldPrimary,
                selectedTextColor = EmeraldPrimary
            )

            NavigationDrawerItem(
                label = { Text("Beranda", fontWeight = FontWeight.SemiBold) },
                icon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                selected = currentTab == MainTab.HOME,
                onClick = { onSelectTab(MainTab.HOME) },
                colors = itemColors,
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 2.dp)
                    .testTag("drawer_nav_home")
            )
            NavigationDrawerItem(
                label = { Text("Buat Pengaduan", fontWeight = FontWeight.SemiBold) },
                icon = { Icon(Icons.Rounded.AddCircle, contentDescription = null) },
                selected = currentTab == MainTab.REPORT,
                onClick = { onSelectTab(MainTab.REPORT) },
                colors = itemColors,
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 2.dp)
                    .testTag("drawer_nav_report")
            )
            NavigationDrawerItem(
                label = { Text("Riwayat Pengaduan", fontWeight = FontWeight.SemiBold) },
                icon = { Icon(Icons.Rounded.History, contentDescription = null) },
                badge = {
                    if (reportCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = EmeraldPrimary
                        ) {
                            Text(
                                text = reportCount.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                },
                selected = currentTab == MainTab.HISTORY,
                onClick = { onSelectTab(MainTab.HISTORY) },
                colors = itemColors,
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 2.dp)
                    .testTag("drawer_nav_history")
            )

            HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp))

            Text(
                text = "PROFIL & LAINNYA",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
            )

            NavigationDrawerItem(
                label = { Text("Edit Profil Pengadu", fontWeight = FontWeight.SemiBold) },
                icon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                selected = false,
                onClick = onOpenEditProfile,
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 2.dp)
                    .testTag("drawer_edit_profile_item")
            )
            NavigationDrawerItem(
                label = { Text("Mode Slide Latar", fontWeight = FontWeight.SemiBold) },
                icon = { Icon(Icons.Rounded.Slideshow, contentDescription = null) },
                selected = false,
                onClick = onOpenSlideGallery,
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 2.dp)
                    .testTag("drawer_slide_gallery_item")
            )
            NavigationDrawerItem(
                label = { Text("Profil & Pengaturan", fontWeight = FontWeight.SemiBold) },
                icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                selected = currentTab == MainTab.SETTINGS,
                onClick = { onSelectTab(MainTab.SETTINGS) },
                colors = itemColors,
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 2.dp)
                    .testTag("drawer_nav_settings")
            )
        }

        // Bottom logout & footer
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HorizontalDivider()
            Surface(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().testTag("drawer_logout_button"),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Kembali ke Laman Masuk",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            Text(
                text = "LaporBersih Nagekeo • #NagekeoBersih",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }
}
