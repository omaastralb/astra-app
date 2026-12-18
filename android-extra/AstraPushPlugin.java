package com.oma.astra;

import android.Manifest;
import android.content.Intent;
import android.os.Build;
import com.getcapacitor.JSObject;
import com.getcapacitor.PermissionState;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;
import com.getcapacitor.annotation.PermissionCallback;
import com.google.firebase.messaging.FirebaseMessaging;

/** Lets the Astra page ask for notification permission, get this phone's push address, and learn which notification was tapped. */
@CapacitorPlugin(name = "AstraPush", permissions = { @Permission(strings = { Manifest.permission.POST_NOTIFICATIONS }, alias = "notif") })
public class AstraPushPlugin extends Plugin {

    @PluginMethod
    public void register(PluginCall call) {
        if (Build.VERSION.SDK_INT >= 33 && getPermissionState("notif") != PermissionState.GRANTED) {
            if (Boolean.TRUE.equals(call.getBoolean("silent", false))) {
                call.resolve(new JSObject());
                return;
            }
            requestPermissionForAlias("notif", call, "notifPerm");
            return;
        }
        fetchToken(call);
    }

    @PermissionCallback
    private void notifPerm(PluginCall call) {
        if (getPermissionState("notif") == PermissionState.GRANTED) {
            fetchToken(call);
        } else {
            call.resolve(new JSObject());
        }
    }

    private void fetchToken(final PluginCall call) {
        try {
            FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
                JSObject o = new JSObject();
                if (task.isSuccessful() && task.getResult() != null) {
                    o.put("token", task.getResult());
                }
                call.resolve(o);
            });
        } catch (Exception e) {
            call.reject("Push is not set up in this app build");
        }
    }

    @PluginMethod
    public void getTap(PluginCall call) {
        JSObject o = null;
        try {
            o = readTap(getActivity().getIntent());
        } catch (Exception e) {
            o = null;
        }
        call.resolve(o == null ? new JSObject() : o);
    }

    @Override
    protected void handleOnNewIntent(Intent intent) {
        super.handleOnNewIntent(intent);
        JSObject o = readTap(intent);
        if (o != null) {
            notifyListeners("tap", o, true);
        }
    }

    private JSObject readTap(Intent i) {
        if (i == null) return null;
        String t = i.getStringExtra("astra_tap");
        if (t == null) return null;
        String ac = i.getStringExtra("astra_ac");
        i.removeExtra("astra_tap");
        i.removeExtra("astra_ac");
        try {
            JSObject o = new JSObject();
            o.put("tp", new JSObject(t));
            o.put("ac", ac == null ? "" : ac);
            return o;
        } catch (Exception e) {
            return null;
        }
    }
}
