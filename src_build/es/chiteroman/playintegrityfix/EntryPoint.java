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
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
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
    private static volatile boolean initialized = false;
    private static Object unsafeInstance = null;
    private static boolean unsafeSearched = false;
    private static Method unsafeObjectFieldOffset = null;
    private static Method unsafeGetObject = null;
    private static Method unsafePutObject = null;
    private static Method unsafeGetInt = null;
    private static Method unsafePutInt = null;
    private static Method unsafeGetLong = null;
    private static Method unsafePutLong = null;
    private static Method unsafeGetBoolean = null;
    private static Method unsafePutBoolean = null;
    private static Field fieldOffsetField = null;
    private static Field fieldAccessFlagsField = null;

    public static void log(String msg) {
        Log.d(TAG, msg);
    }

    private static synchronized void ensureUnsafe() {
        if (unsafeSearched) return;
        unsafeSearched = true;
        try {
            Class<?> unsafeCls = Class.forName("sun.misc.Unsafe");
            Field f = unsafeCls.getDeclaredField("theUnsafe");
            f.setAccessible(true);
            unsafeInstance = f.get(null);
            unsafeObjectFieldOffset = unsafeCls.getMethod("objectFieldOffset", Field.class);
            unsafeGetObject = unsafeCls.getMethod("getObject", Object.class, long.class);
            unsafePutObject = unsafeCls.getMethod("putObject", Object.class, long.class, Object.class);
            unsafeGetInt = unsafeCls.getMethod("getInt", Object.class, long.class);
            unsafePutInt = unsafeCls.getMethod("putInt", Object.class, long.class, int.class);
            unsafeGetLong = unsafeCls.getMethod("getLong", Object.class, long.class);
            unsafePutLong = unsafeCls.getMethod("putLong", Object.class, long.class, long.class);
            unsafeGetBoolean = unsafeCls.getMethod("getBoolean", Object.class, long.class);
            unsafePutBoolean = unsafeCls.getMethod("putBoolean", Object.class, long.class, boolean.class);
        } catch (Throwable t) {
            Log.w(TAG, "Unsafe unavailable: " + t);
        }
        try {
            fieldOffsetField = Field.class.getDeclaredField("offset");
            fieldOffsetField.setAccessible(true);
        } catch (Throwable ignored) {}
        try {
            fieldAccessFlagsField = Field.class.getDeclaredField("accessFlags");
            fieldAccessFlagsField.setAccessible(true);
        } catch (Throwable ignored) {}
    }

    private static boolean setStaticField(Field f, Object value, String label) {
        Class<?> type = f.getType();
        try {
            f.setAccessible(true);
            f.set(null, value);
            return true;
        } catch (IllegalAccessException blocked) {
            // Expected on Android 16/17 ART for public static final fields
        } catch (Throwable t) {
            Log.e(TAG, "Error setting field '" + label + "' via reflection: " + t);
            return false;
        }

        ensureUnsafe();
        if (unsafeInstance == null) {
            Log.e(TAG, "Cannot bypass final restriction for '" + label + "': Unsafe unavailable");
            return false;
        }

        Class<?> owner = f.getDeclaringClass();

        // Method 1: Write directly into Class<?> static storage slot via Unsafe after verifying current value
        try {
            long offset = -1L;
            if (fieldOffsetField != null) {
                offset = ((Number) fieldOffsetField.get(f)).longValue() & 0xFFFFFFFFL;
            }
            if (offset <= 0L && unsafeObjectFieldOffset != null) {
                offset = ((Long) unsafeObjectFieldOffset.invoke(unsafeInstance, f)).longValue();
            }
            if (offset > 0L) {
                Object current = f.get(null);
                if (type == String.class || !type.isPrimitive()) {
                    Object slotVal = unsafeGetObject.invoke(unsafeInstance, owner, offset);
                    if (slotVal == current) {
                        unsafePutObject.invoke(unsafeInstance, owner, offset, value);
                        Object after = f.get(null);
                        if (after == value || (value != null && value.equals(after))) {
                            return true;
                        }
                    }
                } else if (type == Integer.TYPE) {
                    int slotVal = ((Integer) unsafeGetInt.invoke(unsafeInstance, owner, offset)).intValue();
                    if (slotVal == ((Integer) current).intValue()) {
                        unsafePutInt.invoke(unsafeInstance, owner, offset, value);
                        return ((Integer) f.get(null)).intValue() == ((Integer) value).intValue();
                    }
                } else if (type == Long.TYPE) {
                    long slotVal = ((Long) unsafeGetLong.invoke(unsafeInstance, owner, offset)).longValue();
                    if (slotVal == ((Long) current).longValue()) {
                        unsafePutLong.invoke(unsafeInstance, owner, offset, value);
                        return ((Long) f.get(null)).longValue() == ((Long) value).longValue();
                    }
                } else if (type == Boolean.TYPE) {
                    boolean slotVal = ((Boolean) unsafeGetBoolean.invoke(unsafeInstance, owner, offset)).booleanValue();
                    if (slotVal == ((Boolean) current).booleanValue()) {
                        unsafePutBoolean.invoke(unsafeInstance, owner, offset, value);
                        return ((Boolean) f.get(null)).booleanValue() == ((Boolean) value).booleanValue();
                    }
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "Unsafe static write failed for '" + label + "': " + t);
        }

        // Method 2: Clear Field.accessFlags via Unsafe and retry reflection
        try {
            if (fieldAccessFlagsField != null && unsafeObjectFieldOffset != null) {
                long flagsOff = ((Long) unsafeObjectFieldOffset.invoke(unsafeInstance, fieldAccessFlagsField)).longValue();
                int jflags = ((Integer) unsafeGetInt.invoke(unsafeInstance, f, flagsOff)).intValue();
                unsafePutInt.invoke(unsafeInstance, f, flagsOff, jflags & ~Modifier.FINAL);
                f.setAccessible(true);
                f.set(null, value);
                return true;
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed all static final bypass methods for '" + label + "': " + t);
        }
        return false;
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
                Class<?> type = f.getType();
                Object targetVal = null;
                String displayVal = val;
                if (val.isEmpty()) {
                    if (type == String.class) targetVal = "";
                    else if (type == Integer.TYPE) targetVal = Integer.valueOf(0);
                    else if (type == Long.TYPE) targetVal = Long.valueOf(0L);
                    else if (type == Boolean.TYPE) targetVal = Boolean.FALSE;
                    else continue;
                    displayVal = "<cleared>";
                } else {
                    if (type == String.class) targetVal = val;
                    else if (type == Integer.TYPE) targetVal = Integer.valueOf(Integer.parseInt(val));
                    else if (type == Long.TYPE) targetVal = Long.valueOf(Long.parseLong(val));
                    else if (type == Boolean.TYPE) targetVal = Boolean.valueOf(Boolean.parseBoolean(val));
                    else continue;
                }
                if (setStaticField(f, targetVal, str)) {
                    log("[" + str + "]: Set to '" + displayVal + "'");
                }
            } catch (Throwable t) {
                Log.e(TAG, "Error modifying field '" + str + "': " + t);
            }
        }
    }

    public static void init(int spoofProvider, int spoofBuildArg, int verboseLogsArg, int spoofSignature) {
        if (initialized) {
            if (verboseLogsArg > 1) log("EntryPoint.init already executed, skipping duplicate call");
            return;
        }
        initialized = true;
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
                if (setStaticField(field, creator, "PackageInfo.CREATOR")) {
                    log("Spoofed PackageInfo creator");
                }
            } catch (Throwable t) {
                Log.e(TAG, "Failed to spoof PackageInfo creator: " + t);
            }
        }
    }
}
