# Build Amaraty APK with GitHub Actions

This repository is configured to build a debug APK on GitHub. The workflow is:

`.github/workflows/android-apk.yml`

## Upload this project to GitHub

1. Create a new repository on GitHub, for example `Amaraty-Android`. A private repository is fine.
2. Extract `Amaraty-Android-GitHub-APK.zip` on your computer.
3. Open the extracted `Amaraty-Android` folder. Upload the **contents of this folder** to the repository root. The `.github` folder must be included.
4. Commit the files to GitHub. A push automatically starts the APK workflow.

You can upload through the GitHub website using **Add file → Upload files**, or use Git from your computer:

```bash
git init
git add .
git commit -m "Add Amaraty Android project and APK workflow"
git branch -M main
git remote add origin https://github.com/YOUR-USERNAME/Amaraty-Android.git
git push -u origin main
```

Replace `YOUR-USERNAME` with your GitHub username and use your actual repository URL.

## Download the APK

1. Open the GitHub repository.
2. Select the **Actions** tab.
3. Open the latest **Build Amaraty APK** run.
4. Wait until all build and test steps show a green check mark.
5. At the bottom of the run summary, under **Artifacts**, select `amaraty-debug-apk`.
6. Extract the downloaded ZIP. It contains `app-debug.apk`.
7. Transfer `app-debug.apk` to your Android phone and install it. Android may ask you to allow installation from that file/browser app.

Every push creates a fresh build artifact. Each uploaded artifact is retained for 14 days by this workflow.

## What the workflow does

- Uses JDK 17 and the project's Gradle Wrapper (Gradle 9.9.2).
- Installs the Android 17 SDK (API 37) and Android SDK Build Tools 36.0.0.
- Runs `:app:assembleDebug`, `:app:testDebugUnitTest`, `:app:lintDebug`, and `:core:domain:test`.
- Uploads the debug APK only if the build and verification steps succeed.

The official Gradle Wrapper is checked in, so the workflow runs `./gradlew` directly. If the build fails, the workflow uploads an `amaraty-build-reports` artifact with the test and lint reports.

## Important limits

- This produces a **debug APK**, not a signed release APK for Play Store publishing.
- This is milestone M1 (foundation), not the complete apartment/building/owners' union application. Core production workflows remain unimplemented; see `README.md` and `TEST_REPORT.md`.
- A successful GitHub workflow is the first actual Android build verification. Do not treat the APK as ready for real financial or building administration until the remaining features and device tests are complete.

## Troubleshooting

- If the workflow fails at SDK installation, open the failed step and check whether Android API 37 / Build Tools 36.0.0 are available (the step retries on the preview channel).
- If Gradle fails, open the **Build APK and run verification** step and use the first `What went wrong` message as the diagnostic starting point.
- If no artifact appears, the build or tests did not complete successfully. Fix the failed step and push a new commit, or rerun the workflow from **Actions → Build Amaraty APK → Run workflow**.
