package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.PersonAddAlt1
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ComplainantTier
import com.example.model.ReportSyncStatus
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberStatus
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralError
import com.example.ui.theme.MintContainer
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnCoralContainer
import com.example.ui.theme.OnMintContainer
import com.example.ui.theme.TealSecondary

data class TierStyle(
    val accent: Color,
    val container: Color,
    val onContainer: Color,
    val icon: ImageVector
)

fun ComplainantTier.style(): TierStyle = when (this) {
    ComplainantTier.LUNAS -> TierStyle(
        accent = TealSecondary,
        container = MintContainer,
        onContainer = OnMintContainer,
        icon = Icons.Rounded.CheckCircle
    )
    ComplainantTier.BELUM_BAYAR -> TierStyle(
        accent = AmberStatus,
        container = AmberContainer,
        onContainer = OnAmberContainer,
        icon = Icons.Rounded.HourglassTop
    )
    ComplainantTier.BELUM_TERDAFTAR -> TierStyle(
        accent = CoralError,
        container = CoralContainer,
        onContainer = OnCoralContainer,
        icon = Icons.Rounded.PersonAddAlt1
    )
}

fun ReportSyncStatus.colors(): Pair<Color, Color> = when (this) {
    ReportSyncStatus.TERKIRIM -> MintContainer to OnMintContainer
    ReportSyncStatus.MENUNGGU_KIRIM -> AmberContainer to OnAmberContainer
    ReportSyncStatus.GAGAL_KIRIM -> CoralContainer to OnCoralContainer
}

@Composable
fun TierBadge(
    tier: ComplainantTier,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val style = tier.style()
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = style.container
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 8.dp else 12.dp,
                vertical = if (compact) 4.dp else 6.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = style.icon,
                contentDescription = tier.fullLabel,
                tint = style.accent,
                modifier = Modifier.size(if (compact) 14.dp else 16.dp)
            )
            Text(
                text = tier.shortLabel,
                style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = style.onContainer
            )
        }
    }
}

@Composable
fun SyncStatusBadge(
    status: ReportSyncStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = status.colors()
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}
