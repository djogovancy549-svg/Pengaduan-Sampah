package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.ComplainantTier
import com.example.model.UserProfile
import com.example.ui.components.style
import com.example.ui.theme.EmeraldPrimary
import com.example.util.SapuConstants

@Composable
fun SettingsAccountScreen(
    profile: UserProfile,
    onSaveProfile: (
        fullName: String,
        phone: String,
        kelurahan: String,
        addressDetail: String,
        nikOptional: String,
        tier: ComplainantTier
    ) -> Unit,
    onToggleAutoSlide: (Boolean) -> Unit,
    onOpenSlideGallery: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var fullName by remember(profile.fullName) { mutableStateOf(profile.fullName) }
    var phone by remember(profile.phone) { mutableStateOf(profile.phone) }
    var kelurahan by remember(profile.kelurahan) { mutableStateOf(profile.kelurahan) }
    var addressDetail by remember(profile.addressDetail) { mutableStateOf(profile.addressDetail) }
    var nikOptional by remember(profile.nikOptional) { mutableStateOf(profile.nikOptional) }
    var selectedTier by remember(profile.tier) { mutableStateOf(profile.tier) }
    var formError by remember { mutableStateOf<String?>(null) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Citizen Identity Card (editable!)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "Profil Pengadu",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ComplainantTier.entries.forEach { tier ->
                            val active = selectedTier == tier
                            val style = tier.style()
                            Surface(
                                onClick = { selectedTier = tier },
                                modifier = Modifier.weight(1f).testTag("settings_tier_${tier.gasCode}"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (active) style.container else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    if (active) 2.dp else 1.dp,
                                    if (active) style.accent else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Text(
                                    text = tier.shortLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    color = if (active) style.onContainer else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = {
                            fullName = it
                            formError = null
                        },
                        label = { Text("Nama Lengkap") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = {
                            phone = it.filter { ch -> ch.isDigit() || ch == '+' }
                            formError = null
                        },
                        label = { Text("Nomor HP / WhatsApp") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = kelurahan,
                        onValueChange = {
                            kelurahan = it
                            formError = null
                        },
                        label = { Text("Kelurahan / Desa (Pilih atau Ketik)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    val filteredAreas = remember(kelurahan) {
                        val q = kelurahan.trim()
                        val matches = if (q.isEmpty()) SapuConstants.KELURAHAN_NAGEKEO
                        else SapuConstants.KELURAHAN_NAGEKEO.filter { it.contains(q, ignoreCase = true) }
                        if (matches.isEmpty()) SapuConstants.KELURAHAN_NAGEKEO.take(12)
                        else matches.take(16)
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        filteredAreas.forEach { area ->
                            FilterChip(
                                selected = kelurahan.equals(area, ignoreCase = true),
                                onClick = { kelurahan = area },
                                label = { Text(area, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = addressDetail,
                        onValueChange = { addressDetail = it },
                        label = { Text("Alamat Lengkap / Jalan / RT-RW") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (selectedTier != ComplainantTier.BELUM_TERDAFTAR) {
                        OutlinedTextField(
                            value = nikOptional,
                            onValueChange = { nikOptional = it.filter { ch -> ch.isDigit() }.take(16) },
                            label = { Text("NIK / ID Wajib (Opsional)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (formError != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = formError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            when {
                                fullName.trim().length < 2 -> formError = "Nama lengkap minimal 2 karakter."
                                !SapuConstants.isValidIndonesianPhone(phone) -> formError = "Masukkan nomor HP yang valid (9–15 digit)."
                                kelurahan.isBlank() -> formError = "Kelurahan / Desa wajib diisi."
                                else -> onSaveProfile(fullName, phone, kelurahan, addressDetail, nikOptional, selectedTier)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_profile_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Simpan Profil")
                    }
                }
            }

            // Slide Mode Setting Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Mode Slide Otomatis",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Putar otomatis 4 latar belakang di laman masuk",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = profile.slideAutoMode,
                            onCheckedChange = onToggleAutoSlide,
                            modifier = Modifier.testTag("settings_auto_slide_switch")
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenSlideGallery,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_open_slides_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Slideshow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Buka Galeri Slide Latar")
                    }
                }
            }

            // Logout / Change Account Button
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("logout_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Kembali ke Laman Masuk / Ganti Akun")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
