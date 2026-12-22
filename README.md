# ClipX

Clipboard cleaner.

> [!WARNING]
> It may not work on some Samsung devices because Samsung's clipboard API can ignore clear calls. ClipX includes an empty-text overwrite fallback.

<img 
     src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" 
     width="30%" 
     height="30%">

Tiny, privacy-first app to clean the clipboard.

* Tap the **app icon** to clear the clipboard immediately.
* Add the **Quick Settings tile** (`Clean clipboard`) to clear the clipboard from anywhere—even on the lock screen.
* Long-tap the app icon and open **Settings** to configure auto-clean on screen off (with an optional delay), haptic feedback, and one-tap Quick Settings tile setup (Android 13+).

## Permissions

* `NOTIFICATION_LISTENER` (optional) — used solely to receive screen-off events for auto-clean. All notification types (`alerting|conversations|ongoing|silent`) are filtered out.
* `VIBRATE` — used for optional subtle haptic feedback on manual clear.
* **No `INTERNET` permission.** ClipX operates completely offline and has cloud backups disabled.

## Related

* [ClipboardCleaner](https://github.com/DeweyReed/ClipboardCleaner)
* [ClipeusX](https://github.com/x13a/ClipeusX)
* [MemoryGuardian](https://github.com/hashemi-hossein/memory-guardian)
* [ClearClipboard](https://github.com/amnesica/ClearClipboard)

## License

[![GNU GPLv3 Image](https://www.gnu.org/graphics/gplv3-127x51.png)](https://www.gnu.org/licenses/gpl-3.0.en.html)
