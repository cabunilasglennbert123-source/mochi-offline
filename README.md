# Mochi (offline)

A private photo and notes app for two. **No server, no hosting, no internet.**
Everything is stored on the phone and locked with a 4-digit PIN.
Features: photos and videos (with year and month filters), albums, memories from past years, a song on the Home screen, love notes, backup and restore.

- `docs/` is the whole app (HTML, CSS and JavaScript in one page).
- `android/` wraps `docs/` into an APK. The GitHub workflow copies `docs/` into the APK while building.

## Get the APK
1. Open the **Actions** tab, choose **Build Mochi Offline APK**, then **Run workflow**.
2. When it turns green, open **Releases** and download `app-debug.apk`.

## Good to know
- The PIN locks the app screen. It does not encrypt the files on the phone.
- Photos live only on the phone. Use **Settings > Save backup** often, and **Restore backup** on a new phone (or on your partner's phone to share).
- Clearing the app data or uninstalling the app erases the photos, so save a backup first.
- iPhone and iPad cannot install an APK. To use it there, turn on GitHub Pages (Settings > Pages > main > /docs), open that page in Safari and choose Add to Home Screen.


## Phone gallery picker update
The Android WebView now opens Android's content chooser for photo/video selection
instead of forcing the Storage Access Framework document picker. It requests
multiple selection when the page input supports it. Android will show compatible
Gallery/Files apps available on the phone; the exact picker appearance depends on
the Android version and installed apps.
