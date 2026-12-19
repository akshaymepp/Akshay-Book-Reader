# Akshay Book Reader

Android PDF reader starter project with selectable PDF text and English-to-Malayalam translation popup.

## Build locally

- Android Studio with JDK 17
- Open this folder as an existing Gradle project.
- Allow Gradle sync, then run the `app` configuration on an Android device/emulator.

## GitHub Actions APK build

1. Push the project files to your GitHub repository.
2. If you want the workflow to extract a ZIP and push the extracted source (including workflow changes), create a fine-grained personal access token for this repository with **Contents: Read and write** and **Workflows: Read and write**.
3. Add it under repository Settings → Secrets and variables → Actions as `WORKFLOW_TOKEN`.
4. Upload exactly one project ZIP to the repository root and push it, or run **Extract source and build APK** manually. The workflow extracts the project, copies its contents to the repository root, deletes the ZIP, commits the changes, and builds the debug APK. If no ZIP exists, it builds the source already in the repository. More than one root ZIP causes a clear failure.
5. Download `Akshay-Book-Reader-APK` from the workflow run's Artifacts section.

## Notes

- Requires internet for PDF.js CDN and MyMemory translation.
- Scanned PDFs (image-only pages) do not have selectable text; OCR is not included.
- MyMemory is a public translation service and can have rate limits or translation inaccuracies.
- Kotlin and Compose Compiler Gradle plugin versions are both `2.0.21`.
- Java and Kotlin JVM targets are both 17.
