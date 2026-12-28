# VLC for Android — Sound Compressor Fork

<p align="center">
  <a href="./README.uk.md">🇺🇦 Українська версія</a>
</p>

<p align="center">
  <b>💖 Підтримати проєкт / Support the project:</b><br><br>
  <a href="https://send.monobank.ua/jar/5uPPFW5FqV" target="_blank" rel="noopener noreferrer">
    <img src="./icons/UAH.png" alt="UAH" width="128" height="128" style="vertical-align: middle; margin-right: 6px;" />
  </a>
  &nbsp;&nbsp;&nbsp;&nbsp;|&nbsp;&nbsp;&nbsp;&nbsp;
  <a href="https://send.monobank.ua/jar/5uPPFW5FqV" target="_blank" rel="noopener noreferrer">
    <img src="./icons/DOLLAR.png" alt="USD" width="128" height="128" style="vertical-align: middle; margin-right: 6px;" />
  </a>
  &nbsp;&nbsp;&nbsp;&nbsp;|&nbsp;&nbsp;&nbsp;&nbsp;
  <a href="https://send.monobank.ua/jar/5uPPFW5FqV" target="_blank" rel="noopener noreferrer">
    <img src="./icons/EURO.png" alt="EUR" width="128" height="128" style="vertical-align: middle; margin-right: 6px;" />
  </a>
</p>

A fork of [VLC for Android](https://code.videolan.org/videolan/vlc-android/) (the official Android port of [VLC](https://videolan.org/vlc/)) featuring an experimental **Sound Compressor (Dynamic Range Compressor)**.

> This repository only adds the audio compression feature. For full upstream documentation, LibVLC build instructions, contributing guidelines, and general support, please refer to the [original VLC for Android repository](https://code.videolan.org/videolan/vlc-android/).

## Fork Features

### 🔊 Experimental Sound Compressor

A simple dynamic range compressor designed to **tame loud music and bass** while **lifting quiet dialogue**.

- **Single-slider control:** an on/off switch and a single compression strength slider (`0–100%`) with no complex tuning required.
- **Quick access during playback:** opened from the player options menu as a BottomSheet dialog (`AudioCompressorDialog`).
- **Audio engine:** built on Android's `DynamicsProcessing` API — uses a 3-band MBC (multi-band compressor) plus a safety limiter.
- **Persistent settings:** enabled state and strength are saved in preferences and automatically re-applied whenever a new audio session becomes active.
- **Localization:** includes both English and Ukrainian UI strings.

## Requirements

- The compressor requires **Android 9.0 (API 28)** or newer. On older Android versions, the feature is automatically reported as unavailable.

## Key Modified Files

- `application/vlc-android/src/org/videolan/vlc/util/AudioCompressor.kt` — compressor logic (`DynamicsProcessing`, 3-band MBC + limiter).
- `application/vlc-android/src/org/videolan/vlc/gui/dialogs/AudioCompressorDialog.kt` — playback control dialog.
- `application/vlc-android/res/layout/dialog_audio_compressor.xml` — dialog layout.
- `application/vlc-android/src/org/videolan/vlc/gui/helpers/PlayerOptionsDelegate.kt` — entry point in the player options menu.
- `application/vlc-android/src/org/videolan/vlc/media/PlayerController.kt` & `PlaybackService.kt` — audio session attachment and lifecycle handling.
- `application/resources/src/main/java/org/videolan/resources/VLCOptions.kt` & `application/tools/src/main/java/org/videolan/tools/Settings.kt` — preferences storage.
- `application/resources/src/main/res/values/strings.xml` & `values-uk/strings.xml` — localization strings.

## License

Like the original VLC for Android, this fork is licensed under [GPLv2 (or later)](COPYING).
