package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.model.ColoringColor
import com.example.data.model.CrayonPalette
import com.example.ui.theme.NavyInk
import com.example.ui.theme.OutlineSoft
import com.example.ui.theme.PaperWhite
import com.example.ui.theme.WarmWhite

val avatarIcons: List<ImageVector> = listOf(
    Icons.Rounded.Face,
    Icons.Rounded.Pets,
    Icons.Rounded.Star,
    Icons.Rounded.Favorite,
    Icons.Rounded.RocketLaunch,
    Icons.Rounded.AutoAwesome
)

/**
 * Friendly 64dp+ circular tool button designed specifically for small hands (ages 2-8).
 */
@Composable
fun KidIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = WarmWhite,
    iconTint: Color = NavyInk,
    selected: Boolean = false,
    testTag: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 450f),
        label = "btn_scale"
    )

    val bg = when {
        !enabled -> containerColor.copy(alpha = 0.45f)
        selected -> NavyInk
        else -> containerColor
    }
    val fg = when {
        !enabled -> iconTint.copy(alpha = 0.35f)
        selected -> PaperWhite
        else -> iconTint
    }

    Surface(
        modifier = modifier
            .size(64.dp)
            .scale(scale)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clip(CircleShape)
            .semantics { this.contentDescription = contentDescription }
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                onClick = onClick
            ),
        shape = CircleShape,
        color = bg,
        shadowElevation = if (enabled) 4.dp else 0.dp,
        border = BorderStroke(
            width = if (selected) 3.dp else 2.dp,
            color = if (selected) PaperWhite else OutlineSoft
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

/**
 * Big friendly rounded pill button with minimum 64dp height.
 */
@Composable
fun KidPillButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = PaperWhite,
    testTag: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 450f),
        label = "pill_scale"
    )

    Surface(
        modifier = modifier
            .scale(scale)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clip(RoundedCornerShape(32.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                onClick = onClick
            ),
        shape = RoundedCornerShape(32.dp),
        color = containerColor,
        shadowElevation = 5.dp,
        border = BorderStroke(2.dp, Color.Black.copy(alpha = 0.08f))
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = contentColor
            )
        }
    }
}

/**
 * Tactile 12-color crayon swatch picker bar with 64dp touch targets and clear selected indicator.
 */
@Composable
fun CrayonColorBar(
    selectedColor: ColoringColor,
    isEraserSelected: Boolean,
    onColorSelected: (ColoringColor, Int) -> Unit,
    onEraserToggle: () -> Unit,
    modifier: Modifier = Modifier,
    colors: List<ColoringColor> = CrayonPalette.twelveColors
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = WarmWhite,
        shadowElevation = 6.dp,
        border = BorderStroke(2.dp, OutlineSoft)
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item(key = "eraser_swatch") {
                val isSelected = isEraserSelected
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.08f else 1f,
                    animationSpec = spring(dampingRatio = 0.55f),
                    label = "eraser_scale"
                )
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .scale(scale)
                        .testTag("eraser_button")
                        .clip(CircleShape)
                        .semantics { contentDescription = "Eraser" }
                        .clickable(onClick = onEraserToggle),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(PaperWhite)
                            .border(
                                width = if (isSelected) 4.dp else 2.5.dp,
                                color = if (isSelected) NavyInk else OutlineSoft,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CleaningServices,
                            contentDescription = null,
                            tint = NavyInk,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            itemsIndexed(colors, key = { _, item -> item.id }) { index, swatch ->
                val isSelected = !isEraserSelected && selectedColor.id == swatch.id
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.12f else 1f,
                    animationSpec = spring(dampingRatio = 0.55f),
                    label = "swatch_scale"
                )
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .scale(scale)
                        .testTag("color_${swatch.id}")
                        .clip(CircleShape)
                        .semantics { contentDescription = "${swatch.name} crayon" }
                        .clickable { onColorSelected(swatch, index) },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (isSelected) 54.dp else 46.dp)
                            .clip(CircleShape)
                            .background(swatch.color)
                            .border(
                                width = if (isSelected) 4.dp else 2.dp,
                                color = if (isSelected) NavyInk else PaperWhite,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = PaperWhite,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileAvatarBadge(
    colorArgb: Int,
    iconIndex: Int,
    modifier: Modifier = Modifier,
    sizeDp: Int = 52
) {
    val icon = avatarIcons[iconIndex.coerceIn(0, avatarIcons.lastIndex)]
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(Color(colorArgb))
            .border(3.dp, PaperWhite, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PaperWhite,
            modifier = Modifier.size((sizeDp * 0.55f).dp)
        )
    }
}
