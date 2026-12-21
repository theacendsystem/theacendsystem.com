# Ascend

## Download the Android app

Push a version tag such as `v1.0.0` to build the APK and publish it as a GitHub
Release asset. [Download the latest APK](https://github.com/theacendsystem/theacendsystem.com/releases/latest/download/app-debug.apk).

Every push to `main` also builds an APK. Download it from the **ascend-apk**
artifact in the completed run on the [Actions page](https://github.com/theacendsystem/theacendsystem.com/actions/workflows/build.yml).

The downloadable APK is debug-signed for direct installation and testing. A
production release should be signed with a private release keystore.
