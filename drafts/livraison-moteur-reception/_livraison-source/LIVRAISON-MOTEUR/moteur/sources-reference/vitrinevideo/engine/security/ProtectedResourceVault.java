package com.vitrinevideo.engine.security;

import android.content.Context;
import android.os.Build;
import android.security.keystore.KeyGenParameterSpec;
import com.vitrinevideo.engine.security.ProtectedResourceVault;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;

/* compiled from: ProtectedResourceVault.kt */
@Metadata(d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010 \n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0006\u0018\u0000 \u001b2\u00020\u0001:\u0001\u001bB\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\f\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005¢\u0006\u0004\b\u0007\u0010\bJ\u0016\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\n2\u0006\u0010\f\u001a\u00020\rJ\u000e\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u000b\u001a\u00020\nJ\u000e\u0010\u0010\u001a\u00020\r2\u0006\u0010\u000b\u001a\u00020\nJ\u001c\u0010\u0011\u001a\u00020\u00032\f\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\n0\u00132\u0006\u0010\u0014\u001a\u00020\u0003J\u000e\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0014\u001a\u00020\u0003J\u0010\u0010\u0017\u001a\u00020\u00032\u0006\u0010\u0018\u001a\u00020\nH\u0002J\u0010\u0010\u0019\u001a\u00020\n2\u0006\u0010\u001a\u001a\u00020\nH\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001c"}, d2 = {"Lcom/vitrinevideo/engine/security/ProtectedResourceVault;", "", "vaultRootDir", "Ljava/io/File;", "keyProvider", "Lkotlin/Function0;", "Ljavax/crypto/SecretKey;", "<init>", "(Ljava/io/File;Lkotlin/jvm/functions/Function0;)V", "storeEncrypted", "", "relativePath", "plaintextBytes", "", "hasEncryptedAsset", "", "decryptBytes", "materializeToWorkdir", "relativePaths", "", "ephemeralWorkDir", "wipeWorkdir", "", "vaultFileFor", "safeRel", "sanitizeRelativePath", "rel", "Companion", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class ProtectedResourceVault {
    private static final String ANDROID_KEYSTORE = "AndroidKeyStore";

    /* renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String DEFAULT_ALIAS = "vitrine_resource_vault_aes256";
    private static final int GCM_TAG_BITS = 128;
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private final Function0<SecretKey> keyProvider;
    private final File vaultRootDir;

    /* JADX WARN: Multi-variable type inference failed */
    public ProtectedResourceVault(File vaultRootDir, Function0<? extends SecretKey> keyProvider) {
        Intrinsics.checkNotNullParameter(vaultRootDir, "vaultRootDir");
        Intrinsics.checkNotNullParameter(keyProvider, "keyProvider");
        this.vaultRootDir = vaultRootDir;
        this.keyProvider = keyProvider;
        vaultRootDir.mkdirs();
    }

    public final String storeEncrypted(String relativePath, byte[] plaintextBytes) throws BadPaddingException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, InvalidKeyException, IOException {
        Intrinsics.checkNotNullParameter(relativePath, "relativePath");
        Intrinsics.checkNotNullParameter(plaintextBytes, "plaintextBytes");
        File fileVaultFileFor = vaultFileFor(sanitizeRelativePath(relativePath));
        File parentFile = fileVaultFileFor.getParentFile();
        if (parentFile != null) {
            parentFile.mkdirs();
        }
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(1, this.keyProvider.invoke());
        byte[] iv = cipher.getIV();
        byte[] bArrDoFinal = cipher.doFinal(plaintextBytes);
        File file = new File(fileVaultFileFor.getParentFile(), fileVaultFileFor.getName() + ".tmp");
        FileOutputStream fileOutputStream = new FileOutputStream(file);
        try {
            FileOutputStream fileOutputStream2 = fileOutputStream;
            fileOutputStream2.write(iv.length & 255);
            fileOutputStream2.write(iv);
            fileOutputStream2.write(bArrDoFinal);
            Unit unit = Unit.INSTANCE;
            CloseableKt.closeFinally(fileOutputStream, null);
            if (!file.renameTo(fileVaultFileFor)) {
                FilesKt.copyTo$default(file, fileVaultFileFor, true, 0, 4, null);
                file.delete();
            }
            return INSTANCE.sha256Hex(plaintextBytes);
        } finally {
        }
    }

    public final boolean hasEncryptedAsset(String relativePath) {
        Intrinsics.checkNotNullParameter(relativePath, "relativePath");
        return vaultFileFor(sanitizeRelativePath(relativePath)).exists();
    }

    public final byte[] decryptBytes(String relativePath) throws BadPaddingException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, InvalidKeyException, InvalidAlgorithmParameterException {
        Intrinsics.checkNotNullParameter(relativePath, "relativePath");
        File fileVaultFileFor = vaultFileFor(sanitizeRelativePath(relativePath));
        if (!fileVaultFileFor.exists()) {
            throw new IllegalArgumentException(("Ressource chiffrée absente du coffre: " + relativePath).toString());
        }
        byte[] bytes = FilesKt.readBytes(fileVaultFileFor);
        if (bytes.length <= 16) {
            throw new IllegalArgumentException(("Enveloppe chiffrée corrompue: " + relativePath).toString());
        }
        int i = bytes[0] & 255;
        if (12 > i || i >= 17 || bytes.length <= i + 17) {
            throw new IllegalArgumentException(("IV invalide dans " + relativePath).toString());
        }
        int i2 = i + 1;
        byte[] bArrCopyOfRange = ArraysKt.copyOfRange(bytes, 1, i2);
        byte[] bArrCopyOfRange2 = ArraysKt.copyOfRange(bytes, i2, bytes.length);
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(2, this.keyProvider.invoke(), new GCMParameterSpec(128, bArrCopyOfRange));
        byte[] bArrDoFinal = cipher.doFinal(bArrCopyOfRange2);
        Intrinsics.checkNotNullExpressionValue(bArrDoFinal, "doFinal(...)");
        return bArrDoFinal;
    }

    public final File materializeToWorkdir(List<String> relativePaths, File ephemeralWorkDir) {
        Intrinsics.checkNotNullParameter(relativePaths, "relativePaths");
        Intrinsics.checkNotNullParameter(ephemeralWorkDir, "ephemeralWorkDir");
        ephemeralWorkDir.mkdirs();
        Iterator<String> it = relativePaths.iterator();
        while (it.hasNext()) {
            String strSanitizeRelativePath = sanitizeRelativePath(it.next());
            File file = new File(ephemeralWorkDir, strSanitizeRelativePath);
            File parentFile = file.getParentFile();
            if (parentFile != null) {
                parentFile.mkdirs();
            }
            FilesKt.writeBytes(file, decryptBytes(strSanitizeRelativePath));
        }
        return ephemeralWorkDir;
    }

    public final void wipeWorkdir(File ephemeralWorkDir) {
        Intrinsics.checkNotNullParameter(ephemeralWorkDir, "ephemeralWorkDir");
        if (ephemeralWorkDir.exists()) {
            FilesKt.deleteRecursively(ephemeralWorkDir);
        }
    }

    private final File vaultFileFor(String safeRel) {
        Companion companion = INSTANCE;
        byte[] bytes = safeRel.getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
        String strSha256Hex = companion.sha256Hex(bytes);
        return new File(this.vaultRootDir, strSha256Hex + ".vpack");
    }

    private final String sanitizeRelativePath(String rel) {
        String strTrimStart = StringsKt.trimStart(StringsKt.replace$default(rel, '\\', '/', false, 4, (Object) null), '/');
        String str = strTrimStart;
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "..", false, 2, (Object) null)) {
            throw new IllegalArgumentException(("Chemin invalide: " + rel).toString());
        }
        if (str.length() > 0) {
            return strTrimStart;
        }
        throw new IllegalArgumentException("Chemin vide".toString());
    }

    /* compiled from: ProtectedResourceVault.kt */
    @Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0012\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u0018\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\r2\b\b\u0002\u0010\u000e\u001a\u00020\u0005J\u0010\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u0005H\u0002J\u000e\u0010\u0012\u001a\u00020\u00052\u0006\u0010\u0013\u001a\u00020\u0014R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082T¢\u0006\u0002\n\u0000¨\u0006\u0015"}, d2 = {"Lcom/vitrinevideo/engine/security/ProtectedResourceVault$Companion;", "", "<init>", "()V", "ANDROID_KEYSTORE", "", "DEFAULT_ALIAS", "TRANSFORMATION", "GCM_TAG_BITS", "", "createForAndroid", "Lcom/vitrinevideo/engine/security/ProtectedResourceVault;", "context", "Landroid/content/Context;", "keyAlias", "getOrCreateAndroidKeystoreKey", "Ljavax/crypto/SecretKey;", "alias", "sha256Hex", "bytes", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public static /* synthetic */ ProtectedResourceVault createForAndroid$default(Companion companion, Context context, String str, int i, Object obj) {
            if ((i & 2) != 0) {
                str = ProtectedResourceVault.DEFAULT_ALIAS;
            }
            return companion.createForAndroid(context, str);
        }

        public final ProtectedResourceVault createForAndroid(Context context, final String keyAlias) {
            Intrinsics.checkNotNullParameter(context, "context");
            Intrinsics.checkNotNullParameter(keyAlias, "keyAlias");
            return new ProtectedResourceVault(new File(context.getNoBackupFilesDir(), "vitrine_vault"), new Function0() { // from class: com.vitrinevideo.engine.security.ProtectedResourceVault$Companion$$ExternalSyntheticLambda1
                @Override // kotlin.jvm.functions.Function0
                public final Object invoke() {
                    return ProtectedResourceVault.Companion.createForAndroid$lambda$0(keyAlias);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final SecretKey createForAndroid$lambda$0(String str) {
            return ProtectedResourceVault.INSTANCE.getOrCreateAndroidKeystoreKey(str);
        }

        private final SecretKey getOrCreateAndroidKeystoreKey(String alias) throws NoSuchAlgorithmException, UnrecoverableKeyException, IOException, KeyStoreException, CertificateException, NoSuchProviderException, InvalidAlgorithmParameterException {
            KeyStore keyStore = KeyStore.getInstance(ProtectedResourceVault.ANDROID_KEYSTORE);
            keyStore.load(null);
            Key key = keyStore.getKey(alias, null);
            SecretKey secretKey = key instanceof SecretKey ? (SecretKey) key : null;
            if (secretKey != null) {
                return secretKey;
            }
            KeyGenerator keyGenerator = KeyGenerator.getInstance("AES", ProtectedResourceVault.ANDROID_KEYSTORE);
            KeyGenParameterSpec.Builder keySize = new KeyGenParameterSpec.Builder(alias, 3).setBlockModes("GCM").setEncryptionPaddings("NoPadding").setKeySize(256);
            Intrinsics.checkNotNullExpressionValue(keySize, "setKeySize(...)");
            if (Build.VERSION.SDK_INT >= 28) {
                keySize.setUnlockedDeviceRequired(false);
            }
            keyGenerator.init(keySize.build());
            SecretKey secretKeyGenerateKey = keyGenerator.generateKey();
            Intrinsics.checkNotNullExpressionValue(secretKeyGenerateKey, "generateKey(...)");
            return secretKeyGenerateKey;
        }

        public final String sha256Hex(byte[] bytes) {
            Intrinsics.checkNotNullParameter(bytes, "bytes");
            byte[] bArrDigest = MessageDigest.getInstance("SHA-256").digest(bytes);
            Intrinsics.checkNotNullExpressionValue(bArrDigest, "digest(...)");
            return ArraysKt.joinToString$default(bArrDigest, (CharSequence) "", (CharSequence) null, (CharSequence) null, 0, (CharSequence) null, new Function1() { // from class: com.vitrinevideo.engine.security.ProtectedResourceVault$Companion$$ExternalSyntheticLambda2
                @Override // kotlin.jvm.functions.Function1
                public final Object invoke(Object obj) {
                    return ProtectedResourceVault.Companion.sha256Hex$lambda$3(((Byte) obj).byteValue());
                }
            }, 30, (Object) null);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final CharSequence sha256Hex$lambda$3(byte b) {
            String str = String.format("%02x", Arrays.copyOf(new Object[]{Byte.valueOf(b)}, 1));
            Intrinsics.checkNotNullExpressionValue(str, "format(...)");
            return str;
        }
    }
}
