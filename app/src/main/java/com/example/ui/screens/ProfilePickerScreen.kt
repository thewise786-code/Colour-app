package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.db.ChildProfileEntity
import com.example.data.model.CrayonPalette
import com.example.ui.components.KidIconButton
import com.example.ui.components.ProfileAvatarBadge
import com.example.ui.components.avatarIcons
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.MintGreen
import com.example.ui.theme.NavyInk
import com.example.ui.theme.OutlineSoft
import com.example.ui.theme.PaperWhite
import com.example.ui.theme.WarmWhite

@Composable
fun ProfilePickerScreen(
    profiles: List<ChildProfileEntity>,
    activeProfileId: Long?,
    canGoBack: Boolean,
    onBack: () -> Unit,
    onSelectProfile: (ChildProfileEntity) -> Unit,
    onCreateProfile: (name: String, colorArgb: Int, iconIndex: Int) -> Unit,
    onDeleteProfile: (Long) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var deleteCandidate by remember { mutableStateOf<ChildProfileEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 840.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (canGoBack) {
                KidIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.canvas_back),
                    onClick = onBack,
                    testTag = "profiles_back_button"
                )
            } else {
                Spacer(modifier = Modifier.size(64.dp))
            }

            Text(
                text = stringResource(R.string.profiles_title),
                style = MaterialTheme.typography.headlineLarge,
                color = NavyInk,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.size(64.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(profiles, key = { it.id }) { profile ->
                val isSelected = profile.id == activeProfileId
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_card_${profile.id}")
                        .clip(RoundedCornerShape(32.dp))
                        .clickable { onSelectProfile(profile) },
                    shape = RoundedCornerShape(32.dp),
                    color = WarmWhite,
                    shadowElevation = 5.dp,
                    border = BorderStroke(
                        width = if (isSelected) 4.dp else 2.dp,
                        color = if (isSelected) MintGreen else OutlineSoft
                    )
                ) {
                    Box(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MintGreen,
                                modifier = Modifier.align(Alignment.TopEnd).size(26.dp)
                            )
                        }

                        if (profiles.size > 1) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .semantics { contentDescription = "Remove ${profile.name}" }
                                    .clickable { deleteCandidate = profile },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = null,
                                    tint = NavyInk.copy(alpha = 0.4f),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ProfileAvatarBadge(
                                colorArgb = profile.avatarColorArgb,
                                iconIndex = profile.avatarIconIndex,
                                sizeDp = 82
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = profile.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = NavyInk,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            item(key = "add_new_artist") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .testTag("add_profile_button")
                        .clip(RoundedCornerShape(32.dp))
                        .clickable { showCreateDialog = true },
                    shape = RoundedCornerShape(32.dp),
                    color = PaperWhite.copy(alpha = 0.85f),
                    border = BorderStroke(3.dp, CoralPrimary.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(CoralPrimary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = CoralPrimary,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.profiles_add),
                            style = MaterialTheme.typography.titleMedium,
                            color = CoralPrimary
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateProfileDialog(
            onSave = { name, colorArgb, iconIdx ->
                showCreateDialog = false
                onCreateProfile(name, colorArgb, iconIdx)
            },
            onDismiss = { showCreateDialog = false }
        )
    }

    deleteCandidate?.let { victim ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            shape = RoundedCornerShape(32.dp),
            containerColor = WarmWhite,
            title = {
                Text(
                    text = stringResource(R.string.profiles_delete_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = NavyInk
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.profiles_delete_message),
                    style = MaterialTheme.typography.bodyLarge,
                    color = NavyInk
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = victim.id
                        deleteCandidate = null
                        onDeleteProfile(id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                    shape = CircleShape,
                    modifier = Modifier.height(52.dp)
                ) {
                    Text(stringResource(R.string.profiles_delete))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { deleteCandidate = null },
                    modifier = Modifier.height(52.dp)
                ) {
                    Text(stringResource(R.string.profiles_cancel), color = NavyInk)
                }
            }
        )
    }
}

@Composable
private fun CreateProfileDialog(
    onSave: (name: String, colorArgb: Int, iconIndex: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var colorIndex by remember { mutableIntStateOf(0) }
    var iconIndex by remember { mutableIntStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(32.dp),
        containerColor = WarmWhite,
        title = {
            Text(
                text = stringResource(R.string.profiles_add),
                style = MaterialTheme.typography.headlineMedium,
                color = NavyInk
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(18) },
                    label = { Text(stringResource(R.string.profiles_name_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                )

                Text(
                    text = stringResource(R.string.profiles_pick_color),
                    style = MaterialTheme.typography.labelLarge,
                    color = NavyInk
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CrayonPalette.avatarColors.forEachIndexed { idx, color ->
                        val selected = idx == colorIndex
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { colorIndex = idx },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (selected) 3.5.dp else 0.dp,
                                        color = if (selected) NavyInk else Color.Transparent,
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    avatarIcons.forEachIndexed { idx, icon ->
                        val selected = idx == iconIndex
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { iconIndex = idx },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) NavyInk else PaperWhite),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) PaperWhite else NavyInk,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val chosenColor = CrayonPalette.avatarColors[colorIndex].toArgb()
                    onSave(name, chosenColor, iconIndex)
                },
                enabled = name.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = MintGreen),
                shape = CircleShape,
                modifier = Modifier.height(52.dp).testTag("save_profile_button")
            ) {
                Text(stringResource(R.string.profiles_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.height(52.dp)) {
                Text(stringResource(R.string.profiles_cancel), color = NavyInk)
            }
        }
    )
}
