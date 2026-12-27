package com.vitrinevideo.engine.capture;

import java.util.List;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: GuidedCaptureContract.kt */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\b\u0007\u0018\u00002\u00060\u0001j\u0002`\u0002B'\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0004\u0012\u000e\b\u0002\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00040\u0007¢\u0006\u0004\b\b\u0010\tR\u0011\u0010\u0003\u001a\u00020\u0004¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0017\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00040\u0007¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\r¨\u0006\u000e"}, d2 = {"Lcom/vitrinevideo/engine/capture/GuidedCaptureValidationException;", "Ljava/lang/IllegalStateException;", "Lkotlin/IllegalStateException;", "code", "", "message", "recoverableSceneIds", "", "<init>", "(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V", "getCode", "()Ljava/lang/String;", "getRecoverableSceneIds", "()Ljava/util/List;", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class GuidedCaptureValidationException extends IllegalStateException {
    private final String code;
    private final List<String> recoverableSceneIds;

    public final String getCode() {
        return this.code;
    }

    public /* synthetic */ GuidedCaptureValidationException(String str, String str2, List list, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, str2, (i & 4) != 0 ? CollectionsKt.emptyList() : list);
    }

    public final List<String> getRecoverableSceneIds() {
        return this.recoverableSceneIds;
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public GuidedCaptureValidationException(String code, String message, List<String> recoverableSceneIds) {
        super(message);
        Intrinsics.checkNotNullParameter(code, "code");
        Intrinsics.checkNotNullParameter(message, "message");
        Intrinsics.checkNotNullParameter(recoverableSceneIds, "recoverableSceneIds");
        this.code = code;
        this.recoverableSceneIds = recoverableSceneIds;
    }
}
