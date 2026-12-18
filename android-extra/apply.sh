#!/bin/bash
# Adds Astra's own pieces (text-by-SIM plugin, permissions, icon) to the generated Android project.
set -e
DIR=android/app/src/main/java/com/oma/astra
mkdir -p "$DIR"
cp android-extra/AstraSmsPlugin.java "$DIR/"
# phone notifications (Android): only when google-services.json from Firebase is in the repository root
PUSH=0
if [ -f google-services.json ]; then
  PUSH=1
  cp google-services.json android/app/google-services.json
  cp android-extra/AstraPushPlugin.java android-extra/AstraFcmService.java "$DIR/"
  mkdir -p android/app/src/main/res/drawable
  cp android-extra/ic_stat_astra.xml android/app/src/main/res/drawable/ic_stat_astra.xml
  sed -i '0,/^dependencies {/s//dependencies {\n    implementation "com.google.firebase:firebase-messaging:23.4.1"/' android/app/build.gradle
  echo "Push notifications: ON"
else
  echo "Push notifications: OFF (no google-services.json in the repository)"
fi
EXTRA=""
if [ "$PUSH" = "1" ]; then EXTRA="        registerPlugin(AstraPushPlugin.class);"; fi
cat > "$DIR/MainActivity.java" <<J
package com.oma.astra;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(AstraSmsPlugin.class);
$EXTRA
        super.onCreate(savedInstanceState);
    }
}
J
M=android/app/src/main/AndroidManifest.xml
if ! grep -q SEND_SMS "$M"; then
  sed -i 's#<application#<uses-permission android:name="android.permission.SEND_SMS" />\n    <uses-permission android:name="android.permission.CAMERA" />\n    <application#' "$M"
fi
if [ "$PUSH" = "1" ] && ! grep -q AstraFcmService "$M"; then
  sed -i 's#</application>#<service android:name=".AstraFcmService" android:exported="false"><intent-filter><action android:name="com.google.firebase.MESSAGING_EVENT" /></intent-filter></service>\n    </application>#' "$M"
  sed -i 's#<application#<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />\n    <application#' "$M"
fi
# icon
pip install pillow -q 2>/dev/null || true
python3 android-extra/icons.py || echo "icon step skipped"
# keep the same signature on every build so the app can be updated in place
mkdir -p ~/.android
cp android-extra/debug.keystore ~/.android/debug.keystore
