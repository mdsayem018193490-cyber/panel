package com.example.ui.main

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Screenshot
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.BuildConfig
import com.example.R
import com.example.model.DeviceDetails
import com.example.model.GameTarget
import com.example.overlay.FloatingOverlayService
import com.example.state.PanelStateHolder
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonNeon
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.ReadyGreen
import com.example.ui.theme.ReadyGreenBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber

@Composable
fun MainScreen(
    viewModel: MainViewModel = viewModel(),
) {
    val context = LocalContext.current
    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val panelState by viewModel.panelState.collectAsStateWithLifecycle()

    val overlayPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        viewModel.refreshStatus()
    }

    LifecycleResumeEffect(Unit) {
        viewModel.refreshStatus()
        onPauseOrDispose {}
    }

    val openOverlaySettings = {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}"),
        )
        overlayPermissionLauncher.launch(intent)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .drawBehind {
                // Top-left atmospheric crimson radial glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            CrimsonNeon.copy(alpha = 0.22f),
                            CrimsonDeep.copy(alpha = 0.08f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.15f, size.height * 0.08f),
                        radius = size.maxDimension * 0.55f,
                    ),
                    radius = size.maxDimension * 0.55f,
                    center = Offset(size.width * 0.15f, size.height * 0.08f),
                )
                // Bottom-right subtle ember glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            CrimsonPrimary.copy(alpha = 0.14f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.88f, size.height * 0.88f),
                        radius = size.maxDimension * 0.45f,
                    ),
                    radius = size.maxDimension * 0.45f,
                    center = Offset(size.width * 0.88f, size.height * 0.88f),
                )
            }
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            BrandHeaderBanner(isOverlayRunning = panelState.isServiceRunning)

            TargetGameSelectorCard(
                selectedGame = panelState.selectedGame,
                onSelectGame = PanelStateHolder::selectGame,
            )

            DeviceDetailsCard(details = dashboardState.deviceDetails)

            FloatingPermissionCard(
                isGranted = dashboardState.hasOverlayPermission,
                onRequestPermission = openOverlaySettings,
            )

            Spacer(modifier = Modifier.weight(1f, fill = false))

            StartPanelSection(
                hasOverlayPermission = dashboardState.hasOverlayPermission,
                isServiceRunning = panelState.isServiceRunning,
                selectedGame = panelState.selectedGame,
                onStartClick = {
                    if (!Settings.canDrawOverlays(context)) {
                        openOverlaySettings()
                    } else if (panelState.isServiceRunning) {
                        FloatingOverlayService.stop(context)
                    } else {
                        FloatingOverlayService.start(context)
                        launchSelectedGame(context, panelState.selectedGame)
                    }
                },
            )
        }
    }
}

@Composable
private fun BrandHeaderBanner(isOverlayRunning: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        ObsidianElevated.copy(alpha = 0.92f),
                        ObsidianSurface.copy(alpha = 0.95f),
                    ),
                ),
            )
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(CrimsonNeon.copy(alpha = 0.8f), BorderSubtle),
                ),
                shape = RoundedCornerShape(20.dp),
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(id = R.drawable.frg_panel_icon_1797167676097),
            contentDescription = stringResource(R.string.cd_app_emblem),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(58.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(1.5.dp, CrimsonNeon.copy(alpha = 0.85f), RoundedCornerShape(14.dp)),
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = TextPrimary)) { append("FRG ") }
                    withStyle(SpanStyle(color = CrimsonNeon)) { append("PANEL") }
                },
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 26.sp),
                maxLines = 1,
            )
            Text(
                text = BuildConfig.APPLICATION_ID,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        val badgeColor by animateColorAsState(
            targetValue = if (isOverlayRunning) ReadyGreen else TextMuted,
            label = "headerStatus",
        )
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(if (isOverlayRunning) ReadyGreenBg else ObsidianCard)
                .border(1.dp, badgeColor.copy(alpha = 0.6f), CircleShape)
                .padding(horizontal = 10.dp, vertical = 5.dp),
        ) {
            Text(
                text = if (isOverlayRunning) "ACTIVE" else "IDLE",
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = badgeColor,
            )
        }
    }
}

@Composable
private fun DeviceDetailsCard(details: DeviceDetails) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(ObsidianCard.copy(alpha = 0.94f))
            .border(1.dp, BorderSubtle, RoundedCornerShape(20.dp))
            .padding(16.dp)
            .testTag("device_details_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(CrimsonDeep.copy(alpha = 0.45f))
                    .border(1.dp, CrimsonNeon.copy(alpha = 0.5f), RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Smartphone,
                    contentDescription = null,
                    tint = CrimsonNeon,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = stringResource(R.string.device_details_title),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DeviceSpecRow(
                icon = Icons.Default.PhoneAndroid,
                label = "Device Model",
                value = details.manufacturerModel,
            )
            DeviceSpecRow(
                icon = Icons.Default.Layers,
                label = "System OS",
                value = details.androidVersion,
            )
            DeviceSpecRow(
                icon = Icons.Default.DeveloperBoard,
                label = "Architecture",
                value = "${details.cpuAbi} • ${details.cpuCores} Cores",
            )
            DeviceSpecRow(
                icon = Icons.Default.Memory,
                label = "Memory (RAM)",
                value = details.ramSummary,
            )
            DeviceSpecRow(
                icon = Icons.Default.Screenshot,
                label = "Display",
                value = details.screenSummary,
            )
            DeviceSpecRow(
                icon = Icons.Default.BatteryStd,
                label = "Battery",
                value = "${details.batteryPercent}%",
            )
        }
    }
}

@Composable
private fun DeviceSpecRow(
    icon: ImageVector,
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianElevated.copy(alpha = 0.55f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun FloatingPermissionCard(
    isGranted: Boolean,
    onRequestPermission: () -> Unit,
) {
    val accentColor by animateColorAsState(
        targetValue = if (isGranted) ReadyGreen else WarningAmber,
        label = "permColor",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(ObsidianCard.copy(alpha = 0.94f))
            .border(
                width = 1.dp,
                color = if (isGranted) ReadyGreen.copy(alpha = 0.45f) else WarningAmber.copy(alpha = 0.45f),
                shape = RoundedCornerShape(20.dp),
            )
            .padding(16.dp)
            .testTag("floating_permission_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = if (isGranted) Icons.Default.CheckCircle else Icons.Default.WarningAmber,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = stringResource(R.string.floating_permission_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(accentColor.copy(alpha = 0.14f))
                    .border(1.dp, accentColor.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = stringResource(
                        if (isGranted) R.string.permission_granted else R.string.permission_required,
                    ),
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = accentColor,
                )
            }
        }

        Text(
            text = if (isGranted) {
                "Display over other apps is enabled. You can launch FRG CHEATS floating overlay."
            } else {
                "Allow display over other apps permission to render the floating panel, FOV ring, and crosshair."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
        )

        if (!isGranted) {
            OutlinedButton(
                onClick = onRequestPermission,
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.2.dp, WarningAmber),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = WarningAmber),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("grant_overlay_permission_button"),
            ) {
                Text(
                    text = stringResource(R.string.grant_permission_cta),
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    letterSpacing = 1.sp,
                )
            }
        }
    }
}

@Composable
private fun TargetGameSelectorCard(
    selectedGame: GameTarget,
    onSelectGame: (GameTarget) -> Unit,
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(ObsidianCard.copy(alpha = 0.94f))
            .border(1.dp, BorderSubtle, RoundedCornerShape(20.dp))
            .padding(16.dp)
            .testTag("target_game_selector_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(CrimsonDeep.copy(alpha = 0.45f))
                    .border(1.dp, CrimsonNeon.copy(alpha = 0.5f), RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.SportsEsports,
                    contentDescription = null,
                    tint = CrimsonNeon,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = stringResource(R.string.target_game_title),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            GameTarget.entries.forEach { game ->
                val isSelected = game == selectedGame
                val isInstalled = remember(game, context) {
                    context.packageManager.getLaunchIntentForPackage(game.packageName) != null
                }
                val borderColor by animateColorAsState(
                    targetValue = if (isSelected) CrimsonNeon else BorderSubtle,
                    label = "gameBorder",
                )
                val bgBrush = if (isSelected) {
                    Brush.linearGradient(
                        colors = listOf(
                            CrimsonDeep.copy(alpha = 0.55f),
                            ObsidianElevated.copy(alpha = 0.95f),
                        ),
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(
                            ObsidianElevated.copy(alpha = 0.6f),
                            ObsidianSurface.copy(alpha = 0.7f),
                        ),
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(bgBrush)
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = borderColor,
                            shape = RoundedCornerShape(14.dp),
                        )
                        .clickable { onSelectGame(game) }
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("select_game_${game.name.lowercase()}"),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (isSelected) CrimsonPrimary else ObsidianCard,
                                )
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = game.shortBadge,
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (isSelected) Color.White else MoltenGold,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) CrimsonNeon else Color.Transparent,
                                )
                                .border(
                                    width = 1.5.dp,
                                    color = if (isSelected) Color.White else TextMuted,
                                    shape = CircleShape,
                                ),
                        )
                    }

                    Text(
                        text = game.displayName,
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = if (isSelected) TextPrimary else TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Text(
                        text = if (isInstalled) game.packageName else "${game.packageName} • Not installed",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.5.sp,
                        color = if (isInstalled) ReadyGreen else TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun StartPanelSection(
    hasOverlayPermission: Boolean,
    isServiceRunning: Boolean,
    selectedGame: GameTarget,
    onStartClick: () -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = if (isServiceRunning) 1.01f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "startScale",
    )

    val gradientColors = if (isServiceRunning) {
        listOf(Color(0xFF1F2A22), Color(0xFF131D16))
    } else {
        listOf(CrimsonNeon, CrimsonPrimary, CrimsonDeep)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .scale(scale)
                .shadow(
                    elevation = 18.dp,
                    shape = RoundedCornerShape(18.dp),
                    ambientColor = if (isServiceRunning) ReadyGreen else CrimsonNeon,
                    spotColor = if (isServiceRunning) ReadyGreen else CrimsonNeon,
                )
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.horizontalGradient(gradientColors))
                .border(
                    width = 1.4.dp,
                    color = if (isServiceRunning) ReadyGreen.copy(alpha = 0.8f) else CrimsonNeon,
                    shape = RoundedCornerShape(18.dp),
                )
                .clickable(onClick = onStartClick)
                .height(58.dp)
                .minimumInteractiveComponentSize()
                .testTag("start_panel_button"),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = if (isServiceRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = if (isServiceRunning) ReadyGreen else Color.White,
                    modifier = Modifier.size(26.dp),
                )
                Text(
                    text = if (isServiceRunning) {
                        stringResource(R.string.stop_panel_cta)
                    } else {
                        "START • ${selectedGame.shortBadge}"
                    },
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    letterSpacing = 1.6.sp,
                    color = if (isServiceRunning) ReadyGreen else Color.White,
                )
            }
        }

        Text(
            text = stringResource(
                when {
                    isServiceRunning -> R.string.panel_running_hint
                    hasOverlayPermission -> R.string.panel_permission_ready_hint
                    else -> R.string.panel_ready_hint
                },
            ),
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = TextSecondary,
        )
    }
}

private fun launchSelectedGame(context: Context, game: GameTarget) {
    val launchIntent = context.packageManager.getLaunchIntentForPackage(game.packageName)
    if (launchIntent != null) {
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launchIntent)
    } else {
        Toast.makeText(
            context,
            context.getString(R.string.game_not_installed_toast, game.displayName),
            Toast.LENGTH_SHORT,
        ).show()
    }
}
