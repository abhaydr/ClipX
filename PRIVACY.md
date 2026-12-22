# Privacy Policy

The app ClipX (`app.abhaydr.clipx`) has nothing to store.

- **No network access:** ClipX does not request the `INTERNET` permission and sends no data anywhere.
- **No clipboard reading:** ClipX only clears the primary clipboard entry; it never reads, logs, or stores clipboard contents.
- **No cloud backup:** `android:allowBackup` is disabled.
- **Notification Listener usage:** The optional `BIND_NOTIFICATION_LISTENER_SERVICE` permission is used strictly to receive screen-off events for auto-clean. All notification types (`alerting|conversations|ongoing|silent`) are filtered out.
