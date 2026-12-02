FC MOBILE OVERLAY — PHONE BUILD NOTES
=====================================

What this is
------------
A small Android floating-window demo. It shows illustrative Coins, Gems,
and FC Points values. It does NOT connect to EA, read account balances,
modify game data, inject into FC Mobile, or generate currency.

Project language: Java
Package: com.cart3r.fcmobileoverlay
Minimum Android: API 23
Compile SDK: 35
Target SDK: 34

Files
-----
settings.gradle
build.gradle
gradle.properties
app/build.gradle
app/src/main/AndroidManifest.xml
app/src/main/java/com/cart3r/fcmobileoverlay/MainActivity.java
app/src/main/java/com/cart3r/fcmobileoverlay/OverlayService.java

Building on Android
-------------------
This is a standard Gradle Android project, not a Sketchware import project.
Use a phone-based Android IDE that supports importing/opening Gradle projects
and Android Gradle Plugin 8.6.1, such as a compatible AndroidIDE installation.
AIDE/Sketchware versions may not support this Gradle setup directly.

1. Extract this ZIP into a folder on your phone.
2. Open/import the extracted project folder in a compatible Android IDE.
3. Allow it to download Gradle and Android SDK components if requested.
4. Build the app's debug APK.
5. Install the APK.
6. Open the app and tap ACTIVATE FLOATING MENU.
7. Allow Display over other apps.
8. Return to the app and tap ACTIVATE FLOATING MENU again.
9. Stop the overlay from the app's STOP button.

Android notes
-------------
- The app requests notification permission on Android 13+.
- The overlay requires the user to grant "Display over other apps".
- Android may restrict special-use foreground services by device policy.
- If build tools report an SDK or plugin incompatibility, use an IDE with
  Gradle 8.7 and Android Gradle Plugin 8.6.1 support.
- This project intentionally has no Gradle wrapper JAR. The IDE should use
  its installed Gradle distribution or provide wrapper setup.

Troubleshooting
---------------
If "Unresolved reference" or missing Android classes appear, check that the
project was imported as a Gradle Android application, not as a plain Java file.
If the app opens but the overlay does not, check the Android overlay permission
and notification permission, then reopen the app and activate again.
