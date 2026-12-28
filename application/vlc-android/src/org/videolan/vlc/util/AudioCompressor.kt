/*
 * ************************************************************************
 *  AudioCompressor.kt
 * *************************************************************************
 * Copyright © 2026 VLC authors and VideoLAN
 *
 * This program is free software; you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; either version 2 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston MA 02110-1301, USA.
 * **************************************************************************
 */
package org.videolan.vlc.util

import android.media.audiofx.DynamicsProcessing
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi

/**
 * Simple single-slider dynamic range compressor built on Android's [DynamicsProcessing] API.
 * Uses a 3-band MBC (taming loud bass/music and lifting quiet dialogue) plus a safety limiter.
 */
class AudioCompressor {

    private var dynamicsProcessing: DynamicsProcessing? = null
    private var attachedSessionId: Int = 0
    private var currentEnabled: Boolean = false
    private var currentStrength: Int = DEFAULT_STRENGTH

    fun isSupported(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P

    /**
     * Applies enabled state and compression strength (0..100) to the given audio session.
     * Returns true if applied successfully (or disabled cleanly), false if the effect failed to initialize.
     */
    fun apply(sessionId: Int, enabled: Boolean, strengthPercent: Int): Boolean {
        val strength = strengthPercent.coerceIn(0, 100)
        currentEnabled = enabled
        currentStrength = strength

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return false

        if (!enabled) {
            return try {
                dynamicsProcessing?.enabled = false
                true
            } catch (e: Exception) {
                Log.w(TAG, "Failed to disable DynamicsProcessing", e)
                release()
                true
            }
        }

        if (sessionId == 0) {
            Log.w(TAG, "Cannot attach DynamicsProcessing: invalid audio sessionId 0")
            return false
        }

        return applyApi28(sessionId, strength)
    }

    /**
     * Re-applies the last configured state if a new audio session becomes active.
     */
    fun reapplyIfNeeded(sessionId: Int) {
        if (!currentEnabled || Build.VERSION.SDK_INT < Build.VERSION_CODES.P || sessionId == 0) return
        if (dynamicsProcessing == null || attachedSessionId != sessionId) {
            applyApi28(sessionId, currentStrength)
        }
    }

    fun release() {
        val dp = dynamicsProcessing
        dynamicsProcessing = null
        attachedSessionId = 0
        if (dp != null) {
            try {
                dp.release()
            } catch (e: Exception) {
                Log.w(TAG, "Failed to release DynamicsProcessing", e)
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private fun applyApi28(sessionId: Int, strengthPercent: Int): Boolean {
        return try {
            val mbc = buildMbc(strengthPercent)
            val dp = ensureInstance(sessionId, mbc)
            dp.setMbcAllChannelsTo(mbc)
            dp.setLimiterAllChannelsTo(buildLimiter())
            dp.enabled = true
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to apply DynamicsProcessing for session $sessionId", e)
            release()
            false
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private fun ensureInstance(sessionId: Int, initialMbc: DynamicsProcessing.Mbc): DynamicsProcessing {
        val existing = dynamicsProcessing
        if (existing != null && attachedSessionId == sessionId) {
            return existing
        }
        release()
        val config = DynamicsProcessing.Config.Builder(
            DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
            CHANNEL_COUNT,
            false, 0,
            true, BAND_COUNT,
            false, 0,
            true
        )
            .setPreferredFrameDuration(FRAME_DURATION_MS)
            .setMbcAllChannelsTo(initialMbc)
            .setLimiterAllChannelsTo(buildLimiter())
            .build()
        return DynamicsProcessing(0, sessionId, config).also {
            dynamicsProcessing = it
            attachedSessionId = sessionId
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private fun buildMbc(strengthPercent: Int): DynamicsProcessing.Mbc {
        val s = strengthPercent.coerceIn(0, 100) / 100f
        val mbc = DynamicsProcessing.Mbc(true, true, BAND_COUNT)

        // Band 0: Low frequencies (explosions, bass-heavy music)
        mbc.setBand(
            0,
            DynamicsProcessing.MbcBand(
                true,
                LOW_CUTOFF_HZ,
                lerp(15f, 8f, s),
                lerp(160f, 200f, s),
                lerp(1f, 7f, s),
                lerp(0f, -36f, s),
                8f,
                NOISE_GATE_OFF_DB,
                1f,
                0f,
                lerp(0f, 4f, s)
            )
        )

        // Band 1: Mid frequencies (human dialogue range) - stronger makeup lift for clarity
        mbc.setBand(
            1,
            DynamicsProcessing.MbcBand(
                true,
                MID_CUTOFF_HZ,
                lerp(12f, 5f, s),
                lerp(120f, 160f, s),
                lerp(1f, 6f, s),
                lerp(0f, -40f, s),
                10f,
                NOISE_GATE_OFF_DB,
                1f,
                0f,
                lerp(0f, 10.5f, s)
            )
        )

        // Band 2: High frequencies (harsh music hits, sharp SFX)
        mbc.setBand(
            2,
            DynamicsProcessing.MbcBand(
                true,
                HIGH_CUTOFF_HZ,
                lerp(10f, 5f, s),
                lerp(110f, 130f, s),
                lerp(1f, 5.5f, s),
                lerp(0f, -38f, s),
                8f,
                NOISE_GATE_OFF_DB,
                1f,
                0f,
                lerp(0f, 5f, s)
            )
        )

        return mbc
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private fun buildLimiter(): DynamicsProcessing.Limiter {
        return DynamicsProcessing.Limiter(
            true,
            true,
            0,
            1f,
            60f,
            10f,
            -1.5f,
            0f
        )
    }

    private fun lerp(start: Float, end: Float, fraction: Float): Float {
        return start + (end - start) * fraction
    }

    companion object {
        private const val TAG = "VLC/AudioCompressor"
        const val DEFAULT_STRENGTH = 50
        private const val CHANNEL_COUNT = 2
        private const val BAND_COUNT = 3
        private const val FRAME_DURATION_MS = 10f
        private const val LOW_CUTOFF_HZ = 250f
        private const val MID_CUTOFF_HZ = 4000f
        private const val HIGH_CUTOFF_HZ = 20000f
        private const val NOISE_GATE_OFF_DB = -90f
    }
}
