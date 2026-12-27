package com.vitrinevideo.app.flow;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import androidx.media3.common.MimeTypes;
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage;
import com.vitrinevideo.engine.pkg.TemplatePackageLoader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import kotlin.Metadata;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.MapsKt;
import kotlin.io.ByteStreamsKt;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Regex;
import kotlin.text.StringsKt;

/* compiled from: TemplatePackageRepository.kt */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\bÆ\u0002\u0018\u00002\u00020\u0001:\u0001\u0017B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u0017\u0010\b\u001a\u0004\u0018\u00010\u00062\u0006\u0010\t\u001a\u00020\u0006H\u0000¢\u0006\u0002\b\nJ\u0016\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\t\u001a\u00020\u0006J(\u0010\u000f\u001a\u00020\u00102\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\t\u001a\u00020\u00062\u0006\u0010\u0011\u001a\u00020\u00062\u0006\u0010\u0012\u001a\u00020\u0013H\u0002J&\u0010\u0014\u001a\u00020\u00062\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u0015\u001a\u00020\u00132\u0006\u0010\u0016\u001a\u00020\u00062\u0006\u0010\t\u001a\u00020\u0006R\u001a\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00070\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lcom/vitrinevideo/app/flow/TemplatePackageRepository;", "", "<init>", "()V", "supported", "", "", "Lcom/vitrinevideo/app/flow/TemplatePackageRepository$Asset;", "packageAssetPath", "templateId", "packageAssetPath$vitrine_video_app_release", "ensureLoaded", "Lcom/vitrinevideo/engine/pkg/LoadedTemplatePackage;", "context", "Landroid/content/Context;", "ensureMusicLibrary", "", "version", "storageRoot", "Ljava/io/File;", "publishFinalVideo", "renderedMp4", "sessionId", "Asset", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class TemplatePackageRepository {
    public static final TemplatePackageRepository INSTANCE = new TemplatePackageRepository();
    private static final Map<String, Asset> supported = MapsKt.mapOf(TuplesKt.to("COMMERCE-T1", new Asset("packages/COMMERCE-T1-2.0.0.zip", "2.0.0", "COMMERCE-T1")), TuplesKt.to("COMMERCE-T2", new Asset("packages/COMMERCE-T2-1.0.0.zip", "1.0.0", "COMMERCE-T2")), TuplesKt.to("COMMERCE-T3", new Asset("packages/COMMERCE-T3-1.0.0.zip", "1.0.0", "COMMERCE-T3")), TuplesKt.to("COMMERCE-T4", new Asset("packages/COMMERCE-T4-1.0.0.zip", "1.0.0", "COMMERCE-T4")), TuplesKt.to(TemplateCatalogue.RESTAURATION_T1, new Asset("packages/RESTAURATION-T1-1.0.0.zip", "1.0.0", TemplateCatalogue.RESTAURATION_T1)), TuplesKt.to(TemplateCatalogue.RESTAURATION_T2, new Asset("packages/RESTAURATION-T2-1.0.0.zip", "1.0.0", TemplateCatalogue.RESTAURATION_T2)), TuplesKt.to(TemplateCatalogue.RESTAURATION_T3, new Asset("packages/RESTAURATION-T3-1.0.0.zip", "1.0.0", TemplateCatalogue.RESTAURATION_T3)), TuplesKt.to(TemplateCatalogue.RESTAURATION_T5, new Asset("packages/RESTAURATION-T5-1.0.0.zip", "1.0.0", TemplateCatalogue.RESTAURATION_T5)), TuplesKt.to("BEAUTE-T1", new Asset("packages/BEAUTE-T1-1.0.1.zip", "1.0.1", "BEAUTE-T1")), TuplesKt.to(TemplateCatalogue.BEAUTY_COIFFEUR_T1, new Asset("packages/BEAUTE-T1-1.0.1.zip", "1.0.1", "BEAUTE-T1")), TuplesKt.to(TemplateCatalogue.BEAUTY_COIFFEUSE_T1, new Asset("packages/BEAUTE-T1-1.0.1.zip", "1.0.1", "BEAUTE-T1")), TuplesKt.to(TemplateCatalogue.BEAUTY_ESTHETICIENNE_T1, new Asset("packages/BEAUTE-T1-1.0.1.zip", "1.0.1", "BEAUTE-T1")));

    /* compiled from: TemplatePackageRepository.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\r\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0082\b\u0018\u00002\u00020\u0001B\u001f\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003¢\u0006\u0004\b\u0006\u0010\u0007J\t\u0010\f\u001a\u00020\u0003HÆ\u0003J\t\u0010\r\u001a\u00020\u0003HÆ\u0003J\t\u0010\u000e\u001a\u00020\u0003HÆ\u0003J'\u0010\u000f\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u0010\u001a\u00020\u00112\b\u0010\u0012\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0013\u001a\u00020\u0014HÖ\u0001J\t\u0010\u0015\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\tR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\t¨\u0006\u0016"}, d2 = {"Lcom/vitrinevideo/app/flow/TemplatePackageRepository$Asset;", "", "path", "", "version", "packageId", "<init>", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V", "getPath", "()Ljava/lang/String;", "getVersion", "getPackageId", "component1", "component2", "component3", "copy", "equals", "", "other", "hashCode", "", "toString", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    private static final /* data */ class Asset {
        private final String packageId;
        private final String path;
        private final String version;

        public static /* synthetic */ Asset copy$default(Asset asset, String str, String str2, String str3, int i, Object obj) {
            if ((i & 1) != 0) {
                str = asset.path;
            }
            if ((i & 2) != 0) {
                str2 = asset.version;
            }
            if ((i & 4) != 0) {
                str3 = asset.packageId;
            }
            return asset.copy(str, str2, str3);
        }

        /* renamed from: component1, reason: from getter */
        public final String getPath() {
            return this.path;
        }

        /* renamed from: component2, reason: from getter */
        public final String getVersion() {
            return this.version;
        }

        /* renamed from: component3, reason: from getter */
        public final String getPackageId() {
            return this.packageId;
        }

        public final Asset copy(String path, String version, String packageId) {
            Intrinsics.checkNotNullParameter(path, "path");
            Intrinsics.checkNotNullParameter(version, "version");
            Intrinsics.checkNotNullParameter(packageId, "packageId");
            return new Asset(path, version, packageId);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Asset)) {
                return false;
            }
            Asset asset = (Asset) other;
            return Intrinsics.areEqual(this.path, asset.path) && Intrinsics.areEqual(this.version, asset.version) && Intrinsics.areEqual(this.packageId, asset.packageId);
        }

        public int hashCode() {
            return (((this.path.hashCode() * 31) + this.version.hashCode()) * 31) + this.packageId.hashCode();
        }

        public String toString() {
            return "Asset(path=" + this.path + ", version=" + this.version + ", packageId=" + this.packageId + ")";
        }

        public Asset(String path, String version, String packageId) {
            Intrinsics.checkNotNullParameter(path, "path");
            Intrinsics.checkNotNullParameter(version, "version");
            Intrinsics.checkNotNullParameter(packageId, "packageId");
            this.path = path;
            this.version = version;
            this.packageId = packageId;
        }

        public final String getPackageId() {
            return this.packageId;
        }

        public final String getPath() {
            return this.path;
        }

        public final String getVersion() {
            return this.version;
        }
    }

    private TemplatePackageRepository() {
    }

    public final String packageAssetPath$vitrine_video_app_release(String templateId) {
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Asset asset = supported.get(templateId);
        if (asset != null) {
            return asset.getPath();
        }
        return null;
    }

    public final synchronized LoadedTemplatePackage ensureLoaded(Context context, String templateId) {
        Object objM792constructorimpl;
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Asset asset = supported.get(templateId);
        if (asset == null) {
            throw new IllegalArgumentException("Gabarit non pris en charge: " + templateId);
        }
        File file = new File(context.getFilesDir(), "template_packages");
        File file2 = new File(context.getFilesDir(), "music_libraries");
        ensureMusicLibrary(context, asset.getPackageId(), asset.getVersion(), file2);
        File file3 = new File(new File(file, asset.getPackageId()), asset.getVersion());
        if (file3.exists() && new File(file3, "MANIFEST.json").exists()) {
            try {
                Result.Companion companion = Result.INSTANCE;
                TemplatePackageRepository templatePackageRepository = this;
                objM792constructorimpl = Result.m792constructorimpl(TemplatePackageLoader.INSTANCE.loadFromDirectory(file3, file2));
            } catch (Throwable th) {
                Result.Companion companion2 = Result.INSTANCE;
                objM792constructorimpl = Result.m792constructorimpl(ResultKt.createFailure(th));
            }
            if (Result.m798isFailureimpl(objM792constructorimpl)) {
                objM792constructorimpl = null;
            }
            LoadedTemplatePackage loadedTemplatePackage = (LoadedTemplatePackage) objM792constructorimpl;
            if (loadedTemplatePackage != null) {
                return loadedTemplatePackage;
            }
            InputStream inputStreamOpen = context.getAssets().open(asset.getPath());
            InputStream inputStream = inputStreamOpen;
            TemplatePackageLoader templatePackageLoader = TemplatePackageLoader.INSTANCE;
            Intrinsics.checkNotNull(inputStream);
            LoadedTemplatePackage loadedTemplatePackageImportZipStream = templatePackageLoader.importZipStream(inputStream, file, file2);
            CloseableKt.closeFinally(inputStreamOpen, null);
            return loadedTemplatePackageImportZipStream;
        }
        InputStream inputStreamOpen2 = context.getAssets().open(asset.getPath());
        try {
            InputStream inputStream2 = inputStreamOpen2;
            TemplatePackageLoader templatePackageLoader2 = TemplatePackageLoader.INSTANCE;
            Intrinsics.checkNotNull(inputStream2);
            LoadedTemplatePackage loadedTemplatePackageImportZipStream2 = templatePackageLoader2.importZipStream(inputStream2, file, file2);
            CloseableKt.closeFinally(inputStreamOpen2, null);
            return loadedTemplatePackageImportZipStream2;
        } finally {
        }
    }

    private final void ensureMusicLibrary(Context context, String templateId, String version, File storageRoot) throws IOException {
        Object objM792constructorimpl;
        String str = "music/" + templateId + "/" + version;
        try {
            Result.Companion companion = Result.INSTANCE;
            TemplatePackageRepository templatePackageRepository = this;
            objM792constructorimpl = Result.m792constructorimpl(context.getAssets().list(str));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM792constructorimpl = Result.m792constructorimpl(ResultKt.createFailure(th));
        }
        if (Result.m798isFailureimpl(objM792constructorimpl)) {
            objM792constructorimpl = null;
        }
        String[] strArr = (String[]) objM792constructorimpl;
        if (strArr == null || strArr.length == 0) {
            return;
        }
        File file = new File(new File(storageRoot, templateId), version);
        file.mkdirs();
        for (String str2 : strArr) {
            File file2 = new File(file, str2);
            if (!file2.isFile() || file2.length() <= 0) {
                FileOutputStream fileOutputStreamOpen = context.getAssets().open(str + "/" + str2);
                try {
                    InputStream inputStream = fileOutputStreamOpen;
                    File file3 = new File(file, str2 + ".tmp");
                    fileOutputStreamOpen = new FileOutputStream(file3);
                    try {
                        Intrinsics.checkNotNull(inputStream);
                        ByteStreamsKt.copyTo(inputStream, fileOutputStreamOpen, 32768);
                        CloseableKt.closeFinally(fileOutputStreamOpen, null);
                        if (!file3.renameTo(file2)) {
                            FilesKt.copyTo$default(file3, file2, true, 0, 4, null);
                            file3.delete();
                        }
                        Unit unit = Unit.INSTANCE;
                        CloseableKt.closeFinally(fileOutputStreamOpen, null);
                    } finally {
                    }
                } finally {
                }
            }
        }
    }

    public final String publishFinalVideo(Context context, File renderedMp4, String sessionId, String templateId) throws IOException {
        Object objM792constructorimpl;
        Object objM792constructorimpl2;
        String absolutePath;
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(renderedMp4, "renderedMp4");
        Intrinsics.checkNotNullParameter(sessionId, "sessionId");
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        String strReplace = new Regex("[^A-Za-z0-9_-]").replace(StringsKt.removePrefix(templateId, (CharSequence) "COMMERCE-"), "");
        String str = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        String str2 = sessionId;
        StringBuilder sb = new StringBuilder();
        int length = str2.length();
        for (int i = 0; i < length; i++) {
            char cCharAt = str2.charAt(i);
            if (Character.isLetterOrDigit(cCharAt)) {
                sb.append(cCharAt);
            }
        }
        String string = sb.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        String strTakeLast = StringsKt.takeLast(string, 4);
        if (strTakeLast.length() == 0) {
            strTakeLast = "0000";
        }
        String str3 = "Vitrine_" + strReplace + "_" + str + "_" + strTakeLast + ".mp4";
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                Result.Companion companion = Result.INSTANCE;
                TemplatePackageRepository templatePackageRepository = this;
                ContentValues contentValues = new ContentValues();
                contentValues.put("_display_name", str3);
                contentValues.put("mime_type", MimeTypes.VIDEO_MP4);
                contentValues.put("relative_path", Environment.DIRECTORY_MOVIES + "/VitrineVideo");
                contentValues.put("is_pending", (Integer) 1);
                ContentResolver contentResolver = context.getContentResolver();
                Uri uriInsert = contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, contentValues);
                if (uriInsert == null) {
                    absolutePath = renderedMp4.getAbsolutePath();
                } else {
                    OutputStream outputStreamOpenOutputStream = contentResolver.openOutputStream(uriInsert);
                    if (outputStreamOpenOutputStream != null) {
                        FileInputStream fileInputStream = outputStreamOpenOutputStream;
                        try {
                            OutputStream outputStream = fileInputStream;
                            fileInputStream = new FileInputStream(renderedMp4);
                            try {
                                long jCopyTo = ByteStreamsKt.copyTo(fileInputStream, outputStream, 32768);
                                CloseableKt.closeFinally(fileInputStream, null);
                                Long.valueOf(jCopyTo);
                                CloseableKt.closeFinally(fileInputStream, null);
                            } finally {
                            }
                        } finally {
                        }
                    }
                    contentValues.clear();
                    contentValues.put("is_pending", (Integer) 0);
                    contentResolver.update(uriInsert, contentValues, null, null);
                    absolutePath = "Movies/VitrineVideo/" + str3;
                }
                objM792constructorimpl2 = Result.m792constructorimpl(absolutePath);
            } catch (Throwable th) {
                Result.Companion companion2 = Result.INSTANCE;
                objM792constructorimpl2 = Result.m792constructorimpl(ResultKt.createFailure(th));
            }
            if (Result.m795exceptionOrNullimpl(objM792constructorimpl2) != null) {
                objM792constructorimpl2 = renderedMp4.getAbsolutePath();
            }
            Intrinsics.checkNotNullExpressionValue(objM792constructorimpl2, "getOrElse(...)");
            return (String) objM792constructorimpl2;
        }
        try {
            Result.Companion companion3 = Result.INSTANCE;
            TemplatePackageRepository templatePackageRepository2 = this;
            File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), "VitrineVideo");
            file.mkdirs();
            File file2 = new File(file, str3);
            FilesKt.copyTo$default(renderedMp4, file2, true, 0, 4, null);
            objM792constructorimpl = Result.m792constructorimpl(file2.getAbsolutePath());
        } catch (Throwable th2) {
            Result.Companion companion4 = Result.INSTANCE;
            objM792constructorimpl = Result.m792constructorimpl(ResultKt.createFailure(th2));
        }
        if (Result.m795exceptionOrNullimpl(objM792constructorimpl) != null) {
            objM792constructorimpl = renderedMp4.getAbsolutePath();
        }
        Intrinsics.checkNotNullExpressionValue(objM792constructorimpl, "getOrElse(...)");
        return (String) objM792constructorimpl;
    }
}
