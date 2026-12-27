package com.vitrinevideo.engine.interpreter;

import androidx.camera.video.AudioStats;
import androidx.media3.common.C;
import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;

/* compiled from: RenderScriptTextLayoutParser.kt */
@Metadata(d1 = {"\u0000R\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010$\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\bÆ\u0002\u0018\u00002\u00020\u0001:\u0003 !\"B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J.\u0010\n\u001a\u0004\u0018\u00010\u000b2\u0006\u0010\f\u001a\u00020\r2\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u00100\u000f2\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0012J\"\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00150\u000f2\u0006\u0010\f\u001a\u00020\r2\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u00100\u000fJ6\u0010\u0016\u001a\u001a\u0012\u0004\u0012\u00020\u0012\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u0012\u0012\u0004\u0012\u00020\u00120\u00180\u00172\u0006\u0010\f\u001a\u00020\r2\f\u0010\u0019\u001a\b\u0012\u0004\u0012\u00020\u001a0\u000fH\u0002J\u0016\u0010\u001b\u001a\b\u0012\u0004\u0012\u00020\u001a0\u000f2\u0006\u0010\f\u001a\u00020\rH\u0002J\u001c\u0010\u001c\u001a\u000e\u0012\u0004\u0012\u00020\r\u0012\u0004\u0012\u00020\r0\u00172\u0006\u0010\f\u001a\u00020\rH\u0002J\u0010\u0010\u001d\u001a\u00020\u00122\u0006\u0010\f\u001a\u00020\rH\u0002J\u0012\u0010\u001e\u001a\u0004\u0018\u00010\u001f2\u0006\u0010\f\u001a\u00020\rH\u0002R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006#"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/RenderScriptTextLayoutParser;", "", "<init>", "()V", "colorDefinition", "Lkotlin/text/Regex;", "textCall", "sceneLine", "phaseZero", "pairPattern", "parseTextOverlay", "Lcom/vitrinevideo/engine/interpreter/TextOverlaySpec;", "script", "", "scenes", "", "Lcom/vitrinevideo/engine/interpreter/SceneSpec;", "width", "", "height", "parseEffects", "Lcom/vitrinevideo/engine/interpreter/VisualEffectSpec;", "parseWindows", "", "Lkotlin/Pair;", "groups", "Lcom/vitrinevideo/engine/interpreter/RenderScriptTextLayoutParser$TextGroup;", "parseGroups", "parseColors", "parseRamp", "parseScrim", "Lcom/vitrinevideo/engine/interpreter/RenderScriptTextLayoutParser$Scrim;", "TextCall", "TextGroup", "Scrim", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class RenderScriptTextLayoutParser {
    public static final RenderScriptTextLayoutParser INSTANCE = new RenderScriptTextLayoutParser();
    private static final Regex colorDefinition = new Regex("([A-Za-z_]+)=\\((\\d+),(\\d+),(\\d+)(?:,(\\d+))?\\)");
    private static final Regex textCall = new Regex("text\\(\\s*(\\d+)\\s*,\\s*(\\d+)\\s*,\\s*(ans\\['([^']+)'\\]|'([^']+)')\\s*,\\s*(\\d+)\\s*,\\s*'([^']+)'\\s*(?:,\\s*([A-Za-z_]+))?\\s*\\)");
    private static final Regex sceneLine = new Regex("(?:if|elif)\\s+j==(\\d+)\\s*:");
    private static final Regex phaseZero = new Regex("if\\s+phase==0\\s*:");
    private static final Regex pairPattern = new Regex("\\((\\d+)\\s*,\\s*(\\d+)\\)");

    private RenderScriptTextLayoutParser() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* compiled from: RenderScriptTextLayoutParser.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0018\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0082\b\u0018\u00002\u00020\u0001BC\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\u0006\u0012\u0006\u0010\b\u001a\u00020\u0003\u0012\u0006\u0010\t\u001a\u00020\u0006\u0012\u0006\u0010\n\u001a\u00020\u0006¢\u0006\u0004\b\u000b\u0010\fJ\t\u0010\u0016\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0017\u001a\u00020\u0003HÆ\u0003J\u000b\u0010\u0018\u001a\u0004\u0018\u00010\u0006HÆ\u0003J\u000b\u0010\u0019\u001a\u0004\u0018\u00010\u0006HÆ\u0003J\t\u0010\u001a\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001b\u001a\u00020\u0006HÆ\u0003J\t\u0010\u001c\u001a\u00020\u0006HÆ\u0003JS\u0010\u001d\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\n\b\u0002\u0010\u0005\u001a\u0004\u0018\u00010\u00062\n\b\u0002\u0010\u0007\u001a\u0004\u0018\u00010\u00062\b\b\u0002\u0010\b\u001a\u00020\u00032\b\b\u0002\u0010\t\u001a\u00020\u00062\b\b\u0002\u0010\n\u001a\u00020\u0006HÆ\u0001J\u0013\u0010\u001e\u001a\u00020\u001f2\b\u0010 \u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010!\u001a\u00020\u0003HÖ\u0001J\t\u0010\"\u001a\u00020\u0006HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u000eR\u0013\u0010\u0005\u001a\u0004\u0018\u00010\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0013\u0010\u0007\u001a\u0004\u0018\u00010\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0011R\u0011\u0010\b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u000eR\u0011\u0010\t\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0011R\u0011\u0010\n\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0011¨\u0006#"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/RenderScriptTextLayoutParser$TextCall;", "", "x", "", "y", "fieldKey", "", "fixedLabel", "size", "face", "colorName", "<init>", "(IILjava/lang/String;Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;)V", "getX", "()I", "getY", "getFieldKey", "()Ljava/lang/String;", "getFixedLabel", "getSize", "getFace", "getColorName", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "copy", "equals", "", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    static final /* data */ class TextCall {
        private final String colorName;
        private final String face;
        private final String fieldKey;
        private final String fixedLabel;
        private final int size;
        private final int x;
        private final int y;

        public static /* synthetic */ TextCall copy$default(TextCall textCall, int i, int i2, String str, String str2, int i3, String str3, String str4, int i4, Object obj) {
            if ((i4 & 1) != 0) {
                i = textCall.x;
            }
            if ((i4 & 2) != 0) {
                i2 = textCall.y;
            }
            int i5 = i2;
            if ((i4 & 4) != 0) {
                str = textCall.fieldKey;
            }
            String str5 = str;
            if ((i4 & 8) != 0) {
                str2 = textCall.fixedLabel;
            }
            String str6 = str2;
            if ((i4 & 16) != 0) {
                i3 = textCall.size;
            }
            int i6 = i3;
            if ((i4 & 32) != 0) {
                str3 = textCall.face;
            }
            String str7 = str3;
            if ((i4 & 64) != 0) {
                str4 = textCall.colorName;
            }
            return textCall.copy(i, i5, str5, str6, i6, str7, str4);
        }

        /* renamed from: component1, reason: from getter */
        public final int getX() {
            return this.x;
        }

        /* renamed from: component2, reason: from getter */
        public final int getY() {
            return this.y;
        }

        /* renamed from: component3, reason: from getter */
        public final String getFieldKey() {
            return this.fieldKey;
        }

        /* renamed from: component4, reason: from getter */
        public final String getFixedLabel() {
            return this.fixedLabel;
        }

        /* renamed from: component5, reason: from getter */
        public final int getSize() {
            return this.size;
        }

        /* renamed from: component6, reason: from getter */
        public final String getFace() {
            return this.face;
        }

        /* renamed from: component7, reason: from getter */
        public final String getColorName() {
            return this.colorName;
        }

        public final TextCall copy(int x, int y, String fieldKey, String fixedLabel, int size, String face, String colorName) {
            Intrinsics.checkNotNullParameter(face, "face");
            Intrinsics.checkNotNullParameter(colorName, "colorName");
            return new TextCall(x, y, fieldKey, fixedLabel, size, face, colorName);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof TextCall)) {
                return false;
            }
            TextCall textCall = (TextCall) other;
            return this.x == textCall.x && this.y == textCall.y && Intrinsics.areEqual(this.fieldKey, textCall.fieldKey) && Intrinsics.areEqual(this.fixedLabel, textCall.fixedLabel) && this.size == textCall.size && Intrinsics.areEqual(this.face, textCall.face) && Intrinsics.areEqual(this.colorName, textCall.colorName);
        }

        public int hashCode() {
            int i = ((this.x * 31) + this.y) * 31;
            String str = this.fieldKey;
            int iHashCode = (i + (str == null ? 0 : str.hashCode())) * 31;
            String str2 = this.fixedLabel;
            return ((((((iHashCode + (str2 != null ? str2.hashCode() : 0)) * 31) + this.size) * 31) + this.face.hashCode()) * 31) + this.colorName.hashCode();
        }

        public String toString() {
            return "TextCall(x=" + this.x + ", y=" + this.y + ", fieldKey=" + this.fieldKey + ", fixedLabel=" + this.fixedLabel + ", size=" + this.size + ", face=" + this.face + ", colorName=" + this.colorName + ")";
        }

        public TextCall(int i, int i2, String str, String str2, int i3, String face, String colorName) {
            Intrinsics.checkNotNullParameter(face, "face");
            Intrinsics.checkNotNullParameter(colorName, "colorName");
            this.x = i;
            this.y = i2;
            this.fieldKey = str;
            this.fixedLabel = str2;
            this.size = i3;
            this.face = face;
            this.colorName = colorName;
        }

        public final int getX() {
            return this.x;
        }

        public final int getY() {
            return this.y;
        }

        public final String getFieldKey() {
            return this.fieldKey;
        }

        public final String getFixedLabel() {
            return this.fixedLabel;
        }

        public final int getSize() {
            return this.size;
        }

        public final String getFace() {
            return this.face;
        }

        public final String getColorName() {
            return this.colorName;
        }
    }

    /* compiled from: RenderScriptTextLayoutParser.kt */
    @Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\f\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\b\u0082\b\u0018\u00002\u00020\u0001B%\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\f\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006¢\u0006\u0004\b\b\u0010\tJ\t\u0010\u000f\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0010\u001a\u00020\u0003HÆ\u0003J\u000f\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006HÆ\u0003J-\u0010\u0012\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\u000e\b\u0002\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006HÆ\u0001J\u0013\u0010\u0013\u001a\u00020\u00142\b\u0010\u0015\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0016\u001a\u00020\u0003HÖ\u0001J\t\u0010\u0017\u001a\u00020\u0018HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\u000bR\u0017\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000e¨\u0006\u0019"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/RenderScriptTextLayoutParser$TextGroup;", "", "sceneIndex", "", "phase", "calls", "", "Lcom/vitrinevideo/engine/interpreter/RenderScriptTextLayoutParser$TextCall;", "<init>", "(IILjava/util/List;)V", "getSceneIndex", "()I", "getPhase", "getCalls", "()Ljava/util/List;", "component1", "component2", "component3", "copy", "equals", "", "other", "hashCode", "toString", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    private static final /* data */ class TextGroup {
        private final List<TextCall> calls;
        private final int phase;
        private final int sceneIndex;

        /* JADX WARN: Multi-variable type inference failed */
        public static /* synthetic */ TextGroup copy$default(TextGroup textGroup, int i, int i2, List list, int i3, Object obj) {
            if ((i3 & 1) != 0) {
                i = textGroup.sceneIndex;
            }
            if ((i3 & 2) != 0) {
                i2 = textGroup.phase;
            }
            if ((i3 & 4) != 0) {
                list = textGroup.calls;
            }
            return textGroup.copy(i, i2, list);
        }

        /* renamed from: component1, reason: from getter */
        public final int getSceneIndex() {
            return this.sceneIndex;
        }

        /* renamed from: component2, reason: from getter */
        public final int getPhase() {
            return this.phase;
        }

        public final List<TextCall> component3() {
            return this.calls;
        }

        public final TextGroup copy(int sceneIndex, int phase, List<TextCall> calls) {
            Intrinsics.checkNotNullParameter(calls, "calls");
            return new TextGroup(sceneIndex, phase, calls);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof TextGroup)) {
                return false;
            }
            TextGroup textGroup = (TextGroup) other;
            return this.sceneIndex == textGroup.sceneIndex && this.phase == textGroup.phase && Intrinsics.areEqual(this.calls, textGroup.calls);
        }

        public int hashCode() {
            return (((this.sceneIndex * 31) + this.phase) * 31) + this.calls.hashCode();
        }

        public String toString() {
            return "TextGroup(sceneIndex=" + this.sceneIndex + ", phase=" + this.phase + ", calls=" + this.calls + ")";
        }

        public TextGroup(int i, int i2, List<TextCall> calls) {
            Intrinsics.checkNotNullParameter(calls, "calls");
            this.sceneIndex = i;
            this.phase = i2;
            this.calls = calls;
        }

        public final int getSceneIndex() {
            return this.sceneIndex;
        }

        public final int getPhase() {
            return this.phase;
        }

        public final List<TextCall> getCalls() {
            return this.calls;
        }
    }

    public final TextOverlaySpec parseTextOverlay(String script, List<SceneSpec> scenes, int width, int height) {
        Iterator it;
        Map<Integer, Pair<Integer, Integer>> map;
        boolean z;
        boolean z2;
        Intrinsics.checkNotNullParameter(script, "script");
        Intrinsics.checkNotNullParameter(scenes, "scenes");
        Map<String, String> colors = parseColors(script);
        List<TextGroup> groups = parseGroups(script);
        Map<Integer, Pair<Integer, Integer>> windows = parseWindows(script, groups);
        ArrayList arrayList = new ArrayList();
        Iterator it2 = groups.iterator();
        int i = 0;
        while (true) {
            String str = "#FFFFFF";
            if (!it2.hasNext()) {
                break;
            }
            Object next = it2.next();
            int i2 = i + 1;
            if (i < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            TextGroup textGroup = (TextGroup) next;
            Pair<Integer, Integer> pair = windows.get(Integer.valueOf(i));
            if (pair != null) {
                for (Iterator it3 = textGroup.getCalls().iterator(); it3.hasNext(); it3 = it3) {
                    TextCall textCall2 = (TextCall) it3.next();
                    String face = textCall2.getFace();
                    String str2 = C.SERIF_NAME;
                    if (!StringsKt.equals(face, C.SERIF_NAME, true)) {
                        str2 = "sans";
                    }
                    String str3 = str2;
                    String fieldKey = textCall2.getFieldKey();
                    if (fieldKey == null) {
                        String fixedLabel = textCall2.getFixedLabel();
                        Intrinsics.checkNotNull(fixedLabel);
                        String lowerCase = new Regex("[^A-Za-z0-9]+").replace(fixedLabel, "_").toLowerCase(Locale.ROOT);
                        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
                        fieldKey = "__label_" + lowerCase;
                    }
                    String str4 = fieldKey;
                    ArrayList arrayList2 = arrayList;
                    int iIntValue = pair.getFirst().intValue();
                    int iIntValue2 = pair.getSecond().intValue();
                    String fixedLabel2 = textCall2.getFixedLabel();
                    List listListOf = fixedLabel2 != null ? CollectionsKt.listOf(fixedLabel2) : null;
                    TextEntryAnim textEntryAnim = TextEntryAnim.FONDU;
                    int i3 = i2;
                    double y = textCall2.getY() + (textCall2.getSize() * 0.8d);
                    double x = textCall2.getX();
                    String str5 = colors.get(textCall2.getColorName());
                    String str6 = str5 == null ? str : str5;
                    if (Intrinsics.areEqual(textCall2.getFieldKey(), "whatsapp")) {
                        it = it2;
                        map = windows;
                        z = true;
                    } else {
                        String fixedLabel3 = textCall2.getFixedLabel();
                        if (fixedLabel3 != null) {
                            it = it2;
                            map = windows;
                            z = true;
                            if (StringsKt.contains$default((CharSequence) fixedLabel3, (CharSequence) "WhatsApp", false, 2, (Object) null)) {
                            }
                            arrayList2.add(new TextWindowSpec(iIntValue, iIntValue2, str4, listListOf, textEntryAnim, 8, 8, false, Double.valueOf(y), null, 2, null, null, str3, Double.valueOf(x), null, null, str6, null, z2, false, 0, AudioStats.AUDIO_AMPLITUDE_NONE, null, null, null, new TextStyleSpec(textCall2.getSize(), 624.0d, textCall2.getSize() * 1.15d, textCall2.getY() + (textCall2.getSize() * 0.8d), textCall2.getY() + (textCall2.getSize() * 0.8d), textCall2.getSize(), false, 64, null), null, null, null, null, null, null, null, null, null, null, false, null, null, AudioStats.AUDIO_AMPLITUDE_NONE, null, null, -67790208, 2047, null));
                            pair = pair;
                            i2 = i3;
                            windows = map;
                            it2 = it;
                            str = str;
                        } else {
                            it = it2;
                            map = windows;
                        }
                        z2 = false;
                        arrayList2.add(new TextWindowSpec(iIntValue, iIntValue2, str4, listListOf, textEntryAnim, 8, 8, false, Double.valueOf(y), null, 2, null, null, str3, Double.valueOf(x), null, null, str6, null, z2, false, 0, AudioStats.AUDIO_AMPLITUDE_NONE, null, null, null, new TextStyleSpec(textCall2.getSize(), 624.0d, textCall2.getSize() * 1.15d, textCall2.getY() + (textCall2.getSize() * 0.8d), textCall2.getY() + (textCall2.getSize() * 0.8d), textCall2.getSize(), false, 64, null), null, null, null, null, null, null, null, null, null, null, false, null, null, AudioStats.AUDIO_AMPLITUDE_NONE, null, null, -67790208, 2047, null));
                        pair = pair;
                        i2 = i3;
                        windows = map;
                        it2 = it;
                        str = str;
                    }
                    z2 = z;
                    arrayList2.add(new TextWindowSpec(iIntValue, iIntValue2, str4, listListOf, textEntryAnim, 8, 8, false, Double.valueOf(y), null, 2, null, null, str3, Double.valueOf(x), null, null, str6, null, z2, false, 0, AudioStats.AUDIO_AMPLITUDE_NONE, null, null, null, new TextStyleSpec(textCall2.getSize(), 624.0d, textCall2.getSize() * 1.15d, textCall2.getY() + (textCall2.getSize() * 0.8d), textCall2.getY() + (textCall2.getSize() * 0.8d), textCall2.getSize(), false, 64, null), null, null, null, null, null, null, null, null, null, null, false, null, null, AudioStats.AUDIO_AMPLITUDE_NONE, null, null, -67790208, 2047, null));
                    pair = pair;
                    i2 = i3;
                    windows = map;
                    it2 = it;
                    str = str;
                }
            }
            i = i2;
            windows = windows;
            it2 = it2;
        }
        if (arrayList.isEmpty()) {
            return null;
        }
        int ramp = parseRamp(script);
        String str7 = colors.get("cream");
        double d = height * 0.72d;
        return new TextOverlaySpec("sans", 400, "", null, null, null, str7 == null ? "#FFFFFF" : str7, null, null, new TextStyleSpec(48.0d, 624.0d, 56.0d, d, d, 48.0d, false, 64, null), null, null, new BandExportSpec(0, height), new TextReliefSpec("rgba(38,27,17,130)", AudioStats.AUDIO_AMPLITUDE_NONE, AudioStats.AUDIO_AMPLITUDE_NONE, AudioStats.AUDIO_AMPLITUDE_NONE, "rgba(38,27,17,130)", 1.0d), null, MapsKt.emptyMap(), MapsKt.emptyMap(), arrayList, ramp, null, null, null, null, null, null, null, false, null, null, 536347064, null);
    }

    public final List<VisualEffectSpec> parseEffects(String script, List<SceneSpec> scenes) {
        SceneSpec sceneSpec;
        Intrinsics.checkNotNullParameter(script, "script");
        Intrinsics.checkNotNullParameter(scenes, "scenes");
        List<TextGroup> groups = parseGroups(script);
        Map<Integer, Pair<Integer, Integer>> windows = parseWindows(script, groups);
        Scrim scrim = parseScrim(script);
        if (scrim == null) {
            return CollectionsKt.emptyList();
        }
        ArrayList arrayList = new ArrayList();
        int i = 0;
        for (Object obj : groups) {
            int i2 = i + 1;
            if (i < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            TextGroup textGroup = (TextGroup) obj;
            Pair<Integer, Integer> pair = windows.get(Integer.valueOf(i));
            if (pair != null && (sceneSpec = (SceneSpec) CollectionsKt.getOrNull(scenes, textGroup.getSceneIndex())) != null) {
                int startFrame = sceneSpec.getStartFrame();
                int endFrameExcluded = sceneSpec.getEndFrameExcluded();
                int iIntValue = pair.getFirst().intValue();
                if (startFrame > iIntValue || iIntValue >= endFrameExcluded) {
                    throw new IllegalArgumentException(("Texte hors scène: " + sceneSpec.getId() + " / " + pair.getFirst()).toString());
                }
                arrayList.add(new VisualEffectSpec(sceneSpec.getId() + "_scrim_" + textGroup.getPhase(), "ombre_portee_texte", EffectKind.SCRIM, pair.getFirst().intValue(), pair.getSecond().intValue(), null, null, null, null, null, null, null, null, AudioStats.AUDIO_AMPLITUDE_NONE, scrim.getCenterY(), scrim.getSpreadY(), scrim.getStrength(), scrim.getRampFrames(), null, 278496, null));
            }
            i = i2;
        }
        return arrayList;
    }

    private final Map<Integer, Pair<Integer, Integer>> parseWindows(String script, List<TextGroup> groups) {
        String next;
        Iterator<String> it = StringsKt.lineSequence(script).iterator();
        while (true) {
            if (!it.hasNext()) {
                next = null;
                break;
            }
            next = it.next();
            String str = next;
            if (StringsKt.contains$default((CharSequence) str, (CharSequence) "a,b=", false, 2, (Object) null) && StringsKt.contains$default((CharSequence) str, (CharSequence) "phase]", false, 2, (Object) null)) {
                break;
            }
        }
        String str2 = next;
        if (str2 != null) {
            script = str2;
        }
        List list = SequencesKt.toList(SequencesKt.map(Regex.findAll$default(pairPattern, script, 0, 2, null), new Function1() { // from class: com.vitrinevideo.engine.interpreter.RenderScriptTextLayoutParser$$ExternalSyntheticLambda0
            @Override // kotlin.jvm.functions.Function1
            public final Object invoke(Object obj) {
                return RenderScriptTextLayoutParser.parseWindows$lambda$6((MatchResult) obj);
            }
        }));
        IntRange indices = CollectionsKt.getIndices(groups);
        LinkedHashMap linkedHashMap = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(indices, 10)), 16));
        for (Integer num : indices) {
            LinkedHashMap linkedHashMap2 = linkedHashMap;
            int iIntValue = num.intValue();
            linkedHashMap2.put(num, (Pair) ((iIntValue < 0 || iIntValue >= list.size()) ? TuplesKt.to(0, 0) : list.get(iIntValue)));
        }
        return linkedHashMap;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Pair parseWindows$lambda$6(MatchResult m) {
        Intrinsics.checkNotNullParameter(m, "m");
        return TuplesKt.to(Integer.valueOf(Integer.parseInt(m.getGroupValues().get(1))), Integer.valueOf(Integer.parseInt(m.getGroupValues().get(2))));
    }

    private final List<TextGroup> parseGroups(String script) {
        ArrayList arrayList = new ArrayList();
        Integer numValueOf = null;
        int i = 0;
        for (String str : StringsKt.lineSequence(script)) {
            MatchResult matchResultFind$default = Regex.find$default(sceneLine, str, 0, 2, null);
            if (matchResultFind$default != null) {
                numValueOf = Integer.valueOf(Integer.parseInt(matchResultFind$default.getGroupValues().get(1)));
            }
            if (phaseZero.containsMatchIn(str)) {
                i = 0;
            } else if (StringsKt.startsWith$default(StringsKt.trimStart((CharSequence) str).toString(), "else:text(", false, 2, (Object) null)) {
                i = 1;
            }
            List list = SequencesKt.toList(SequencesKt.map(Regex.findAll$default(textCall, str, 0, 2, null), new Function1() { // from class: com.vitrinevideo.engine.interpreter.RenderScriptTextLayoutParser$$ExternalSyntheticLambda1
                @Override // kotlin.jvm.functions.Function1
                public final Object invoke(Object obj) {
                    return RenderScriptTextLayoutParser.parseGroups$lambda$13((MatchResult) obj);
                }
            }));
            if (!list.isEmpty() && numValueOf != null) {
                arrayList.add(new TextGroup(numValueOf.intValue(), i, list));
            }
        }
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final TextCall parseGroups$lambda$13(MatchResult m) throws NumberFormatException {
        Intrinsics.checkNotNullParameter(m, "m");
        int i = Integer.parseInt(m.getGroupValues().get(1));
        int i2 = Integer.parseInt(m.getGroupValues().get(2));
        String str = m.getGroupValues().get(4);
        if (StringsKt.isBlank(str)) {
            str = null;
        }
        String str2 = str;
        String str3 = m.getGroupValues().get(5);
        String str4 = StringsKt.isBlank(str3) ? null : str3;
        int i3 = Integer.parseInt(m.getGroupValues().get(6));
        String str5 = m.getGroupValues().get(7);
        String str6 = m.getGroupValues().get(8);
        if (StringsKt.isBlank(str6)) {
            str6 = "cream";
        }
        return new TextCall(i, i2, str2, str4, i3, str5, str6);
    }

    private final Map<String, String> parseColors(String script) {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (MatchResult matchResult : Regex.findAll$default(colorDefinition, script, 0, 2, null)) {
            int iCoerceIn = RangesKt.coerceIn(Integer.parseInt(matchResult.getGroupValues().get(2)), 0, 255);
            int iCoerceIn2 = RangesKt.coerceIn(Integer.parseInt(matchResult.getGroupValues().get(3)), 0, 255);
            int iCoerceIn3 = RangesKt.coerceIn(Integer.parseInt(matchResult.getGroupValues().get(4)), 0, 255);
            String str = matchResult.getGroupValues().get(1);
            String str2 = String.format("#%02X%02X%02X", Arrays.copyOf(new Object[]{Integer.valueOf(iCoerceIn), Integer.valueOf(iCoerceIn2), Integer.valueOf(iCoerceIn3)}, 3));
            Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
            linkedHashMap.put(str, str2);
        }
        return linkedHashMap;
    }

    private final int parseRamp(String script) {
        String next;
        MatchResult matchResultFind$default;
        List<String> groupValues;
        String str;
        Iterator<String> it = StringsKt.lineSequence(script).iterator();
        while (true) {
            if (!it.hasNext()) {
                next = null;
                break;
            }
            next = it.next();
            if (StringsKt.contains$default((CharSequence) next, (CharSequence) "visibility=np.clip", false, 2, (Object) null)) {
                break;
            }
        }
        String str2 = next;
        if (str2 == null || (matchResultFind$default = Regex.find$default(new Regex("\\(i-a\\)/(\\d+)"), str2, 0, 2, null)) == null || (groupValues = matchResultFind$default.getGroupValues()) == null || (str = groupValues.get(1)) == null) {
            return 8;
        }
        return Integer.parseInt(str);
    }

    /* compiled from: RenderScriptTextLayoutParser.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u000e\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\b\u0082\b\u0018\u00002\u00020\u0001B'\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0004\b\b\u0010\tJ\t\u0010\u0010\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0011\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0012\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0013\u001a\u00020\u0007HÆ\u0003J1\u0010\u0014\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u0007HÆ\u0001J\u0013\u0010\u0015\u001a\u00020\u00162\b\u0010\u0017\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0018\u001a\u00020\u0007HÖ\u0001J\t\u0010\u0019\u001a\u00020\u001aHÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\u000bR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000bR\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000f¨\u0006\u001b"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/RenderScriptTextLayoutParser$Scrim;", "", "centerY", "", "spreadY", "strength", "rampFrames", "", "<init>", "(DDDI)V", "getCenterY", "()D", "getSpreadY", "getStrength", "getRampFrames", "()I", "component1", "component2", "component3", "component4", "copy", "equals", "", "other", "hashCode", "toString", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    private static final /* data */ class Scrim {
        private final double centerY;
        private final int rampFrames;
        private final double spreadY;
        private final double strength;

        /* renamed from: component1, reason: from getter */
        public final double getCenterY() {
            return this.centerY;
        }

        /* renamed from: component2, reason: from getter */
        public final double getSpreadY() {
            return this.spreadY;
        }

        /* renamed from: component3, reason: from getter */
        public final double getStrength() {
            return this.strength;
        }

        /* renamed from: component4, reason: from getter */
        public final int getRampFrames() {
            return this.rampFrames;
        }

        public final Scrim copy(double centerY, double spreadY, double strength, int rampFrames) {
            return new Scrim(centerY, spreadY, strength, rampFrames);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Scrim)) {
                return false;
            }
            Scrim scrim = (Scrim) other;
            return Double.compare(this.centerY, scrim.centerY) == 0 && Double.compare(this.spreadY, scrim.spreadY) == 0 && Double.compare(this.strength, scrim.strength) == 0 && this.rampFrames == scrim.rampFrames;
        }

        public int hashCode() {
            return (((((EngineConfig$$ExternalSyntheticBackport0.m(this.centerY) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.spreadY)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.strength)) * 31) + this.rampFrames;
        }

        public String toString() {
            return "Scrim(centerY=" + this.centerY + ", spreadY=" + this.spreadY + ", strength=" + this.strength + ", rampFrames=" + this.rampFrames + ")";
        }

        public Scrim(double d, double d2, double d3, int i) {
            this.centerY = d;
            this.spreadY = d2;
            this.strength = d3;
            this.rampFrames = i;
        }

        public final double getCenterY() {
            return this.centerY;
        }

        public final int getRampFrames() {
            return this.rampFrames;
        }

        public final double getSpreadY() {
            return this.spreadY;
        }

        public final double getStrength() {
            return this.strength;
        }
    }

    private final Scrim parseScrim(String script) {
        String next;
        String str;
        MatchResult matchResultFind$default;
        List<String> groupValues;
        String str2;
        Double doubleOrNull;
        Iterator<String> it = StringsKt.lineSequence(script).iterator();
        while (true) {
            if (!it.hasNext()) {
                next = null;
                break;
            }
            next = it.next();
            String str3 = next;
            if (StringsKt.contains$default((CharSequence) str3, (CharSequence) "visibility", false, 2, (Object) null) && StringsKt.contains$default((CharSequence) str3, (CharSequence) "np.exp", false, 2, (Object) null)) {
                break;
            }
        }
        String str4 = next;
        if (str4 == null || (matchResultFind$default = Regex.find$default(new Regex("1-([0-9.]+)\\*visibility"), (str = str4), 0, 2, null)) == null || (groupValues = matchResultFind$default.getGroupValues()) == null || (str2 = groupValues.get(1)) == null || (doubleOrNull = StringsKt.toDoubleOrNull(str2)) == null) {
            return null;
        }
        double dDoubleValue = doubleOrNull.doubleValue();
        MatchResult matchResultFind$default2 = Regex.find$default(new Regex("yy-([0-9.]+)\\)/([0-9.]+)"), str, 0, 2, null);
        if (matchResultFind$default2 == null) {
            return null;
        }
        return new Scrim(Double.parseDouble(matchResultFind$default2.getGroupValues().get(1)), Double.parseDouble(matchResultFind$default2.getGroupValues().get(2)), dDoubleValue, parseRamp(script));
    }
}
