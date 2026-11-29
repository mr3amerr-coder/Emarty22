# Test and build report

**Updated:** 29 November 2026  
**Status:** Domain layer verified locally (18 JUnit tests pass). The Android build, Room tests and APK are **not** verified; the first GitHub Actions run is the real gate.

## Environment used for this revision

| Tool | Observed result |
|---|---|
| Java | OpenJDK 21 |
| Kotlin | Compiler bundled in Gradle 8.14.3's `lib` folder (Kotlin 2.0.21), invoked directly |
| Android SDK | Not available |
| Network | Maven Central, Google Maven, Gradle services and the Android SDK host were unreachable |

## Executed successfully

`core/domain` main and test sources were compiled and the JUnit suite run directly:

```text
JUnit version 4.13.2
OK (18 tests)
```

This covers the money parser/formatter, the allocator, digit normalisation, form validation (`RecordValidator`) and `AreaFormatter`. It runs against Kotlin 2.0.21, not the project's configured 2.4.21.

The official Gradle Wrapper files were generated with a local Gradle (`gradle wrapper --gradle-version 9.9.2`) and checked in.

## Not executed / not verified

All Android-side code written or changed in this revision was reviewed by reading only; it has **never been compiled**: `MainActivity`, `SettingsViewModel`, every Compose screen and dialog, `RecordsDao`, `PropertyRepository`, the DataStore changes and all resources. Also unexecuted:

- Gradle dependency resolution, `assembleDebug`, `testDebugUnitTest`, `lintDebug`.
- Room instrumentation tests, including the new `createUnitWritesRecordAndAuditAndRejectsDuplicateNumber`.
- Detekt and Spotless.
- Dependency and plugin versions in `gradle/libs.versions.toml` (e.g. AGP 9.5.3, Kotlin 2.4.21, Room 2.8.5) were carried over from the original archive; only AGP 9.5.x, `actions/checkout@v7` and `actions/setup-java@v6` were confirmed to exist via web search.
- Device checks: app lock (including Android 8-10 and removed-credential cases), edge-to-edge insets, RTL/LTR, dark theme, accessibility.

Expect that the first CI run may surface compile errors in the new code; the workflow uploads `amaraty-build-reports` on failure.

## Current result

- Domain compile and tests: **passed locally**.
- Android build, Android tests, APK: **not verified**.

Do not treat this as production-ready or use it as the sole record of a building's finances.
