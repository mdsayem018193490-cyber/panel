package com.example.model

enum class PanelTab(val label: String) {
    HOME("Home"),
    AIM("AIM"),
    ESP("ESP"),
    BRUTAL("BRUTAL"),
    SETTINGS("Settings"),
    ABOUT("About"),
}

enum class CrosshairStyle(val label: String) {
    CIRCLE_CROSS("Circle +"),
    CLASSIC_PLUS("Plus +"),
    TACTICAL_DOT("Dot •"),
    X_RETICLE("Cross X"),
    DIAMOND("Diamond ◇"),
}

data class OverlayColorSwatch(
    val name: String,
    val argb: Long,
)

object OverlayColors {
    val presets: List<OverlayColorSwatch> = listOf(
        OverlayColorSwatch("Crimson", 0xFFFF1A2B),
        OverlayColorSwatch("Cyan", 0xFF00E5FF),
        OverlayColorSwatch("Green", 0xFF22E55C),
        OverlayColorSwatch("Gold", 0xFFFFB800),
        OverlayColorSwatch("Violet", 0xFFB84DFF),
        OverlayColorSwatch("White", 0xFFFFFFFF),
    )
}

enum class GameTarget(
    val displayName: String,
    val shortBadge: String,
    val packageName: String,
) {
    FREE_FIRE("Free Fire", "FF", "com.dts.freefireth"),
    FREE_FIRE_MAX("Free Fire MAX", "FF MAX", "com.dts.freefiremax"),
}

data class DeviceDetails(
    val manufacturerModel: String,
    val androidVersion: String,
    val cpuAbi: String,
    val cpuCores: Int,
    val ramSummary: String,
    val screenSummary: String,
    val batteryPercent: Int,
)

data class PanelUiState(
    val isServiceRunning: Boolean = false,
    val isMinimized: Boolean = false,
    val activeTab: PanelTab = PanelTab.HOME,
    val selectedGame: GameTarget = GameTarget.FREE_FIRE,

    // Live Working FOV Circle Overlay
    val fovEnabled: Boolean = true,
    val aimFov: Int = 180,
    val fovColorArgb: Long = 0xFFFF1A2B,
    val fovStrokeDp: Float = 2.0f,

    // Live Working Crosshair Overlay
    val crosshairEnabled: Boolean = true,
    val crosshairStyle: CrosshairStyle = CrosshairStyle.CIRCLE_CROSS,
    val crosshairSizeDp: Float = 26f,
    val crosshairColorArgb: Long = 0xFFFF1A2B,

    // Panel Visual Preferences
    val panelOpacity: Float = 0.94f,

    // AIM Module Options
    val enableAimbot: Boolean = false,
    val noRecoil: Boolean = false,
    val noReload: Boolean = false,
    val ignoreKnock: Boolean = false,
    val headshotLock: Boolean = false,
    val smoothAim: Boolean = false,

    // ESP & Location Module Options
    val espLine: Boolean = false,
    val espBox: Boolean = false,
    val espDistance: Boolean = false,
    val espName: Boolean = false,
    val espHealth: Boolean = false,
    val espLocation: Boolean = false,
    val enemyRadar: Boolean = false,
    val lootLocation: Boolean = false,
    val espColorArgb: Long = 0xFFFF1A2B,

    // BRUTAL Module Options
    val fastSwitch: Boolean = false,
    val speedBoost: Boolean = false,
    val highSensitivity: Boolean = false,
    val magicBullet: Boolean = false,
    val wallView: Boolean = false,
    val antiShake: Boolean = false,
) {
    val hasAnyActiveModule: Boolean
        get() = fovEnabled || crosshairEnabled || enableAimbot || noRecoil || noReload ||
            ignoreKnock || headshotLock || smoothAim || espLine || espBox || espDistance ||
            espName || espHealth || espLocation || enemyRadar || lootLocation ||
            fastSwitch || speedBoost || highSensitivity || magicBullet || wallView || antiShake
}
