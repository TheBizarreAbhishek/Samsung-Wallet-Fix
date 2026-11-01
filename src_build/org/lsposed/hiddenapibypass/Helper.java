package org.lsposed.hiddenapibypass;

import java.lang.invoke.MethodType;
import java.util.HashSet;
import java.util.Set;

/* JADX INFO: compiled from: r8-map-id-7b270b3a9e3aa40f59d4b7c497d326450a9e617e8071a5f957ed72809faa9464 */
/* JADX INFO: loaded from: /tmp/pif_classes.dex */
public class Helper {
    private static long[] cachedOffsetData;
    static final Set signaturePrefixes = new HashSet();

    /* JADX INFO: compiled from: r8-map-id-7b270b3a9e3aa40f59d4b7c497d326450a9e617e8071a5f957ed72809faa9464 */
    public class AccessibleObject {
        private boolean override;
    }

    /* JADX INFO: compiled from: r8-map-id-7b270b3a9e3aa40f59d4b7c497d326450a9e617e8071a5f957ed72809faa9464 */
    public final class Class {
        private transient int accessFlags;
        private transient int classFlags;
        private transient ClassLoader classLoader;
        private transient int classSize;
        private transient int clinitThreadId;
        private transient java.lang.Class componentType;
        private transient short copiedMethodsOffset;
        private transient Object dexCache;
        private transient int dexClassDefIndex;
        private volatile transient int dexTypeIndex;
        private transient Object extData;
        private transient long iFields;
        private transient Object[] ifTable;
        private transient long methods;
        private transient String name;
        private transient int numReferenceInstanceFields;
        private transient int numReferenceStaticFields;
        private transient int objectSize;
        private transient int objectSizeAllocFastPath;
        private transient int primitiveType;
        private transient int referenceInstanceOffsets;
        private transient long sFields;
        private transient int status;
        private transient java.lang.Class superClass;
        private transient short virtualMethodsOffset;
        private transient Object vtable;
    }

    /* JADX INFO: compiled from: r8-map-id-7b270b3a9e3aa40f59d4b7c497d326450a9e617e8071a5f957ed72809faa9464 */
    public final class Executable extends AccessibleObject {
        private int accessFlags;
        private long artMethod;
        private Class declaringClass;
        private Class declaringClassOfOverriddenMethod;
        private Object[] parameters;
    }

    /* JADX INFO: compiled from: r8-map-id-7b270b3a9e3aa40f59d4b7c497d326450a9e617e8071a5f957ed72809faa9464 */
    public final class Field extends AccessibleObject {
        private int accessFlags;
        private int artFieldIndex;
        private Class declaringClass;
        private int offset;
        private Class type;
    }

    /* JADX INFO: compiled from: r8-map-id-7b270b3a9e3aa40f59d4b7c497d326450a9e617e8071a5f957ed72809faa9464 */
    public static class InvokeStub {
        private InvokeStub(Object... objArr) {
            throw new IllegalStateException("Failed to new a instance");
        }

        private static Object invoke(Object... objArr) {
            throw new IllegalStateException("Failed to invoke the method");
        }
    }

    /* JADX INFO: compiled from: r8-map-id-7b270b3a9e3aa40f59d4b7c497d326450a9e617e8071a5f957ed72809faa9464 */
    public class MethodHandle {
        private MethodHandle cachedSpreadInvoker;
        private MethodType nominalType;
        private final MethodType type = null;
        protected final int handleKind = 0;
        protected final long artFieldOrMethod = 0;
    }

    public static boolean checkArgsForInvokeMethod(java.lang.Class[] clsArr, Object[] objArr) {
        if (clsArr.length != objArr.length) {
            return false;
        }
        for (int i = 0; i < clsArr.length; i++) {
            if (clsArr[i].isPrimitive()) {
                java.lang.Class cls = clsArr[i];
                if (cls == Integer.TYPE && !(objArr[i] instanceof Integer)) {
                    return false;
                }
                if (cls == Byte.TYPE && !(objArr[i] instanceof Byte)) {
                    return false;
                }
                if (cls == Character.TYPE && !(objArr[i] instanceof Character)) {
                    return false;
                }
                if (cls == Boolean.TYPE && !(objArr[i] instanceof Boolean)) {
                    return false;
                }
                if (cls == Double.TYPE && !(objArr[i] instanceof Double)) {
                    return false;
                }
                if (cls == Float.TYPE && !(objArr[i] instanceof Float)) {
                    return false;
                }
                if (cls == Long.TYPE && !(objArr[i] instanceof Long)) {
                    return false;
                }
                if (cls == Short.TYPE && !(objArr[i] instanceof Short)) {
                    return false;
                }
            } else {
                Object obj = objArr[i];
                if (obj != null && !clsArr[i].isInstance(obj)) {
                    return false;
                }
            }
        }
        return true;
    }

    public static long[] getCachedOffsetData() {
        return cachedOffsetData;
    }

    public static void setCachedOffsetData(long[] jArr) {
        if (cachedOffsetData != null || jArr.length != 6) {
            throw new IllegalArgumentException();
        }
        cachedOffsetData = jArr;
    }

    /* JADX INFO: compiled from: r8-map-id-7b270b3a9e3aa40f59d4b7c497d326450a9e617e8071a5f957ed72809faa9464 */
    public static class NeverCall {
        private static int s;
        private static int t;
        private int i;
        private int j;

        private static void a() {
        }

        private static void b() {
        }
    }
}
