package com.vitrinevideo.engine.api;

import androidx.core.app.NotificationCompat;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: RenderContracts.kt */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\b\n\u0002\b\u000f\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001BM\u0012\b\b\u0002\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0007\u001a\u0004\u0018\u00010\b\u0012\n\b\u0002\u0010\t\u001a\u0004\u0018\u00010\u0003\u0012\n\b\u0002\u0010\n\u001a\u0004\u0018\u00010\u0003¢\u0006\u0004\b\u000b\u0010\fJ\u0006\u0010\u0017\u001a\u00020\u0018J\u0006\u0010\u0019\u001a\u00020\u0018J\t\u0010\u001a\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001b\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001c\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001d\u001a\u00020\u0003HÆ\u0003J\u0010\u0010\u001e\u001a\u0004\u0018\u00010\bHÆ\u0003¢\u0006\u0002\u0010\u0013J\u000b\u0010\u001f\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\u000b\u0010 \u001a\u0004\u0018\u00010\u0003HÆ\u0003JZ\u0010!\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00032\n\b\u0002\u0010\u0007\u001a\u0004\u0018\u00010\b2\n\b\u0002\u0010\t\u001a\u0004\u0018\u00010\u00032\n\b\u0002\u0010\n\u001a\u0004\u0018\u00010\u0003HÆ\u0001¢\u0006\u0002\u0010\"J\u0013\u0010#\u001a\u00020$2\b\u0010%\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010&\u001a\u00020\bHÖ\u0001J\t\u0010'\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u000eR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u000eR\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u000eR\u0015\u0010\u0007\u001a\u0004\u0018\u00010\b¢\u0006\n\n\u0002\u0010\u0014\u001a\u0004\b\u0012\u0010\u0013R\u0013\u0010\t\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u000eR\u0013\u0010\n\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u000e¨\u0006("}, d2 = {"Lcom/vitrinevideo/engine/api/RenderError;", "", NotificationCompat.CATEGORY_STATUS, "", "stage", "code", "message", "errorCode", "", "causeClass", "causeChain", "<init>", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Integer;Ljava/lang/String;Ljava/lang/String;)V", "getStatus", "()Ljava/lang/String;", "getStage", "getCode", "getMessage", "getErrorCode", "()Ljava/lang/Integer;", "Ljava/lang/Integer;", "getCauseClass", "getCauseChain", "toJson", "Lorg/json/JSONObject;", "toSchemaErrorJson", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "copy", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Integer;Ljava/lang/String;Ljava/lang/String;)Lcom/vitrinevideo/engine/api/RenderError;", "equals", "", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class RenderError {
    private final String causeChain;
    private final String causeClass;
    private final String code;
    private final Integer errorCode;
    private final String message;
    private final String stage;
    private final String status;

    public static /* synthetic */ RenderError copy$default(RenderError renderError, String str, String str2, String str3, String str4, Integer num, String str5, String str6, int i, Object obj) {
        if ((i & 1) != 0) {
            str = renderError.status;
        }
        if ((i & 2) != 0) {
            str2 = renderError.stage;
        }
        String str7 = str2;
        if ((i & 4) != 0) {
            str3 = renderError.code;
        }
        String str8 = str3;
        if ((i & 8) != 0) {
            str4 = renderError.message;
        }
        String str9 = str4;
        if ((i & 16) != 0) {
            num = renderError.errorCode;
        }
        Integer num2 = num;
        if ((i & 32) != 0) {
            str5 = renderError.causeClass;
        }
        String str10 = str5;
        if ((i & 64) != 0) {
            str6 = renderError.causeChain;
        }
        return renderError.copy(str, str7, str8, str9, num2, str10, str6);
    }

    /* renamed from: component1, reason: from getter */
    public final String getStatus() {
        return this.status;
    }

    /* renamed from: component2, reason: from getter */
    public final String getStage() {
        return this.stage;
    }

    /* renamed from: component3, reason: from getter */
    public final String getCode() {
        return this.code;
    }

    /* renamed from: component4, reason: from getter */
    public final String getMessage() {
        return this.message;
    }

    /* renamed from: component5, reason: from getter */
    public final Integer getErrorCode() {
        return this.errorCode;
    }

    /* renamed from: component6, reason: from getter */
    public final String getCauseClass() {
        return this.causeClass;
    }

    /* renamed from: component7, reason: from getter */
    public final String getCauseChain() {
        return this.causeChain;
    }

    public final RenderError copy(String status, String stage, String code, String message, Integer errorCode, String causeClass, String causeChain) {
        Intrinsics.checkNotNullParameter(status, "status");
        Intrinsics.checkNotNullParameter(stage, "stage");
        Intrinsics.checkNotNullParameter(code, "code");
        Intrinsics.checkNotNullParameter(message, "message");
        return new RenderError(status, stage, code, message, errorCode, causeClass, causeChain);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof RenderError)) {
            return false;
        }
        RenderError renderError = (RenderError) other;
        return Intrinsics.areEqual(this.status, renderError.status) && Intrinsics.areEqual(this.stage, renderError.stage) && Intrinsics.areEqual(this.code, renderError.code) && Intrinsics.areEqual(this.message, renderError.message) && Intrinsics.areEqual(this.errorCode, renderError.errorCode) && Intrinsics.areEqual(this.causeClass, renderError.causeClass) && Intrinsics.areEqual(this.causeChain, renderError.causeChain);
    }

    public int hashCode() {
        int iHashCode = ((((((this.status.hashCode() * 31) + this.stage.hashCode()) * 31) + this.code.hashCode()) * 31) + this.message.hashCode()) * 31;
        Integer num = this.errorCode;
        int iHashCode2 = (iHashCode + (num == null ? 0 : num.hashCode())) * 31;
        String str = this.causeClass;
        int iHashCode3 = (iHashCode2 + (str == null ? 0 : str.hashCode())) * 31;
        String str2 = this.causeChain;
        return iHashCode3 + (str2 != null ? str2.hashCode() : 0);
    }

    public String toString() {
        return "RenderError(status=" + this.status + ", stage=" + this.stage + ", code=" + this.code + ", message=" + this.message + ", errorCode=" + this.errorCode + ", causeClass=" + this.causeClass + ", causeChain=" + this.causeChain + ")";
    }

    public RenderError(String status, String stage, String code, String message, Integer num, String str, String str2) {
        Intrinsics.checkNotNullParameter(status, "status");
        Intrinsics.checkNotNullParameter(stage, "stage");
        Intrinsics.checkNotNullParameter(code, "code");
        Intrinsics.checkNotNullParameter(message, "message");
        this.status = status;
        this.stage = stage;
        this.code = code;
        this.message = message;
        this.errorCode = num;
        this.causeClass = str;
        this.causeChain = str2;
    }

    public /* synthetic */ RenderError(String str, String str2, String str3, String str4, Integer num, String str5, String str6, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this((i & 1) != 0 ? "FAILED" : str, str2, str3, str4, (i & 16) != 0 ? null : num, (i & 32) != 0 ? null : str5, (i & 64) != 0 ? null : str6);
    }

    public final String getStatus() {
        return this.status;
    }

    public final String getStage() {
        return this.stage;
    }

    public final String getCode() {
        return this.code;
    }

    public final String getMessage() {
        return this.message;
    }

    public final Integer getErrorCode() {
        return this.errorCode;
    }

    public final String getCauseClass() {
        return this.causeClass;
    }

    public final String getCauseChain() {
        return this.causeChain;
    }

    public final JSONObject toJson() throws JSONException {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put(NotificationCompat.CATEGORY_STATUS, this.status);
        jSONObject.put("stage", this.stage);
        jSONObject.put("code", this.code);
        jSONObject.put("message", StringsKt.take(this.message, 500));
        Integer num = this.errorCode;
        if (num != null) {
            jSONObject.put("error_code", num.intValue());
        }
        String str = this.causeClass;
        if (str != null && !StringsKt.isBlank(str)) {
            jSONObject.put("cause_class", this.causeClass);
        }
        String str2 = this.causeChain;
        if (str2 != null && !StringsKt.isBlank(str2)) {
            jSONObject.put("cause_chain", StringsKt.take(this.causeChain, 1500));
        }
        return jSONObject;
    }

    public final JSONObject toSchemaErrorJson() throws JSONException {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put(NotificationCompat.CATEGORY_STATUS, this.status);
        jSONObject.put("stage", this.stage);
        String strTake = StringsKt.take(this.message, 500);
        if (StringsKt.isBlank(strTake)) {
            strTake = this.code;
        }
        jSONObject.put("message", strTake);
        return jSONObject;
    }
}
