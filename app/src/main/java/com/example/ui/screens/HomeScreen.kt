package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.db.ChildProfileEntity
import com.example.ui.components.KidIconButton
import com.example.ui.components.ProfileAvatarBadge
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MutedInk
import com.example.ui.theme.NavyInk
import com.example.ui.theme.OutlineSoft
import com.example.ui.theme.PaperWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftButter
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.WarmWhite

@Composable
fun HomeScreen(
    activeProfile: ChildProfileEntity?,
    soundEnabled: Boolean,
    savedCount: Int,
    onSwitchProfile: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenTapFill: () -> Unit,
    onOpenFreeDraw: () -> Unit,
    onOpenMyArtwork: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header: Profile switcher pill + Sound toggle (64dp touch targets)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 900.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                modifier = Modifier
                    .height(64.dp)
                    .testTag("switch_profile_button")
                    .clip(CircleShape)
                    .semantics { contentDescription = "Switch child profile" }
                    .clickable(onClick = onSwitchProfile),
                shape = CircleShape,
                color = WarmWhite,
                shadowElevation = 4.dp,
                border = BorderStroke(2.dp, OutlineSoft)
            ) {
                Row(
                    modifier = Modifier.padding(start = 6.dp, end = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProfileAvatarBadge(
                        colorArgb = activeProfile?.avatarColorArgb ?: 0xFFFF6B57.toInt(),
                        iconIndex = activeProfile?.avatarIconIndex ?: 0,
                        sizeDp = 50
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = activeProfile?.name ?: "Artist",
                        style = MaterialTheme.typography.titleMedium,
                        color = NavyInk
                    )
                }
            }

            KidIconButton(
                icon = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                contentDescription = stringResource(if (soundEnabled) R.string.home_sound_on else R.string.home_sound_off),
                onClick = onToggleSound,
                containerColor = if (soundEnabled) SunnyYellow else WarmWhite,
                iconTint = NavyInk,
                testTag = "sound_toggle_button"
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Cheerful Mascot Welcome Hero Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 900.dp),
            shape = RoundedCornerShape(36.dp),
            color = SoftButter,
            border = BorderStroke(2.5.dp, OutlineSoft),
            shadowElevation = 3.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.home_greeting, activeProfile?.name ?: "Friend"),
                        style = MaterialTheme.typography.headlineLarge,
                        color = NavyInk
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.home_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MutedInk
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Image(
                    painter = painterResource(id = R.drawable.img_mascot_hero),
                    contentDescription = stringResource(R.string.cd_mascot),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(28.dp))
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Responsive Big Mode Cards (portrait stacked, wide screen side-by-side)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 900.dp)
        ) {
            val isWide = maxWidth >= 600.dp
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    BigModeCard(
                        title = stringResource(R.string.mode_tap_fill),
                        subtitle = stringResource(R.string.mode_tap_fill_desc),
                        badge = stringResource(R.string.home_badge_pictures),
                        icon = Icons.Rounded.FormatColorFill,
                        cardColor = CoralPrimary,
                        onClick = onOpenTapFill,
                        modifier = Modifier.weight(1f).height(240.dp),
                        testTag = "mode_tap_fill_card"
                    )
                    BigModeCard(
                        title = stringResource(R.string.mode_free_draw),
                        subtitle = stringResource(R.string.mode_free_draw_desc),
                        badge = stringResource(R.string.home_badge_blank),
                        icon = Icons.Rounded.Brush,
                        cardColor = SkyBlue,
                        onClick = onOpenFreeDraw,
                        modifier = Modifier.weight(1f).height(240.dp),
                        testTag = "mode_free_draw_card"
                    )
                    BigModeCard(
                        title = stringResource(R.string.mode_my_artwork),
                        subtitle = stringResource(R.string.mode_my_artwork_desc),
                        badge = stringResource(R.string.home_badge_saved, savedCount),
                        icon = Icons.Rounded.Collections,
                        cardColor = MintGreen,
                        onClick = onOpenMyArtwork,
                        modifier = Modifier.weight(1f).height(240.dp),
                        testTag = "mode_my_artwork_card"
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    BigModeCardHorizontal(
                        title = stringResource(R.string.mode_tap_fill),
                        subtitle = stringResource(R.string.mode_tap_fill_desc),
                        badge = stringResource(R.string.home_badge_pictures),
                        icon = Icons.Rounded.FormatColorFill,
                        cardColor = CoralPrimary,
                        onClick = onOpenTapFill,
                        testTag = "mode_tap_fill_card"
                    )
                    BigModeCardHorizontal(
                        title = stringResource(R.string.mode_free_draw),
                        subtitle = stringResource(R.string.mode_free_draw_desc),
                        badge = stringResource(R.string.home_badge_blank),
                        icon = Icons.Rounded.Brush,
                        cardColor = SkyBlue,
                        onClick = onOpenFreeDraw,
                        testTag = "mode_free_draw_card"
                    )
                    BigModeCardHorizontal(
                        title = stringResource(R.string.mode_my_artwork),
                        subtitle = stringResource(R.string.mode_my_artwork_desc),
                        badge = stringResource(R.string.home_badge_saved, savedCount),
                        icon = Icons.Rounded.Collections,
                        cardColor = MintGreen,
                        onClick = onOpenMyArtwork,
                        testTag = "mode_my_artwork_card"
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun BigModeCard(
    title: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    cardColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "card_scale"
    )

    Surface(
        modifier = modifier
            .scale(scale)
            .testTag(testTag)
            .clip(RoundedCornerShape(36.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                onClick = onClick
            ),
        shape = RoundedCornerShape(36.dp),
        color = cardColor,
        shadowElevation = 6.dp,
        border = BorderStroke(3.dp, Color.Black.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(22.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(PaperWhite.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = PaperWhite,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = PaperWhite.copy(alpha = 0.24f)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelMedium,
                        color = PaperWhite,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = PaperWhite
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PaperWhite.copy(alpha = 0.92f)
                )
            }
        }
    }
}

@Composable
private fun BigModeCardHorizontal(
    title: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    cardColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "hcard_scale"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .testTag(testTag)
            .clip(RoundedCornerShape(36.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                onClick = onClick
            ),
        shape = RoundedCornerShape(36.dp),
        color = cardColor,
        shadowElevation = 6.dp,
        border = BorderStroke(3.dp, Color.Black.copy(alpha = 0.08f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(PaperWhite.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = PaperWhite,
                    modifier = Modifier.size(38.dp)
                )
            }
            Spacer(modifier = Modifier.width(18.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = PaperWhite
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PaperWhite.copy(alpha = 0.92f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = CircleShape,
                    color = PaperWhite.copy(alpha = 0.24f)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelMedium,
                        color = PaperWhite,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}
