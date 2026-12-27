package com.vitrinevideo.engine.interpreter;

import androidx.media3.extractor.text.ttml.TtmlNode;
import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import java.util.List;
import java.util.Map;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u0000f\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010$\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0006\n\u0002\b\u0006\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\bP\b\u0086\b\u0018\u00002\u00020\u0001Bé\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0007\u001a\u00020\u0003\u0012\u0014\b\u0002\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\t\u0012\u0014\b\u0002\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\t\u0012\u0006\u0010\u000b\u001a\u00020\u0003\u0012\b\b\u0002\u0010\f\u001a\u00020\u0003\u0012\b\b\u0002\u0010\r\u001a\u00020\u0003\u0012\u0006\u0010\u000e\u001a\u00020\u000f\u0012\b\u0010\u0010\u001a\u0004\u0018\u00010\u000f\u0012\b\u0010\u0011\u001a\u0004\u0018\u00010\u0005\u0012\u0006\u0010\u0012\u001a\u00020\u0013\u0012\u0006\u0010\u0014\u001a\u00020\u0015\u0012\b\u0010\u0016\u001a\u0004\u0018\u00010\u0017\u0012\u0018\u0010\u0018\u001a\u0014\u0012\u0004\u0012\u00020\u0003\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00030\u00190\t\u0012\u0012\u0010\u001a\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00050\t\u0012\f\u0010\u001b\u001a\b\u0012\u0004\u0012\u00020\u001c0\u0019\u0012\b\b\u0002\u0010\u001d\u001a\u00020\u0005\u0012\n\b\u0002\u0010\u001e\u001a\u0004\u0018\u00010\u0003\u0012\n\b\u0002\u0010\u001f\u001a\u0004\u0018\u00010 \u0012\n\b\u0002\u0010!\u001a\u0004\u0018\u00010 \u0012\n\b\u0002\u0010\"\u001a\u0004\u0018\u00010 \u0012\n\b\u0002\u0010#\u001a\u0004\u0018\u00010\u0003\u0012\b\b\u0002\u0010$\u001a\u00020\u0003\u0012\n\b\u0002\u0010%\u001a\u0004\u0018\u00010 \u0012\b\b\u0002\u0010&\u001a\u00020'\u0012\u000e\b\u0002\u0010(\u001a\b\u0012\u0004\u0012\u00020)0\u0019\u0012\u000e\b\u0002\u0010*\u001a\b\u0012\u0004\u0012\u00020+0\u0019¢\u0006\u0004\b,\u0010-J\t\u0010X\u001a\u00020\u0003HÆ\u0003J\t\u0010Y\u001a\u00020\u0005HÆ\u0003J\t\u0010Z\u001a\u00020\u0003HÆ\u0003J\t\u0010[\u001a\u00020\u0003HÆ\u0003J\u0015\u0010\\\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\tHÆ\u0003J\u0015\u0010]\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\tHÆ\u0003J\t\u0010^\u001a\u00020\u0003HÆ\u0003J\t\u0010_\u001a\u00020\u0003HÆ\u0003J\t\u0010`\u001a\u00020\u0003HÆ\u0003J\t\u0010a\u001a\u00020\u000fHÆ\u0003J\u000b\u0010b\u001a\u0004\u0018\u00010\u000fHÆ\u0003J\u0010\u0010c\u001a\u0004\u0018\u00010\u0005HÆ\u0003¢\u0006\u0002\u0010>J\t\u0010d\u001a\u00020\u0013HÆ\u0003J\t\u0010e\u001a\u00020\u0015HÆ\u0003J\u000b\u0010f\u001a\u0004\u0018\u00010\u0017HÆ\u0003J\u001b\u0010g\u001a\u0014\u0012\u0004\u0012\u00020\u0003\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00030\u00190\tHÆ\u0003J\u0015\u0010h\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00050\tHÆ\u0003J\u000f\u0010i\u001a\b\u0012\u0004\u0012\u00020\u001c0\u0019HÆ\u0003J\t\u0010j\u001a\u00020\u0005HÆ\u0003J\u000b\u0010k\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\u0010\u0010l\u001a\u0004\u0018\u00010 HÆ\u0003¢\u0006\u0002\u0010MJ\u0010\u0010m\u001a\u0004\u0018\u00010 HÆ\u0003¢\u0006\u0002\u0010MJ\u0010\u0010n\u001a\u0004\u0018\u00010 HÆ\u0003¢\u0006\u0002\u0010MJ\u000b\u0010o\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\t\u0010p\u001a\u00020\u0003HÆ\u0003J\u0010\u0010q\u001a\u0004\u0018\u00010 HÆ\u0003¢\u0006\u0002\u0010MJ\t\u0010r\u001a\u00020'HÆ\u0003J\u000f\u0010s\u001a\b\u0012\u0004\u0012\u00020)0\u0019HÆ\u0003J\u000f\u0010t\u001a\b\u0012\u0004\u0012\u00020+0\u0019HÆ\u0003J\u008a\u0003\u0010u\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00032\b\b\u0002\u0010\u0007\u001a\u00020\u00032\u0014\b\u0002\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\t2\u0014\b\u0002\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\t2\b\b\u0002\u0010\u000b\u001a\u00020\u00032\b\b\u0002\u0010\f\u001a\u00020\u00032\b\b\u0002\u0010\r\u001a\u00020\u00032\b\b\u0002\u0010\u000e\u001a\u00020\u000f2\n\b\u0002\u0010\u0010\u001a\u0004\u0018\u00010\u000f2\n\b\u0002\u0010\u0011\u001a\u0004\u0018\u00010\u00052\b\b\u0002\u0010\u0012\u001a\u00020\u00132\b\b\u0002\u0010\u0014\u001a\u00020\u00152\n\b\u0002\u0010\u0016\u001a\u0004\u0018\u00010\u00172\u001a\b\u0002\u0010\u0018\u001a\u0014\u0012\u0004\u0012\u00020\u0003\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00030\u00190\t2\u0014\b\u0002\u0010\u001a\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00050\t2\u000e\b\u0002\u0010\u001b\u001a\b\u0012\u0004\u0012\u00020\u001c0\u00192\b\b\u0002\u0010\u001d\u001a\u00020\u00052\n\b\u0002\u0010\u001e\u001a\u0004\u0018\u00010\u00032\n\b\u0002\u0010\u001f\u001a\u0004\u0018\u00010 2\n\b\u0002\u0010!\u001a\u0004\u0018\u00010 2\n\b\u0002\u0010\"\u001a\u0004\u0018\u00010 2\n\b\u0002\u0010#\u001a\u0004\u0018\u00010\u00032\b\b\u0002\u0010$\u001a\u00020\u00032\n\b\u0002\u0010%\u001a\u0004\u0018\u00010 2\b\b\u0002\u0010&\u001a\u00020'2\u000e\b\u0002\u0010(\u001a\b\u0012\u0004\u0012\u00020)0\u00192\u000e\b\u0002\u0010*\u001a\b\u0012\u0004\u0012\u00020+0\u0019HÆ\u0001¢\u0006\u0002\u0010vJ\u0013\u0010w\u001a\u00020'2\b\u0010x\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010y\u001a\u00020\u0005HÖ\u0001J\t\u0010z\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b.\u0010/R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b0\u00101R\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b2\u0010/R\u0011\u0010\u0007\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b3\u0010/R\u001d\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\t¢\u0006\b\n\u0000\u001a\u0004\b4\u00105R\u001d\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\t¢\u0006\b\n\u0000\u001a\u0004\b6\u00105R\u0011\u0010\u000b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b7\u0010/R\u0011\u0010\f\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b8\u0010/R\u0011\u0010\r\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b9\u0010/R\u0011\u0010\u000e\u001a\u00020\u000f¢\u0006\b\n\u0000\u001a\u0004\b:\u0010;R\u0013\u0010\u0010\u001a\u0004\u0018\u00010\u000f¢\u0006\b\n\u0000\u001a\u0004\b<\u0010;R\u0015\u0010\u0011\u001a\u0004\u0018\u00010\u0005¢\u0006\n\n\u0002\u0010?\u001a\u0004\b=\u0010>R\u0011\u0010\u0012\u001a\u00020\u0013¢\u0006\b\n\u0000\u001a\u0004\b@\u0010AR\u0011\u0010\u0014\u001a\u00020\u0015¢\u0006\b\n\u0000\u001a\u0004\bB\u0010CR\u0013\u0010\u0016\u001a\u0004\u0018\u00010\u0017¢\u0006\b\n\u0000\u001a\u0004\bD\u0010ER#\u0010\u0018\u001a\u0014\u0012\u0004\u0012\u00020\u0003\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00030\u00190\t¢\u0006\b\n\u0000\u001a\u0004\bF\u00105R\u001d\u0010\u001a\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00050\t¢\u0006\b\n\u0000\u001a\u0004\bG\u00105R\u0017\u0010\u001b\u001a\b\u0012\u0004\u0012\u00020\u001c0\u0019¢\u0006\b\n\u0000\u001a\u0004\bH\u0010IR\u0011\u0010\u001d\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\bJ\u00101R\u0013\u0010\u001e\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\bK\u0010/R\u0015\u0010\u001f\u001a\u0004\u0018\u00010 ¢\u0006\n\n\u0002\u0010N\u001a\u0004\bL\u0010MR\u0015\u0010!\u001a\u0004\u0018\u00010 ¢\u0006\n\n\u0002\u0010N\u001a\u0004\bO\u0010MR\u0015\u0010\"\u001a\u0004\u0018\u00010 ¢\u0006\n\n\u0002\u0010N\u001a\u0004\bP\u0010MR\u0013\u0010#\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\bQ\u0010/R\u0011\u0010$\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\bR\u0010/R\u0015\u0010%\u001a\u0004\u0018\u00010 ¢\u0006\n\n\u0002\u0010N\u001a\u0004\bS\u0010MR\u0011\u0010&\u001a\u00020'¢\u0006\b\n\u0000\u001a\u0004\bT\u0010UR\u0017\u0010(\u001a\b\u0012\u0004\u0012\u00020)0\u0019¢\u0006\b\n\u0000\u001a\u0004\bV\u0010IR\u0017\u0010*\u001a\b\u0012\u0004\u0012\u00020+0\u0019¢\u0006\b\n\u0000\u001a\u0004\bW\u0010I¨\u0006{"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/TextOverlaySpec;", "", TtmlNode.ATTR_TTS_FONT_FAMILY, "", TtmlNode.ATTR_TTS_FONT_WEIGHT, "", "fontRelativePath", "fontSha256", "extraFontPaths", "", "extraFontSha256s", "colorHex", "alignment", "absentPriceRule", "defaultStyle", "Lcom/vitrinevideo/engine/interpreter/TextStyleSpec;", "endSectionStyle", "endSectionStartFrame", "exportBand", "Lcom/vitrinevideo/engine/interpreter/BandExportSpec;", "relief", "Lcom/vitrinevideo/engine/interpreter/TextReliefSpec;", "wave", "Lcom/vitrinevideo/engine/interpreter/WaveSpec;", "fieldBindings", "", "maxLinesByField", "windows", "Lcom/vitrinevideo/engine/interpreter/TextWindowSpec;", "fadeFrames", "outlineColorHex", "outlineWidthPx", "", "shadowOffsetYPx", "defaultTextY", "accentColorHex", "caseMode", "strikethroughWidthPx", "conditionOnlyIfNonEmpty", "", "motionGroups", "Lcom/vitrinevideo/engine/interpreter/TextMotionGroupSpec;", "decorations", "Lcom/vitrinevideo/engine/interpreter/TextDecorationSpec;", "<init>", "(Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;Ljava/util/Map;Ljava/util/Map;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lcom/vitrinevideo/engine/interpreter/TextStyleSpec;Lcom/vitrinevideo/engine/interpreter/TextStyleSpec;Ljava/lang/Integer;Lcom/vitrinevideo/engine/interpreter/BandExportSpec;Lcom/vitrinevideo/engine/interpreter/TextReliefSpec;Lcom/vitrinevideo/engine/interpreter/WaveSpec;Ljava/util/Map;Ljava/util/Map;Ljava/util/List;ILjava/lang/String;Ljava/lang/Double;Ljava/lang/Double;Ljava/lang/Double;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Double;ZLjava/util/List;Ljava/util/List;)V", "getFontFamily", "()Ljava/lang/String;", "getFontWeight", "()I", "getFontRelativePath", "getFontSha256", "getExtraFontPaths", "()Ljava/util/Map;", "getExtraFontSha256s", "getColorHex", "getAlignment", "getAbsentPriceRule", "getDefaultStyle", "()Lcom/vitrinevideo/engine/interpreter/TextStyleSpec;", "getEndSectionStyle", "getEndSectionStartFrame", "()Ljava/lang/Integer;", "Ljava/lang/Integer;", "getExportBand", "()Lcom/vitrinevideo/engine/interpreter/BandExportSpec;", "getRelief", "()Lcom/vitrinevideo/engine/interpreter/TextReliefSpec;", "getWave", "()Lcom/vitrinevideo/engine/interpreter/WaveSpec;", "getFieldBindings", "getMaxLinesByField", "getWindows", "()Ljava/util/List;", "getFadeFrames", "getOutlineColorHex", "getOutlineWidthPx", "()Ljava/lang/Double;", "Ljava/lang/Double;", "getShadowOffsetYPx", "getDefaultTextY", "getAccentColorHex", "getCaseMode", "getStrikethroughWidthPx", "getConditionOnlyIfNonEmpty", "()Z", "getMotionGroups", "getDecorations", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "component11", "component12", "component13", "component14", "component15", "component16", "component17", "component18", "component19", "component20", "component21", "component22", "component23", "component24", "component25", "component26", "component27", "component28", "component29", "copy", "(Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;Ljava/util/Map;Ljava/util/Map;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lcom/vitrinevideo/engine/interpreter/TextStyleSpec;Lcom/vitrinevideo/engine/interpreter/TextStyleSpec;Ljava/lang/Integer;Lcom/vitrinevideo/engine/interpreter/BandExportSpec;Lcom/vitrinevideo/engine/interpreter/TextReliefSpec;Lcom/vitrinevideo/engine/interpreter/WaveSpec;Ljava/util/Map;Ljava/util/Map;Ljava/util/List;ILjava/lang/String;Ljava/lang/Double;Ljava/lang/Double;Ljava/lang/Double;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Double;ZLjava/util/List;Ljava/util/List;)Lcom/vitrinevideo/engine/interpreter/TextOverlaySpec;", "equals", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class TextOverlaySpec {
    private final String absentPriceRule;
    private final String accentColorHex;
    private final String alignment;
    private final String caseMode;
    private final String colorHex;
    private final boolean conditionOnlyIfNonEmpty;
    private final List<TextDecorationSpec> decorations;
    private final TextStyleSpec defaultStyle;
    private final Double defaultTextY;
    private final Integer endSectionStartFrame;
    private final TextStyleSpec endSectionStyle;
    private final BandExportSpec exportBand;
    private final Map<String, String> extraFontPaths;
    private final Map<String, String> extraFontSha256s;
    private final int fadeFrames;
    private final Map<String, List<String>> fieldBindings;
    private final String fontFamily;
    private final String fontRelativePath;
    private final String fontSha256;
    private final int fontWeight;
    private final Map<String, Integer> maxLinesByField;
    private final List<TextMotionGroupSpec> motionGroups;
    private final String outlineColorHex;
    private final Double outlineWidthPx;
    private final TextReliefSpec relief;
    private final Double shadowOffsetYPx;
    private final Double strikethroughWidthPx;
    private final WaveSpec wave;
    private final List<TextWindowSpec> windows;

    /* renamed from: component1, reason: from getter */
    public final String getFontFamily() {
        return this.fontFamily;
    }

    /* renamed from: component10, reason: from getter */
    public final TextStyleSpec getDefaultStyle() {
        return this.defaultStyle;
    }

    /* renamed from: component11, reason: from getter */
    public final TextStyleSpec getEndSectionStyle() {
        return this.endSectionStyle;
    }

    /* renamed from: component12, reason: from getter */
    public final Integer getEndSectionStartFrame() {
        return this.endSectionStartFrame;
    }

    /* renamed from: component13, reason: from getter */
    public final BandExportSpec getExportBand() {
        return this.exportBand;
    }

    /* renamed from: component14, reason: from getter */
    public final TextReliefSpec getRelief() {
        return this.relief;
    }

    /* renamed from: component15, reason: from getter */
    public final WaveSpec getWave() {
        return this.wave;
    }

    public final Map<String, List<String>> component16() {
        return this.fieldBindings;
    }

    public final Map<String, Integer> component17() {
        return this.maxLinesByField;
    }

    public final List<TextWindowSpec> component18() {
        return this.windows;
    }

    /* renamed from: component19, reason: from getter */
    public final int getFadeFrames() {
        return this.fadeFrames;
    }

    /* renamed from: component2, reason: from getter */
    public final int getFontWeight() {
        return this.fontWeight;
    }

    /* renamed from: component20, reason: from getter */
    public final String getOutlineColorHex() {
        return this.outlineColorHex;
    }

    /* renamed from: component21, reason: from getter */
    public final Double getOutlineWidthPx() {
        return this.outlineWidthPx;
    }

    /* renamed from: component22, reason: from getter */
    public final Double getShadowOffsetYPx() {
        return this.shadowOffsetYPx;
    }

    /* renamed from: component23, reason: from getter */
    public final Double getDefaultTextY() {
        return this.defaultTextY;
    }

    /* renamed from: component24, reason: from getter */
    public final String getAccentColorHex() {
        return this.accentColorHex;
    }

    /* renamed from: component25, reason: from getter */
    public final String getCaseMode() {
        return this.caseMode;
    }

    /* renamed from: component26, reason: from getter */
    public final Double getStrikethroughWidthPx() {
        return this.strikethroughWidthPx;
    }

    /* renamed from: component27, reason: from getter */
    public final boolean getConditionOnlyIfNonEmpty() {
        return this.conditionOnlyIfNonEmpty;
    }

    public final List<TextMotionGroupSpec> component28() {
        return this.motionGroups;
    }

    public final List<TextDecorationSpec> component29() {
        return this.decorations;
    }

    /* renamed from: component3, reason: from getter */
    public final String getFontRelativePath() {
        return this.fontRelativePath;
    }

    /* renamed from: component4, reason: from getter */
    public final String getFontSha256() {
        return this.fontSha256;
    }

    public final Map<String, String> component5() {
        return this.extraFontPaths;
    }

    public final Map<String, String> component6() {
        return this.extraFontSha256s;
    }

    /* renamed from: component7, reason: from getter */
    public final String getColorHex() {
        return this.colorHex;
    }

    /* renamed from: component8, reason: from getter */
    public final String getAlignment() {
        return this.alignment;
    }

    /* renamed from: component9, reason: from getter */
    public final String getAbsentPriceRule() {
        return this.absentPriceRule;
    }

    public final TextOverlaySpec copy(String fontFamily, int fontWeight, String fontRelativePath, String fontSha256, Map<String, String> extraFontPaths, Map<String, String> extraFontSha256s, String colorHex, String alignment, String absentPriceRule, TextStyleSpec defaultStyle, TextStyleSpec endSectionStyle, Integer endSectionStartFrame, BandExportSpec exportBand, TextReliefSpec relief, WaveSpec wave, Map<String, ? extends List<String>> fieldBindings, Map<String, Integer> maxLinesByField, List<TextWindowSpec> windows, int fadeFrames, String outlineColorHex, Double outlineWidthPx, Double shadowOffsetYPx, Double defaultTextY, String accentColorHex, String caseMode, Double strikethroughWidthPx, boolean conditionOnlyIfNonEmpty, List<TextMotionGroupSpec> motionGroups, List<TextDecorationSpec> decorations) {
        Intrinsics.checkNotNullParameter(fontFamily, "fontFamily");
        Intrinsics.checkNotNullParameter(fontRelativePath, "fontRelativePath");
        Intrinsics.checkNotNullParameter(fontSha256, "fontSha256");
        Intrinsics.checkNotNullParameter(extraFontPaths, "extraFontPaths");
        Intrinsics.checkNotNullParameter(extraFontSha256s, "extraFontSha256s");
        Intrinsics.checkNotNullParameter(colorHex, "colorHex");
        Intrinsics.checkNotNullParameter(alignment, "alignment");
        Intrinsics.checkNotNullParameter(absentPriceRule, "absentPriceRule");
        Intrinsics.checkNotNullParameter(defaultStyle, "defaultStyle");
        Intrinsics.checkNotNullParameter(exportBand, "exportBand");
        Intrinsics.checkNotNullParameter(relief, "relief");
        Intrinsics.checkNotNullParameter(fieldBindings, "fieldBindings");
        Intrinsics.checkNotNullParameter(maxLinesByField, "maxLinesByField");
        Intrinsics.checkNotNullParameter(windows, "windows");
        Intrinsics.checkNotNullParameter(caseMode, "caseMode");
        Intrinsics.checkNotNullParameter(motionGroups, "motionGroups");
        Intrinsics.checkNotNullParameter(decorations, "decorations");
        return new TextOverlaySpec(fontFamily, fontWeight, fontRelativePath, fontSha256, extraFontPaths, extraFontSha256s, colorHex, alignment, absentPriceRule, defaultStyle, endSectionStyle, endSectionStartFrame, exportBand, relief, wave, fieldBindings, maxLinesByField, windows, fadeFrames, outlineColorHex, outlineWidthPx, shadowOffsetYPx, defaultTextY, accentColorHex, caseMode, strikethroughWidthPx, conditionOnlyIfNonEmpty, motionGroups, decorations);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TextOverlaySpec)) {
            return false;
        }
        TextOverlaySpec textOverlaySpec = (TextOverlaySpec) other;
        return Intrinsics.areEqual(this.fontFamily, textOverlaySpec.fontFamily) && this.fontWeight == textOverlaySpec.fontWeight && Intrinsics.areEqual(this.fontRelativePath, textOverlaySpec.fontRelativePath) && Intrinsics.areEqual(this.fontSha256, textOverlaySpec.fontSha256) && Intrinsics.areEqual(this.extraFontPaths, textOverlaySpec.extraFontPaths) && Intrinsics.areEqual(this.extraFontSha256s, textOverlaySpec.extraFontSha256s) && Intrinsics.areEqual(this.colorHex, textOverlaySpec.colorHex) && Intrinsics.areEqual(this.alignment, textOverlaySpec.alignment) && Intrinsics.areEqual(this.absentPriceRule, textOverlaySpec.absentPriceRule) && Intrinsics.areEqual(this.defaultStyle, textOverlaySpec.defaultStyle) && Intrinsics.areEqual(this.endSectionStyle, textOverlaySpec.endSectionStyle) && Intrinsics.areEqual(this.endSectionStartFrame, textOverlaySpec.endSectionStartFrame) && Intrinsics.areEqual(this.exportBand, textOverlaySpec.exportBand) && Intrinsics.areEqual(this.relief, textOverlaySpec.relief) && Intrinsics.areEqual(this.wave, textOverlaySpec.wave) && Intrinsics.areEqual(this.fieldBindings, textOverlaySpec.fieldBindings) && Intrinsics.areEqual(this.maxLinesByField, textOverlaySpec.maxLinesByField) && Intrinsics.areEqual(this.windows, textOverlaySpec.windows) && this.fadeFrames == textOverlaySpec.fadeFrames && Intrinsics.areEqual(this.outlineColorHex, textOverlaySpec.outlineColorHex) && Intrinsics.areEqual((Object) this.outlineWidthPx, (Object) textOverlaySpec.outlineWidthPx) && Intrinsics.areEqual((Object) this.shadowOffsetYPx, (Object) textOverlaySpec.shadowOffsetYPx) && Intrinsics.areEqual((Object) this.defaultTextY, (Object) textOverlaySpec.defaultTextY) && Intrinsics.areEqual(this.accentColorHex, textOverlaySpec.accentColorHex) && Intrinsics.areEqual(this.caseMode, textOverlaySpec.caseMode) && Intrinsics.areEqual((Object) this.strikethroughWidthPx, (Object) textOverlaySpec.strikethroughWidthPx) && this.conditionOnlyIfNonEmpty == textOverlaySpec.conditionOnlyIfNonEmpty && Intrinsics.areEqual(this.motionGroups, textOverlaySpec.motionGroups) && Intrinsics.areEqual(this.decorations, textOverlaySpec.decorations);
    }

    public int hashCode() {
        int iHashCode = ((((((((((((((((((this.fontFamily.hashCode() * 31) + this.fontWeight) * 31) + this.fontRelativePath.hashCode()) * 31) + this.fontSha256.hashCode()) * 31) + this.extraFontPaths.hashCode()) * 31) + this.extraFontSha256s.hashCode()) * 31) + this.colorHex.hashCode()) * 31) + this.alignment.hashCode()) * 31) + this.absentPriceRule.hashCode()) * 31) + this.defaultStyle.hashCode()) * 31;
        TextStyleSpec textStyleSpec = this.endSectionStyle;
        int iHashCode2 = (iHashCode + (textStyleSpec == null ? 0 : textStyleSpec.hashCode())) * 31;
        Integer num = this.endSectionStartFrame;
        int iHashCode3 = (((((iHashCode2 + (num == null ? 0 : num.hashCode())) * 31) + this.exportBand.hashCode()) * 31) + this.relief.hashCode()) * 31;
        WaveSpec waveSpec = this.wave;
        int iHashCode4 = (((((((((iHashCode3 + (waveSpec == null ? 0 : waveSpec.hashCode())) * 31) + this.fieldBindings.hashCode()) * 31) + this.maxLinesByField.hashCode()) * 31) + this.windows.hashCode()) * 31) + this.fadeFrames) * 31;
        String str = this.outlineColorHex;
        int iHashCode5 = (iHashCode4 + (str == null ? 0 : str.hashCode())) * 31;
        Double d = this.outlineWidthPx;
        int iHashCode6 = (iHashCode5 + (d == null ? 0 : d.hashCode())) * 31;
        Double d2 = this.shadowOffsetYPx;
        int iHashCode7 = (iHashCode6 + (d2 == null ? 0 : d2.hashCode())) * 31;
        Double d3 = this.defaultTextY;
        int iHashCode8 = (iHashCode7 + (d3 == null ? 0 : d3.hashCode())) * 31;
        String str2 = this.accentColorHex;
        int iHashCode9 = (((iHashCode8 + (str2 == null ? 0 : str2.hashCode())) * 31) + this.caseMode.hashCode()) * 31;
        Double d4 = this.strikethroughWidthPx;
        return ((((((iHashCode9 + (d4 != null ? d4.hashCode() : 0)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.conditionOnlyIfNonEmpty)) * 31) + this.motionGroups.hashCode()) * 31) + this.decorations.hashCode();
    }

    public String toString() {
        return "TextOverlaySpec(fontFamily=" + this.fontFamily + ", fontWeight=" + this.fontWeight + ", fontRelativePath=" + this.fontRelativePath + ", fontSha256=" + this.fontSha256 + ", extraFontPaths=" + this.extraFontPaths + ", extraFontSha256s=" + this.extraFontSha256s + ", colorHex=" + this.colorHex + ", alignment=" + this.alignment + ", absentPriceRule=" + this.absentPriceRule + ", defaultStyle=" + this.defaultStyle + ", endSectionStyle=" + this.endSectionStyle + ", endSectionStartFrame=" + this.endSectionStartFrame + ", exportBand=" + this.exportBand + ", relief=" + this.relief + ", wave=" + this.wave + ", fieldBindings=" + this.fieldBindings + ", maxLinesByField=" + this.maxLinesByField + ", windows=" + this.windows + ", fadeFrames=" + this.fadeFrames + ", outlineColorHex=" + this.outlineColorHex + ", outlineWidthPx=" + this.outlineWidthPx + ", shadowOffsetYPx=" + this.shadowOffsetYPx + ", defaultTextY=" + this.defaultTextY + ", accentColorHex=" + this.accentColorHex + ", caseMode=" + this.caseMode + ", strikethroughWidthPx=" + this.strikethroughWidthPx + ", conditionOnlyIfNonEmpty=" + this.conditionOnlyIfNonEmpty + ", motionGroups=" + this.motionGroups + ", decorations=" + this.decorations + ")";
    }

    /* JADX WARN: Multi-variable type inference failed */
    public TextOverlaySpec(String fontFamily, int i, String fontRelativePath, String fontSha256, Map<String, String> extraFontPaths, Map<String, String> extraFontSha256s, String colorHex, String alignment, String absentPriceRule, TextStyleSpec defaultStyle, TextStyleSpec textStyleSpec, Integer num, BandExportSpec exportBand, TextReliefSpec relief, WaveSpec waveSpec, Map<String, ? extends List<String>> fieldBindings, Map<String, Integer> maxLinesByField, List<TextWindowSpec> windows, int i2, String str, Double d, Double d2, Double d3, String str2, String caseMode, Double d4, boolean z, List<TextMotionGroupSpec> motionGroups, List<TextDecorationSpec> decorations) {
        Intrinsics.checkNotNullParameter(fontFamily, "fontFamily");
        Intrinsics.checkNotNullParameter(fontRelativePath, "fontRelativePath");
        Intrinsics.checkNotNullParameter(fontSha256, "fontSha256");
        Intrinsics.checkNotNullParameter(extraFontPaths, "extraFontPaths");
        Intrinsics.checkNotNullParameter(extraFontSha256s, "extraFontSha256s");
        Intrinsics.checkNotNullParameter(colorHex, "colorHex");
        Intrinsics.checkNotNullParameter(alignment, "alignment");
        Intrinsics.checkNotNullParameter(absentPriceRule, "absentPriceRule");
        Intrinsics.checkNotNullParameter(defaultStyle, "defaultStyle");
        Intrinsics.checkNotNullParameter(exportBand, "exportBand");
        Intrinsics.checkNotNullParameter(relief, "relief");
        Intrinsics.checkNotNullParameter(fieldBindings, "fieldBindings");
        Intrinsics.checkNotNullParameter(maxLinesByField, "maxLinesByField");
        Intrinsics.checkNotNullParameter(windows, "windows");
        Intrinsics.checkNotNullParameter(caseMode, "caseMode");
        Intrinsics.checkNotNullParameter(motionGroups, "motionGroups");
        Intrinsics.checkNotNullParameter(decorations, "decorations");
        this.fontFamily = fontFamily;
        this.fontWeight = i;
        this.fontRelativePath = fontRelativePath;
        this.fontSha256 = fontSha256;
        this.extraFontPaths = extraFontPaths;
        this.extraFontSha256s = extraFontSha256s;
        this.colorHex = colorHex;
        this.alignment = alignment;
        this.absentPriceRule = absentPriceRule;
        this.defaultStyle = defaultStyle;
        this.endSectionStyle = textStyleSpec;
        this.endSectionStartFrame = num;
        this.exportBand = exportBand;
        this.relief = relief;
        this.wave = waveSpec;
        this.fieldBindings = fieldBindings;
        this.maxLinesByField = maxLinesByField;
        this.windows = windows;
        this.fadeFrames = i2;
        this.outlineColorHex = str;
        this.outlineWidthPx = d;
        this.shadowOffsetYPx = d2;
        this.defaultTextY = d3;
        this.accentColorHex = str2;
        this.caseMode = caseMode;
        this.strikethroughWidthPx = d4;
        this.conditionOnlyIfNonEmpty = z;
        this.motionGroups = motionGroups;
        this.decorations = decorations;
    }

    public /* synthetic */ TextOverlaySpec(String str, int i, String str2, String str3, Map map, Map map2, String str4, String str5, String str6, TextStyleSpec textStyleSpec, TextStyleSpec textStyleSpec2, Integer num, BandExportSpec bandExportSpec, TextReliefSpec textReliefSpec, WaveSpec waveSpec, Map map3, Map map4, List list, int i2, String str7, Double d, Double d2, Double d3, String str8, String str9, Double d4, boolean z, List list2, List list3, int i3, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, i, str2, (i3 & 8) != 0 ? "" : str3, (i3 & 16) != 0 ? MapsKt.emptyMap() : map, (i3 & 32) != 0 ? MapsKt.emptyMap() : map2, str4, (i3 & 128) != 0 ? "centre" : str5, (i3 & 256) != 0 ? "" : str6, textStyleSpec, textStyleSpec2, num, bandExportSpec, textReliefSpec, waveSpec, map3, map4, list, (262144 & i3) != 0 ? 16 : i2, (524288 & i3) != 0 ? null : str7, (1048576 & i3) != 0 ? null : d, (2097152 & i3) != 0 ? null : d2, (4194304 & i3) != 0 ? null : d3, (8388608 & i3) != 0 ? null : str8, (16777216 & i3) != 0 ? "" : str9, (33554432 & i3) != 0 ? null : d4, (67108864 & i3) != 0 ? false : z, (134217728 & i3) != 0 ? CollectionsKt.emptyList() : list2, (i3 & 268435456) != 0 ? CollectionsKt.emptyList() : list3);
    }

    public final String getFontFamily() {
        return this.fontFamily;
    }

    public final int getFontWeight() {
        return this.fontWeight;
    }

    public final String getFontRelativePath() {
        return this.fontRelativePath;
    }

    public final String getFontSha256() {
        return this.fontSha256;
    }

    public final Map<String, String> getExtraFontPaths() {
        return this.extraFontPaths;
    }

    public final Map<String, String> getExtraFontSha256s() {
        return this.extraFontSha256s;
    }

    public final String getColorHex() {
        return this.colorHex;
    }

    public final String getAlignment() {
        return this.alignment;
    }

    public final String getAbsentPriceRule() {
        return this.absentPriceRule;
    }

    public final TextStyleSpec getDefaultStyle() {
        return this.defaultStyle;
    }

    public final TextStyleSpec getEndSectionStyle() {
        return this.endSectionStyle;
    }

    public final Integer getEndSectionStartFrame() {
        return this.endSectionStartFrame;
    }

    public final BandExportSpec getExportBand() {
        return this.exportBand;
    }

    public final TextReliefSpec getRelief() {
        return this.relief;
    }

    public final WaveSpec getWave() {
        return this.wave;
    }

    public final Map<String, List<String>> getFieldBindings() {
        return this.fieldBindings;
    }

    public final Map<String, Integer> getMaxLinesByField() {
        return this.maxLinesByField;
    }

    public final List<TextWindowSpec> getWindows() {
        return this.windows;
    }

    public final int getFadeFrames() {
        return this.fadeFrames;
    }

    public final String getOutlineColorHex() {
        return this.outlineColorHex;
    }

    public final Double getOutlineWidthPx() {
        return this.outlineWidthPx;
    }

    public final Double getShadowOffsetYPx() {
        return this.shadowOffsetYPx;
    }

    public final Double getDefaultTextY() {
        return this.defaultTextY;
    }

    public final String getAccentColorHex() {
        return this.accentColorHex;
    }

    public final String getCaseMode() {
        return this.caseMode;
    }

    public final Double getStrikethroughWidthPx() {
        return this.strikethroughWidthPx;
    }

    public final boolean getConditionOnlyIfNonEmpty() {
        return this.conditionOnlyIfNonEmpty;
    }

    public final List<TextMotionGroupSpec> getMotionGroups() {
        return this.motionGroups;
    }

    public final List<TextDecorationSpec> getDecorations() {
        return this.decorations;
    }
}
