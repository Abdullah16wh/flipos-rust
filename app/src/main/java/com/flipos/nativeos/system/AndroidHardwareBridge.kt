package com.flipos.nativeos.system

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.util.DisplayMetrics
import android.util.LruCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.flipos.nativeos.model.*
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.Inet4Address
import java.util.Locale

class AndroidHardwareBridge(private val context: Context) {

    private val prefs = context.getSharedPreferences("flipos_native_v4_prefs", Context.MODE_PRIVATE)
    private val iconCache = LruCache<String, ImageBitmap>(180)
    private var cachedRetroidPkg: String? = null
    private var retroidScanned = false
    private val customBootFile: File
        get() = File(context.filesDir, "custom_boot_logo.png")

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    private val emulatorHints = listOf(
        "dolphin", "ppsspp", "retroarch", "aethersx2", "nethersx2", "pcsx2",
        "duckstation", "epsxe", "drastic", "melonds", "citra", "lime3ds",
        "azahar", "yuzu", "sudachi", "citron", "uzuy", "ryujinx", "skyline",
        "flycast", "redream", "vita3k", "scummvm", "m64plus", "mupen64",
        "pizzaboy", "myboy", "myoldboy", "exagear", "winlator", "mobox",
        "daijisho", "esde", "pegasus", "lemuroid", "cemu", "rpcs3", "eden"
    )

    private val streamingHints = listOf(
        "moonlight", "steamlink", "chiaki", "psplay", "pxplay", "xbplay",
        "xcloud", "geforcenow", "parsec", "sunshine", "remoteplay", "xbox"
    )

    fun readStorageVolumes(): List<StorageVolumeStats> {
        val list = ArrayList<StorageVolumeStats>()
        try {
            val dataDir = Environment.getDataDirectory()
            val sf = StatFs(dataDir.path)
            val totalGb = sf.totalBytes / (1024f * 1024f * 1024f)
            val freeGb = sf.availableBytes / (1024f * 1024f * 1024f)
            list.add(
                StorageVolumeStats(
                    label = "Internal Drive",
                    path = "/storage/emulated/0",
                    totalGb = totalGb,
                    usedGb = (totalGb - freeGb).coerceAtLeast(0f),
                    freeGb = freeGb,
                    available = true
                )
            )
        } catch (_: Exception) {}

        val sdPath = detectExternalSdPath()
        if (sdPath != null) {
            try {
                val sf = StatFs(sdPath)
                val totalGb = sf.totalBytes / (1024f * 1024f * 1024f)
                val freeGb = sf.availableBytes / (1024f * 1024f * 1024f)
                list.add(
                    StorageVolumeStats(
                        label = "microSD Card",
                        path = sdPath,
                        totalGb = totalGb,
                        usedGb = (totalGb - freeGb).coerceAtLeast(0f),
                        freeGb = freeGb,
                        available = true
                    )
                )
            } catch (_: Exception) {}
        }
        return list
    }

    fun scanInstalledApps(): List<GameApp> {
        val pm = context.packageManager
        val selfPkg = context.packageName
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        val favorites = getFavoritePackages()
        val pinned = getDesktopPinnedPackages()
        val metaMap = loadAppMetadataMap()
        val seen = HashSet<String>()
        val results = ArrayList<GameApp>(resolved.size)

        for (ri in resolved) {
            val ai = ri.activityInfo ?: continue
            val pkg = ai.packageName ?: continue
            if (pkg == selfPkg || !seen.add(pkg)) continue

            val appInfo = try {
                pm.getApplicationInfo(pkg, 0)
            } catch (_: Exception) {
                continue
            }

            val label = ri.loadLabel(pm)?.toString()?.trim().takeUnless { it.isNullOrEmpty() } ?: pkg
            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val isUpdatedSystem = (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
            @Suppress("DEPRECATION")
            val isGameFlag = (appInfo.flags and ApplicationInfo.FLAG_IS_GAME) != 0
            val isGameCat = appInfo.category == ApplicationInfo.CATEGORY_GAME

            val lower = "$pkg $label".lowercase(Locale.US)
            val emuPlatform = detectEmulatorPlatform(lower)
            val category = when {
                emuPlatform != null -> AppCategory.EMULATOR
                streamingHints.any { lower.contains(it) } -> AppCategory.STREAMING
                isGameCat || isGameFlag -> AppCategory.GAME
                else -> AppCategory.APP
            }

            if (isSystem && !isUpdatedSystem && category == AppCategory.APP) {
                val keep = pkg.startsWith("com.android.settings") ||
                    pkg.startsWith("com.android.vending") ||
                    pkg.startsWith("com.android.chrome") ||
                    pkg.startsWith("com.android.documentsui") ||
                    lower.contains("retroid") ||
                    lower.contains("handheld") ||
                    lower.contains("youtube") ||
                    lower.contains("discord") ||
                    lower.contains("spotify")
                if (!keep) continue
            }

            val sizeMb = try {
                val f = File(appInfo.sourceDir)
                if (f.exists()) (f.length() / (1024 * 1024)).toInt().coerceAtLeast(1) else 12
            } catch (_: Exception) {
                12
            }

            var versionName = ""
            var lastUpdate = 0L
            try {
                val pi = pm.getPackageInfo(pkg, 0)
                versionName = pi.versionName ?: ""
                lastUpdate = pi.lastUpdateTime
            } catch (_: Exception) {}

            var cachedIcon = iconCache.get(pkg)
            var accentColor = Color(0xFF1A9FFF)
            try {
                val drawable = loadIconDrawable(pm, ri, appInfo)
                if (drawable != null) {
                    val bmp = drawableToBitmap(drawable, 192)
                    accentColor = extractDominantAccent(bmp)
                    if (cachedIcon == null) {
                        cachedIcon = bmp.asImageBitmap()
                        iconCache.put(pkg, cachedIcon)
                    }
                }
            } catch (_: Exception) {}

            val storedMeta = metaMap[pkg]
            val platform = emuPlatform ?: when (category) {
                AppCategory.STREAMING -> "PC Stream"
                AppCategory.GAME -> "Android Game"
                else -> "Android"
            }

            results.add(
                GameApp(
                    packageName = pkg,
                    title = label,
                    category = category,
                    platform = platform,
                    versionName = versionName,
                    sizeMb = sizeMb,
                    accentColor = accentColor,
                    isSystem = isSystem && !isUpdatedSystem,
                    favorite = favorites.contains(pkg),
                    pinnedToDesktop = pinned.contains(pkg),
                    playtimeMinutes = storedMeta?.optInt("playtime", 0) ?: 0,
                    lastPlayedEpochMs = maxOf(storedMeta?.optLong("lastPlayed", 0L) ?: 0L, lastUpdate),
                    profile = parseProfile(storedMeta?.optJSONObject("profile")),
                    icon = cachedIcon
                )
            )
        }

        return results.sortedWith(
            compareByDescending<GameApp> { it.favorite }
                .thenByDescending { it.category == AppCategory.GAME || it.category == AppCategory.EMULATOR }
                .thenByDescending { it.lastPlayedEpochMs }
        )
    }

    fun requestNetworkAndBluetoothPermissions(activity: Activity?) {
        val act = activity ?: return
        val needed = ArrayList<String>()
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            needed.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT)
            != PackageManager.PERMISSION_GRANTED
        ) {
            needed.add(Manifest.permission.BLUETOOTH_CONNECT)
        }
        if (needed.isNotEmpty()) {
            ActivityCompat.requestPermissions(act, needed.toTypedArray(), 9415)
        }
    }

    fun saveCustomBootImage(uri: Uri): ImageBitmap? {
        return try {
            val stream = context.contentResolver.openInputStream(uri) ?: return null
            val raw = stream.use { BitmapFactory.decodeStream(it) } ?: return null
            val maxDim = 512
            val scale = minOf(1f, maxDim.toFloat() / maxOf(raw.width, raw.height).coerceAtLeast(1))
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    raw,
                    (raw.width * scale).toInt().coerceAtLeast(64),
                    (raw.height * scale).toInt().coerceAtLeast(64),
                    true
                )
            } else {
                raw
            }
            FileOutputStream(customBootFile).use { out ->
                scaled.compress(Bitmap.CompressFormat.PNG, 92, out)
            }
            scaled.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    fun loadCustomBootImage(): ImageBitmap? {
        return try {
            if (!customBootFile.exists()) return null
            BitmapFactory.decodeFile(customBootFile.absolutePath)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    fun clearCustomBootImage() {
        try {
            if (customBootFile.exists()) customBootFile.delete()
        } catch (_: Exception) {}
    }

    fun detectExternalSdPath(): String? {
        val storageDir = File("/storage")
        val children = storageDir.listFiles() ?: return null
        return children.firstOrNull {
            it.isDirectory &&
                it.name != "emulated" &&
                it.name != "self" &&
                it.canRead()
        }?.absolutePath
    }

    fun launchPackage(packageName: String): Boolean {
        return try {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openAppInfo(packageName: String) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    fun openDefaultHomeChooser() {
        try {
            val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            openSystemPanel("settings")
        }
    }

    fun openAllFilesAccessSettings() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                    data = Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } else {
                openSystemPanel("storage")
            }
        } catch (_: Exception) {
            openSystemPanel("storage")
        }
    }

    fun triggerHaptic(pattern: String, enabled: Boolean, strength: Int) {
        if (!enabled) return
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        val amp = (strength.coerceIn(10, 100) * 2.3f).toInt().coerceIn(25, 255)
        try {
            when (pattern) {
                "tick" -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        v.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
                    } else {
                        v.vibrate(VibrationEffect.createOneShot(8, (amp * 0.45f).toInt().coerceAtLeast(20)))
                    }
                }
                "confirm" -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        v.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
                    } else {
                        v.vibrate(VibrationEffect.createOneShot(18, amp))
                    }
                }
                "heavy" -> {
                    v.vibrate(VibrationEffect.createOneShot(58, 255))
                }
                else -> {
                    v.vibrate(VibrationEffect.createOneShot(12, (amp * 0.7f).toInt().coerceAtLeast(25)))
                }
            }
        } catch (_: Exception) {}
    }

    fun setSystemVolume(percent: Int, muted: Boolean) {
        try {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val target = if (muted) 0 else ((percent.coerceIn(0, 100) / 100f) * max).toInt()
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        } catch (_: Exception) {}
    }

    fun setWindowBrightness(activity: Activity?, percent: Int) {
        val act = activity ?: return
        act.runOnUiThread {
            try {
                val lp = act.window.attributes
                lp.screenBrightness = (percent.coerceIn(2, 100) / 100f).coerceIn(0.015f, 1.0f)
                act.window.attributes = lp
            } catch (_: Exception) {}
        }
    }

    fun setOrientation(activity: Activity?, forceLandscape: Boolean) {
        val act = activity ?: return
        act.runOnUiThread {
            try {
                act.requestedOrientation = if (forceLandscape) {
                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                } else {
                    ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
                }
            } catch (_: Exception) {}
        }
    }

    fun readBatteryInfo(): BatteryInfo {
        return try {
            val bat = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                ?: return BatteryInfo()
            val level = bat.getIntExtra(BatteryManager.EXTRA_LEVEL, 100)
            val scale = bat.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
            val status = bat.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val tempTenths = bat.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
            val voltageMv = bat.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0)
            val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            val statusLabel = when (status) {
                BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
                BatteryManager.BATTERY_STATUS_FULL -> "Full"
                else -> "On Battery"
            }
            BatteryInfo(
                level = ((level * 100f) / scale).toInt().coerceIn(0, 100),
                charging = charging,
                tempC = tempTenths / 10f,
                voltageMv = voltageMv,
                statusLabel = statusLabel
            )
        } catch (_: Exception) {
            BatteryInfo()
        }
    }

    @SuppressLint("MissingPermission")
    fun readNetworkInfo(): NetworkInfo {
        var online = false
        var wifiConnected = false
        var wifiEnabled = false
        var ssid = ""
        var ip = ""
        var signalBars = 0
        var linkSpeed = 0
        var band = ""
        val hasLocPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        var btEnabled = false
        val hasBtPerm = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) ==
            PackageManager.PERMISSION_GRANTED
        val btDevices = ArrayList<BluetoothDeviceInfo>()

        try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val active = cm?.activeNetwork
            if (active != null) {
                val caps = cm.getNetworkCapabilities(active)
                if (caps != null) {
                    online = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                    wifiConnected = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                }
                val lp = cm.getLinkProperties(active)
                ip = lp?.linkAddresses?.firstOrNull { it.address is Inet4Address }
                    ?.address?.hostAddress ?: ""
            }

            val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            if (wm != null) {
                wifiEnabled = wm.isWifiEnabled
                if (wifiConnected) {
                    @Suppress("DEPRECATION")
                    val info = wm.connectionInfo
                    if (info != null) {
                        linkSpeed = info.linkSpeed.coerceAtLeast(0)
                        val freq = info.frequency
                        band = when {
                            freq >= 5925 -> "6 GHz"
                            freq >= 4900 -> "5 GHz"
                            freq >= 2400 -> "2.4 GHz"
                            else -> ""
                        }
                        @Suppress("DEPRECATION")
                        signalBars = WifiManager.calculateSignalLevel(info.rssi, 5)
                        val rawSsid = info.ssid
                        if (rawSsid != null && rawSsid != "<unknown ssid>") {
                            ssid = rawSsid.trim('"')
                        }
                    }
                }
            }
        } catch (_: Exception) {}

        try {
            @Suppress("DEPRECATION")
            val adapter = BluetoothAdapter.getDefaultAdapter()
            if (adapter != null) {
                btEnabled = adapter.isEnabled
                if (btEnabled && hasBtPerm) {
                    val bonded = adapter.bondedDevices ?: emptySet()
                    for (dev in bonded) {
                        val name = dev.name?.takeIf { it.isNotBlank() } ?: dev.address
                        val major = dev.bluetoothClass?.majorDeviceClass ?: 0
                        val kind = when (major) {
                            0x0400 -> "Audio"
                            0x0500 -> "Controller"
                            else -> "Accessory"
                        }
                        val connected = try {
                            val m = dev.javaClass.getMethod("isConnected")
                            (m.invoke(dev) as? Boolean) ?: false
                        } catch (_: Exception) {
                            false
                        }
                        btDevices.add(
                            BluetoothDeviceInfo(
                                name = name,
                                address = dev.address,
                                kind = kind,
                                connected = connected
                            )
                        )
                    }
                    btDevices.sortByDescending { it.connected }
                }
            }
        } catch (_: Exception) {}

        return NetworkInfo(
            online = online,
            wifiEnabled = wifiEnabled,
            wifiConnected = wifiConnected,
            ssid = ssid,
            ipAddress = ip,
            signalBars = signalBars,
            linkSpeedMbps = linkSpeed,
            band = band,
            hasLocationPermission = hasLocPerm,
            bluetoothEnabled = btEnabled,
            hasBluetoothPermission = hasBtPerm,
            bluetoothDevices = btDevices
        )
    }

    fun expandQuickSettings(): Boolean {
        return try {
            @SuppressLint("WrongConstant")
            val service = context.getSystemService("statusbar") ?: return false
            val cls = Class.forName("android.app.StatusBarManager")
            try {
                cls.getMethod("expandSettingsPanel").invoke(service)
            } catch (_: NoSuchMethodException) {
                cls.getMethod("expandNotificationsPanel").invoke(service)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openSystemPanel(panel: String) {
        val intent = when (panel) {
            "wifi" -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Intent(Settings.Panel.ACTION_WIFI)
            } else {
                Intent(Settings.ACTION_WIFI_SETTINGS)
            }
            "bluetooth" -> Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
            "display" -> Intent(Settings.ACTION_DISPLAY_SETTINGS)
            "sound" -> Intent(Settings.ACTION_SOUND_SETTINGS)
            "battery" -> Intent(Intent.ACTION_POWER_USAGE_SUMMARY)
            "storage" -> Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)
            "apps" -> Intent(Settings.ACTION_APPLICATION_SETTINGS)
            else -> Intent(Settings.ACTION_SETTINGS)
        }.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }

        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            } catch (_: Exception) {}
        }
    }

    fun openRetroidHandheldSettings(target: String = "handheld"): Boolean {
        val pkg = findRetroidSettingsPackage()
        if (pkg != null) {
            val keywords = when (target) {
                "fan" -> listOf("fan", "cool", "thermal")
                "performance" -> listOf("perf", "power", "cpu", "gpu", "mode")
                "led" -> listOf("led", "rgb", "light", "stick", "joystick")
                else -> listOf("handheld", "main", "settings")
            }
            try {
                val pi = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    context.packageManager.getPackageInfo(
                        pkg,
                        PackageManager.PackageInfoFlags.of(PackageManager.GET_ACTIVITIES.toLong())
                    )
                } else {
                    @Suppress("DEPRECATION")
                    context.packageManager.getPackageInfo(pkg, PackageManager.GET_ACTIVITIES)
                }
                val match = pi.activities?.firstOrNull { act ->
                    act.exported && keywords.any { kw -> act.name.lowercase(Locale.US).contains(kw) }
                }
                if (match != null) {
                    val sub = Intent().apply {
                        component = ComponentName(pkg, match.name)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(sub)
                    return true
                }
            } catch (_: Exception) {}

            if (launchPackage(pkg)) return true
        }
        openSystemPanel("settings")
        return false
    }

    fun findRetroidSettingsPackage(): String? {
        if (retroidScanned) return cachedRetroidPkg
        val pm = context.packageManager
        val known = listOf(
            "com.retroidpocket.settings",
            "com.retroidpocket.handheldsettings",
            "com.retroidpocket.tool",
            "com.retroidpocket.gameassistant",
            "com.gamedevice.handheldsettings",
            "com.retroid.handheldsettings",
            "com.retroid.settings",
            "com.moorechip.handheldsettings",
            "com.android.handheldsettings"
        )
        for (pkg in known) {
            try {
                pm.getPackageInfo(pkg, 0)
                cachedRetroidPkg = pkg
                retroidScanned = true
                return pkg
            } catch (_: Exception) {}
        }
        retroidScanned = true
        return null
    }

    fun loadSettings(): FlipSettings {
        val raw = prefs.getString("settings_json", null) ?: return FlipSettings()
        return try {
            val o = JSONObject(raw)
            FlipSettings(
                userName = o.optString("userName", "Flip 2 Player"),
                oledPureBlack = o.optBoolean("oledPureBlack", false),
                brightnessPercent = o.optInt("brightnessPercent", 82),
                volumePercent = o.optInt("volumePercent", 70),
                muted = o.optBoolean("muted", false),
                uiSoundsEnabled = o.optBoolean("uiSoundsEnabled", true),
                audioTheme = AudioTheme.entries.getOrElse(o.optInt("audioTheme", 0)) { AudioTheme.STEAMOS_DECK },
                nightMode = o.optBoolean("nightMode", false),
                hapticsEnabled = o.optBoolean("hapticsEnabled", true),
                hapticStrength = o.optInt("hapticStrength", 80),
                overlayLevel = OverlayLevel.entries.getOrElse(o.optInt("overlayLevel", 2)) { OverlayLevel.HORIZONTAL_STRIP },
                frameLimitFps = o.optInt("frameLimitFps", 60),
                scalingFilter = ScalingFilter.entries.getOrElse(o.optInt("scalingFilter", 0)) { ScalingFilter.LINEAR },
                allowTearing = o.optBoolean("allowTearing", false),
                halfRateShading = o.optBoolean("halfRateShading", false),
                advancedPerfView = o.optBoolean("advancedPerfView", true),
                powerMode = PowerMode.entries.getOrElse(o.optInt("powerMode", 1)) { PowerMode.STANDARD },
                fanMode = FanMode.entries.getOrElse(o.optInt("fanMode", 2)) { FanMode.SMART },
                manualFanEnabled = o.optBoolean("manualFanEnabled", false),
                manualFanPercent = o.optInt("manualFanPercent", 55),
                cpuClockPresetMhz = o.optInt("cpuClockPresetMhz", 2841),
                gpuClockPresetMhz = o.optInt("gpuClockPresetMhz", 0),
                stickLedOff = o.optBoolean("stickLedOff", false),
                stickRgbEffect = StickRgbEffect.entries.getOrElse(o.optInt("stickRgbEffect", 0)) { StickRgbEffect.STATIC },
                stickLedHex = o.optString("stickLedHex", "#1A9FFF"),
                stickLedBrightness = o.optInt("stickLedBrightness", 80),
                controllerLayout = ControllerLayout.entries.getOrElse(o.optInt("controllerLayout", 0)) { ControllerLayout.XBOX },
                deadzonePercent = o.optInt("deadzonePercent", 15),
                desktopCursorSpeed = o.optDouble("desktopCursorSpeed", 1.0).toFloat().coerceIn(0.4f, 2.2f),
                desktopWallpaper = DesktopWallpaperStyle.entries.getOrElse(o.optInt("desktopWallpaper", 0)) { DesktopWallpaperStyle.STEAMOS_PRISM },
                desktopShowWidgets = o.optBoolean("desktopShowWidgets", true),
                forceLandscape = o.optBoolean("forceLandscape", true),
                playBootSplash = o.optBoolean("playBootSplash", true),
                playWakeSplash = o.optBoolean("playWakeSplash", true),
                bootSplashStyle = BootSplashStyle.entries.getOrElse(o.optInt("bootSplashStyle", 0)) { BootSplashStyle.STEAMOS_PRISM },
                customBootTitle = o.optString("customBootTitle", "FlipOS"),
                customBootSubtitle = o.optString("customBootSubtitle", ""),
                customBootAccentHex = o.optString("customBootAccentHex", ""),
                bootDurationMs = o.optInt("bootDurationMs", 1800).coerceIn(900, 4000),
                sleepShowBattery = o.optBoolean("sleepShowBattery", true),
                sleepShowNetwork = o.optBoolean("sleepShowNetwork", true),
                sleepBurnInShift = o.optBoolean("sleepBurnInShift", true),
                lockPinEnabled = o.optBoolean("lockPinEnabled", false),
                lockPinCode = o.optString("lockPinCode", "1234"),
                use24HourClock = o.optBoolean("use24HourClock", false)
            )
        } catch (_: Exception) {
            FlipSettings()
        }
    }

    fun saveSettings(s: FlipSettings) {
        val o = JSONObject().apply {
            put("userName", s.userName)
            put("oledPureBlack", s.oledPureBlack)
            put("brightnessPercent", s.brightnessPercent)
            put("volumePercent", s.volumePercent)
            put("muted", s.muted)
            put("uiSoundsEnabled", s.uiSoundsEnabled)
            put("audioTheme", s.audioTheme.ordinal)
            put("nightMode", s.nightMode)
            put("hapticsEnabled", s.hapticsEnabled)
            put("hapticStrength", s.hapticStrength)
            put("overlayLevel", s.overlayLevel.ordinal)
            put("frameLimitFps", s.frameLimitFps)
            put("scalingFilter", s.scalingFilter.ordinal)
            put("allowTearing", s.allowTearing)
            put("halfRateShading", s.halfRateShading)
            put("advancedPerfView", s.advancedPerfView)
            put("powerMode", s.powerMode.ordinal)
            put("fanMode", s.fanMode.ordinal)
            put("manualFanEnabled", s.manualFanEnabled)
            put("manualFanPercent", s.manualFanPercent)
            put("cpuClockPresetMhz", s.cpuClockPresetMhz)
            put("gpuClockPresetMhz", s.gpuClockPresetMhz)
            put("stickLedOff", s.stickLedOff)
            put("stickRgbEffect", s.stickRgbEffect.ordinal)
            put("stickLedHex", s.stickLedHex)
            put("stickLedBrightness", s.stickLedBrightness)
            put("controllerLayout", s.controllerLayout.ordinal)
            put("deadzonePercent", s.deadzonePercent)
            put("desktopCursorSpeed", s.desktopCursorSpeed.toDouble())
            put("desktopWallpaper", s.desktopWallpaper.ordinal)
            put("desktopShowWidgets", s.desktopShowWidgets)
            put("forceLandscape", s.forceLandscape)
            put("playBootSplash", s.playBootSplash)
            put("playWakeSplash", s.playWakeSplash)
            put("bootSplashStyle", s.bootSplashStyle.ordinal)
            put("customBootTitle", s.customBootTitle)
            put("customBootSubtitle", s.customBootSubtitle)
            put("customBootAccentHex", s.customBootAccentHex)
            put("bootDurationMs", s.bootDurationMs)
            put("sleepShowBattery", s.sleepShowBattery)
            put("sleepShowNetwork", s.sleepShowNetwork)
            put("sleepBurnInShift", s.sleepBurnInShift)
            put("lockPinEnabled", s.lockPinEnabled)
            put("lockPinCode", s.lockPinCode)
            put("use24HourClock", s.use24HourClock)
        }
        prefs.edit().putString("settings_json", o.toString()).apply()
    }

    fun loadDesktopNotes(): String =
        prefs.getString(
            "desktop_notes",
            "# FlipOS v4 · SteamOS KDE Plasma Desktop\n- Left Stick moves cursor · Hold A to click/drag/resize\n- Right Stick scrolls · X opens Desktop Context Menu\n- LB/RB switches open windows · Start opens Kickoff\n"
        ) ?: ""

    fun saveDesktopNotes(text: String) {
        prefs.edit().putString("desktop_notes", text).apply()
    }

    fun getFavoritePackages(): Set<String> =
        prefs.getStringSet("favorite_pkgs", emptySet())?.toSet() ?: emptySet()

    fun saveFavoritePackages(pkgs: Set<String>) {
        prefs.edit().putStringSet("favorite_pkgs", pkgs).apply()
    }

    fun getDesktopPinnedPackages(): Set<String> =
        prefs.getStringSet("desktop_pinned_pkgs", emptySet())?.toSet() ?: emptySet()

    fun saveDesktopPinnedPackages(pkgs: Set<String>) {
        prefs.edit().putStringSet("desktop_pinned_pkgs", pkgs).apply()
    }

    fun saveAppMeta(pkg: String, playtime: Int, lastPlayed: Long, profile: PerGameProfile) {
        val root = try {
            JSONObject(prefs.getString("app_meta_json", "{}") ?: "{}")
        } catch (_: Exception) {
            JSONObject()
        }
        val item = JSONObject().apply {
            put("playtime", playtime)
            put("lastPlayed", lastPlayed)
            put("profile", JSONObject().apply {
                put("useCustom", profile.useCustom)
                put("powerMode", profile.powerMode.ordinal)
                put("fanMode", profile.fanMode.ordinal)
                put("fpsCap", profile.fpsCap)
                put("scalingFilter", profile.scalingFilter.ordinal)
                put("halfRateShading", profile.halfRateShading)
            })
        }
        root.put(pkg, item)
        prefs.edit().putString("app_meta_json", root.toString()).apply()
    }

    private fun loadAppMetadataMap(): Map<String, JSONObject> {
        val raw = prefs.getString("app_meta_json", null) ?: return emptyMap()
        return try {
            val root = JSONObject(raw)
            val map = HashMap<String, JSONObject>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                root.optJSONObject(k)?.let { map[k] = it }
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun parseProfile(o: JSONObject?): PerGameProfile {
        if (o == null) return PerGameProfile()
        return PerGameProfile(
            useCustom = o.optBoolean("useCustom", false),
            powerMode = PowerMode.entries.getOrElse(o.optInt("powerMode", 1)) { PowerMode.STANDARD },
            fanMode = FanMode.entries.getOrElse(o.optInt("fanMode", 2)) { FanMode.SMART },
            fpsCap = o.optInt("fpsCap", 60),
            scalingFilter = ScalingFilter.entries.getOrElse(o.optInt("scalingFilter", 0)) { ScalingFilter.LINEAR },
            halfRateShading = o.optBoolean("halfRateShading", false)
        )
    }

    private fun detectEmulatorPlatform(lower: String): String? = when {
        listOf("aethersx2", "nethersx2", "pcsx2").any { lower.contains(it) } -> "PS2"
        lower.contains("dolphin") -> "GC / Wii"
        listOf("yuzu", "sudachi", "citron", "uzuy", "ryujinx", "skyline", "eden").any { lower.contains(it) } -> "Switch"
        lower.contains("ppsspp") -> "PSP"
        listOf("citra", "lime3ds", "azahar").any { lower.contains(it) } -> "3DS"
        listOf("drastic", "melonds").any { lower.contains(it) } -> "NDS"
        listOf("flycast", "redream").any { lower.contains(it) } -> "Dreamcast"
        listOf("duckstation", "epsxe").any { lower.contains(it) } -> "PS1"
        listOf("pizzaboy", "myboy", "mgba").any { lower.contains(it) } -> "GBA"
        lower.contains("vita3k") -> "PS Vita"
        listOf("winlator", "mobox", "exagear").any { lower.contains(it) } -> "Windows"
        emulatorHints.any { lower.contains(it) } -> "Retro"
        else -> null
    }

    private fun loadIconDrawable(
        pm: PackageManager,
        ri: android.content.pm.ResolveInfo,
        appInfo: ApplicationInfo
    ): Drawable? {
        try {
            val res = pm.getResourcesForApplication(appInfo)
            val id = if (ri.activityInfo != null && ri.activityInfo.icon != 0) ri.activityInfo.icon else appInfo.icon
            if (id != 0) {
                val d = res.getDrawableForDensity(id, DisplayMetrics.DENSITY_XXHIGH, null)
                if (d != null) return d
            }
        } catch (_: Exception) {}
        return ri.loadIcon(pm)
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        when {
            drawable is BitmapDrawable && drawable.bitmap != null -> {
                canvas.drawBitmap(drawable.bitmap, null, Rect(0, 0, sizePx, sizePx), paint)
            }
            drawable is AdaptiveIconDrawable -> {
                val bgBleed = (sizePx * 0.20f).toInt()
                val fgBleed = (sizePx * 0.14f).toInt()
                drawable.background?.let {
                    it.setBounds(-bgBleed, -bgBleed, sizePx + bgBleed, sizePx + bgBleed)
                    it.draw(canvas)
                }
                drawable.foreground?.let {
                    it.setBounds(-fgBleed, -fgBleed, sizePx + fgBleed, sizePx + fgBleed)
                    it.draw(canvas)
                }
            }
            else -> {
                drawable.setBounds(0, 0, sizePx, sizePx)
                drawable.draw(canvas)
            }
        }
        return bmp
    }

    private fun extractDominantAccent(bmp: Bitmap): Color {
        val w = bmp.width
        val h = bmp.height
        val pixels = IntArray(w * h)
        bmp.getPixels(pixels, 0, w, 0, 0, w, h)
        val step = (w / 14).coerceAtLeast(1)
        var rSum = 0L
        var gSum = 0L
        var bSum = 0L
        var count = 0
        val hsv = FloatArray(3)
        var y = step
        while (y < h) {
            var x = step
            while (x < w) {
                val p = pixels[y * w + x]
                if (AndroidColor.alpha(p) > 180) {
                    AndroidColor.colorToHSV(p, hsv)
                    if (hsv[1] > 0.22f && hsv[2] in 0.22f..0.95f) {
                        rSum += AndroidColor.red(p)
                        gSum += AndroidColor.green(p)
                        bSum += AndroidColor.blue(p)
                        count++
                    }
                }
                x += step
            }
            y += step
        }
        if (count == 0) return Color(0xFF1A9FFF)
        val avg = AndroidColor.rgb((rSum / count).toInt(), (gSum / count).toInt(), (bSum / count).toInt())
        AndroidColor.colorToHSV(avg, hsv)
        hsv[1] = hsv[1].coerceIn(0.38f, 0.85f)
        hsv[2] = hsv[2].coerceIn(0.45f, 0.85f)
        return Color(AndroidColor.HSVToColor(hsv))
    }
}
