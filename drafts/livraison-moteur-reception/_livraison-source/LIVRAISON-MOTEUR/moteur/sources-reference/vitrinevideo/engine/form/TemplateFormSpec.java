package com.vitrinevideo.engine.form;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: TemplateFormContract.kt */
@Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010\"\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\f\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005¢\u0006\u0004\b\u0007\u0010\bJ\f\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u00030\u000eJ\f\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00030\u000eJ\t\u0010\u0010\u001a\u00020\u0003HÆ\u0003J\u000f\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005HÆ\u0003J#\u0010\u0012\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\u000e\b\u0002\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005HÆ\u0001J\u0013\u0010\u0013\u001a\u00020\u00142\b\u0010\u0015\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0016\u001a\u00020\u0017HÖ\u0001J\t\u0010\u0018\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0017\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\f¨\u0006\u0019"}, d2 = {"Lcom/vitrinevideo/engine/form/TemplateFormSpec;", "", "title", "", "questions", "", "Lcom/vitrinevideo/engine/form/TemplateFormQuestion;", "<init>", "(Ljava/lang/String;Ljava/util/List;)V", "getTitle", "()Ljava/lang/String;", "getQuestions", "()Ljava/util/List;", "keys", "", "requiredKeys", "component1", "component2", "copy", "equals", "", "other", "hashCode", "", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class TemplateFormSpec {
    private final List<TemplateFormQuestion> questions;
    private final String title;

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ TemplateFormSpec copy$default(TemplateFormSpec templateFormSpec, String str, List list, int i, Object obj) {
        if ((i & 1) != 0) {
            str = templateFormSpec.title;
        }
        if ((i & 2) != 0) {
            list = templateFormSpec.questions;
        }
        return templateFormSpec.copy(str, list);
    }

    /* renamed from: component1, reason: from getter */
    public final String getTitle() {
        return this.title;
    }

    public final List<TemplateFormQuestion> component2() {
        return this.questions;
    }

    public final TemplateFormSpec copy(String title, List<TemplateFormQuestion> questions) {
        Intrinsics.checkNotNullParameter(title, "title");
        Intrinsics.checkNotNullParameter(questions, "questions");
        return new TemplateFormSpec(title, questions);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TemplateFormSpec)) {
            return false;
        }
        TemplateFormSpec templateFormSpec = (TemplateFormSpec) other;
        return Intrinsics.areEqual(this.title, templateFormSpec.title) && Intrinsics.areEqual(this.questions, templateFormSpec.questions);
    }

    public int hashCode() {
        return (this.title.hashCode() * 31) + this.questions.hashCode();
    }

    public String toString() {
        return "TemplateFormSpec(title=" + this.title + ", questions=" + this.questions + ")";
    }

    public TemplateFormSpec(String title, List<TemplateFormQuestion> questions) {
        Intrinsics.checkNotNullParameter(title, "title");
        Intrinsics.checkNotNullParameter(questions, "questions");
        this.title = title;
        this.questions = questions;
    }

    public final String getTitle() {
        return this.title;
    }

    public final List<TemplateFormQuestion> getQuestions() {
        return this.questions;
    }

    public final Set<String> keys() {
        List<TemplateFormQuestion> list = this.questions;
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
        Iterator<T> it = list.iterator();
        while (it.hasNext()) {
            arrayList.add(((TemplateFormQuestion) it.next()).getKey());
        }
        return CollectionsKt.toSet(arrayList);
    }

    public final Set<String> requiredKeys() {
        List<TemplateFormQuestion> list = this.questions;
        ArrayList arrayList = new ArrayList();
        for (Object obj : list) {
            if (((TemplateFormQuestion) obj).getRequired()) {
                arrayList.add(obj);
            }
        }
        ArrayList arrayList2 = arrayList;
        ArrayList arrayList3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(arrayList2, 10));
        Iterator it = arrayList2.iterator();
        while (it.hasNext()) {
            arrayList3.add(((TemplateFormQuestion) it.next()).getKey());
        }
        return CollectionsKt.toSet(arrayList3);
    }
}
