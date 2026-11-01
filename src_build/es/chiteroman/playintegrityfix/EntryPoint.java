package es.chiteroman.playintegrityfix;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import android.os.Parcel;
import android.util.Base64;
import android.util.JsonReader;
import android.util.Log;
import java.io.IOException;
import java.io.StringReader;
import java.lang.reflect.Field;
import java.security.KeyStore;
import java.security.KeyStoreSpi;
import java.security.Security;
import java.util.HashMap;
import java.util.Map;
import org.lsposed.hiddenapibypass.LSPass;

public final class EntryPoint {
    private static final String TAG = "TFIX/Java:APP";
    public static int verboseLogs = 0;
    public static int spoofBuild = 1;
    public static final Map<String, String> map = new HashMap<>();

    public static void log(String msg) {
        Log.d(TAG, msg);
    }

    public static void receiveJson(String json) {
        try {
            JsonReader reader = new JsonReader(new StringReader(json));
            reader.beginObject();
            while (reader.hasNext()) {
                String name = reader.nextName();
                String val = reader.nextString();
                map.put(name, val);
            }
            reader.endObject();
            reader.close();
            log("Loaded " + map.size() + " properties to spoof");
        } catch (Throwable t) {
            Log.e(TAG, "Error parsing JSON from Zygisk: " + t);
        }
    }

    public static void spoofFields() {
        for (Map.Entry<String, String> entry : map.entrySet()) {
            String str = entry.getKey();
            String val = entry.getValue();
            try {
                Field f = null;
                try {
                    f = Build.class.getDeclaredField(str);
                } catch (NoSuchFieldException ignored) {
                    try {
                        f = Build.VERSION.class.getDeclaredField(str);
                    } catch (NoSuchFieldException ignored2) {}
                }
                if (f == null) {
                    if (verboseLogs > 1) log("Field '" + str + "' not found in Build or Build.VERSION");
                    continue;
                }
                f.setAccessible(true);
                Class<?> type = f.getType();
                if (val.isEmpty()) {
                    if (type == String.class) f.set(null, "");
                    else if (type == Integer.TYPE) f.set(null, 0);
                    else if (type == Long.TYPE) f.set(null, 0L);
                    else if (type == Boolean.TYPE) f.set(null, Boolean.FALSE);
                    log("[" + str + "]: Cleared");
                } else {
                    if (type == String.class) f.set(null, val);
                    else if (type == Integer.TYPE) f.set(null, Integer.parseInt(val));
                    else if (type == Long.TYPE) f.set(null, Long.parseLong(val));
                    else if (type == Boolean.TYPE) f.set(null, Boolean.parseBoolean(val));
                    log("[" + str + "]: Set to '" + val + "'");
                }
            } catch (Throwable t) {
                Log.e(TAG, "Error modifying field '" + str + "': " + t);
            }
        }
    }

    public static void init(int spoofProvider, int spoofBuildArg, int verboseLogsArg, int spoofSignature) {
        verboseLogs = verboseLogsArg;
        spoofBuild = spoofBuildArg;
        log("EntryPoint.init: spoofProvider=" + spoofProvider + ", spoofBuild=" + spoofBuild + ", verboseLogs=" + verboseLogs + ", spoofSignature=" + spoofSignature);

        // 1. Unconditionally bypass Hidden API restrictions on Android 9+ / 17
        if (Build.VERSION.SDK_INT >= 28) {
            try {
                LSPass.setHiddenApiExemptions("");
                log("Hidden API exemptions granted successfully via LSPass");
            } catch (Throwable t) {
                Log.e(TAG, "Failed to exempt Hidden APIs: " + t);
            }
        }

        // 2. Spoof Build fields
        if (spoofBuild > 0) {
            spoofFields();
        }

        // 3. Spoof Provider if requested
        if (spoofProvider > 0) {
            try {
                KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
                Field field = keyStore.getClass().getDeclaredField("keyStoreSpi");
                field.setAccessible(true);
                CustomKeyStoreSpi.keyStoreSpi = (KeyStoreSpi) field.get(keyStore);
                field.setAccessible(false);
                CustomProvider customProvider = new CustomProvider(Security.getProvider("AndroidKeyStore"));
                Security.removeProvider("AndroidKeyStore");
                Security.insertProviderAt(customProvider, 1);
                log("Spoofed KeyStore provider");
            } catch (Throwable t) {
                Log.e(TAG, "Failed to spoof KeyStore provider: " + t);
            }
        }

        // 4. Spoof Signature if requested
        if (spoofSignature > 0) {
            try {
                CustomPackageInfoCreator creator = new CustomPackageInfoCreator(
                    PackageInfo.CREATOR,
                    new Signature(Base64.decode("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\nF7Xt\n", 0))
                );
                Field field = PackageInfo.class.getDeclaredField("CREATOR");
                field.setAccessible(true);
                field.set(null, creator);
                log("Spoofed PackageInfo creator");
            } catch (Throwable t) {
                Log.e(TAG, "Failed to spoof PackageInfo creator: " + t);
            }
        }
    }
}
