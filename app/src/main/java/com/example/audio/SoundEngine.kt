package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.MusicTheme
import com.example.model.SfxStyle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class SoundCue {
    TAP_ROCK,
    DISCOVER_COMMON,
    DISCOVER_RARE,
    DISCOVER_MYTHIC,
    BRUSH_CLEAN,
    COIN_GAIN,
    LEVEL_UP
}

class SoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null

    @Volatile
    private var currentTheme: MusicTheme = MusicTheme.PALEOZOIC_STRATA

    @Volatile
    private var musicVolume: Float = 0.65f

    @Volatile
    private var currentSfxStyle: SfxStyle = SfxStyle.ROCK_CHISEL

    @Volatile
    private var isPausedByLifecycle: Boolean = false

    fun updateSettings(theme: MusicTheme, volume: Float, sfxStyle: SfxStyle) {
        val themeChanged = theme != currentTheme
        currentTheme = theme
        musicVolume = volume.coerceIn(0f, 1f)
        currentSfxStyle = sfxStyle

        if (theme == MusicTheme.OFF || musicVolume <= 0.01f || isPausedByLifecycle) {
            stopMusic()
        } else if (themeChanged || musicJob == null || musicJob?.isActive != true) {
            startMusicLoop()
        }
    }

    fun setLifecyclePaused(paused: Boolean) {
        isPausedByLifecycle = paused
        if (paused) {
            stopMusic()
        } else if (currentTheme != MusicTheme.OFF && musicVolume > 0.01f) {
            startMusicLoop()
        }
    }

    private fun startMusicLoop() {
        musicJob?.cancel()
        musicJob = scope.launch {
            val sampleRate = 22050
            val chunkSamples = 4096
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(chunkSamples * 2)

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Throwable) {
                return@launch
            }

            try {
                track.play()
                val buffer = ShortArray(chunkSamples)
                var sampleIndex = 0L
                val scales = mapOf(
                    MusicTheme.PALEOZOIC_STRATA to doubleArrayOf(220.0, 261.63, 293.66, 329.63, 392.0, 440.0),
                    MusicTheme.AMBER_EXPEDITION to doubleArrayOf(246.94, 293.66, 329.63, 369.99, 440.0, 493.88),
                    MusicTheme.ABYSSAL_RELIC to doubleArrayOf(174.61, 207.65, 233.08, 261.63, 311.13, 349.23)
                )
                val stepSeconds = 0.65
                val stepSamples = (sampleRate * stepSeconds).toInt()
                val melodyPattern = intArrayOf(0, 2, 4, 3, 5, 4, 2, 1)

                while (isActive && currentTheme != MusicTheme.OFF && !isPausedByLifecycle) {
                    val scale = scales[currentTheme] ?: scales[MusicTheme.PALEOZOIC_STRATA]!!
                    val vol = musicVolume * 0.16f
                    for (i in 0 until chunkSamples) {
                        val tGlobal = sampleIndex + i
                        val noteStep = ((tGlobal / stepSamples) % melodyPattern.size).toInt()
                        val localPos = (tGlobal % stepSamples).toDouble() / sampleRate
                        val freq = scale[melodyPattern[noteStep]]
                        val padFreq = scale[0] * 0.5
                        val env = exp(-localPos * 3.2) * (1.0 - exp(-localPos * 45.0))
                        val tone = sin(2.0 * PI * freq * localPos) * env * 0.72 +
                            sin(2.0 * PI * padFreq * (tGlobal.toDouble() / sampleRate)) * 0.25
                        val pcm = (tone * vol * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        buffer[i] = pcm.toShort()
                    }
                    sampleIndex += chunkSamples
                    track.write(buffer, 0, buffer.size)
                }
            } catch (_: Throwable) {
                // Ignore audio output interruptions gracefully
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    private fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    fun playSfx(cue: SoundCue) {
        val style = currentSfxStyle
        if (style == SfxStyle.MUTED) return
        scope.launch {
            val sampleRate = 22050
            val durationMs = when (cue) {
                SoundCue.TAP_ROCK -> 75
                SoundCue.BRUSH_CLEAN -> 110
                SoundCue.DISCOVER_COMMON -> 220
                SoundCue.DISCOVER_RARE -> 360
                SoundCue.DISCOVER_MYTHIC -> 520
                SoundCue.COIN_GAIN -> 190
                SoundCue.LEVEL_UP -> 460
            }
            val numSamples = (sampleRate * durationMs) / 1000
            val samples = ShortArray(numSamples)
            val pitchOffset = when (style) {
                SfxStyle.ROCK_CHISEL -> 1.0
                SfxStyle.ARCADE_CHIME -> 1.25
                SfxStyle.MUSEUM_TACTILE -> 0.85
                SfxStyle.MUTED -> 1.0
            }

            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val progress = i.toDouble() / numSamples
                val signal = when (cue) {
                    SoundCue.TAP_ROCK -> {
                        val env = exp(-t * 48.0)
                        val noise = (Random.nextDouble() * 2.0 - 1.0) * 0.5
                        val thud = sin(2.0 * PI * (180.0 * pitchOffset) * t)
                        (thud * 0.65 + noise * 0.35) * env
                    }
                    SoundCue.BRUSH_CLEAN -> {
                        val env = sin(progress * PI)
                        val shimmer = sin(2.0 * PI * (920.0 * pitchOffset + progress * 340.0) * t) * 0.3
                        val grit = (Random.nextDouble() * 2.0 - 1.0) * 0.28
                        (shimmer + grit) * env
                    }
                    SoundCue.COIN_GAIN -> {
                        val f = if (progress < 0.45) 987.77 else 1318.51
                        val env = exp(-t * 14.0)
                        sin(2.0 * PI * f * pitchOffset * t) * env
                    }
                    SoundCue.DISCOVER_COMMON -> {
                        val f = if (progress < 0.5) 440.0 else 554.37
                        sin(2.0 * PI * f * pitchOffset * t) * exp(-t * 10.0)
                    }
                    SoundCue.DISCOVER_RARE -> {
                        val notes = doubleArrayOf(523.25, 659.25, 783.99)
                        val f = notes[(progress * notes.size).toInt().coerceIn(0, 2)]
                        sin(2.0 * PI * f * pitchOffset * t) * exp(-t * 6.0)
                    }
                    SoundCue.DISCOVER_MYTHIC, SoundCue.LEVEL_UP -> {
                        val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.5)
                        val f = notes[(progress * notes.size).toInt().coerceIn(0, 3)]
                        (sin(2.0 * PI * f * pitchOffset * t) + 0.3 * sin(2.0 * PI * f * 2.0 * t)) * exp(-t * 4.5)
                    }
                }
                samples[i] = (signal * 0.35 * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    .toShort()
            }

            try {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(samples.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(samples, 0, samples.size)
                track.play()
                kotlinx.coroutines.delay(durationMs.toLong() + 40L)
                track.stop()
                track.release()
            } catch (_: Throwable) {
            }
        }
    }

    fun release() {
        stopMusic()
        scope.cancel()
    }
}
