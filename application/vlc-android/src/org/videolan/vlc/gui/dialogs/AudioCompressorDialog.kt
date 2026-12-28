/*
 * ************************************************************************
 *  AudioCompressorDialog.kt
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
package org.videolan.vlc.gui.dialogs

import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.edit
import com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_EXPANDED
import com.google.android.material.slider.Slider
import org.videolan.resources.VLCOptions
import org.videolan.tools.KEY_COMPRESSOR_ENABLED
import org.videolan.tools.KEY_COMPRESSOR_STRENGTH
import org.videolan.tools.Settings
import org.videolan.vlc.R
import org.videolan.vlc.databinding.DialogAudioCompressorBinding
import kotlin.math.roundToInt

/**
 * Simple BottomSheet dialog allowing users to toggle the dynamic range compressor
 * and adjust its intensity with a single slider during playback.
 */
class AudioCompressorDialog : PlaybackBottomSheetDialogFragment(), Slider.OnChangeListener {

    private lateinit var binding: DialogAudioCompressorBinding
    private lateinit var settings: SharedPreferences
    private var suppressSwitchCallback = false

    override fun getDefaultState(): Int = STATE_EXPANDED

    override fun needToManageOrientation(): Boolean = true

    override fun initialFocusedView(): View = binding.compressorSwitch

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DialogAudioCompressorBinding.inflate(inflater, container, false)
        settings = Settings.getInstance(requireActivity())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val enabled = VLCOptions.isCompressorEnabled(settings)
        val strength = VLCOptions.getCompressorStrength(settings)

        suppressSwitchCallback = true
        binding.compressorSwitch.isChecked = enabled
        suppressSwitchCallback = false

        binding.compressorStrengthSlider.value = strength.toFloat()
        updateStrengthText(strength)
        updateControlsEnabledState(enabled)

        binding.compressorSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (suppressSwitchCallback) return@setOnCheckedChangeListener
            val currentStrength = binding.compressorStrengthSlider.value.roundToInt()
            val applied = applyCompressor(isChecked, currentStrength)
            if (isChecked && !applied) {
                suppressSwitchCallback = true
                binding.compressorSwitch.isChecked = false
                suppressSwitchCallback = false
                updateControlsEnabledState(false)
                settings.edit { putBoolean(KEY_COMPRESSOR_ENABLED, false) }
                Toast.makeText(requireContext(), R.string.audio_compressor_unavailable, Toast.LENGTH_SHORT).show()
                return@setOnCheckedChangeListener
            }
            settings.edit {
                putBoolean(KEY_COMPRESSOR_ENABLED, isChecked)
                putInt(KEY_COMPRESSOR_STRENGTH, currentStrength)
            }
            updateControlsEnabledState(isChecked)
        }

        binding.compressorStrengthSlider.addOnChangeListener(this)
        super.onViewCreated(view, savedInstanceState)
    }

    override fun onValueChange(slider: Slider, value: Float, fromUser: Boolean) {
        val strength = value.roundToInt().coerceIn(0, 100)
        updateStrengthText(strength)
        if (!fromUser) return
        settings.edit { putInt(KEY_COMPRESSOR_STRENGTH, strength) }
        if (binding.compressorSwitch.isChecked) {
            playbackService?.setCompressor(true, strength)
        }
    }

    override fun onServiceAvailable() {
        val enabled = binding.compressorSwitch.isChecked
        if (enabled) {
            val strength = binding.compressorStrengthSlider.value.roundToInt()
            if (playbackService?.setCompressor(true, strength) == false) {
                suppressSwitchCallback = true
                binding.compressorSwitch.isChecked = false
                suppressSwitchCallback = false
                updateControlsEnabledState(false)
                settings.edit { putBoolean(KEY_COMPRESSOR_ENABLED, false) }
                Toast.makeText(requireContext(), R.string.audio_compressor_unavailable, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onMediaChanged() {}

    private fun applyCompressor(enabled: Boolean, strength: Int): Boolean {
        val service = playbackService ?: return true
        return service.setCompressor(enabled, strength)
    }

    private fun updateStrengthText(strength: Int) {
        binding.compressorStrengthValue.text = getString(R.string.audio_compressor_percent, strength)
    }

    private fun updateControlsEnabledState(enabled: Boolean) {
        val alpha = if (enabled) 1f else 0.45f
        binding.compressorStrengthSlider.isEnabled = enabled
        binding.compressorStrengthSlider.alpha = alpha
        binding.compressorStrengthLabel.alpha = alpha
        binding.compressorStrengthValue.alpha = alpha
        binding.compressorHintLow.alpha = if (enabled) 0.6f else 0.35f
        binding.compressorHintHigh.alpha = if (enabled) 0.6f else 0.35f
    }

    companion object {
        fun newInstance(): AudioCompressorDialog = AudioCompressorDialog()
    }
}
