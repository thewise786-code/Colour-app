package com.example.ui.screens

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.KidPillButton
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MutedInk
import com.example.ui.theme.NavyInk
import com.example.ui.theme.PinkBubble
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunnyYellow

@Composable
fun SplashScreen(onPlayClick: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "mascot_bob")
    val bobOffset by transition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob_y"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Gentle decorative confetti dots in background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(SunnyYellow.copy(alpha = 0.25f), radius = w * 0.14f, center = Offset(w * 0.08f, h * 0.12f))
            drawCircle(SkyBlue.copy(alpha = 0.18f), radius = w * 0.16f, center = Offset(w * 0.92f, h * 0.18f))
            drawCircle(MintGreen.copy(alpha = 0.20f), radius = w * 0.15f, center = Offset(w * 0.12f, h * 0.88f))
            drawCircle(PinkBubble.copy(alpha = 0.18f), radius = w * 0.13f, center = Offset(w * 0.9f, h * 0.84f))
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            val isLandscape = maxWidth > maxHeight
            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_mascot_hero),
                        contentDescription = stringResource(R.string.cd_mascot),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(230.dp)
                            .offset(y = bobOffset.dp)
                            .clip(RoundedCornerShape(48.dp))
                    )
                    Spacer(modifier = Modifier.width(36.dp))
                    SplashTextAndAction(onPlayClick = onPlayClick)
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_mascot_hero),
                        contentDescription = stringResource(R.string.cd_mascot),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(270.dp)
                            .offset(y = bobOffset.dp)
                            .clip(RoundedCornerShape(48.dp))
                    )
                    Spacer(modifier = Modifier.height(28.dp))
                    SplashTextAndAction(onPlayClick = onPlayClick)
                }
            }
        }
    }
}

@Composable
private fun SplashTextAndAction(onPlayClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.displayLarge,
            color = NavyInk,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.splash_tagline),
            style = MaterialTheme.typography.titleLarge,
            color = MutedInk,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))
        KidPillButton(
            label = stringResource(R.string.splash_start),
            icon = Icons.Rounded.PlayArrow,
            onClick = onPlayClick,
            containerColor = CoralPrimary,
            modifier = Modifier.width(220.dp),
            testTag = "splash_play_button"
        )
    }
}
