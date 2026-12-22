FocusFinder (Android)

A timetable, progress and flashcard app for Focus (focus.barton.ac.uk).

Build
  .\gradlew.bat :app:compileDebugKotlin --rerun-tasks --console=plain
  .\gradlew.bat assembleDebug

Making a signed release
  The app id is io.github.shorttuxgit.focusfinder. It is a different app from any
  earlier build under another id, so existing installs will not update to it.

  1. Create your signing key ONCE, on your own computer (never share it):

       keytool -genkeypair -v -keystore focusfinder-release.jks ^
         -alias focusfinder -keyalg RSA -keysize 4096 -validity 10000

     keytool ships with Android Studio, e.g.
       "C:\Program Files\Android\Android Studio\jbr\bin\keytool.exe"
     Choose strong passwords and keep a backup of the .jks file and both
     passwords somewhere safe and private. If you lose them you can never
     publish an update that installs over this version.

  2. Copy keystore.properties.example to keystore.properties and fill in the
     file name, alias and passwords. Both files are git-ignored.

  3. Raise versionCode (and versionName) in app/build.gradle.kts for every
     release. Android only installs an update with a higher versionCode.

  4. Build:
       .\gradlew.bat assembleRelease     ->  app\build\outputs\apk\release\app-release.apk
       .\gradlew.bat bundleRelease       ->  app\build\outputs\bundle\release\app-release.aab  (Google Play)

  5. Check the signature (apksigner is in Android\Sdk\build-tools\<version>):
       apksigner verify --verbose --print-certs app\build\outputs\apk\release\app-release.apk
     It should say "Verified using v2 scheme (APK Signature Scheme v2): true"
     and show your certificate, not "Android Debug".

  Because FocusFinder is GPL-3.0-or-later, publish the matching source code
  alongside any APK you distribute.

Licence
  Copyright (C) 2026 mipusinit
  Copyright (C) 2026 Shorttuxgit
  Modified by Shorttuxgit, 2026.

  FocusFinder is free software: you can redistribute it and/or modify it under
  the terms of the GNU General Public License as published by the Free Software
  Foundation, either version 3 of the License, or (at your option) any later
  version. It is distributed WITHOUT ANY WARRANTY. See the LICENSE file for the
  full text.

  Third-party libraries are listed, with their licences, on the Licences page
  inside the app (Settings > Licences). To refresh app/src/main/assets/licences.json
  after changing dependencies, run:  .\gradlew.bat reportLicences

Privacy and security notes
  - Your Focus password is never stored by the app. It is read from your Android
    password manager (Credential Manager) at sign-in and typed only into
    https://accounts.google.com.
  - The sign-in WebView only follows https links, and data is only accepted from
    pages on https://focus.barton.ac.uk.
  - WebView cookies and the widget cache are excluded from cloud backup.
