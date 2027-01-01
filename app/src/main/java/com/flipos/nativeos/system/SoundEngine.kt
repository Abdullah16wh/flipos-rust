package com.flipos.nativeos.system

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.flipos.nativeos.model.AudioTheme
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

class SoundEngine {

    private val executor = Executors.newSingleThreadExecutor()
    private val pcmCache = ConcurrentHashMap<String, ShortArray>()

    fun play(kind: String, enabled: Boolean, muted: Boolean, theme: AudioTheme) {
        if (!enabled || muted) return
        executor.execute {
            try {
                val key = "${theme.id}:$kind"
                val samples = pcmCache.getOrPut(key) {
                    RustCoreBridge.synthesizeSfx(kind, theme.id) ?: ShortArray(0)
                }
                if (samples.isEmpty()) return@execute

                val byteSize = samples.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(44100)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(byteSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.play()
                val durationMs = ((samples.size * 1000L) / 44100L) + 30L
                Thread.sleep(durationMs.coerceIn(40L, 700L))
                track.stop()
                track.release()
            } catch (_: Throwable) {
                // Never crash UI on audio hardware contention
            }
        }
    }

    fun release() {
        executor.shutdownNow()
        pcmCache.clear()
    }
}
