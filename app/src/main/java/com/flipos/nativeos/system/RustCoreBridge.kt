package com.flipos.nativeos.system

import com.flipos.nativeos.model.ControlFeedback
import com.flipos.nativeos.model.DirListing
import com.flipos.nativeos.model.FileEntry
import com.flipos.nativeos.model.HardwareProbe
import com.flipos.nativeos.model.LiveTelemetry
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object RustCoreBridge {

    val isLoaded: Boolean = try {
        System.loadLibrary("flipos_core")
        true
    } catch (_: Throwable) {
        false
    }

    @JvmStatic
    private external fun synthesizeSfxPcm(kind: String, theme: Int): ShortArray?

    @JvmStatic
    private external fun readTelemetryJson(): String

    @JvmStatic
    private external fun probeHardwareJson(forceRecheck: Boolean): String

    @JvmStatic
    private external fun applyFanControl(mode: String, manual: Boolean, percent: Int): String

    @JvmStatic
    private external fun applyStickLed(off: Boolean, r: Int, g: Int, b: Int, brightness: Int): String

    @JvmStatic
    private external fun applyPowerControl(powerMode: String, cpuKhz: Long, gpuHz: Long): String

    @JvmStatic
    private external fun listDirectoryJson(path: String): String

    @JvmStatic
    private external fun runShellCommand(cmd: String): String

    fun synthesizeSfx(kind: String, themeId: Int): ShortArray? {
        if (!isLoaded) return null
        return try {
            synthesizeSfxPcm(kind, themeId)
        } catch (_: Throwable) {
            null
        }
    }

    fun readTelemetry(): LiveTelemetry {
        if (!isLoaded) return LiveTelemetry(rustEngineActive = false)
        return try {
            val obj = JSONObject(readTelemetryJson())
            val clustersArr = obj.optJSONArray("cluster_mhz") ?: JSONArray()
            val clusters = buildList {
                for (i in 0 until clustersArr.length()) {
                    add(clustersArr.optInt(i))
                }
            }
            LiveTelemetry(
                cpuPercent = obj.optDouble("cpu_percent", 0.0).toFloat(),
                cpuMhz = obj.optInt("cpu_mhz", 0),
                clusterMhz = clusters,
                gpuPercent = obj.optDouble("gpu_percent", 0.0).toFloat(),
                gpuMhz = obj.optInt("gpu_mhz", 0),
                socTempC = obj.optDouble("soc_temp_c", 0.0).toFloat(),
                ramTotalMb = obj.optLong("ram_total_mb", 0L),
                ramUsedMb = obj.optLong("ram_used_mb", 0L),
                ramAvailableMb = obj.optLong("ram_available_mb", 0L),
                uptimeSecs = obj.optLong("uptime_secs", 0L),
                kernelVersion = obj.optString("kernel_version", "Linux"),
                rustEngineActive = obj.optBoolean("rust_engine_active", true)
            )
        } catch (_: Throwable) {
            LiveTelemetry(rustEngineActive = false)
        }
    }

    fun probeHardware(forceRecheck: Boolean, retroidPkg: String?): HardwareProbe {
        if (!isLoaded) {
            return HardwareProbe(
                hasRetroidSettings = retroidPkg != null,
                retroidPackage = retroidPkg ?: ""
            )
        }
        return try {
            val obj = JSONObject(probeHardwareJson(forceRecheck))
            HardwareProbe(
                hasRoot = obj.optBoolean("has_root", false),
                fanNodes = jsonToList(obj.optJSONArray("fan_nodes")),
                ledNodes = jsonToList(obj.optJSONArray("led_nodes")),
                cpuNodes = jsonToList(obj.optJSONArray("cpu_nodes")),
                gpuNodes = jsonToList(obj.optJSONArray("gpu_nodes")),
                fanWritable = obj.optBoolean("fan_writable", false),
                ledWritable = obj.optBoolean("led_writable", false),
                powerWritable = obj.optBoolean("power_writable", false),
                hasRetroidSettings = retroidPkg != null,
                retroidPackage = retroidPkg ?: ""
            )
        } catch (_: Throwable) {
            HardwareProbe(
                hasRetroidSettings = retroidPkg != null,
                retroidPackage = retroidPkg ?: ""
            )
        }
    }

    fun setFan(mode: String, manual: Boolean, percent: Int): ControlFeedback {
        if (!isLoaded) return ControlFeedback(message = "Rust native engine unavailable.")
        return parseFeedback(applyFanControl(mode, manual, percent))
    }

    fun setStickLed(off: Boolean, r: Int, g: Int, b: Int, brightness: Int): ControlFeedback {
        if (!isLoaded) return ControlFeedback(message = "Rust native engine unavailable.")
        return parseFeedback(applyStickLed(off, r, g, b, brightness))
    }

    fun setPower(powerMode: String, cpuKhz: Long, gpuHz: Long): ControlFeedback {
        if (!isLoaded) return ControlFeedback(message = "Rust native engine unavailable.")
        return parseFeedback(applyPowerControl(powerMode, cpuKhz, gpuHz))
    }

    fun listDirectory(path: String): DirListing {
        if (isLoaded) {
            try {
                val obj = JSONObject(listDirectoryJson(path))
                val arr = obj.optJSONArray("entries") ?: JSONArray()
                val items = buildList {
                    for (i in 0 until arr.length()) {
                        val e = arr.optJSONObject(i) ?: continue
                        add(
                            FileEntry(
                                name = e.optString("name"),
                                path = e.optString("path"),
                                isDir = e.optBoolean("is_dir"),
                                sizeBytes = e.optLong("size_bytes"),
                                romTag = e.optString("rom_tag")
                            )
                        )
                    }
                }
                return DirListing(
                    path = obj.optString("path", path),
                    parent = obj.optString("parent", "/"),
                    readable = obj.optBoolean("readable", false),
                    error = obj.optString("error", ""),
                    entries = items
                )
            } catch (_: Throwable) {}
        }
        val dir = File(path.ifBlank { "/storage/emulated/0" })
        val children = dir.listFiles()
            ?.filter { !it.name.startsWith(".") }
            ?.sortedWith(compareByDescending<File> { it.isDirectory }.thenBy { it.name.lowercase() })
            ?.take(200)
            ?.map {
                FileEntry(
                    name = it.name,
                    path = it.absolutePath,
                    isDir = it.isDirectory,
                    sizeBytes = if (it.isDirectory) 0L else it.length(),
                    romTag = ""
                )
            } ?: emptyList()
        return DirListing(
            path = dir.absolutePath,
            parent = dir.parent ?: "/",
            readable = dir.canRead(),
            error = if (dir.canRead()) "" else "Storage permission needed to read this directory.",
            entries = children
        )
    }

    fun execShell(cmd: String): String {
        if (!isLoaded) return "Rust shell engine not loaded."
        return try {
            runShellCommand(cmd)
        } catch (e: Throwable) {
            "Command failed: ${e.message}"
        }
    }

    private fun parseFeedback(raw: String): ControlFeedback {
        return try {
            val obj = JSONObject(raw)
            ControlFeedback(
                applied = obj.optBoolean("applied", false),
                writable = obj.optBoolean("writable", false),
                hasRoot = obj.optBoolean("has_root", false),
                path = obj.optString("path", ""),
                message = obj.optString("message", "")
            )
        } catch (_: Throwable) {
            ControlFeedback(message = "Could not parse hardware response.")
        }
    }

    private fun jsonToList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                add(arr.optString(i))
            }
        }
    }
}
