# VLC for Android — Sound Compressor Fork

<p align="center">
  <a href="./README.md">🇬🇧 English version</a>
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

Форк [VLC for Android](https://code.videolan.org/videolan/vlc-android/) (оригінальний [VLC](https://videolan.org/vlc/)) з експериментальним **компресором звуку (Dynamic Range Compressor)**.

> Цей репозиторій містить лише додаткову функцію компресії звуку. Усю базову документацію, інформацію про збірку LibVLC, контриб'ютинг та підтримку дивіться в [оригінальному репозиторії VLC for Android](https://code.videolan.org/videolan/vlc-android/).

## Особливості форку

### 🔊 Експериментальний компресор звуку (Sound Compressor)

Простий компресор динамічного діапазону, який допомагає **приглушити занадто гучну музику/баси** та **підтягнути тихі діалоги**.

- **Керування одним повзунком:** перемикач увімкнення/вимкнення та один слайдер сили компресії (`0–100%`) без складних налаштувань.
- **Швидкий доступ під час відтворення:** відкривається через меню параметрів плеєра у вигляді зручного BottomSheet-діалогу (`AudioCompressorDialog`).
- **Аудіо-движок:** побудований на Android API `DynamicsProcessing` — використовує 3-смуговий MBC (multi-band compressor) та захисний лімітер (safety limiter).
- **Збереження стану:** увімкнення та сила компресії зберігаються у налаштуваннях і автоматично застосовуються повторно при зміні аудіосесії.
- **Локалізація:** додано український та англійський переклади інтерфейсу.

## Вимоги

- Для роботи компресора потрібен **Android 9.0 (API 28)** або новіший. На старіших версіях Android функція автоматично позначається як недоступна.

## Основні змінені файли

- `application/vlc-android/src/org/videolan/vlc/util/AudioCompressor.kt` — логіка компресора (`DynamicsProcessing`, 3-band MBC + лімітер).
- `application/vlc-android/src/org/videolan/vlc/gui/dialogs/AudioCompressorDialog.kt` — діалог керування компресором під час відтворення.
- `application/vlc-android/res/layout/dialog_audio_compressor.xml` — розмітка діалогу.
- `application/vlc-android/src/org/videolan/vlc/gui/helpers/PlayerOptionsDelegate.kt` — кнопка виклику в меню плеєра.
- `application/vlc-android/src/org/videolan/vlc/media/PlayerController.kt` та `PlaybackService.kt` — прив'язка до аудіосесії та життєвого циклу.
- `application/resources/src/main/java/org/videolan/resources/VLCOptions.kt` та `application/tools/src/main/java/org/videolan/tools/Settings.kt` — збереження налаштувань.
- `application/resources/src/main/res/values/strings.xml` та `values-uk/strings.xml` — рядки локалізації.

## Ліцензія

Як і оригінальний VLC for Android, цей форк поширюється за ліцензією [GPLv2 (або новішою)](COPYING).
