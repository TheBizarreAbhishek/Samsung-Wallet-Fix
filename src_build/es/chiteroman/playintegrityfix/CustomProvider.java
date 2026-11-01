package es.chiteroman.playintegrityfix;

import java.security.Provider;

/* JADX INFO: compiled from: r8-map-id-7b270b3a9e3aa40f59d4b7c497d326450a9e617e8071a5f957ed72809faa9464 */
/* JADX INFO: loaded from: /tmp/pif_classes.dex */
public final class CustomProvider extends Provider {
    public CustomProvider(Provider provider) {
        super(provider.getName(), provider.getVersion(), provider.getInfo());
        putAll(provider);
        put("KeyStore.AndroidKeyStore", CustomKeyStoreSpi.class.getName());
    }

    @Override // java.security.Provider
    public final synchronized Provider.Service getService(String str, String str2) {
        EntryPoint.spoofFields();
        return super.getService(str, str2);
    }
}
