package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesomeMotion
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Recycling
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ComplainantTier
import com.example.model.SapuSlides
import com.example.model.SlideBackgroundMode
import com.example.model.UserProfile
import com.example.ui.components.WindLeavesOverlay
import com.example.ui.components.style
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.MintHighlight
import com.example.util.SapuConstants
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@Composable
fun LoginSlideScreen(
    existingProfile: UserProfile,
    isPreviewOnly: Boolean = false,
    onClosePreview: (() -> Unit)? = null,
    onSlidePreferenceChanged: (autoMode: Boolean, slideIndex: Int) -> Unit,
    onLoginSubmit: (
        fullName: String,
        phone: String,
        kelurahan: String,
        addressDetail: String,
        nikOptional: String,
        tier: ComplainantTier
    ) -> Unit
) {
    val slides = SapuSlides.items
    val scope = rememberCoroutineScope()

    // Capture initial index ONCE so DataStore updates never recreate or interrupt transitions
    val initialIndex = remember { existingProfile.lastSlideIndex.coerceIn(0, slides.lastIndex) }

    var isAutoSlide by remember { mutableStateOf(existingProfile.slideAutoMode) }
    var transitionMode by remember { mutableStateOf(SlideBackgroundMode.FADE) }
    var fadeIndex by remember { mutableIntStateOf(initialIndex) }
    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { slides.size })
    var isFormExpanded by remember { mutableStateOf(!isPreviewOnly) }

    // Form fields
    var selectedTier by remember(existingProfile.tier) { mutableStateOf(existingProfile.tier) }
    var fullName by remember(existingProfile.fullName) { mutableStateOf(existingProfile.fullName) }
    var phone by remember(existingProfile.phone) { mutableStateOf(existingProfile.phone) }
    var kelurahan by remember(existingProfile.kelurahan) {
        mutableStateOf(existingProfile.kelurahan)
    }
    var addressDetail by remember(existingProfile.addressDetail) { mutableStateOf(existingProfile.addressDetail) }
    var nikOptional by remember(existingProfile.nikOptional) { mutableStateOf(existingProfile.nikOptional) }
    var formError by remember { mutableStateOf<String?>(null) }

    val activeIndex = if (transitionMode == SlideBackgroundMode.FADE) fadeIndex else pagerState.currentPage
    val currentSlide = slides[activeIndex.coerceIn(0, slides.lastIndex)]

    // Jump helper that keeps Fade and Pager indices synchronized cleanly
    val goToSlide: (Int) -> Unit = { target ->
        val safe = ((target % slides.size) + slides.size) % slides.size
        fadeIndex = safe
        scope.launch {
            if (transitionMode == SlideBackgroundMode.SLIDE) {
                pagerState.animateScrollToPage(safe, animationSpec = tween(650))
            } else {
                pagerState.scrollToPage(safe)
            }
        }
    }

    // Smooth auto-advance loop — keyed ONLY on isAutoSlide & transitionMode so nothing cancels mid-animation!
    LaunchedEffect(isAutoSlide, transitionMode) {
        if (!isAutoSlide) return@LaunchedEffect
        while (isActive) {
            delay(4500L)
            if (transitionMode == SlideBackgroundMode.FADE) {
                val next = (fadeIndex + 1) % slides.size
                fadeIndex = next
                pagerState.scrollToPage(next)
            } else {
                if (!pagerState.isScrollInProgress) {
                    val next = (pagerState.currentPage + 1) % slides.size
                    pagerState.animateScrollToPage(
                        page = next,
                        animationSpec = tween(durationMillis = 750)
                    )
                    fadeIndex = next
                }
            }
        }
    }

    // Persist preference cleanly AFTER settling, never mid-transition
    LaunchedEffect(transitionMode) {
        snapshotFlow {
            if (transitionMode == SlideBackgroundMode.FADE) fadeIndex else pagerState.settledPage
        }
            .distinctUntilChanged()
            .collect { settled ->
                onSlidePreferenceChanged(isAutoSlide, settled.coerceIn(0, slides.lastIndex))
            }
    }

    Box(modifier = Modifier.fillMaxSize().background(EmeraldDeep)) {
        // Background Layer: Choose between silky Crossfade (Fade) or smooth HorizontalPager (Geser)
        if (transitionMode == SlideBackgroundMode.FADE) {
            var dragSum by remember { mutableFloatStateOf(0f) }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragStart = { dragSum = 0f },
                            onHorizontalDrag = { _, dragAmount -> dragSum += dragAmount },
                            onDragEnd = {
                                if (dragSum < -70f) goToSlide(fadeIndex + 1)
                                else if (dragSum > 70f) goToSlide(fadeIndex - 1)
                                dragSum = 0f
                            }
                        )
                    }
                    .testTag("login_slide_fade")
            ) {
                Crossfade(
                    targetState = fadeIndex,
                    animationSpec = tween(durationMillis = 900),
                    label = "slide_crossfade"
                ) { idx ->
                    val slide = slides[idx.coerceIn(0, slides.lastIndex)]
                    SlideArtworkFrame(imageRes = slide.imageRes, contentDescription = slide.title)
                }
            }
        } else {
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = slides.size,
                modifier = Modifier.fillMaxSize().testTag("login_slide_pager")
            ) { page ->
                val slide = slides[page]
                SlideArtworkFrame(imageRes = slide.imageRes, contentDescription = slide.title)
            }
        }

        // Smooth, slow wind-blown fresh & dry leaves drifting across the 4 login slide backgrounds
        WindLeavesOverlay(
            modifier = Modifier.fillMaxSize(),
            leafCount = 6,
            alphaScale = 0.92f,
            durationMillis = 46000
        )

        // Foreground content aligned safely inside system bars
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .imePadding()
        ) {
            // Top bar: App name pill + Otomatis/Manual toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xCC0B3D35),
                    border = BorderStroke(1.dp, Color(0x44FFFFFF)),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(MintHighlight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Recycling,
                                contentDescription = "Logo LaporBersih Nagekeo",
                                tint = EmeraldDeep,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = "LaporBersih",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    onClick = {
                        val next = !isAutoSlide
                        isAutoSlide = next
                        onSlidePreferenceChanged(next, activeIndex)
                    },
                    shape = RoundedCornerShape(50),
                    color = if (isAutoSlide) GoldAccent else Color(0xCC0B3D35),
                    border = BorderStroke(
                        1.dp,
                        if (isAutoSlide) GoldAccent else Color(0x66FFFFFF)
                    ),
                    modifier = Modifier.testTag("toggle_slide_mode_button")
                ) {
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .padding(horizontal = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isAutoSlide) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Ubah putar otomatis",
                            tint = if (isAutoSlide) EmeraldDeep else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isAutoSlide) "Otomatis" else "Manual",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isAutoSlide) EmeraldDeep else Color.White
                        )
                    }
                }
            }

            // Compact Transition Style Toggle (Fade / Geser) aligned cleanly on the right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xB307231E),
                    border = BorderStroke(1.dp, Color(0x44FFFFFF))
                ) {
                    Row(
                        modifier = Modifier.padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        SlideBackgroundMode.entries.forEach { mode ->
                            val selected = transitionMode == mode
                            Surface(
                                onClick = {
                                    transitionMode = mode
                                    val idx = activeIndex.coerceIn(0, slides.lastIndex)
                                    fadeIndex = idx
                                    scope.launch { pagerState.scrollToPage(idx) }
                                },
                                shape = RoundedCornerShape(50),
                                color = if (selected) MintHighlight else Color.Transparent,
                                modifier = Modifier.testTag("transition_mode_${mode.name.lowercase()}")
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) EmeraldDeep else Color.White,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Slide caption, 4-slot clean selector (ZERO clipping!), and gold indicator bars
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isAutoSlide) Icons.Rounded.AutoAwesomeMotion else Icons.Rounded.TouchApp,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Slide ${activeIndex + 1}/4 • ${transitionMode.label} • ${if (isAutoSlide) "Otomatis" else "Manual"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Text(
                    text = currentSlide.title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = currentSlide.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xEBFFFFFF),
                    maxLines = if (isFormExpanded) 2 else 4,
                    overflow = TextOverflow.Ellipsis
                )

                // Equal-width 4 slide buttons — always fits 100% cleanly on screen!
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    slides.forEach { slide ->
                        val selected = slide.index == activeIndex
                        Surface(
                            onClick = { goToSlide(slide.index) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("slide_chip_${slide.index}"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) GoldAccent else Color(0x990B3D35),
                            border = BorderStroke(
                                1.dp,
                                if (selected) GoldAccent else Color(0x55FFFFFF)
                            )
                        ) {
                            Text(
                                text = "${slide.index + 1}. ${slide.badge}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (selected) EmeraldDeep else Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                // Gold active pill indicators
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    slides.forEach { slide ->
                        val active = slide.index == activeIndex
                        val width by animateDpAsState(
                            targetValue = if (active) 32.dp else 10.dp,
                            label = "indicator_width"
                        )
                        val color by animateColorAsState(
                            targetValue = if (active) GoldAccent else Color(0x66FFFFFF),
                            label = "indicator_color"
                        )
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(width)
                                .clip(RoundedCornerShape(4.dp))
                                .background(color)
                                .clickable { goToSlide(slide.index) }
                        )
                    }
                }
            }

            if (isPreviewOnly) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp),
                    color = Color.Transparent
                ) {
                    Button(
                        onClick = { onClosePreview?.invoke() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("close_slide_preview_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldAccent,
                            contentColor = EmeraldDeep
                        )
                    ) {
                        Text(
                            text = "Kembali ke Beranda",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                // Bottom Login & Tier Selection Sheet
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .align(Alignment.CenterHorizontally),
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp,
                    shadowElevation = 16.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isFormExpanded = !isFormExpanded }
                                .padding(bottom = 8.dp)
                                .testTag("toggle_login_sheet_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "LaporBersih Nagekeo",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "#NagekeoBersih • Bidang PLP",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Icon(
                                    imageVector = if (isFormExpanded) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                                    contentDescription = if (isFormExpanded) "Tampilkan latar penuh" else "Buka form masuk",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(8.dp).size(22.dp)
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = isFormExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Pilih Status Wajib Retribusi",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ComplainantTier.entries.forEach { tier ->
                                        val isSelected = selectedTier == tier
                                        val style = tier.style()
                                        Surface(
                                            onClick = {
                                                selectedTier = tier
                                                formError = null
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("tier_option_${tier.gasCode}"),
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (isSelected) style.container else MaterialTheme.colorScheme.surfaceVariant,
                                            border = BorderStroke(
                                                width = if (isSelected) 2.dp else 1.dp,
                                                color = if (isSelected) style.accent else MaterialTheme.colorScheme.outline
                                            )
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = style.icon,
                                                    contentDescription = tier.fullLabel,
                                                    tint = style.accent,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Text(
                                                    text = tier.shortLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected) style.onContainer else MaterialTheme.colorScheme.onSurface,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 2
                                                )
                                            }
                                        }
                                    }
                                }

                                val activeStyle = selectedTier.style()
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = activeStyle.container.copy(alpha = 0.7f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = selectedTier.detailHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = activeStyle.onContainer,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }

                                OutlinedTextField(
                                    value = fullName,
                                    onValueChange = {
                                        fullName = it
                                        formError = null
                                    },
                                    label = { Text("Nama Lengkap") },
                                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("login_name_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = EmeraldPrimary,
                                        focusedLabelColor = EmeraldPrimary
                                    )
                                )

                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = {
                                        phone = it.filter { ch -> ch.isDigit() || ch == '+' }
                                        formError = null
                                    },
                                    label = { Text("Nomor HP / WhatsApp") },
                                    leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("login_phone_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = EmeraldPrimary,
                                        focusedLabelColor = EmeraldPrimary
                                    )
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedTextField(
                                        value = kelurahan,
                                        onValueChange = {
                                            kelurahan = it
                                            formError = null
                                        },
                                        label = { Text("Kelurahan / Desa") },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.LocationOn, contentDescription = null)
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("login_kelurahan_input"),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = EmeraldPrimary,
                                            focusedLabelColor = EmeraldPrimary
                                        )
                                    )
                                    val filteredAreas = remember(kelurahan) {
                                        val q = kelurahan.trim()
                                        val matches = if (q.isEmpty()) SapuConstants.KELURAHAN_NAGEKEO
                                        else SapuConstants.KELURAHAN_NAGEKEO.filter {
                                            it.contains(q, ignoreCase = true)
                                        }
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
                                        label = { Text("Alamat Lengkap / Jalan / RT-RW (Opsional)") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("login_address_input"),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = EmeraldPrimary,
                                            focusedLabelColor = EmeraldPrimary
                                        )
                                    )
                                }

                                if (selectedTier != ComplainantTier.BELUM_TERDAFTAR) {
                                    OutlinedTextField(
                                        value = nikOptional,
                                        onValueChange = { nikOptional = it.filter { ch -> ch.isDigit() }.take(16) },
                                        label = { Text("NIK / ID Wajib (Opsional)") },
                                        leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("login_nik_input")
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
                                            fullName.trim().length < 2 -> {
                                                formError = "Nama lengkap wajib diisi minimal 2 huruf."
                                            }
                                            !SapuConstants.isValidIndonesianPhone(phone) -> {
                                                formError = "Masukkan nomor HP aktif yang valid (9–15 digit)."
                                            }
                                            kelurahan.isBlank() -> {
                                                formError = "Pilih Kelurahan/Desa tempat tinggal Anda."
                                            }
                                            else -> {
                                                onLoginSubmit(
                                                    fullName.trim(),
                                                    phone.trim(),
                                                    kelurahan.trim(),
                                                    addressDetail.trim(),
                                                    nikOptional.trim(),
                                                    selectedTier
                                                )
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("login_submit_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 20.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldPrimary,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text(
                                        text = "Masuk sebagai ${selectedTier.shortLabel}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SlideArtworkFrame(
    imageRes: Int,
    contentDescription: String
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0x8A07231E),
                            0.20f to Color(0x1A07231E),
                            0.55f to Color(0xA607231E),
                            1.0f to Color(0xF507231E)
                        )
                    )
                )
        )
    }
}
