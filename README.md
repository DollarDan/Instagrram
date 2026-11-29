# Instagrrm - Phase 4 (core + gallery + storage + compression + links)

Native Android (Kotlin + Jetpack Compose + Media3), for a Samsung S24 (Android 14).

## Install on your phone
1. On the phone: Settings > About phone > Software information > tap "Build number" 7 times. Then Settings > Developer options > turn on USB debugging.
2. Install Android Studio on your computer. Open this folder (Instagrrm) with File > Open. Let it sync (it downloads Gradle and libraries; needs internet).
3. Connect the phone with a USB cable and allow the debugging prompt on the phone.
4. Pick your phone in the device list at the top and press the green Run button. The app installs and opens.
5. When the app asks to show notifications, allow it.

To get a file you can copy to the phone: Build > Build Bundle(s) / APK(s) > Build APK(s), then copy app/build/outputs/apk/debug/app-debug.apk to the phone and open it.

## What is in Phase 1
- Home: title and icon, paste box (stub), Single video, folder list, Add new folder, Storage card (stub), Instagram accounts block (stub).
- Folder rows: tap the name to play, shuffle / scroll mode / sleep rings, remembered between launches. Scroll mode filled = Loop each, empty = Auto-scroll (default).
- Long-press a folder name: edit mode. Drag rows to re-order, drag a row onto the red bar to remove it from the list (files are not deleted), Done to leave.
- Player: swipe up/down, tap to pause/resume, folder name, "1 of 6", progress bar, Scroll ON/OFF (bottom right), back arrow, sleep timer, MP3 cover screen.
- Audio keeps playing with the screen off. Media notification; tapping it opens the playing video.
- Stubs show a short message and arrive in later phases: folder gallery (phase 2), Storage (phase 2), Recent links / downloads (phase 4).

## Known limits in this phase
- Only files directly inside a folder are played (not subfolders).
- The edit-mode list does not scroll; with many folders, remove or reorder a few at a time.
- Not compiled here: if Android Studio reports an error, paste it back and I will fix it.

## Added in Phase 2
- Folder icon on a folder row opens the gallery: 3 columns, video length on each tile, MP3 tiles with length.
- Tap a reel: it loops until you swipe up, then continues through the folder. The folder's sleep ring is respected.
- Long-press to select. "3 selected of 20", Select all, ticked and dimmed tiles. Share, Move and Delete in the bottom bar.
- Move opens the phone's file manager so you can pick any destination folder.
- Delete asks first. Files go to the Android recycle bin when possible; the dialog tells you if any cannot and will be deleted permanently.
- Storage card on Home shows used and free space and opens the Storage screen: folder sizes, five largest videos (Play, Move, Delete), Clear temp files, Free memory.
- Compress buttons are placeholders until Phase 3.

## Added in Phase 3
- Share photos or videos from the gallery to Instagrrm. Photos and videos shared together: it asks which kind first.
- Photos: 6 options (3000x4000 ... 600x800, free-form Crop), quality slider. 600x800 keeps no metadata; the others keep time + location. Crop shows each photo in turn.
- Videos: 5 options (original size smallest HEVC, UHD, QHD, FHD, HD), options that would enlarge are greyed out, estimated savings per option, frame rate Original / 30 / 24.
- Runs in the background with a progress notification ("Video 2 of 5, 40%"). Pauses between files if the battery is below 15% (not charging) or the phone is too hot. Skips files already compressed. If the result is not smaller than the original, it is skipped.
- Output goes to DCIM/MODIFIED, named ParentFolder_OriginalName. Compress a folder (Storage screen) saves into DCIM/MODIFIED/<Folder>_compressed. Storage > Largest videos > Compress works on one file.
- "Delete originals after saving": when finished, a notification appears; tap it and Android asks to move the originals to the recycle bin.
- Failed files are stored and will show in Recent links in phase 4.
- minSdk is now 29 (Android 10).

## Phase 4
- Recent links (link icon on Home): newest first, last 100. Downloaded (green), Downloading (yellow), Failed (red) with the full error. Buttons: Open, Copy, Delete, Retry on failed ones, Clear all. Only successful links drop off after 100. Compression failures from phase 3 are listed here too. Tapping the Instagram download notification opens this screen.
- Paste box on Home and links shared from Instagram / YouTube behave the same way.
- Instagram: starts silently, best quality, notification "Downloading..." then "Saved: <title>" or "Failed". Carousels download every item. A profile link downloads every video. First tries without login, then each saved account in turn (accounts are at the bottom of Home; they need the sessionid cookie, not the password).
- YouTube: a pop-up asks Video or Audio (MP3) and the resolution. Android requires a notification for background work, so a silent minimal one appears and disappears when it finishes.
- Everything saves to the Downloads folder. Downloads are not added to the app automatically.
- "Update downloader" (bottom of Home) updates the bundled yt-dlp. Do this whenever downloads start failing.
- Metadata fix: the app now asks for photo, video and location access so shared photos and videos keep their original location and time. Choose "Allow all" for photos and videos.

## Phase 4 fixes (4.1)
- Log in on the real Instagram / Google page (bottom of Home) instead of typing cookies. YouTube also has a Paste option for a cookies.txt export.
- The bundled downloader now updates itself about once a day, and YouTube links are retried with different client modes before giving up.
- Instagram links drop tracking parameters; a single photo post falls back to its preview image.
- Error messages explain what to do (log in, update, retry).
- The Android "16 KB compatibility" message comes from the downloader's own libraries and is harmless. Tap "Don't show again".

## Phase 4 v2 (4.2)
- Downloading now follows the logic of the older app that worked: same yt-dlp library version (0.17.2), same format choices, no pre-check of the link, Instagram's own media info when logged in, and image fallbacks for photo posts and carousels. Profile links save into Downloads/<profile>.
- YouTube now also shows "Downloading...", then "Saved: <title>" or "Failed: <reason>" notifications.
- The YouTube pop-up offers Video or Audio and Best / 2160p / 1440p / 1080p / 720p / 480p.

