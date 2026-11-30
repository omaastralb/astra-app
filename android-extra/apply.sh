#!/bin/bash
# Adds Astra's own pieces (text-by-SIM plugin, permissions, icon) to the generated Android project.
set -e
DIR=android/app/src/main/java/com/oma/astra
mkdir -p "$DIR"
cp android-extra/AstraSmsPlugin.java "$DIR/"
cat > "$DIR/MainActivity.java" <<'J'
package com.oma.astra;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(AstraSmsPlugin.class);
        super.onCreate(savedInstanceState);
    }
}
J
M=android/app/src/main/AndroidManifest.xml
if ! grep -q SEND_SMS "$M"; then
  sed -i 's#<application#<uses-permission android:name="android.permission.SEND_SMS" />\n    <uses-permission android:name="android.permission.CAMERA" />\n    <application#' "$M"
fi
# icon
pip install pillow -q 2>/dev/null || true
python3 android-extra/icons.py || echo "icon step skipped"
# keep the same signature on every build so the app can be updated in place
mkdir -p ~/.android
cp android-extra/debug.keystore ~/.android/debug.keystore
