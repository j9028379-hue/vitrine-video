package com.vitrinevideo.engine.graphics;

import com.vitrinevideo.engine.interpreter.TextWindowSpec;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: TextFieldResolver.kt */
@Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0010\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B-\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\f\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\b¢\u0006\u0004\b\n\u0010\u000bJ\t\u0010\u0013\u001a\u00020\u0003HÆ\u0003J\u000f\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005HÆ\u0003J\t\u0010\u0015\u001a\u00020\bHÆ\u0003J\t\u0010\u0016\u001a\u00020\bHÆ\u0003J7\u0010\u0017\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\u000e\b\u0002\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u00052\b\b\u0002\u0010\u0007\u001a\u00020\b2\b\b\u0002\u0010\t\u001a\u00020\bHÆ\u0001J\u0013\u0010\u0018\u001a\u00020\u00192\b\u0010\u001a\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u001b\u001a\u00020\u001cHÖ\u0001J\t\u0010\u001d\u001a\u00020\u0006HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0017\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0011\u0010\t\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0011¨\u0006\u001e"}, d2 = {"Lcom/vitrinevideo/engine/graphics/ResolvedTextWindow;", "", "spec", "Lcom/vitrinevideo/engine/interpreter/TextWindowSpec;", "lines", "", "", "fontSizePx", "", "baseY", "<init>", "(Lcom/vitrinevideo/engine/interpreter/TextWindowSpec;Ljava/util/List;FF)V", "getSpec", "()Lcom/vitrinevideo/engine/interpreter/TextWindowSpec;", "getLines", "()Ljava/util/List;", "getFontSizePx", "()F", "getBaseY", "component1", "component2", "component3", "component4", "copy", "equals", "", "other", "hashCode", "", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class ResolvedTextWindow {
    private final float baseY;
    private final float fontSizePx;
    private final List<String> lines;
    private final TextWindowSpec spec;

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ ResolvedTextWindow copy$default(ResolvedTextWindow resolvedTextWindow, TextWindowSpec textWindowSpec, List list, float f, float f2, int i, Object obj) {
        if ((i & 1) != 0) {
            textWindowSpec = resolvedTextWindow.spec;
        }
        if ((i & 2) != 0) {
            list = resolvedTextWindow.lines;
        }
        if ((i & 4) != 0) {
            f = resolvedTextWindow.fontSizePx;
        }
        if ((i & 8) != 0) {
            f2 = resolvedTextWindow.baseY;
        }
        return resolvedTextWindow.copy(textWindowSpec, list, f, f2);
    }

    /* renamed from: component1, reason: from getter */
    public final TextWindowSpec getSpec() {
        return this.spec;
    }

    public final List<String> component2() {
        return this.lines;
    }

    /* renamed from: component3, reason: from getter */
    public final float getFontSizePx() {
        return this.fontSizePx;
    }

    /* renamed from: component4, reason: from getter */
    public final float getBaseY() {
        return this.baseY;
    }

    public final ResolvedTextWindow copy(TextWindowSpec spec, List<String> lines, float fontSizePx, float baseY) {
        Intrinsics.checkNotNullParameter(spec, "spec");
        Intrinsics.checkNotNullParameter(lines, "lines");
        return new ResolvedTextWindow(spec, lines, fontSizePx, baseY);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ResolvedTextWindow)) {
            return false;
        }
        ResolvedTextWindow resolvedTextWindow = (ResolvedTextWindow) other;
        return Intrinsics.areEqual(this.spec, resolvedTextWindow.spec) && Intrinsics.areEqual(this.lines, resolvedTextWindow.lines) && Float.compare(this.fontSizePx, resolvedTextWindow.fontSizePx) == 0 && Float.compare(this.baseY, resolvedTextWindow.baseY) == 0;
    }

    public int hashCode() {
        return (((((this.spec.hashCode() * 31) + this.lines.hashCode()) * 31) + Float.floatToIntBits(this.fontSizePx)) * 31) + Float.floatToIntBits(this.baseY);
    }

    public String toString() {
        return "ResolvedTextWindow(spec=" + this.spec + ", lines=" + this.lines + ", fontSizePx=" + this.fontSizePx + ", baseY=" + this.baseY + ")";
    }

    public ResolvedTextWindow(TextWindowSpec spec, List<String> lines, float f, float f2) {
        Intrinsics.checkNotNullParameter(spec, "spec");
        Intrinsics.checkNotNullParameter(lines, "lines");
        this.spec = spec;
        this.lines = lines;
        this.fontSizePx = f;
        this.baseY = f2;
    }

    public final TextWindowSpec getSpec() {
        return this.spec;
    }

    public final List<String> getLines() {
        return this.lines;
    }

    public final float getFontSizePx() {
        return this.fontSizePx;
    }

    public final float getBaseY() {
        return this.baseY;
    }
}
