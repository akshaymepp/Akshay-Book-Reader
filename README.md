# Akshay-Book-Reader (Android MVP)

An Android PDF reader starter project with selectable PDF text and an English-to-Malayalam translation popup.

## Features in this starter
- Open a PDF using Android's document picker.
- Render PDF pages using Mozilla PDF.js inside Android WebView.
- Select text in the PDF text layer.
- Show a floating translation card near the selection.
- Translate English to Malayalam online using the MyMemory REST API.
- Basic page display and text zoom controls (zoom currently applies after reopening/reloading the PDF).

## Requirements
- Android Studio (current stable release)
- JDK 17
- Android SDK Platform 35
- Internet connection for Gradle dependencies, PDF.js CDN files, and translation requests

## Build the APK
1. Extract this project ZIP.
2. Open the `Akshay-Book-Reader` folder in Android Studio.
3. Allow Gradle sync to finish. Use JDK 17 if Android Studio asks.
4. Connect an Android phone with USB debugging enabled, or start an emulator.
5. Press **Run** to install and test.
6. To create an APK, choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
7. Android Studio will show a notification with **Locate**. The debug APK is normally at `app/build/outputs/apk/debug/app-debug.apk`.

## Translation service
This MVP calls MyMemory's public endpoint (`https://api.mymemory.translated.net/get`) with `langpair=en|ml`. It is an online third-party service, not Google Translate. Its free anonymous quota is limited (documented as 5,000 characters/day); usage limits and service availability can change. Selected text is sent to the service for translation. Avoid sending confidential book content.

To switch to Google Cloud Translation later, replace the HTTP request in `MainActivity.kt` with a call to your own secure backend. Do not embed a permanent Google Cloud API key in an APK because APK contents can be inspected.

## Important limitations of this first build
- Text selection works for text-based PDFs. Scanned/image-only PDFs need OCR, not included yet.
- PDF.js is loaded from a CDN, so the reader needs internet access to load the PDF engine. Bundle a pinned PDF.js distribution locally for a fully self-contained reader.
- Large PDFs are limited to 20 MB in this MVP because the selected document is transferred to WebView as Base64.
- Password-protected PDFs, bookmarks, reading-position persistence, in-document search, OCR, and advanced Drive-style navigation are not implemented yet.
- This is a starter source project; it has not been compiled or device-tested in this environment. Build and test it in Android Studio before installing it on a primary device.

## Project structure
```
Akshay-Book-Reader/
  app/
    build.gradle.kts
    src/main/AndroidManifest.xml
    src/main/java/com/akshay/bookreader/MainActivity.kt
    src/main/assets/reader.html
  build.gradle.kts
  settings.gradle.kts
  gradle.properties
```
