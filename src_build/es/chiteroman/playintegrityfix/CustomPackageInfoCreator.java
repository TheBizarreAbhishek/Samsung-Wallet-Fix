package es.chiteroman.playintegrityfix;

import android.content.pm.PackageInfo;
import android.content.pm.Signature;
import android.os.Build;
import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: compiled from: r8-map-id-7b270b3a9e3aa40f59d4b7c497d326450a9e617e8071a5f957ed72809faa9464 */
/* JADX INFO: loaded from: /tmp/pif_classes.dex */
public final class CustomPackageInfoCreator implements Parcelable.Creator {
    public final Parcelable.Creator originalCreator;
    public final Signature spoofedSignature;

    public CustomPackageInfoCreator(Parcelable.Creator creator, Signature signature) {
        this.originalCreator = creator;
        this.spoofedSignature = signature;
    }

    @Override // android.os.Parcelable.Creator
    public PackageInfo createFromParcel(Parcel parcel) {
        Signature[] apkContentsSigners;
        PackageInfo packageInfo = (PackageInfo) this.originalCreator.createFromParcel(parcel);
        if (packageInfo.packageName.equals("android")) {
            Signature[] signatureArr = packageInfo.signatures;
            Signature signature = this.spoofedSignature;
            if (signatureArr != null && signatureArr.length > 0) {
                signatureArr[0] = signature;
            }
            if (Build.VERSION.SDK_INT >= 28 && packageInfo.signingInfo != null && (apkContentsSigners = packageInfo.signingInfo.getApkContentsSigners()) != null && apkContentsSigners.length > 0) {
                apkContentsSigners[0] = signature;
            }
        }
        return packageInfo;
    }

    @Override // android.os.Parcelable.Creator
    public PackageInfo[] newArray(int i) {
        return (PackageInfo[]) this.originalCreator.newArray(i);
    }
}
