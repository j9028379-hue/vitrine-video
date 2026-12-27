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
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import kotlin.Metadata;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.io.ByteStreamsKt;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* compiled from: T3PackageRepository.kt */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000bJ\u001e\u0010\f\u001a\u00020\u00052\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0005R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/vitrinevideo/app/flow/T3PackageRepository;", "", "<init>", "()V", "ASSET_ZIP_PATH", "", "TEMPLATE_ID", "TEMPLATE_VERSION", "ensureLoaded", "Lcom/vitrinevideo/engine/pkg/LoadedTemplatePackage;", "context", "Landroid/content/Context;", "publishFinalVideo", "renderedMp4", "Ljava/io/File;", "sessionId", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class T3PackageRepository {
    private static final String ASSET_ZIP_PATH = "packages/COMMERCE-T3-1.0.0.zip";
    public static final T3PackageRepository INSTANCE = new T3PackageRepository();
    private static final String TEMPLATE_ID = "COMMERCE-T3";
    private static final String TEMPLATE_VERSION = "1.0.0";

    private T3PackageRepository() {
    }

    public final synchronized LoadedTemplatePackage ensureLoaded(Context context) {
        Object objM792constructorimpl;
        Intrinsics.checkNotNullParameter(context, "context");
        File file = new File(context.getFilesDir(), "template_packages");
        File file2 = new File(new File(file, TEMPLATE_ID), TEMPLATE_VERSION);
        if (file2.exists() && new File(file2, "MANIFEST.json").exists()) {
            try {
                Result.Companion companion = Result.INSTANCE;
                T3PackageRepository t3PackageRepository = this;
                objM792constructorimpl = Result.m792constructorimpl(TemplatePackageLoader.loadFromDirectory$default(TemplatePackageLoader.INSTANCE, file2, null, 2, null));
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
            InputStream inputStreamOpen = context.getAssets().open(ASSET_ZIP_PATH);
            InputStream inputStream = inputStreamOpen;
            TemplatePackageLoader templatePackageLoader = TemplatePackageLoader.INSTANCE;
            Intrinsics.checkNotNull(inputStream);
            LoadedTemplatePackage loadedTemplatePackageImportZipStream$default = TemplatePackageLoader.importZipStream$default(templatePackageLoader, inputStream, file, null, 4, null);
            CloseableKt.closeFinally(inputStreamOpen, null);
            return loadedTemplatePackageImportZipStream$default;
        }
        InputStream inputStreamOpen2 = context.getAssets().open(ASSET_ZIP_PATH);
        try {
            InputStream inputStream2 = inputStreamOpen2;
            TemplatePackageLoader templatePackageLoader2 = TemplatePackageLoader.INSTANCE;
            Intrinsics.checkNotNull(inputStream2);
            LoadedTemplatePackage loadedTemplatePackageImportZipStream$default2 = TemplatePackageLoader.importZipStream$default(templatePackageLoader2, inputStream2, file, null, 4, null);
            CloseableKt.closeFinally(inputStreamOpen2, null);
            return loadedTemplatePackageImportZipStream$default2;
        } finally {
        }
    }

    public final String publishFinalVideo(Context context, File renderedMp4, String sessionId) throws IOException {
        Object objM792constructorimpl;
        Object objM792constructorimpl2;
        String absolutePath;
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(renderedMp4, "renderedMp4");
        Intrinsics.checkNotNullParameter(sessionId, "sessionId");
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
        String str3 = "Vitrine_T3_" + str + "_" + strTakeLast + ".mp4";
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                Result.Companion companion = Result.INSTANCE;
                T3PackageRepository t3PackageRepository = this;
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
            T3PackageRepository t3PackageRepository2 = this;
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
