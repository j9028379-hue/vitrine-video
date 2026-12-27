package com.vitrinevideo.engine.form;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: TemplateFormContract.kt */
@Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0013\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B/\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\u0003¢\u0006\u0004\b\t\u0010\nJ\t\u0010\u0012\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0013\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0014\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0015\u001a\u00020\u0007HÆ\u0003J\t\u0010\u0016\u001a\u00020\u0003HÆ\u0003J;\u0010\u0017\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00072\b\b\u0002\u0010\b\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u0018\u001a\u00020\u00072\b\u0010\u0019\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u001a\u001a\u00020\u001bHÖ\u0001J\t\u0010\u001c\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\fR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\fR\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u0011\u0010\b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\f¨\u0006\u001d"}, d2 = {"Lcom/vitrinevideo/engine/form/TemplateFormQuestion;", "", "key", "", "prompt", "example", "required", "", "valueType", "<init>", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZLjava/lang/String;)V", "getKey", "()Ljava/lang/String;", "getPrompt", "getExample", "getRequired", "()Z", "getValueType", "component1", "component2", "component3", "component4", "component5", "copy", "equals", "other", "hashCode", "", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class TemplateFormQuestion {
    private final String example;
    private final String key;
    private final String prompt;
    private final boolean required;
    private final String valueType;

    public static /* synthetic */ TemplateFormQuestion copy$default(TemplateFormQuestion templateFormQuestion, String str, String str2, String str3, boolean z, String str4, int i, Object obj) {
        if ((i & 1) != 0) {
            str = templateFormQuestion.key;
        }
        if ((i & 2) != 0) {
            str2 = templateFormQuestion.prompt;
        }
        String str5 = str2;
        if ((i & 4) != 0) {
            str3 = templateFormQuestion.example;
        }
        String str6 = str3;
        if ((i & 8) != 0) {
            z = templateFormQuestion.required;
        }
        boolean z2 = z;
        if ((i & 16) != 0) {
            str4 = templateFormQuestion.valueType;
        }
        return templateFormQuestion.copy(str, str5, str6, z2, str4);
    }

    /* renamed from: component1, reason: from getter */
    public final String getKey() {
        return this.key;
    }

    /* renamed from: component2, reason: from getter */
    public final String getPrompt() {
        return this.prompt;
    }

    /* renamed from: component3, reason: from getter */
    public final String getExample() {
        return this.example;
    }

    /* renamed from: component4, reason: from getter */
    public final boolean getRequired() {
        return this.required;
    }

    /* renamed from: component5, reason: from getter */
    public final String getValueType() {
        return this.valueType;
    }

    public final TemplateFormQuestion copy(String key, String prompt, String example, boolean required, String valueType) {
        Intrinsics.checkNotNullParameter(key, "key");
        Intrinsics.checkNotNullParameter(prompt, "prompt");
        Intrinsics.checkNotNullParameter(example, "example");
        Intrinsics.checkNotNullParameter(valueType, "valueType");
        return new TemplateFormQuestion(key, prompt, example, required, valueType);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TemplateFormQuestion)) {
            return false;
        }
        TemplateFormQuestion templateFormQuestion = (TemplateFormQuestion) other;
        return Intrinsics.areEqual(this.key, templateFormQuestion.key) && Intrinsics.areEqual(this.prompt, templateFormQuestion.prompt) && Intrinsics.areEqual(this.example, templateFormQuestion.example) && this.required == templateFormQuestion.required && Intrinsics.areEqual(this.valueType, templateFormQuestion.valueType);
    }

    public int hashCode() {
        return (((((((this.key.hashCode() * 31) + this.prompt.hashCode()) * 31) + this.example.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.required)) * 31) + this.valueType.hashCode();
    }

    public String toString() {
        return "TemplateFormQuestion(key=" + this.key + ", prompt=" + this.prompt + ", example=" + this.example + ", required=" + this.required + ", valueType=" + this.valueType + ")";
    }

    public TemplateFormQuestion(String key, String prompt, String example, boolean z, String valueType) {
        Intrinsics.checkNotNullParameter(key, "key");
        Intrinsics.checkNotNullParameter(prompt, "prompt");
        Intrinsics.checkNotNullParameter(example, "example");
        Intrinsics.checkNotNullParameter(valueType, "valueType");
        this.key = key;
        this.prompt = prompt;
        this.example = example;
        this.required = z;
        this.valueType = valueType;
    }

    public final String getKey() {
        return this.key;
    }

    public final String getPrompt() {
        return this.prompt;
    }

    public final String getExample() {
        return this.example;
    }

    public final boolean getRequired() {
        return this.required;
    }

    public final String getValueType() {
        return this.valueType;
    }
}
