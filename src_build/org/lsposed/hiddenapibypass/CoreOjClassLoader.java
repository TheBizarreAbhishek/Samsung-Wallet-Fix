package org.lsposed.hiddenapibypass;

import dalvik.system.PathClassLoader;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Executable;
import java.lang.reflect.Field;

/* JADX INFO: compiled from: r8-map-id-7b270b3a9e3aa40f59d4b7c497d326450a9e617e8071a5f957ed72809faa9464 */
/* JADX INFO: loaded from: /tmp/pif_classes.dex */
final class CoreOjClassLoader extends PathClassLoader {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private final boolean useHelperStubs;

    public CoreOjClassLoader() {
        this(getCoreOjPath(), null, true);
    }

    public static String getBootClassPath() {
        return System.getProperty("java.boot.class.path", "");
    }

    private static String getCoreOjPath() {
        return getBootClassPath().split(":", 2)[0];
    }

    @Override // java.lang.ClassLoader
    public Class loadClass(String str) throws ClassNotFoundException {
        if (Object.class.getName().equals(str)) {
            return Object.class;
        }
        try {
            return findClass(str);
        } catch (ClassNotFoundException unused) {
            if (!this.useHelperStubs) {
                return super.loadClass(str);
            }
            if (Executable.class.getName().equals(str)) {
                return Helper.Executable.class;
            }
            if (MethodHandle.class.getName().equals(str)) {
                return Helper.MethodHandle.class;
            }
            if (Class.class.getName().equals(str)) {
                return Helper.Class.class;
            }
            return Field.class.getName().equals(str) ? Helper.Field.class : super.loadClass(str);
        }
    }

    public CoreOjClassLoader(String str) {
        this(str, null, true);
    }

    public CoreOjClassLoader(String str, ClassLoader classLoader) {
        this(str, classLoader, false);
    }

    private CoreOjClassLoader(String str, ClassLoader classLoader, boolean z) {
        super(str, classLoader);
        this.useHelperStubs = z;
    }
}
