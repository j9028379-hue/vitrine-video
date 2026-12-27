package com.vitrinevideo.engine.graphics;

import android.graphics.Typeface;
import android.os.Build;
import com.vitrinevideo.app.MainActivity$$ExternalSyntheticApiModelOutline0;
import java.io.File;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* compiled from: EngineTypefaceFactory.kt */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u0018\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\b\u0010\b\u001a\u0004\u0018\u00010\t¨\u0006\n"}, d2 = {"Lcom/vitrinevideo/engine/graphics/EngineTypefaceFactory;", "", "<init>", "()V", "create", "Landroid/graphics/Typeface;", "request", "Lcom/vitrinevideo/engine/graphics/TextTypefaceRequest;", "fontFile", "Ljava/io/File;", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class EngineTypefaceFactory {
    public static final EngineTypefaceFactory INSTANCE = new EngineTypefaceFactory();

    private EngineTypefaceFactory() {
    }

    public final Typeface create(TextTypefaceRequest request, File fontFile) {
        Intrinsics.checkNotNullParameter(request, "request");
        if (fontFile == null || !fontFile.exists() || fontFile.length() <= 0) {
            Typeface typefaceCreate = Typeface.create(request.getFamily(), request.getSyntheticBoldFallback() ? 1 : 0);
            Intrinsics.checkNotNullExpressionValue(typefaceCreate, "create(...)");
            return typefaceCreate;
        }
        Intrinsics.checkNotNull(fontFile);
        if (!request.getApplyDeclaredWeight()) {
            Typeface typefaceCreateFromFile = Typeface.createFromFile(fontFile);
            Intrinsics.checkNotNullExpressionValue(typefaceCreateFromFile, "createFromFile(...)");
            return typefaceCreateFromFile;
        }
        if (Build.VERSION.SDK_INT >= 26) {
            Typeface.Builder weight = MainActivity$$ExternalSyntheticApiModelOutline0.m(fontFile).setWeight(RangesKt.coerceIn(request.getDeclaredWeight(), 100, 900));
            if (request.getVariationSettings() != null) {
                weight.setFontVariationSettings(request.getVariationSettings());
            }
            Typeface typefaceBuild = weight.build();
            Intrinsics.checkNotNull(typefaceBuild);
            return typefaceBuild;
        }
        Typeface typefaceCreate2 = Typeface.create(Typeface.createFromFile(fontFile), 1);
        Intrinsics.checkNotNull(typefaceCreate2);
        return typefaceCreate2;
    }
}
