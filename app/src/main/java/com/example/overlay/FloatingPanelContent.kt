package com.example.overlay

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.R
import com.example.model.CrosshairStyle
import com.example.model.OverlayColors
import com.example.model.PanelTab
import com.example.model.PanelUiState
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
import com.example.ui.theme.ObsidianSidebar
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.ReadyGreen
import com.example.ui.theme.ReadyGreenBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun FloatingPanelRoot(
    onDrag: (dx: Float, dy: Float) -> Unit,
    onCloseService: () -> Unit,
) {
    val state by PanelStateHolder.state.collectAsStateWithLifecycle()

    if (state.isMinimized) {
        MinimizedFloatingBubble(
            onDrag = onDrag,
            onExpand = { PanelStateHolder.setMinimized(false) },
        )
    } else {
        ExpandedFrgCheatsPanel(
            state = state,
            onDrag = onDrag,
            onMinimize = { PanelStateHolder.setMinimized(true) },
            onClose = onCloseService,
        )
    }
}

@Composable
private fun MinimizedFloatingBubble(
    onDrag: (dx: Float, dy: Float) -> Unit,
    onExpand: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(58.dp)
            .shadow(14.dp, CircleShape, spotColor = CrimsonNeon, ambientColor = CrimsonNeon)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(ObsidianElevated, ObsidianBg),
                ),
            )
            .border(2.dp, CrimsonNeon, CircleShape)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount.x, dragAmount.y)
                }
            }
            .clickable(onClick = onExpand)
            .testTag("floating_bubble_restore"),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.frg_panel_icon_1797167676097),
            contentDescription = stringResource(R.string.cd_restore_panel),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape),
        )
    }
}

@Composable
private fun ExpandedFrgCheatsPanel(
    state: PanelUiState,
    onDrag: (dx: Float, dy: Float) -> Unit,
    onMinimize: () -> Unit,
    onClose: () -> Unit,
) {
    val config = LocalConfiguration.current
    val screenWidthDp = config.screenWidthDp
    val panelWidth = if (screenWidthDp >= 560) 530.dp else (screenWidthDp - 20).coerceIn(310, 410).dp
    val maxContentHeight = if (config.screenHeightDp >= 500) 325.dp else 235.dp
    val panelShape = RoundedCornerShape(16.dp)
    val bgAlpha = state.panelOpacity

    Box(
        modifier = Modifier
            .width(panelWidth)
            .shadow(
                elevation = 20.dp,
                shape = panelShape,
                ambientColor = CrimsonNeon,
                spotColor = CrimsonNeon,
            )
            .clip(panelShape)
            .background(ObsidianBg.copy(alpha = bgAlpha))
            .border(
                width = 1.8.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        CrimsonNeon,
                        CrimsonPrimary,
                        CrimsonNeon.copy(alpha = 0.85f),
                    ),
                ),
                shape = panelShape,
            )
            .testTag("floating_panel_container"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            PanelHeaderBar(
                onDrag = onDrag,
                onMinimize = onMinimize,
                onClose = onClose,
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(CrimsonNeon.copy(alpha = 0.45f)),
            )

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 210.dp, max = maxContentHeight),
            ) {
                val showRightArtPane = maxWidth >= 460.dp

                Row(modifier = Modifier.fillMaxWidth()) {
                    PanelSidebar(
                        activeTab = state.activeTab,
                        onSelectTab = PanelStateHolder::selectTab,
                        compact = !showRightArtPane,
                    )

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(BorderSubtle),
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(10.dp),
                    ) {
                        PanelMainContent(
                            state = state,
                            showInlineStatus = !showRightArtPane,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    if (showRightArtPane) {
                        PanelVisualShowcase(
                            state = state,
                            modifier = Modifier
                                .width(142.dp)
                                .fillMaxHeight()
                                .padding(top = 10.dp, bottom = 10.dp, end = 10.dp),
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianSidebar.copy(alpha = 0.92f))
                    .border(width = 0.5.dp, color = BorderSubtle)
                    .padding(vertical = 5.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = buildAnnotatedString {
                        append("Crafted with ")
                        withStyle(SpanStyle(color = CrimsonNeon)) { append("♥") }
                        append(" by ")
                        withStyle(SpanStyle(color = TextPrimary, fontWeight = FontWeight.SemiBold)) {
                            append("FRG Cheats")
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 11.sp,
                        color = TextSecondary,
                    ),
                )
            }
        }
    }
}

@Composable
private fun PanelHeaderBar(
    onDrag: (dx: Float, dy: Float) -> Unit,
    onMinimize: () -> Unit,
    onClose: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        ObsidianElevated.copy(alpha = 0.95f),
                        ObsidianSurface.copy(alpha = 0.95f),
                        CrimsonDeep.copy(alpha = 0.35f),
                    ),
                ),
            )
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount.x, dragAmount.y)
                }
            }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(CrimsonNeon),
                )
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(MoltenGold),
                )
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(ReadyGreen),
                )
            }
            CrownVectorIcon(modifier = Modifier.size(22.dp))
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = TextPrimary)) { append("FRG ") }
                    withStyle(SpanStyle(color = CrimsonNeon)) { append("CHEATS") }
                },
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                letterSpacing = 1.2.sp,
                maxLines = 1,
            )
            Text(
                text = stringResource(R.string.brand_subtitle),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 11.sp,
                    color = TextSecondary,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            HeaderControlIcon(
                icon = Icons.Default.Remove,
                contentDescription = stringResource(R.string.cd_minimize_panel),
                testTag = "panel_minimize_button",
                onClick = onMinimize,
            )
            HeaderControlIcon(
                icon = Icons.Default.Close,
                contentDescription = stringResource(R.string.cd_close_panel),
                testTag = "panel_close_button",
                tint = CrimsonNeon,
                onClick = onClose,
            )
        }
    }
}

@Composable
private fun HeaderControlIcon(
    icon: ImageVector,
    contentDescription: String,
    testTag: String,
    tint: Color = TextPrimary,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(ObsidianCard.copy(alpha = 0.9f))
            .border(1.dp, BorderSubtle, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun PanelSidebar(
    activeTab: PanelTab,
    onSelectTab: (PanelTab) -> Unit,
    compact: Boolean,
) {
    val sidebarWidth = if (compact) 84.dp else 102.dp
    Column(
        modifier = Modifier
            .width(sidebarWidth)
            .fillMaxHeight()
            .background(ObsidianSidebar.copy(alpha = 0.88f))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 6.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        PanelTab.entries.forEach { tab ->
            val selected = tab == activeTab
            val bgColor by animateColorAsState(
                targetValue = if (selected) CrimsonPrimary else Color.Transparent,
                label = "tabBg",
            )
            val textColor by animateColorAsState(
                targetValue = if (selected) TextPrimary else TextSecondary,
                label = "tabText",
            )
            val icon = tabIcon(tab, selected)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(bgColor)
                    .clickable { onSelectTab(tab) }
                    .padding(horizontal = 7.dp, vertical = 8.dp)
                    .testTag("tab_${tab.name.lowercase()}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = tab.label,
                    tint = textColor,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = tab.label,
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun tabIcon(tab: PanelTab, selected: Boolean): ImageVector {
    return when (tab) {
        PanelTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        PanelTab.AIM -> if (selected) Icons.Filled.GpsFixed else Icons.Outlined.GpsFixed
        PanelTab.ESP -> if (selected) Icons.Filled.Visibility else Icons.Outlined.Visibility
        PanelTab.BRUTAL -> if (selected) Icons.Filled.Security else Icons.Outlined.Security
        PanelTab.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
        PanelTab.ABOUT -> if (selected) Icons.Filled.Info else Icons.Outlined.Info
    }
}

@Composable
private fun PanelMainContent(
    state: PanelUiState,
    showInlineStatus: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(ObsidianCard.copy(alpha = 0.85f))
            .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
            .verticalScroll(rememberScrollState())
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (showInlineStatus) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SectionHeader(tab = state.activeTab)
                StatusPill(isActive = state.hasAnyActiveModule)
            }
        } else {
            SectionHeader(tab = state.activeTab)
        }

        when (state.activeTab) {
            PanelTab.HOME -> HomeTabContent(state)
            PanelTab.AIM -> AimTabContent(state)
            PanelTab.ESP -> EspTabContent(state)
            PanelTab.BRUTAL -> BrutalTabContent(state)
            PanelTab.SETTINGS -> SettingsTabContent(state)
            PanelTab.ABOUT -> AboutTabContent(state)
        }
    }
}

@Composable
private fun SectionHeader(tab: PanelTab) {
    val title = when (tab) {
        PanelTab.HOME -> "AIMBOT SETTINGS"
        PanelTab.AIM -> "AIM & FOV HUD"
        PanelTab.ESP -> "ESP & LOCATION"
        PanelTab.BRUTAL -> "BRUTAL MODULES"
        PanelTab.SETTINGS -> "HUD STUDIO"
        PanelTab.ABOUT -> "PANEL INFO"
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = tabIcon(tab, true),
            contentDescription = null,
            tint = CrimsonNeon,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = title,
            fontFamily = RajdhaniFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = TextPrimary,
            letterSpacing = 0.8.sp,
        )
    }
}

@Composable
private fun HomeTabContent(state: PanelUiState) {
    PanelSwitchRow(
        label = "Enable Aimbot",
        checked = state.enableAimbot,
        testTag = "toggle_enable_aimbot",
        onToggle = { checked -> PanelStateHolder.updateToggle { it.copy(enableAimbot = checked) } },
    )
    PanelSwitchRow(
        label = "Show FOV Circle",
        checked = state.fovEnabled,
        testTag = "toggle_fov_circle",
        onToggle = PanelStateHolder::setFovEnabled,
    )
    FovSliderRow(
        label = "Aim FOV",
        value = state.aimFov,
        onValueChange = PanelStateHolder::setAimFov,
    )
    ColorSwatchRow(
        label = "FOV Color",
        selectedArgb = state.fovColorArgb,
        onSelectColor = PanelStateHolder::setFovColor,
    )
    PanelSwitchRow(
        label = "Crosshair HUD",
        checked = state.crosshairEnabled,
        testTag = "toggle_crosshair_hud",
        onToggle = PanelStateHolder::setCrosshairEnabled,
    )
    CrosshairStyleSelector(
        selected = state.crosshairStyle,
        onSelect = PanelStateHolder::setCrosshairStyle,
    )
    ColorSwatchRow(
        label = "Crosshair Color",
        selectedArgb = state.crosshairColorArgb,
        onSelectColor = PanelStateHolder::setCrosshairColor,
    )
    PanelSwitchRow(
        label = "No Recoil",
        checked = state.noRecoil,
        testTag = "toggle_no_recoil",
        onToggle = { checked -> PanelStateHolder.updateToggle { it.copy(noRecoil = checked) } },
    )
    PanelSwitchRow(
        label = "No Reload",
        checked = state.noReload,
        testTag = "toggle_no_reload",
        onToggle = { checked -> PanelStateHolder.updateToggle { it.copy(noReload = checked) } },
    )
    PanelSwitchRow(
        label = "Ignore Knock",
        checked = state.ignoreKnock,
        testTag = "toggle_ignore_knock",
        onToggle = { checked -> PanelStateHolder.updateToggle { it.copy(ignoreKnock = checked) } },
    )
}

@Composable
private fun AimTabContent(state: PanelUiState) {
    PanelSwitchRow(
        label = "Enable Aimbot",
        checked = state.enableAimbot,
        testTag = "aim_toggle_aimbot",
        onToggle = { checked -> PanelStateHolder.updateToggle { it.copy(enableAimbot = checked) } },
    )
    PanelSwitchRow(
        label = "Headshot Lock",
        checked = state.headshotLock,
        testTag = "aim_toggle_headshot",
        onToggle = { checked -> PanelStateHolder.updateToggle { it.copy(headshotLock = checked) } },
    )
    PanelSwitchRow(
        label = "Smooth Aim",
        checked = state.smoothAim,
        testTag = "aim_toggle_smooth",
        onToggle = { checked -> PanelStateHolder.updateToggle { it.copy(smoothAim = checked) } },
    )
    PanelSwitchRow(
        label = "Show FOV Circle",
        checked = state.fovEnabled,
        testTag = "aim_toggle_fov",
        onToggle = PanelStateHolder::setFovEnabled,
    )
    FovSliderRow(
        label = "Aim FOV",
        value = state.aimFov,
        onValueChange = PanelStateHolder::setAimFov,
    )
    ColorSwatchRow(
        label = "FOV Color",
        selectedArgb = state.fovColorArgb,
        onSelectColor = PanelStateHolder::setFovColor,
    )
    PanelSwitchRow(
        label = "No Recoil",
        checked = state.noRecoil,
        testTag = "aim_toggle_norecoil",
        onToggle = { checked -> PanelStateHolder.updateToggle { it.copy(noRecoil = checked) } },
    )
    PanelSwitchRow(
        label = "Ignore Knock",
        checked = state.ignoreKnock,
        testTag = "aim_toggle_ignore_knock",
        onToggle = { checked -> PanelStateHolder.updateToggle { it.copy(ignoreKnock = checked) } },
    )
}

@Composable
private fun EspTabContent(state: PanelUiState) {
    PanelSwitchRow(
        label = "ESP Line",
        checked = state.espLine,
        testTag = "esp_toggle_line",
        onToggle = { checked -> PanelStateHolder.updateToggle { it.copy(espLine = checked) } },
    )
    PanelSwitchRow(
        label = "ESP Box",
        checked = state.espBox,
        testTag = "esp_toggle_box",
        onToggle = { checked -> PanelStateHolder.updateToggle { it.copy(espBox = checked) } },
    )
    PanelSwitchRow(
        label = "ESP Distance",
        checked = state.espDistance,
        testTag = "esp_toggle_distance",
        onToggle = { checked -> PanelStateHolder.updateToggle { it.copy(espDistance = checked) } },
    )
    PanelSwitchRow(
        label = "ESP Name",
        checked = state.espName,
        testTag = "esp_toggle_name",
        onToggle = { checked -> PanelStateHolder.updateToggle { it.copy(espName = checked) } },
    )
    PanelSwitchRow(
        label = "ESP Health",
        checked = state.espHealth,
        testTag = "esp_toggle_health",
        onToggle = { checked -> PanelStateHolder.updateToggle { it.copy(espHealth = checked) } },
    )
    PanelSwitchRow(
        label = "ESP Location",
        checked = state.espLocation,
        testTag = "esp_toggle_location",
        onToggle = { checked -> PanelStateHolder.updateToggle { it.copy(espLocation = checked) } },
    )
    PanelSwitchRow(
        label = "Enemy Radar",
        checked = state.enemyRadar,
        testTag = "esp_toggle_radar",
        onToggle = { checked -> PanelStateHolder.updateToggle { it.copy(enemyRadar = checked) } },
    )
    PanelSwitchRow(
        label = "Loot Location",
        checked = state.lootLocation,
        testTag = "esp_toggle_loot",
        onToggle = { checked -> PanelStateHolder.updateToggle { it.copy(lootLocation = checked) } },
    )
    ColorSwatchRow(
        label = "ESP Color",
        selectedArgb = state.espColorArgb,
        onSelectColor = { argb -> PanelStateHolder.updateToggle { it.copy(espColorArgb = argb) } },
    )
}

@Composable
private fun BrutalTabContent(state: PanelUiState) {
    PanelSwitchRow(
        label = "Fast Switch",
        checked = state.fastSwitch,
        testTag = "brutal_toggle_fast_switch",
        onToggle = { checked -> PanelStateHolder.updateToggle { it.copy(fastSwitch = checked) } },
    )
    PanelSwitchRow(
        label = "Speed Boost",
        checked = state.speedBoost,
        testTag = "brutal_toggle_speed_boost",
        onToggle = { checked -> PanelStateHolder.updateToggle { it.copy(speedBoost = checked) } },
    )
    PanelSwitchRow(
        label = "High Sensitivity",
        checked = state.highSensitivity,
        testTag = "brutal_toggle_sensitivity",
        onToggle = { checked -> PanelStateHolder.updateToggle { it.copy(highSensitivity = checked) } },
    )
    PanelSwitchRow(
        label = "Magic Bullet",
        checked = state.magicBullet,
        testTag = "brutal_toggle_magic_bullet",
        onToggle = { checked -> PanelStateHolder.updateToggle { it.copy(magicBullet = checked) } },
    )
    PanelSwitchRow(
        label = "Wall View",
        checked = state.wallView,
        testTag = "brutal_toggle_wall_view",
        onToggle = { checked -> PanelStateHolder.updateToggle { it.copy(wallView = checked) } },
    )
    PanelSwitchRow(
        label = "Anti-Shake",
        checked = state.antiShake,
        testTag = "brutal_toggle_anti_shake",
        onToggle = { checked -> PanelStateHolder.updateToggle { it.copy(antiShake = checked) } },
    )
}

@Composable
private fun SettingsTabContent(state: PanelUiState) {
    PanelSwitchRow(
        label = "Show FOV Circle",
        checked = state.fovEnabled,
        testTag = "settings_toggle_fov",
        onToggle = PanelStateHolder::setFovEnabled,
    )
    FovSliderRow(
        label = "FOV Radius",
        value = state.aimFov,
        onValueChange = PanelStateHolder::setAimFov,
    )
    FloatSliderRow(
        label = "FOV Stroke",
        value = state.fovStrokeDp,
        valueRange = 1f..5f,
        displayValue = String.format("%.1fdp", state.fovStrokeDp),
        onValueChange = PanelStateHolder::setFovStroke,
    )
    ColorSwatchRow(
        label = "FOV Color",
        selectedArgb = state.fovColorArgb,
        onSelectColor = PanelStateHolder::setFovColor,
    )

    PanelSwitchRow(
        label = "Show Crosshair",
        checked = state.crosshairEnabled,
        testTag = "settings_toggle_crosshair",
        onToggle = PanelStateHolder::setCrosshairEnabled,
    )
    CrosshairStyleSelector(
        selected = state.crosshairStyle,
        onSelect = PanelStateHolder::setCrosshairStyle,
    )
    FloatSliderRow(
        label = "Crosshair Size",
        value = state.crosshairSizeDp,
        valueRange = 12f..64f,
        displayValue = "${state.crosshairSizeDp.toInt()}dp",
        onValueChange = PanelStateHolder::setCrosshairSize,
    )
    ColorSwatchRow(
        label = "Crosshair Color",
        selectedArgb = state.crosshairColorArgb,
        onSelectColor = PanelStateHolder::setCrosshairColor,
    )

    FloatSliderRow(
        label = "Panel Opacity",
        value = state.panelOpacity,
        valueRange = 0.55f..1f,
        displayValue = "${(state.panelOpacity * 100).toInt()}%",
        onValueChange = PanelStateHolder::setPanelOpacity,
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(ObsidianElevated)
            .border(1.dp, CrimsonNeon.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
            .clickable { PanelStateHolder.resetDefaults() }
            .padding(vertical = 8.dp)
            .testTag("settings_reset_button"),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "RESET HUD DEFAULTS",
            fontFamily = RajdhaniFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = TextPrimary,
        )
    }
}

@Composable
private fun AboutTabContent(state: PanelUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AboutInfoRow("Brand", "FRG CHEATS")
        AboutInfoRow("Application", "FRG PANEL")
        AboutInfoRow("Package", BuildConfig.APPLICATION_ID)
        AboutInfoRow("Edition", "v${BuildConfig.VERSION_NAME} Premium")
        AboutInfoRow(
            "HUD Status",
            if (state.fovEnabled || state.crosshairEnabled) "Active Overlay" else "Standby",
        )
    }
}

@Composable
private fun AboutInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(7.dp))
            .background(ObsidianElevated.copy(alpha = 0.65f))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, color = TextSecondary),
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = TextPrimary,
        )
    }
}

@Composable
private fun PanelSwitchRow(
    label: String,
    checked: Boolean,
    testTag: String,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onToggle(!checked) }
            .padding(vertical = 3.dp, horizontal = 2.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        FrgCustomToggle(checked = checked)
    }
}

@Composable
private fun FrgCustomToggle(checked: Boolean) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) CrimsonPrimary else Color(0xFF2B1C22),
        label = "track",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 18.dp else 2.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 500f),
        label = "thumb",
    )

    Box(
        modifier = Modifier
            .width(38.dp)
            .height(20.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(
                width = 1.dp,
                color = if (checked) CrimsonNeon else BorderSubtle,
                shape = CircleShape,
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(15.dp)
                .clip(CircleShape)
                .background(if (checked) Color.White else TextSecondary),
        )
    }
}

@Composable
private fun FovSliderRow(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, color = TextPrimary),
            )
            Text(
                text = value.toString(),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = CrimsonNeon,
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = 40f..320f,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = CrimsonNeon,
                inactiveTrackColor = Color(0xFF332026),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .testTag("slider_aim_fov"),
        )
    }
}

@Composable
private fun FloatSliderRow(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    displayValue: String,
    onValueChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, color = TextPrimary),
            )
            Text(
                text = displayValue,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = CrimsonNeon,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = CrimsonNeon,
                inactiveTrackColor = Color(0xFF332026),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp),
        )
    }
}

@Composable
private fun ColorSwatchRow(
    label: String,
    selectedArgb: Long,
    onSelectColor: (Long) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, color = TextSecondary),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OverlayColors.presets.forEach { swatch ->
                val isSelected = swatch.argb == selectedArgb
                Box(
                    modifier = Modifier
                        .size(if (isSelected) 20.dp else 17.dp)
                        .clip(CircleShape)
                        .background(Color(swatch.argb))
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) Color.White else Color.Black.copy(alpha = 0.6f),
                            shape = CircleShape,
                        )
                        .clickable { onSelectColor(swatch.argb) }
                        .testTag("swatch_${swatch.name.lowercase()}"),
                )
            }
        }
    }
}

@Composable
private fun CrosshairStyleSelector(
    selected: CrosshairStyle,
    onSelect: (CrosshairStyle) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        CrosshairStyle.entries.forEach { style ->
            val isSelected = style == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) CrimsonPrimary else ObsidianElevated)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) CrimsonNeon else BorderSubtle,
                        shape = RoundedCornerShape(6.dp),
                    )
                    .clickable { onSelect(style) }
                    .padding(horizontal = 8.dp, vertical = 5.dp)
                    .testTag("crosshair_style_${style.name.lowercase()}"),
            ) {
                Text(
                    text = style.label,
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = if (isSelected) Color.White else TextSecondary,
                )
            }
        }
    }
}

@Composable
private fun PanelVisualShowcase(
    state: PanelUiState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .size(106.dp),
            contentAlignment = Alignment.Center,
        ) {
            val ringColor = Color(state.fovColorArgb)
            val crossColor = Color(state.crosshairColorArgb)

            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val ringRadius = size.minDimension * 0.36f
                // Outer glow
                drawCircle(
                    color = ringColor.copy(alpha = 0.22f),
                    radius = ringRadius,
                    center = center,
                    style = Stroke(width = 6.dp.toPx()),
                )
                drawCircle(
                    color = ringColor,
                    radius = ringRadius,
                    center = center,
                    style = Stroke(width = 2.dp.toPx()),
                )
                // Crosshair ticks
                val outer = size.minDimension * 0.48f
                val inner = size.minDimension * 0.24f
                val tickStroke = 2.dp.toPx()
                drawLine(crossColor, Offset(center.x - outer, center.y), Offset(center.x - inner, center.y), tickStroke, StrokeCap.Round)
                drawLine(crossColor, Offset(center.x + inner, center.y), Offset(center.x + outer, center.y), tickStroke, StrokeCap.Round)
                drawLine(crossColor, Offset(center.x, center.y - outer), Offset(center.x, center.y - inner), tickStroke, StrokeCap.Round)
                drawLine(crossColor, Offset(center.x, center.y + inner), Offset(center.x, center.y + outer), tickStroke, StrokeCap.Round)
            }

            Image(
                painter = painterResource(id = R.drawable.frg_panel_icon_1797167676097),
                contentDescription = stringResource(R.string.cd_app_emblem),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .border(1.dp, ringColor.copy(alpha = 0.8f), CircleShape),
            )
        }

        StatusPill(isActive = state.hasAnyActiveModule)
    }
}

@Composable
private fun StatusPill(isActive: Boolean) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(ReadyGreenBg)
            .border(1.dp, ReadyGreen.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(ReadyGreen),
        )
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = TextPrimary)) { append("Status : ") }
                withStyle(SpanStyle(color = CrimsonNeon, fontWeight = FontWeight.Bold)) {
                    append(if (isActive) "Active" else "Ready")
                }
            },
            fontFamily = RajdhaniFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            maxLines = 1,
        )
    }
}

@Composable
private fun CrownVectorIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.1f, h * 0.78f)
            lineTo(w * 0.1f, h * 0.3f)
            lineTo(w * 0.32f, h * 0.54f)
            lineTo(w * 0.5f, h * 0.18f)
            lineTo(w * 0.68f, h * 0.54f)
            lineTo(w * 0.9f, h * 0.3f)
            lineTo(w * 0.9f, h * 0.78f)
            close()
        }
        drawPath(
            path = path,
            color = CrimsonNeon,
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
        )
        drawLine(
            color = CrimsonNeon,
            start = Offset(w * 0.1f, h * 0.88f),
            end = Offset(w * 0.9f, h * 0.88f),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}
