use jni::objects::{JClass, JString};
use jni::sys::{jboolean, jint, jlong, jshortArray, jstring};
use jni::JNIEnv;
use serde::Serialize;
use std::collections::HashSet;
use std::f32::consts::PI;
use std::fs;
use std::io::Write;
use std::path::{Path, PathBuf};
use std::process::{Command, Stdio};
use std::sync::Mutex;

static LAST_CPU_TIMES: Mutex<Option<(u64, u64)>> = Mutex::new(None);
static CACHED_ROOT: Mutex<Option<bool>> = Mutex::new(None);

const FAN_EXACT_PATHS: &[&str] = &[
    "/sys/class/hwmon/hwmon0/pwm1",
    "/sys/class/hwmon/hwmon1/pwm1",
    "/sys/class/hwmon/hwmon2/pwm1",
    "/sys/class/hwmon/hwmon3/pwm1",
    "/sys/devices/platform/pwm-fan/hwmon/hwmon0/pwm1",
    "/sys/devices/platform/pwm-fan/hwmon/hwmon1/pwm1",
    "/sys/devices/platform/soc/soc:pwm-fan/hwmon/hwmon0/pwm1",
    "/sys/devices/virtual/thermal/cooling_device0/cur_state",
    "/sys/class/thermal/cooling_device0/cur_state",
    "/sys/class/thermal/cooling_device1/cur_state",
    "/sys/class/fan/fan_speed",
    "/sys/class/fan/fan_mode",
    "/sys/class/gpio_fan/speed",
];

const LED_EXACT_PATHS: &[&str] = &[
    "/sys/class/leds/joystick_left/brightness",
    "/sys/class/leds/joystick_right/brightness",
    "/sys/class/leds/left_joystick/brightness",
    "/sys/class/leds/right_joystick/brightness",
    "/sys/class/leds/rgb_left/brightness",
    "/sys/class/leds/rgb_right/brightness",
    "/sys/class/leds/l_joystick/brightness",
    "/sys/class/leds/r_joystick/brightness",
    "/sys/class/leds/joystick/brightness",
    "/sys/class/leds/led:left/brightness",
    "/sys/class/leds/led:right/brightness",
    "/sys/class/leds/multi_intensity",
    "/sys/class/leds/rgb/multi_intensity",
    "/sys/class/leds/joystick_left/multi_intensity",
    "/sys/class/leds/joystick_right/multi_intensity",
    "/sys/class/leds/left::joystick-left/brightness",
    "/sys/class/leds/right::joystick-right/brightness",
    "/sys/class/leds/left::joystick-left/multi_intensity",
    "/sys/class/leds/right::joystick-right/multi_intensity",
];

const CPU_GOV_PATHS: &[&str] = &[
    "/sys/devices/system/cpu/cpufreq/policy7/scaling_governor",
    "/sys/devices/system/cpu/cpufreq/policy4/scaling_governor",
    "/sys/devices/system/cpu/cpufreq/policy0/scaling_governor",
    "/sys/devices/system/cpu/cpu7/cpufreq/scaling_governor",
    "/sys/devices/system/cpu/cpu4/cpufreq/scaling_governor",
    "/sys/devices/system/cpu/cpu0/cpufreq/scaling_governor",
];

const CPU_MAX_PATHS: &[&str] = &[
    "/sys/devices/system/cpu/cpufreq/policy7/scaling_max_freq",
    "/sys/devices/system/cpu/cpufreq/policy4/scaling_max_freq",
    "/sys/devices/system/cpu/cpufreq/policy0/scaling_max_freq",
    "/sys/devices/system/cpu/cpu7/cpufreq/scaling_max_freq",
    "/sys/devices/system/cpu/cpu4/cpufreq/scaling_max_freq",
    "/sys/devices/system/cpu/cpu0/cpufreq/scaling_max_freq",
];

const GPU_MAX_PATHS: &[&str] = &[
    "/sys/class/kgsl/kgsl-3d0/devfreq/max_freq",
    "/sys/class/kgsl/kgsl-3d0/max_gpuclk",
];

#[derive(Serialize)]
struct TelemetrySnapshot {
    cpu_percent: f32,
    cpu_mhz: u32,
    cluster_mhz: Vec<u32>,
    gpu_percent: f32,
    gpu_mhz: u32,
    soc_temp_c: f32,
    ram_total_mb: u64,
    ram_used_mb: u64,
    ram_available_mb: u64,
    uptime_secs: u64,
    kernel_version: String,
    rust_engine_active: bool,
}

#[derive(Serialize)]
struct HardwareProbe {
    has_root: bool,
    fan_nodes: Vec<String>,
    led_nodes: Vec<String>,
    cpu_nodes: Vec<String>,
    gpu_nodes: Vec<String>,
    fan_writable: bool,
    led_writable: bool,
    power_writable: bool,
}

#[derive(Serialize)]
struct ControlResult {
    applied: bool,
    writable: bool,
    has_root: bool,
    path: String,
    message: String,
}

#[derive(Serialize)]
struct FileEntry {
    name: String,
    path: String,
    is_dir: bool,
    size_bytes: u64,
    rom_tag: String,
}

#[derive(Serialize)]
struct DirListing {
    path: String,
    parent: String,
    readable: bool,
    error: String,
    entries: Vec<FileEntry>,
}

fn to_jstring(env: &mut JNIEnv, s: &str) -> jstring {
    env.new_string(s)
        .map(|js| js.into_raw())
        .unwrap_or(std::ptr::null_mut())
}

fn from_jstring(env: &mut JNIEnv, s: JString) -> String {
    env.get_string(&s)
        .map(|j| j.to_string_lossy().into_owned())
        .unwrap_or_default()
}

fn read_trimmed(path: &str) -> Option<String> {
    fs::read_to_string(path).ok().map(|s| s.trim().to_string())
}

fn read_cpu_usage_percent() -> f32 {
    let Ok(content) = fs::read_to_string("/proc/stat") else {
        return 0.0;
    };
    let Some(first_line) = content.lines().next() else {
        return 0.0;
    };
    let parts: Vec<u64> = first_line
        .split_whitespace()
        .skip(1)
        .filter_map(|p| p.parse::<u64>().ok())
        .collect();
    if parts.len() < 4 {
        return 0.0;
    }
    let idle = parts[3] + parts.get(4).copied().unwrap_or(0);
    let total: u64 = parts.iter().sum();

    let mut guard = LAST_CPU_TIMES.lock().unwrap();
    let pct = if let Some((prev_idle, prev_total)) = *guard {
        let d_total = total.saturating_sub(prev_total);
        let d_idle = idle.saturating_sub(prev_idle);
        if d_total > 0 {
            ((d_total.saturating_sub(d_idle)) as f32 / d_total as f32) * 100.0
        } else {
            0.0
        }
    } else {
        0.0
    };
    *guard = Some((idle, total));
    pct.clamp(0.0, 100.0)
}

fn read_cluster_freqs_mhz() -> (u32, Vec<u32>) {
    let mut freqs = Vec::new();
    for policy in [0, 4, 7] {
        let p = format!("/sys/devices/system/cpu/cpufreq/policy{policy}/scaling_cur_freq");
        if let Some(raw) = read_trimmed(&p) {
            if let Ok(khz) = raw.parse::<u64>() {
                freqs.push((khz / 1000) as u32);
            }
        }
    }
    if freqs.is_empty() {
        for cpu in [0, 4, 7] {
            let p = format!("/sys/devices/system/cpu/cpu{cpu}/cpufreq/scaling_cur_freq");
            if let Some(raw) = read_trimmed(&p) {
                if let Ok(khz) = raw.parse::<u64>() {
                    freqs.push((khz / 1000) as u32);
                }
            }
        }
    }
    let max_mhz = freqs.iter().copied().max().unwrap_or(0);
    (max_mhz, freqs)
}

fn read_gpu_metrics() -> (f32, u32) {
    let pct = read_trimmed("/sys/class/kgsl/kgsl-3d0/gpu_busy_percentage")
        .and_then(|s| s.trim_end_matches('%').trim().parse::<f32>().ok())
        .unwrap_or(0.0)
        .clamp(0.0, 100.0);

    let mhz = read_trimmed("/sys/class/kgsl/kgsl-3d0/devfreq/cur_freq")
        .or_else(|| read_trimmed("/sys/class/kgsl/kgsl-3d0/gpuclk"))
        .and_then(|s| s.parse::<u64>().ok())
        .map(|v| {
            if v > 1_000_000 {
                (v / 1_000_000) as u32
            } else if v > 1_000 {
                (v / 1_000) as u32
            } else {
                v as u32
            }
        })
        .unwrap_or(0);

    (pct, mhz)
}

fn read_soc_temp_c() -> f32 {
    let mut fallback = 0.0f32;
    for i in 0..48 {
        let base = format!("/sys/class/thermal/thermal_zone{i}");
        let temp_path = format!("{base}/temp");
        let Some(raw) = read_trimmed(&temp_path) else {
            continue;
        };
        let Ok(mut val) = raw.parse::<f32>() else {
            continue;
        };
        if val > 1000.0 {
            val /= 1000.0;
        }
        if !(15.0..=115.0).contains(&val) {
            continue;
        }
        let rounded = (val * 10.0).round() / 10.0;
        let kind = read_trimmed(&format!("{base}/type"))
            .unwrap_or_default()
            .to_lowercase();
        if kind.contains("cpu")
            || kind.contains("soc")
            || kind.contains("tsens")
            || kind.contains("gpu")
            || kind.contains("ap_therm")
        {
            return rounded;
        }
        if fallback == 0.0 {
            fallback = rounded;
        }
    }
    fallback
}

fn read_meminfo_mb() -> (u64, u64, u64) {
    let Ok(content) = fs::read_to_string("/proc/meminfo") else {
        return (0, 0, 0);
    };
    let mut total_kb = 0u64;
    let mut avail_kb = 0u64;
    let mut free_kb = 0u64;
    for line in content.lines() {
        let mut parts = line.split_whitespace();
        let Some(key) = parts.next() else { continue };
        let Some(val_str) = parts.next() else { continue };
        let Ok(val) = val_str.parse::<u64>() else { continue };
        match key {
            "MemTotal:" => total_kb = val,
            "MemAvailable:" => avail_kb = val,
            "MemFree:" => free_kb = val,
            _ => {}
        }
    }
    let avail = if avail_kb > 0 { avail_kb } else { free_kb };
    let total_mb = total_kb / 1024;
    let avail_mb = avail / 1024;
    let used_mb = total_mb.saturating_sub(avail_mb);
    (total_mb, used_mb, avail_mb)
}

fn read_uptime_secs() -> u64 {
    read_trimmed("/proc/uptime")
        .and_then(|s| s.split_whitespace().next().map(|v| v.to_string()))
        .and_then(|v| v.parse::<f64>().ok())
        .map(|s| s as u64)
        .unwrap_or(0)
}

fn check_root_access(force: bool) -> bool {
    {
        let mut guard = CACHED_ROOT.lock().unwrap();
        if force {
            *guard = None;
        } else if let Some(v) = *guard {
            return v;
        }
    }

    let bins = [
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "/system/su",
        "/data/adb/magisk/su",
        "/data/adb/ksu/bin/su",
    ];
    let has_bin = bins.iter().any(|b| Path::new(b).exists());
    let has_root = if !has_bin {
        false
    } else {
        Command::new("su")
            .args(["-c", "id"])
            .output()
            .ok()
            .map(|o| {
                o.status.success()
                    && String::from_utf8_lossy(&o.stdout).contains("uid=0")
            })
            .unwrap_or(false)
    };

    *CACHED_ROOT.lock().unwrap() = Some(has_root);
    has_root
}

fn find_sysfs_nodes(exact: &[&str], is_fan: bool) -> Vec<String> {
    let mut found = Vec::new();
    let mut seen = HashSet::new();
    for p in exact {
        if Path::new(p).exists() && seen.insert((*p).to_string()) {
            found.push((*p).to_string());
        }
    }
    if is_fan {
        if let Ok(rd) = fs::read_dir("/sys/class/hwmon") {
            for h in rd.flatten() {
                if let Ok(entries) = fs::read_dir(h.path()) {
                    for e in entries.flatten() {
                        let name = e.file_name().to_string_lossy().to_lowercase();
                        if name.starts_with("pwm") && !name.contains('_') {
                            let s = e.path().to_string_lossy().into_owned();
                            if seen.insert(s.clone()) {
                                found.push(s);
                            }
                        }
                    }
                }
            }
        }
        if let Ok(rd) = fs::read_dir("/sys/class/thermal") {
            for child in rd.flatten() {
                let name = child.file_name().to_string_lossy().to_lowercase();
                if name.starts_with("cooling_device") {
                    let typ = read_trimmed(&child.path().join("type").to_string_lossy())
                        .unwrap_or_default()
                        .to_lowercase();
                    if typ.contains("fan") || typ.contains("pwm") {
                        let cur = child.path().join("cur_state");
                        if cur.exists() {
                            let s = cur.to_string_lossy().into_owned();
                            if seen.insert(s.clone()) {
                                found.push(s);
                            }
                        }
                    }
                }
            }
        }
    } else if let Ok(rd) = fs::read_dir("/sys/class/leds") {
        for child in rd.flatten() {
            let name = child.file_name().to_string_lossy().to_lowercase();
            if name.contains("joystick")
                || name.contains("rgb")
                || name.contains("left")
                || name.contains("right")
            {
                for sub in ["brightness", "multi_intensity"] {
                    let p = child.path().join(sub);
                    if p.exists() {
                        let s = p.to_string_lossy().into_owned();
                        if seen.insert(s.clone()) {
                            found.push(s);
                        }
                    }
                }
            }
        }
    }
    found
}

fn is_writable(path: &str) -> bool {
    fs::OpenOptions::new().write(true).open(path).is_ok()
}

fn write_direct(path: &str, value: &str) -> bool {
    fs::write(path, format!("{value}\n")).is_ok()
}

fn build_echo_cmd(path: &str, value: &str) -> String {
    let clean_val = value.replace('\'', "");
    let clean_path = path.replace('\'', "");
    format!("echo '{clean_val}' > '{clean_path}'")
}

fn run_root_batch(cmds: &[String]) -> bool {
    if cmds.is_empty() || !check_root_access(false) {
        return false;
    }
    let Ok(mut child) = Command::new("su")
        .stdin(Stdio::piped())
        .stdout(Stdio::null())
        .stderr(Stdio::null())
        .spawn()
    else {
        return false;
    };
    if let Some(mut stdin) = child.stdin.take() {
        for c in cmds {
            let _ = writeln!(stdin, "{c}");
        }
        let _ = writeln!(stdin, "exit");
    }
    child.wait().map(|s| s.success()).unwrap_or(false)
}

fn clamp_cluster_khz(scaling_max_path: &str, requested_khz: u64) -> u64 {
    let Some(parent) = Path::new(scaling_max_path).parent() else {
        return requested_khz;
    };
    let hw_max = parent.join("cpuinfo_max_freq");
    if let Some(raw) = read_trimmed(&hw_max.to_string_lossy()) {
        if let Ok(max_val) = raw.parse::<u64>() {
            if max_val > 0 {
                return requested_khz.min(max_val);
            }
        }
    }
    requested_khz
}

fn detect_rom_tag(name: &str) -> &'static str {
    let lower = name.to_lowercase();
    if lower.ends_with(".nsp") || lower.ends_with(".xci") {
        "Switch"
    } else if lower.ends_with(".rvz") || lower.ends_with(".gcm") || lower.ends_with(".wbfs") {
        "GC/Wii"
    } else if lower.ends_with(".chd") || lower.ends_with(".iso") {
        "Disc ROM"
    } else if lower.ends_with(".cso") {
        "PSP"
    } else if lower.ends_with(".3ds") || lower.ends_with(".cia") {
        "3DS"
    } else if lower.ends_with(".nds") {
        "DS"
    } else if lower.ends_with(".gba") {
        "GBA"
    } else if lower.ends_with(".sfc") || lower.ends_with(".smc") {
        "SNES"
    } else if lower.ends_with(".apk") {
        "APK"
    } else {
        ""
    }
}

/// Rust Procedural SteamOS 3 UI Sound Synthesizer (44.1 kHz 16-bit mono PCM)
/// theme: 0 = SteamOS Deck, 1 = OLED Minimal, 2 = Retro Chime
fn synthesize_ui_sfx(kind: &str, theme: i32) -> Vec<i16> {
    let sr = 44100.0f32;
    let pitch_mult = match theme {
        1 => 1.18f32,
        2 => 1.35f32,
        _ => 1.0f32,
    };

    let (dur_sec, f_start, f_end, harmonic, amp) = match kind {
        "nav" => (0.048, 520.0, 620.0, 0.16, 0.28),
        "confirm" => (0.115, 587.3, 880.0, 0.25, 0.36),
        "back" => (0.095, 493.9, 349.2, 0.18, 0.30),
        "drawer" => (0.135, 310.0, 560.0, 0.22, 0.32),
        "toggle" => (0.068, 660.0, 820.0, 0.20, 0.28),
        "launch" => (0.280, 392.0, 784.0, 0.34, 0.42),
        "boot" => (0.520, 220.0, 659.25, 0.38, 0.44),
        _ => (0.050, 480.0, 520.0, 0.15, 0.24),
    };

    let total_samples = (sr * dur_sec) as usize;
    let mut pcm = Vec::with_capacity(total_samples);
    let mut phase1 = 0.0f32;
    let mut phase2 = 0.0f32;

    for i in 0..total_samples {
        let t = i as f32 / total_samples as f32;
        // Smooth exponential pitch glide + crisp console envelope
        let freq = (f_start + (f_end - f_start) * t.powf(0.72)) * pitch_mult;
        let attack = (t / 0.06).min(1.0);
        let decay = (1.0 - t).powf(1.85);
        let env = attack * decay;

        phase1 += 2.0 * PI * freq / sr;
        phase2 += 2.0 * PI * (freq * 1.5) / sr;

        let wave = if theme == 2 {
            // Soft retro triangle + fifth
            let tri = (2.0 / PI) * (phase1.sin()).asin();
            tri * (1.0 - harmonic) + phase2.sin() * harmonic
        } else {
            // Clean SteamOS Deck sine + fifth overtone
            phase1.sin() * (1.0 - harmonic) + phase2.sin() * harmonic
        };

        let sample = (wave * env * amp * 32767.0).clamp(-32767.0, 32767.0) as i16;
        pcm.push(sample);
    }
    pcm
}

#[no_mangle]
pub extern "system" fn Java_com_flipos_nativeos_system_RustCoreBridge_synthesizeSfxPcm(
    mut env: JNIEnv,
    _class: JClass,
    kind: JString,
    theme: jint,
) -> jshortArray {
    let kind_str = from_jstring(&mut env, kind);
    let samples = synthesize_ui_sfx(&kind_str, theme);
    match env.new_short_array(samples.len() as i32) {
        Ok(arr) => {
            let _ = env.set_short_array_region(&arr, 0, &samples);
            arr.into_raw()
        }
        Err(_) => std::ptr::null_mut(),
    }
}

#[no_mangle]
pub extern "system" fn Java_com_flipos_nativeos_system_RustCoreBridge_readTelemetryJson(
    mut env: JNIEnv,
    _class: JClass,
) -> jstring {
    let cpu_percent = read_cpu_usage_percent();
    let (cpu_mhz, cluster_mhz) = read_cluster_freqs_mhz();
    let (gpu_percent, gpu_mhz) = read_gpu_metrics();
    let soc_temp_c = read_soc_temp_c();
    let (ram_total_mb, ram_used_mb, ram_available_mb) = read_meminfo_mb();
    let uptime_secs = read_uptime_secs();
    let kernel_version = read_trimmed("/proc/sys/kernel/osrelease")
        .unwrap_or_else(|| "Linux Android".to_string());

    let snap = TelemetrySnapshot {
        cpu_percent,
        cpu_mhz,
        cluster_mhz,
        gpu_percent,
        gpu_mhz,
        soc_temp_c,
        ram_total_mb,
        ram_used_mb,
        ram_available_mb,
        uptime_secs,
        kernel_version,
        rust_engine_active: true,
    };
    let json = serde_json::to_string(&snap).unwrap_or_else(|_| "{}".to_string());
    to_jstring(&mut env, &json)
}

#[no_mangle]
pub extern "system" fn Java_com_flipos_nativeos_system_RustCoreBridge_probeHardwareJson(
    mut env: JNIEnv,
    _class: JClass,
    force_recheck: jboolean,
) -> jstring {
    let has_root = check_root_access(force_recheck != 0);
    let fan_nodes = find_sysfs_nodes(FAN_EXACT_PATHS, true);
    let led_nodes = find_sysfs_nodes(LED_EXACT_PATHS, false);
    let cpu_nodes: Vec<String> = CPU_MAX_PATHS
        .iter()
        .filter(|p| Path::new(p).exists())
        .map(|p| (*p).to_string())
        .collect();
    let gpu_nodes: Vec<String> = GPU_MAX_PATHS
        .iter()
        .filter(|p| Path::new(p).exists())
        .map(|p| (*p).to_string())
        .collect();

    let fan_writable = (has_root && !fan_nodes.is_empty())
        || fan_nodes.iter().any(|p| is_writable(p));
    let led_writable = (has_root && !led_nodes.is_empty())
        || led_nodes.iter().any(|p| is_writable(p));
    let power_writable = has_root && (!cpu_nodes.is_empty() || !gpu_nodes.is_empty());

    let probe = HardwareProbe {
        has_root,
        fan_nodes,
        led_nodes,
        cpu_nodes,
        gpu_nodes,
        fan_writable,
        led_writable,
        power_writable,
    };
    let json = serde_json::to_string(&probe).unwrap_or_else(|_| "{}".to_string());
    to_jstring(&mut env, &json)
}

#[no_mangle]
pub extern "system" fn Java_com_flipos_nativeos_system_RustCoreBridge_applyFanControl(
    mut env: JNIEnv,
    _class: JClass,
    mode: JString,
    manual: jboolean,
    percent: jint,
) -> jstring {
    let mode_str = from_jstring(&mut env, mode);
    let target_pct = if manual != 0 {
        percent.clamp(0, 100)
    } else {
        match mode_str.to_lowercase().as_str() {
            "off" => 0,
            "quiet" => 35,
            "sport" => 95,
            _ => 60,
        }
    };

    let fan_nodes = find_sysfs_nodes(FAN_EXACT_PATHS, true);
    let has_root = check_root_access(false);
    for p in &fan_nodes {
        let val = if p.contains("pwm") {
            ((target_pct as f32 / 100.0) * 255.0).round() as i32
        } else if p.contains("cur_state") {
            ((target_pct as f32 / 100.0) * 4.0).round() as i32
        } else {
            target_pct
        }
        .to_string();

        if write_direct(p, &val) || run_root_batch(&[build_echo_cmd(p, &val)]) {
            let res = ControlResult {
                applied: true,
                writable: true,
                has_root,
                path: p.clone(),
                message: format!("Rust engine updated fan ({target_pct}%) via {p}"),
            };
            let json = serde_json::to_string(&res).unwrap_or_else(|_| "{}".to_string());
            return to_jstring(&mut env, &json);
        }
    }

    let res = ControlResult {
        applied: false,
        writable: false,
        has_root,
        path: String::new(),
        message: if has_root {
            "Root active, but no compatible fan PWM node responded on this kernel. Use Retroid Handheld Settings.".to_string()
        } else {
            "Unrooted Android SELinux blocks direct fan sysfs writes. Use Retroid Handheld Settings or root (Magisk/KernelSU).".to_string()
        },
    };
    let json = serde_json::to_string(&res).unwrap_or_else(|_| "{}".to_string());
    to_jstring(&mut env, &json)
}

#[no_mangle]
pub extern "system" fn Java_com_flipos_nativeos_system_RustCoreBridge_applyStickLed(
    mut env: JNIEnv,
    _class: JClass,
    off: jboolean,
    r: jint,
    g: jint,
    b: jint,
    brightness: jint,
) -> jstring {
    let br = brightness.clamp(0, 100) as f32 / 100.0;
    let is_off = off != 0;
    let rv = if is_off { 0 } else { (r.clamp(0, 255) as f32 * br).round() as i32 };
    let gv = if is_off { 0 } else { (g.clamp(0, 255) as f32 * br).round() as i32 };
    let bv = if is_off { 0 } else { (b.clamp(0, 255) as f32 * br).round() as i32 };
    let br_255 = if is_off { 0 } else { (255.0 * br).round() as i32 };

    let led_nodes = find_sysfs_nodes(LED_EXACT_PATHS, false);
    let has_root = check_root_access(false);
    let mut wrote_any = false;
    let mut last_path = String::new();
    let mut root_cmds = Vec::new();

    for p in &led_nodes {
        let val = if p.contains("multi_intensity") {
            format!("{rv} {gv} {bv}")
        } else {
            br_255.to_string()
        };
        if write_direct(p, &val) {
            wrote_any = true;
            last_path = p.clone();
        } else {
            root_cmds.push(build_echo_cmd(p, &val));
            last_path = p.clone();
        }
    }

    if !wrote_any && !root_cmds.is_empty() && has_root {
        wrote_any = run_root_batch(&root_cmds);
    }

    let res = ControlResult {
        applied: wrote_any,
        writable: wrote_any,
        has_root,
        path: if wrote_any { last_path.clone() } else { String::new() },
        message: if wrote_any {
            format!("Rust engine updated joystick RGB via {last_path}")
        } else if has_root {
            "Root active, but Retroid's LED sysfs path wasn't found. Use Retroid Handheld Settings.".to_string()
        } else {
            "Unrooted Android blocks direct stick RGB sysfs writes. Use Retroid Handheld Settings or root.".to_string()
        },
    };
    let json = serde_json::to_string(&res).unwrap_or_else(|_| "{}".to_string());
    to_jstring(&mut env, &json)
}

#[no_mangle]
pub extern "system" fn Java_com_flipos_nativeos_system_RustCoreBridge_applyPowerControl(
    mut env: JNIEnv,
    _class: JClass,
    power_mode: JString,
    cpu_khz: jlong,
    gpu_hz: jlong,
) -> jstring {
    let mode_str = from_jstring(&mut env, power_mode);
    let has_root = check_root_access(false);
    if !has_root {
        let res = ControlResult {
            applied: false,
            writable: false,
            has_root: false,
            path: String::new(),
            message: "Unrooted Android blocks CPU/GPU governor & clock writes. Use Retroid Handheld Settings or root.".to_string(),
        };
        let json = serde_json::to_string(&res).unwrap_or_else(|_| "{}".to_string());
        return to_jstring(&mut env, &json);
    }

    let gov = if mode_str.eq_ignore_ascii_case("High Performance") {
        "performance"
    } else if mode_str.eq_ignore_ascii_case("Battery Saver") {
        "powersave"
    } else {
        "schedutil"
    };

    let mut cmds = Vec::new();
    for p in CPU_GOV_PATHS {
        if Path::new(p).exists() {
            cmds.push(build_echo_cmd(p, gov));
        }
    }
    if cpu_khz > 0 {
        for p in CPU_MAX_PATHS {
            if Path::new(p).exists() {
                let clamped = clamp_cluster_khz(p, cpu_khz as u64);
                cmds.push(build_echo_cmd(p, &clamped.to_string()));
            }
        }
    }
    if gpu_hz > 0 {
        for p in GPU_MAX_PATHS {
            if Path::new(p).exists() {
                cmds.push(build_echo_cmd(p, &gpu_hz.to_string()));
            }
        }
    }

    let applied = run_root_batch(&cmds);
    let res = ControlResult {
        applied,
        writable: applied,
        has_root: true,
        path: "cpufreq/kgsl".to_string(),
        message: if applied {
            format!("Rust engine applied {gov} governor & clamped cluster clocks via root.")
        } else {
            "Root active, but sysfs clock nodes rejected the write.".to_string()
        },
    };
    let json = serde_json::to_string(&res).unwrap_or_else(|_| "{}".to_string());
    to_jstring(&mut env, &json)
}

#[no_mangle]
pub extern "system" fn Java_com_flipos_nativeos_system_RustCoreBridge_listDirectoryJson(
    mut env: JNIEnv,
    _class: JClass,
    path: JString,
) -> jstring {
    let raw_path = from_jstring(&mut env, path);
    let target = if raw_path.trim().is_empty() {
        PathBuf::from("/storage/emulated/0")
    } else {
        PathBuf::from(raw_path.trim())
    };
    let parent = target
        .parent()
        .map(|p| p.to_string_lossy().into_owned())
        .unwrap_or_else(|| "/".to_string());

    let listing = match fs::read_dir(&target) {
        Ok(rd) => {
            let mut entries: Vec<FileEntry> = rd
                .flatten()
                .filter_map(|e| {
                    let name = e.file_name().to_string_lossy().into_owned();
                    if name.starts_with('.') {
                        return None;
                    }
                    let meta = e.metadata().ok();
                    let is_dir = meta.as_ref().map(|m| m.is_dir()).unwrap_or(false);
                    let size_bytes = if is_dir {
                        0
                    } else {
                        meta.as_ref().map(|m| m.len()).unwrap_or(0)
                    };
                    let rom_tag = if is_dir {
                        String::new()
                    } else {
                        detect_rom_tag(&name).to_string()
                    };
                    Some(FileEntry {
                        name,
                        path: e.path().to_string_lossy().into_owned(),
                        is_dir,
                        size_bytes,
                        rom_tag,
                    })
                })
                .collect();

            entries.sort_by(|a, b| {
                b.is_dir
                    .cmp(&a.is_dir)
                    .then_with(|| a.name.to_lowercase().cmp(&b.name.to_lowercase()))
            });
            entries.truncate(250);

            DirListing {
                path: target.to_string_lossy().into_owned(),
                parent,
                readable: true,
                error: String::new(),
                entries,
            }
        }
        Err(e) => DirListing {
            path: target.to_string_lossy().into_owned(),
            parent,
            readable: false,
            error: format!("Permission or I/O error: {e}"),
            entries: Vec::new(),
        },
    };

    let json = serde_json::to_string(&listing).unwrap_or_else(|_| "{}".to_string());
    to_jstring(&mut env, &json)
}

#[no_mangle]
pub extern "system" fn Java_com_flipos_nativeos_system_RustCoreBridge_runShellCommand(
    mut env: JNIEnv,
    _class: JClass,
    cmd: JString,
) -> jstring {
    let input = from_jstring(&mut env, cmd);
    let trimmed = input.trim();
    if trimmed.is_empty() {
        return to_jstring(&mut env, "");
    }
    if trimmed.eq_ignore_ascii_case("flipfetch") || trimmed.eq_ignore_ascii_case("neofetch") {
        let (ram_total, ram_used, _) = read_meminfo_mb();
        let (cpu_mhz, clusters) = read_cluster_freqs_mhz();
        let soc_temp = read_soc_temp_c();
        let uptime = read_uptime_secs();
        let kernel = read_trimmed("/proc/sys/kernel/osrelease")
            .unwrap_or_else(|| "Android Linux".to_string());
        let root_str = if check_root_access(false) { "Magisk/SU Active" } else { "Unrooted (Stock)" };
        let fetch = format!(
            "        .----.          flip2@flipos-native\n\
             \x20      /  ()  \\         -------------------\n\
             \x20     |  FLIP  |        OS: FlipOS Native 2.1 (SteamOS 3 UI)\n\
             \x20      \\  OS  /         Core: Rust JNI + DSP Synth + Kotlin Compose\n\
             \x20       '----'          Kernel: {kernel}\n\
             \x20                       Uptime: {}m {}s\n\
             \x20                       CPU Peak: {cpu_mhz} MHz ({} clusters)\n\
             \x20                       Memory: {ram_used} MB / {ram_total} MB\n\
             \x20                       SoC Temp: {soc_temp:.1} C\n\
             \x20                       Root: {root_str}",
            uptime / 60,
            uptime % 60,
            clusters.len()
        );
        return to_jstring(&mut env, &fetch);
    }

    let output = Command::new("/system/bin/sh")
        .arg("-c")
        .arg(trimmed)
        .output();

    let text = match output {
        Ok(out) => {
            let mut s = String::from_utf8_lossy(&out.stdout).into_owned();
            let err = String::from_utf8_lossy(&out.stderr);
            if !err.is_empty() {
                if !s.is_empty() {
                    s.push('\n');
                }
                s.push_str(&err);
            }
            if s.len() > 8192 {
                s.truncate(8192);
                s.push_str("\n... (output truncated)");
            }
            if s.trim().is_empty() {
                "(command finished with no output)".to_string()
            } else {
                s
            }
        }
        Err(e) => format!("Shell error: {e}"),
    };
    to_jstring(&mut env, &text)
}
