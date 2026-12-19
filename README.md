# Akshay Book Reader

Starter Android app for reading PDFs and translating selected English text into Malayalam.

## GitHub Actions workflow
Upload this ZIP to the root of your GitHub repository as `project.zip`, then open Actions and run **Extract source and build APK**. The workflow extracts the project, copies its contents to the repository root, deletes `project.zip`, commits the changes, and builds a debug APK. If the ZIP is absent, it builds the source already in the repository.

Download the APK from the workflow run's Artifacts section.

## Notes
- Requires internet for PDF.js CDN and MyMemory translation.
- Scanned PDFs (image-only pages) do not have selectable text; OCR is not included.
- MyMemory is a public translation service and can have rate limits or translation inaccuracies.
- The project targets Java 17 and Kotlin JVM target 17 to avoid JVM target mismatch.
