package com.oma.astra;

import android.Manifest;
import android.os.Build;
import android.telephony.SmsManager;
import com.getcapacitor.JSObject;
import com.getcapacitor.PermissionState;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;
import com.getcapacitor.annotation.PermissionCallback;
import java.util.ArrayList;

/** Sends a text message through the phone's SIM card (uses the SIM's own rates). */
@CapacitorPlugin(name = "AstraSms", permissions = { @Permission(strings = { Manifest.permission.SEND_SMS }, alias = "sms") })
public class AstraSmsPlugin extends Plugin {

    @PluginMethod
    public void send(PluginCall call) {
        if (getPermissionState("sms") != PermissionState.GRANTED) {
            requestPermissionForAlias("sms", call, "smsPerm");
            return;
        }
        doSend(call);
    }

    @PermissionCallback
    private void smsPerm(PluginCall call) {
        if (getPermissionState("sms") == PermissionState.GRANTED) {
            doSend(call);
        } else {
            call.reject("Permission to send text messages was not given");
        }
    }

    private void doSend(PluginCall call) {
        String to = call.getString("to");
        String text = call.getString("text");
        if (to == null || text == null || to.isEmpty()) {
            call.reject("Missing number or text");
            return;
        }
        try {
            SmsManager sm = Build.VERSION.SDK_INT >= 31 ? getContext().getSystemService(SmsManager.class) : SmsManager.getDefault();
            ArrayList<String> parts = sm.divideMessage(text);
            sm.sendMultipartTextMessage(to, null, parts, null, null);
            JSObject r = new JSObject();
            r.put("sent", true);
            call.resolve(r);
        } catch (Exception e) {
            call.reject(e.getMessage());
        }
    }
}
