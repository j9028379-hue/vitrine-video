package com.vitrinevideo.engine.interpreter;

import androidx.media3.common.C;
import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010 \n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0012\n\u0002\u0018\u0002\n\u0002\bz\b\u0086\b\u0018\u00002\u00020\u0001Bë\u0003\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0010\b\u0002\u0010\u0007\u001a\n\u0012\u0004\u0012\u00020\u0006\u0018\u00010\b\u0012\u0006\u0010\t\u001a\u00020\n\u0012\b\b\u0002\u0010\u000b\u001a\u00020\u0003\u0012\n\b\u0002\u0010\f\u001a\u0004\u0018\u00010\u0003\u0012\b\b\u0002\u0010\r\u001a\u00020\u000e\u0012\n\b\u0002\u0010\u000f\u001a\u0004\u0018\u00010\u0010\u0012\n\b\u0002\u0010\u0011\u001a\u0004\u0018\u00010\u0010\u0012\n\b\u0002\u0010\u0012\u001a\u0004\u0018\u00010\u0003\u0012\n\b\u0002\u0010\u0013\u001a\u0004\u0018\u00010\u0010\u0012\n\b\u0002\u0010\u0014\u001a\u0004\u0018\u00010\u0006\u0012\n\b\u0002\u0010\u0015\u001a\u0004\u0018\u00010\u0006\u0012\n\b\u0002\u0010\u0016\u001a\u0004\u0018\u00010\u0010\u0012\n\b\u0002\u0010\u0017\u001a\u0004\u0018\u00010\u0006\u0012\n\b\u0002\u0010\u0018\u001a\u0004\u0018\u00010\u0006\u0012\n\b\u0002\u0010\u0019\u001a\u0004\u0018\u00010\u0006\u0012\n\b\u0002\u0010\u001a\u001a\u0004\u0018\u00010\u0006\u0012\b\b\u0002\u0010\u001b\u001a\u00020\u000e\u0012\b\b\u0002\u0010\u001c\u001a\u00020\u000e\u0012\b\b\u0002\u0010\u001d\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u001e\u001a\u00020\u0010\u0012\n\b\u0002\u0010\u001f\u001a\u0004\u0018\u00010\u0010\u0012\b\b\u0002\u0010 \u001a\u00020\u0006\u0012\b\b\u0002\u0010!\u001a\u00020\u0006\u0012\n\b\u0002\u0010\"\u001a\u0004\u0018\u00010#\u0012\n\b\u0002\u0010$\u001a\u0004\u0018\u00010\u0006\u0012\n\b\u0002\u0010%\u001a\u0004\u0018\u00010\u0006\u0012\n\b\u0002\u0010&\u001a\u0004\u0018\u00010\u0006\u0012\n\b\u0002\u0010'\u001a\u0004\u0018\u00010\u0006\u0012\n\b\u0002\u0010(\u001a\u0004\u0018\u00010\u0006\u0012\n\b\u0002\u0010)\u001a\u0004\u0018\u00010\u0010\u0012\n\b\u0002\u0010*\u001a\u0004\u0018\u00010\u0010\u0012\n\b\u0002\u0010+\u001a\u0004\u0018\u00010\u0006\u0012\n\b\u0002\u0010,\u001a\u0004\u0018\u00010\u0010\u0012\n\b\u0002\u0010-\u001a\u0004\u0018\u00010\u0006\u0012\b\b\u0002\u0010.\u001a\u00020\u000e\u0012\n\b\u0002\u0010/\u001a\u0004\u0018\u00010\u0006\u0012\n\b\u0002\u00100\u001a\u0004\u0018\u00010\u0010\u0012\b\b\u0002\u00101\u001a\u00020\u0010\u0012\n\b\u0002\u00102\u001a\u0004\u0018\u00010\u0006\u0012\b\b\u0002\u00103\u001a\u00020\u0006¢\u0006\u0004\b4\u00105J\t\u0010l\u001a\u00020\u0003HÆ\u0003J\t\u0010m\u001a\u00020\u0003HÆ\u0003J\t\u0010n\u001a\u00020\u0006HÆ\u0003J\u0011\u0010o\u001a\n\u0012\u0004\u0012\u00020\u0006\u0018\u00010\bHÆ\u0003J\t\u0010p\u001a\u00020\nHÆ\u0003J\t\u0010q\u001a\u00020\u0003HÆ\u0003J\u0010\u0010r\u001a\u0004\u0018\u00010\u0003HÆ\u0003¢\u0006\u0002\u0010AJ\t\u0010s\u001a\u00020\u000eHÆ\u0003J\u0010\u0010t\u001a\u0004\u0018\u00010\u0010HÆ\u0003¢\u0006\u0002\u0010FJ\u0010\u0010u\u001a\u0004\u0018\u00010\u0010HÆ\u0003¢\u0006\u0002\u0010FJ\u0010\u0010v\u001a\u0004\u0018\u00010\u0003HÆ\u0003¢\u0006\u0002\u0010AJ\u0010\u0010w\u001a\u0004\u0018\u00010\u0010HÆ\u0003¢\u0006\u0002\u0010FJ\u000b\u0010x\u001a\u0004\u0018\u00010\u0006HÆ\u0003J\u000b\u0010y\u001a\u0004\u0018\u00010\u0006HÆ\u0003J\u0010\u0010z\u001a\u0004\u0018\u00010\u0010HÆ\u0003¢\u0006\u0002\u0010FJ\u000b\u0010{\u001a\u0004\u0018\u00010\u0006HÆ\u0003J\u000b\u0010|\u001a\u0004\u0018\u00010\u0006HÆ\u0003J\u000b\u0010}\u001a\u0004\u0018\u00010\u0006HÆ\u0003J\u000b\u0010~\u001a\u0004\u0018\u00010\u0006HÆ\u0003J\t\u0010\u007f\u001a\u00020\u000eHÆ\u0003J\n\u0010\u0080\u0001\u001a\u00020\u000eHÆ\u0003J\n\u0010\u0081\u0001\u001a\u00020\u0003HÆ\u0003J\n\u0010\u0082\u0001\u001a\u00020\u0010HÆ\u0003J\u0011\u0010\u0083\u0001\u001a\u0004\u0018\u00010\u0010HÆ\u0003¢\u0006\u0002\u0010FJ\n\u0010\u0084\u0001\u001a\u00020\u0006HÆ\u0003J\n\u0010\u0085\u0001\u001a\u00020\u0006HÆ\u0003J\f\u0010\u0086\u0001\u001a\u0004\u0018\u00010#HÆ\u0003J\f\u0010\u0087\u0001\u001a\u0004\u0018\u00010\u0006HÆ\u0003J\f\u0010\u0088\u0001\u001a\u0004\u0018\u00010\u0006HÆ\u0003J\f\u0010\u0089\u0001\u001a\u0004\u0018\u00010\u0006HÆ\u0003J\f\u0010\u008a\u0001\u001a\u0004\u0018\u00010\u0006HÆ\u0003J\f\u0010\u008b\u0001\u001a\u0004\u0018\u00010\u0006HÆ\u0003J\u0011\u0010\u008c\u0001\u001a\u0004\u0018\u00010\u0010HÆ\u0003¢\u0006\u0002\u0010FJ\u0011\u0010\u008d\u0001\u001a\u0004\u0018\u00010\u0010HÆ\u0003¢\u0006\u0002\u0010FJ\f\u0010\u008e\u0001\u001a\u0004\u0018\u00010\u0006HÆ\u0003J\u0011\u0010\u008f\u0001\u001a\u0004\u0018\u00010\u0010HÆ\u0003¢\u0006\u0002\u0010FJ\f\u0010\u0090\u0001\u001a\u0004\u0018\u00010\u0006HÆ\u0003J\n\u0010\u0091\u0001\u001a\u00020\u000eHÆ\u0003J\f\u0010\u0092\u0001\u001a\u0004\u0018\u00010\u0006HÆ\u0003J\u0011\u0010\u0093\u0001\u001a\u0004\u0018\u00010\u0010HÆ\u0003¢\u0006\u0002\u0010FJ\n\u0010\u0094\u0001\u001a\u00020\u0010HÆ\u0003J\f\u0010\u0095\u0001\u001a\u0004\u0018\u00010\u0006HÆ\u0003J\n\u0010\u0096\u0001\u001a\u00020\u0006HÆ\u0003Jü\u0003\u0010\u0097\u0001\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\u0010\b\u0002\u0010\u0007\u001a\n\u0012\u0004\u0012\u00020\u0006\u0018\u00010\b2\b\b\u0002\u0010\t\u001a\u00020\n2\b\b\u0002\u0010\u000b\u001a\u00020\u00032\n\b\u0002\u0010\f\u001a\u0004\u0018\u00010\u00032\b\b\u0002\u0010\r\u001a\u00020\u000e2\n\b\u0002\u0010\u000f\u001a\u0004\u0018\u00010\u00102\n\b\u0002\u0010\u0011\u001a\u0004\u0018\u00010\u00102\n\b\u0002\u0010\u0012\u001a\u0004\u0018\u00010\u00032\n\b\u0002\u0010\u0013\u001a\u0004\u0018\u00010\u00102\n\b\u0002\u0010\u0014\u001a\u0004\u0018\u00010\u00062\n\b\u0002\u0010\u0015\u001a\u0004\u0018\u00010\u00062\n\b\u0002\u0010\u0016\u001a\u0004\u0018\u00010\u00102\n\b\u0002\u0010\u0017\u001a\u0004\u0018\u00010\u00062\n\b\u0002\u0010\u0018\u001a\u0004\u0018\u00010\u00062\n\b\u0002\u0010\u0019\u001a\u0004\u0018\u00010\u00062\n\b\u0002\u0010\u001a\u001a\u0004\u0018\u00010\u00062\b\b\u0002\u0010\u001b\u001a\u00020\u000e2\b\b\u0002\u0010\u001c\u001a\u00020\u000e2\b\b\u0002\u0010\u001d\u001a\u00020\u00032\b\b\u0002\u0010\u001e\u001a\u00020\u00102\n\b\u0002\u0010\u001f\u001a\u0004\u0018\u00010\u00102\b\b\u0002\u0010 \u001a\u00020\u00062\b\b\u0002\u0010!\u001a\u00020\u00062\n\b\u0002\u0010\"\u001a\u0004\u0018\u00010#2\n\b\u0002\u0010$\u001a\u0004\u0018\u00010\u00062\n\b\u0002\u0010%\u001a\u0004\u0018\u00010\u00062\n\b\u0002\u0010&\u001a\u0004\u0018\u00010\u00062\n\b\u0002\u0010'\u001a\u0004\u0018\u00010\u00062\n\b\u0002\u0010(\u001a\u0004\u0018\u00010\u00062\n\b\u0002\u0010)\u001a\u0004\u0018\u00010\u00102\n\b\u0002\u0010*\u001a\u0004\u0018\u00010\u00102\n\b\u0002\u0010+\u001a\u0004\u0018\u00010\u00062\n\b\u0002\u0010,\u001a\u0004\u0018\u00010\u00102\n\b\u0002\u0010-\u001a\u0004\u0018\u00010\u00062\b\b\u0002\u0010.\u001a\u00020\u000e2\n\b\u0002\u0010/\u001a\u0004\u0018\u00010\u00062\n\b\u0002\u00100\u001a\u0004\u0018\u00010\u00102\b\b\u0002\u00101\u001a\u00020\u00102\n\b\u0002\u00102\u001a\u0004\u0018\u00010\u00062\b\b\u0002\u00103\u001a\u00020\u0006HÆ\u0001¢\u0006\u0003\u0010\u0098\u0001J\u0015\u0010\u0099\u0001\u001a\u00020\u000e2\t\u0010\u009a\u0001\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\n\u0010\u009b\u0001\u001a\u00020\u0003HÖ\u0001J\n\u0010\u009c\u0001\u001a\u00020\u0006HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b6\u00107R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b8\u00107R\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b9\u0010:R\u0019\u0010\u0007\u001a\n\u0012\u0004\u0012\u00020\u0006\u0018\u00010\b¢\u0006\b\n\u0000\u001a\u0004\b;\u0010<R\u0011\u0010\t\u001a\u00020\n¢\u0006\b\n\u0000\u001a\u0004\b=\u0010>R\u0011\u0010\u000b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b?\u00107R\u0015\u0010\f\u001a\u0004\u0018\u00010\u0003¢\u0006\n\n\u0002\u0010B\u001a\u0004\b@\u0010AR\u0011\u0010\r\u001a\u00020\u000e¢\u0006\b\n\u0000\u001a\u0004\bC\u0010DR\u0015\u0010\u000f\u001a\u0004\u0018\u00010\u0010¢\u0006\n\n\u0002\u0010G\u001a\u0004\bE\u0010FR\u0015\u0010\u0011\u001a\u0004\u0018\u00010\u0010¢\u0006\n\n\u0002\u0010G\u001a\u0004\bH\u0010FR\u0015\u0010\u0012\u001a\u0004\u0018\u00010\u0003¢\u0006\n\n\u0002\u0010B\u001a\u0004\bI\u0010AR\u0015\u0010\u0013\u001a\u0004\u0018\u00010\u0010¢\u0006\n\n\u0002\u0010G\u001a\u0004\bJ\u0010FR\u0013\u0010\u0014\u001a\u0004\u0018\u00010\u0006¢\u0006\b\n\u0000\u001a\u0004\bK\u0010:R\u0013\u0010\u0015\u001a\u0004\u0018\u00010\u0006¢\u0006\b\n\u0000\u001a\u0004\bL\u0010:R\u0015\u0010\u0016\u001a\u0004\u0018\u00010\u0010¢\u0006\n\n\u0002\u0010G\u001a\u0004\bM\u0010FR\u0013\u0010\u0017\u001a\u0004\u0018\u00010\u0006¢\u0006\b\n\u0000\u001a\u0004\bN\u0010:R\u0013\u0010\u0018\u001a\u0004\u0018\u00010\u0006¢\u0006\b\n\u0000\u001a\u0004\bO\u0010:R\u0013\u0010\u0019\u001a\u0004\u0018\u00010\u0006¢\u0006\b\n\u0000\u001a\u0004\bP\u0010:R\u0013\u0010\u001a\u001a\u0004\u0018\u00010\u0006¢\u0006\b\n\u0000\u001a\u0004\bQ\u0010:R\u0011\u0010\u001b\u001a\u00020\u000e¢\u0006\b\n\u0000\u001a\u0004\bR\u0010DR\u0011\u0010\u001c\u001a\u00020\u000e¢\u0006\b\n\u0000\u001a\u0004\bS\u0010DR\u0011\u0010\u001d\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\bT\u00107R\u0011\u0010\u001e\u001a\u00020\u0010¢\u0006\b\n\u0000\u001a\u0004\bU\u0010VR\u0015\u0010\u001f\u001a\u0004\u0018\u00010\u0010¢\u0006\n\n\u0002\u0010G\u001a\u0004\bW\u0010FR\u0011\u0010 \u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\bX\u0010:R\u0011\u0010!\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\bY\u0010:R\u0013\u0010\"\u001a\u0004\u0018\u00010#¢\u0006\b\n\u0000\u001a\u0004\bZ\u0010[R\u0013\u0010$\u001a\u0004\u0018\u00010\u0006¢\u0006\b\n\u0000\u001a\u0004\b\\\u0010:R\u0013\u0010%\u001a\u0004\u0018\u00010\u0006¢\u0006\b\n\u0000\u001a\u0004\b]\u0010:R\u0013\u0010&\u001a\u0004\u0018\u00010\u0006¢\u0006\b\n\u0000\u001a\u0004\b^\u0010:R\u0013\u0010'\u001a\u0004\u0018\u00010\u0006¢\u0006\b\n\u0000\u001a\u0004\b_\u0010:R\u0013\u0010(\u001a\u0004\u0018\u00010\u0006¢\u0006\b\n\u0000\u001a\u0004\b`\u0010:R\u0015\u0010)\u001a\u0004\u0018\u00010\u0010¢\u0006\n\n\u0002\u0010G\u001a\u0004\ba\u0010FR\u0015\u0010*\u001a\u0004\u0018\u00010\u0010¢\u0006\n\n\u0002\u0010G\u001a\u0004\bb\u0010FR\u0013\u0010+\u001a\u0004\u0018\u00010\u0006¢\u0006\b\n\u0000\u001a\u0004\bc\u0010:R\u0015\u0010,\u001a\u0004\u0018\u00010\u0010¢\u0006\n\n\u0002\u0010G\u001a\u0004\bd\u0010FR\u0013\u0010-\u001a\u0004\u0018\u00010\u0006¢\u0006\b\n\u0000\u001a\u0004\be\u0010:R\u0011\u0010.\u001a\u00020\u000e¢\u0006\b\n\u0000\u001a\u0004\bf\u0010DR\u0013\u0010/\u001a\u0004\u0018\u00010\u0006¢\u0006\b\n\u0000\u001a\u0004\bg\u0010:R\u0015\u00100\u001a\u0004\u0018\u00010\u0010¢\u0006\n\n\u0002\u0010G\u001a\u0004\bh\u0010FR\u0011\u00101\u001a\u00020\u0010¢\u0006\b\n\u0000\u001a\u0004\bi\u0010VR\u0013\u00102\u001a\u0004\u0018\u00010\u0006¢\u0006\b\n\u0000\u001a\u0004\bj\u0010:R\u0011\u00103\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\bk\u0010:¨\u0006\u009d\u0001"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/TextWindowSpec;", "", "startFrame", "", "endFrameExcluded", "fieldKey", "", "templateLines", "", "entryAnim", "Lcom/vitrinevideo/engine/interpreter/TextEntryAnim;", "exitFadeFrames", "enterFrames", "strikethrough", "", "customY", "", "centerX", "maxLines", "maxHeightPx", "fontRelativePath", "fontFamilyOverride", "leftXPx", "fallbackFontRelativePath", "fontSha256", "inkColorHex", "reliefColorHex", "skipAutoWhatsappPrefix", "firstNonEmptyBinding", "declaredWeight", "trackingPx", "minFontSizePx", "sourceMotionName", "motionGroupId", "overrideStyle", "Lcom/vitrinevideo/engine/interpreter/TextStyleSpec;", "textKind", "whiteTextTemplate", "accentTextTemplate", "whiteColorHex", "accentColorHex", "beforePriceFontPx", "afterPriceFontPx", "conditionTextTemplate", "conditionFontPx", "appendCurrencyWhenAbsent", "groupNumericPrice", "priceCurrencyFontRelativePath", "priceCurrencySizePx", "priceCurrencyGapPx", "pricePrefixWhenAbsent", "joinSeparator", "<init>", "(IILjava/lang/String;Ljava/util/List;Lcom/vitrinevideo/engine/interpreter/TextEntryAnim;ILjava/lang/Integer;ZLjava/lang/Double;Ljava/lang/Double;Ljava/lang/Integer;Ljava/lang/Double;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Double;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZIDLjava/lang/Double;Ljava/lang/String;Ljava/lang/String;Lcom/vitrinevideo/engine/interpreter/TextStyleSpec;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Double;Ljava/lang/Double;Ljava/lang/String;Ljava/lang/Double;Ljava/lang/String;ZLjava/lang/String;Ljava/lang/Double;DLjava/lang/String;Ljava/lang/String;)V", "getStartFrame", "()I", "getEndFrameExcluded", "getFieldKey", "()Ljava/lang/String;", "getTemplateLines", "()Ljava/util/List;", "getEntryAnim", "()Lcom/vitrinevideo/engine/interpreter/TextEntryAnim;", "getExitFadeFrames", "getEnterFrames", "()Ljava/lang/Integer;", "Ljava/lang/Integer;", "getStrikethrough", "()Z", "getCustomY", "()Ljava/lang/Double;", "Ljava/lang/Double;", "getCenterX", "getMaxLines", "getMaxHeightPx", "getFontRelativePath", "getFontFamilyOverride", "getLeftXPx", "getFallbackFontRelativePath", "getFontSha256", "getInkColorHex", "getReliefColorHex", "getSkipAutoWhatsappPrefix", "getFirstNonEmptyBinding", "getDeclaredWeight", "getTrackingPx", "()D", "getMinFontSizePx", "getSourceMotionName", "getMotionGroupId", "getOverrideStyle", "()Lcom/vitrinevideo/engine/interpreter/TextStyleSpec;", "getTextKind", "getWhiteTextTemplate", "getAccentTextTemplate", "getWhiteColorHex", "getAccentColorHex", "getBeforePriceFontPx", "getAfterPriceFontPx", "getConditionTextTemplate", "getConditionFontPx", "getAppendCurrencyWhenAbsent", "getGroupNumericPrice", "getPriceCurrencyFontRelativePath", "getPriceCurrencySizePx", "getPriceCurrencyGapPx", "getPricePrefixWhenAbsent", "getJoinSeparator", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "component11", "component12", "component13", "component14", "component15", "component16", "component17", "component18", "component19", "component20", "component21", "component22", "component23", "component24", "component25", "component26", "component27", "component28", "component29", "component30", "component31", "component32", "component33", "component34", "component35", "component36", "component37", "component38", "component39", "component40", "component41", "component42", "component43", "copy", "(IILjava/lang/String;Ljava/util/List;Lcom/vitrinevideo/engine/interpreter/TextEntryAnim;ILjava/lang/Integer;ZLjava/lang/Double;Ljava/lang/Double;Ljava/lang/Integer;Ljava/lang/Double;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Double;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZIDLjava/lang/Double;Ljava/lang/String;Ljava/lang/String;Lcom/vitrinevideo/engine/interpreter/TextStyleSpec;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Double;Ljava/lang/Double;Ljava/lang/String;Ljava/lang/Double;Ljava/lang/String;ZLjava/lang/String;Ljava/lang/Double;DLjava/lang/String;Ljava/lang/String;)Lcom/vitrinevideo/engine/interpreter/TextWindowSpec;", "equals", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class TextWindowSpec {
    private final String accentColorHex;
    private final String accentTextTemplate;
    private final Double afterPriceFontPx;
    private final String appendCurrencyWhenAbsent;
    private final Double beforePriceFontPx;
    private final Double centerX;
    private final Double conditionFontPx;
    private final String conditionTextTemplate;
    private final Double customY;
    private final int declaredWeight;
    private final int endFrameExcluded;
    private final Integer enterFrames;
    private final TextEntryAnim entryAnim;
    private final int exitFadeFrames;
    private final String fallbackFontRelativePath;
    private final String fieldKey;
    private final boolean firstNonEmptyBinding;
    private final String fontFamilyOverride;
    private final String fontRelativePath;
    private final String fontSha256;
    private final boolean groupNumericPrice;
    private final String inkColorHex;
    private final String joinSeparator;
    private final Double leftXPx;
    private final Double maxHeightPx;
    private final Integer maxLines;
    private final Double minFontSizePx;
    private final String motionGroupId;
    private final TextStyleSpec overrideStyle;
    private final String priceCurrencyFontRelativePath;
    private final double priceCurrencyGapPx;
    private final Double priceCurrencySizePx;
    private final String pricePrefixWhenAbsent;
    private final String reliefColorHex;
    private final boolean skipAutoWhatsappPrefix;
    private final String sourceMotionName;
    private final int startFrame;
    private final boolean strikethrough;
    private final List<String> templateLines;
    private final String textKind;
    private final double trackingPx;
    private final String whiteColorHex;
    private final String whiteTextTemplate;

    public static /* synthetic */ TextWindowSpec copy$default(TextWindowSpec textWindowSpec, int i, int i2, String str, List list, TextEntryAnim textEntryAnim, int i3, Integer num, boolean z, Double d, Double d2, Integer num2, Double d3, String str2, String str3, Double d4, String str4, String str5, String str6, String str7, boolean z2, boolean z3, int i4, double d5, Double d6, String str8, String str9, TextStyleSpec textStyleSpec, String str10, String str11, String str12, String str13, String str14, Double d7, Double d8, String str15, Double d9, String str16, boolean z4, String str17, Double d10, double d11, String str18, String str19, int i5, int i6, Object obj) {
        int i7 = (i5 & 1) != 0 ? textWindowSpec.startFrame : i;
        int i8 = (i5 & 2) != 0 ? textWindowSpec.endFrameExcluded : i2;
        String str20 = (i5 & 4) != 0 ? textWindowSpec.fieldKey : str;
        List list2 = (i5 & 8) != 0 ? textWindowSpec.templateLines : list;
        TextEntryAnim textEntryAnim2 = (i5 & 16) != 0 ? textWindowSpec.entryAnim : textEntryAnim;
        int i9 = (i5 & 32) != 0 ? textWindowSpec.exitFadeFrames : i3;
        Integer num3 = (i5 & 64) != 0 ? textWindowSpec.enterFrames : num;
        boolean z5 = (i5 & 128) != 0 ? textWindowSpec.strikethrough : z;
        Double d12 = (i5 & 256) != 0 ? textWindowSpec.customY : d;
        Double d13 = (i5 & 512) != 0 ? textWindowSpec.centerX : d2;
        Integer num4 = (i5 & 1024) != 0 ? textWindowSpec.maxLines : num2;
        Double d14 = (i5 & 2048) != 0 ? textWindowSpec.maxHeightPx : d3;
        return textWindowSpec.copy(i7, i8, str20, list2, textEntryAnim2, i9, num3, z5, d12, d13, num4, d14, (i5 & 4096) != 0 ? textWindowSpec.fontRelativePath : str2, (i5 & 8192) != 0 ? textWindowSpec.fontFamilyOverride : str3, (i5 & 16384) != 0 ? textWindowSpec.leftXPx : d4, (i5 & 32768) != 0 ? textWindowSpec.fallbackFontRelativePath : str4, (i5 & 65536) != 0 ? textWindowSpec.fontSha256 : str5, (i5 & 131072) != 0 ? textWindowSpec.inkColorHex : str6, (i5 & 262144) != 0 ? textWindowSpec.reliefColorHex : str7, (i5 & 524288) != 0 ? textWindowSpec.skipAutoWhatsappPrefix : z2, (i5 & 1048576) != 0 ? textWindowSpec.firstNonEmptyBinding : z3, (i5 & 2097152) != 0 ? textWindowSpec.declaredWeight : i4, (i5 & 4194304) != 0 ? textWindowSpec.trackingPx : d5, (i5 & 8388608) != 0 ? textWindowSpec.minFontSizePx : d6, (16777216 & i5) != 0 ? textWindowSpec.sourceMotionName : str8, (i5 & 33554432) != 0 ? textWindowSpec.motionGroupId : str9, (i5 & 67108864) != 0 ? textWindowSpec.overrideStyle : textStyleSpec, (i5 & C.BUFFER_FLAG_FIRST_SAMPLE) != 0 ? textWindowSpec.textKind : str10, (i5 & 268435456) != 0 ? textWindowSpec.whiteTextTemplate : str11, (i5 & C.BUFFER_FLAG_LAST_SAMPLE) != 0 ? textWindowSpec.accentTextTemplate : str12, (i5 & 1073741824) != 0 ? textWindowSpec.whiteColorHex : str13, (i5 & Integer.MIN_VALUE) != 0 ? textWindowSpec.accentColorHex : str14, (i6 & 1) != 0 ? textWindowSpec.beforePriceFontPx : d7, (i6 & 2) != 0 ? textWindowSpec.afterPriceFontPx : d8, (i6 & 4) != 0 ? textWindowSpec.conditionTextTemplate : str15, (i6 & 8) != 0 ? textWindowSpec.conditionFontPx : d9, (i6 & 16) != 0 ? textWindowSpec.appendCurrencyWhenAbsent : str16, (i6 & 32) != 0 ? textWindowSpec.groupNumericPrice : z4, (i6 & 64) != 0 ? textWindowSpec.priceCurrencyFontRelativePath : str17, (i6 & 128) != 0 ? textWindowSpec.priceCurrencySizePx : d10, (i6 & 256) != 0 ? textWindowSpec.priceCurrencyGapPx : d11, (i6 & 512) != 0 ? textWindowSpec.pricePrefixWhenAbsent : str18, (i6 & 1024) != 0 ? textWindowSpec.joinSeparator : str19);
    }

    /* renamed from: component1, reason: from getter */
    public final int getStartFrame() {
        return this.startFrame;
    }

    /* renamed from: component10, reason: from getter */
    public final Double getCenterX() {
        return this.centerX;
    }

    /* renamed from: component11, reason: from getter */
    public final Integer getMaxLines() {
        return this.maxLines;
    }

    /* renamed from: component12, reason: from getter */
    public final Double getMaxHeightPx() {
        return this.maxHeightPx;
    }

    /* renamed from: component13, reason: from getter */
    public final String getFontRelativePath() {
        return this.fontRelativePath;
    }

    /* renamed from: component14, reason: from getter */
    public final String getFontFamilyOverride() {
        return this.fontFamilyOverride;
    }

    /* renamed from: component15, reason: from getter */
    public final Double getLeftXPx() {
        return this.leftXPx;
    }

    /* renamed from: component16, reason: from getter */
    public final String getFallbackFontRelativePath() {
        return this.fallbackFontRelativePath;
    }

    /* renamed from: component17, reason: from getter */
    public final String getFontSha256() {
        return this.fontSha256;
    }

    /* renamed from: component18, reason: from getter */
    public final String getInkColorHex() {
        return this.inkColorHex;
    }

    /* renamed from: component19, reason: from getter */
    public final String getReliefColorHex() {
        return this.reliefColorHex;
    }

    /* renamed from: component2, reason: from getter */
    public final int getEndFrameExcluded() {
        return this.endFrameExcluded;
    }

    /* renamed from: component20, reason: from getter */
    public final boolean getSkipAutoWhatsappPrefix() {
        return this.skipAutoWhatsappPrefix;
    }

    /* renamed from: component21, reason: from getter */
    public final boolean getFirstNonEmptyBinding() {
        return this.firstNonEmptyBinding;
    }

    /* renamed from: component22, reason: from getter */
    public final int getDeclaredWeight() {
        return this.declaredWeight;
    }

    /* renamed from: component23, reason: from getter */
    public final double getTrackingPx() {
        return this.trackingPx;
    }

    /* renamed from: component24, reason: from getter */
    public final Double getMinFontSizePx() {
        return this.minFontSizePx;
    }

    /* renamed from: component25, reason: from getter */
    public final String getSourceMotionName() {
        return this.sourceMotionName;
    }

    /* renamed from: component26, reason: from getter */
    public final String getMotionGroupId() {
        return this.motionGroupId;
    }

    /* renamed from: component27, reason: from getter */
    public final TextStyleSpec getOverrideStyle() {
        return this.overrideStyle;
    }

    /* renamed from: component28, reason: from getter */
    public final String getTextKind() {
        return this.textKind;
    }

    /* renamed from: component29, reason: from getter */
    public final String getWhiteTextTemplate() {
        return this.whiteTextTemplate;
    }

    /* renamed from: component3, reason: from getter */
    public final String getFieldKey() {
        return this.fieldKey;
    }

    /* renamed from: component30, reason: from getter */
    public final String getAccentTextTemplate() {
        return this.accentTextTemplate;
    }

    /* renamed from: component31, reason: from getter */
    public final String getWhiteColorHex() {
        return this.whiteColorHex;
    }

    /* renamed from: component32, reason: from getter */
    public final String getAccentColorHex() {
        return this.accentColorHex;
    }

    /* renamed from: component33, reason: from getter */
    public final Double getBeforePriceFontPx() {
        return this.beforePriceFontPx;
    }

    /* renamed from: component34, reason: from getter */
    public final Double getAfterPriceFontPx() {
        return this.afterPriceFontPx;
    }

    /* renamed from: component35, reason: from getter */
    public final String getConditionTextTemplate() {
        return this.conditionTextTemplate;
    }

    /* renamed from: component36, reason: from getter */
    public final Double getConditionFontPx() {
        return this.conditionFontPx;
    }

    /* renamed from: component37, reason: from getter */
    public final String getAppendCurrencyWhenAbsent() {
        return this.appendCurrencyWhenAbsent;
    }

    /* renamed from: component38, reason: from getter */
    public final boolean getGroupNumericPrice() {
        return this.groupNumericPrice;
    }

    /* renamed from: component39, reason: from getter */
    public final String getPriceCurrencyFontRelativePath() {
        return this.priceCurrencyFontRelativePath;
    }

    public final List<String> component4() {
        return this.templateLines;
    }

    /* renamed from: component40, reason: from getter */
    public final Double getPriceCurrencySizePx() {
        return this.priceCurrencySizePx;
    }

    /* renamed from: component41, reason: from getter */
    public final double getPriceCurrencyGapPx() {
        return this.priceCurrencyGapPx;
    }

    /* renamed from: component42, reason: from getter */
    public final String getPricePrefixWhenAbsent() {
        return this.pricePrefixWhenAbsent;
    }

    /* renamed from: component43, reason: from getter */
    public final String getJoinSeparator() {
        return this.joinSeparator;
    }

    /* renamed from: component5, reason: from getter */
    public final TextEntryAnim getEntryAnim() {
        return this.entryAnim;
    }

    /* renamed from: component6, reason: from getter */
    public final int getExitFadeFrames() {
        return this.exitFadeFrames;
    }

    /* renamed from: component7, reason: from getter */
    public final Integer getEnterFrames() {
        return this.enterFrames;
    }

    /* renamed from: component8, reason: from getter */
    public final boolean getStrikethrough() {
        return this.strikethrough;
    }

    /* renamed from: component9, reason: from getter */
    public final Double getCustomY() {
        return this.customY;
    }

    public final TextWindowSpec copy(int startFrame, int endFrameExcluded, String fieldKey, List<String> templateLines, TextEntryAnim entryAnim, int exitFadeFrames, Integer enterFrames, boolean strikethrough, Double customY, Double centerX, Integer maxLines, Double maxHeightPx, String fontRelativePath, String fontFamilyOverride, Double leftXPx, String fallbackFontRelativePath, String fontSha256, String inkColorHex, String reliefColorHex, boolean skipAutoWhatsappPrefix, boolean firstNonEmptyBinding, int declaredWeight, double trackingPx, Double minFontSizePx, String sourceMotionName, String motionGroupId, TextStyleSpec overrideStyle, String textKind, String whiteTextTemplate, String accentTextTemplate, String whiteColorHex, String accentColorHex, Double beforePriceFontPx, Double afterPriceFontPx, String conditionTextTemplate, Double conditionFontPx, String appendCurrencyWhenAbsent, boolean groupNumericPrice, String priceCurrencyFontRelativePath, Double priceCurrencySizePx, double priceCurrencyGapPx, String pricePrefixWhenAbsent, String joinSeparator) {
        Intrinsics.checkNotNullParameter(fieldKey, "fieldKey");
        Intrinsics.checkNotNullParameter(entryAnim, "entryAnim");
        Intrinsics.checkNotNullParameter(sourceMotionName, "sourceMotionName");
        Intrinsics.checkNotNullParameter(motionGroupId, "motionGroupId");
        Intrinsics.checkNotNullParameter(joinSeparator, "joinSeparator");
        return new TextWindowSpec(startFrame, endFrameExcluded, fieldKey, templateLines, entryAnim, exitFadeFrames, enterFrames, strikethrough, customY, centerX, maxLines, maxHeightPx, fontRelativePath, fontFamilyOverride, leftXPx, fallbackFontRelativePath, fontSha256, inkColorHex, reliefColorHex, skipAutoWhatsappPrefix, firstNonEmptyBinding, declaredWeight, trackingPx, minFontSizePx, sourceMotionName, motionGroupId, overrideStyle, textKind, whiteTextTemplate, accentTextTemplate, whiteColorHex, accentColorHex, beforePriceFontPx, afterPriceFontPx, conditionTextTemplate, conditionFontPx, appendCurrencyWhenAbsent, groupNumericPrice, priceCurrencyFontRelativePath, priceCurrencySizePx, priceCurrencyGapPx, pricePrefixWhenAbsent, joinSeparator);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TextWindowSpec)) {
            return false;
        }
        TextWindowSpec textWindowSpec = (TextWindowSpec) other;
        return this.startFrame == textWindowSpec.startFrame && this.endFrameExcluded == textWindowSpec.endFrameExcluded && Intrinsics.areEqual(this.fieldKey, textWindowSpec.fieldKey) && Intrinsics.areEqual(this.templateLines, textWindowSpec.templateLines) && this.entryAnim == textWindowSpec.entryAnim && this.exitFadeFrames == textWindowSpec.exitFadeFrames && Intrinsics.areEqual(this.enterFrames, textWindowSpec.enterFrames) && this.strikethrough == textWindowSpec.strikethrough && Intrinsics.areEqual((Object) this.customY, (Object) textWindowSpec.customY) && Intrinsics.areEqual((Object) this.centerX, (Object) textWindowSpec.centerX) && Intrinsics.areEqual(this.maxLines, textWindowSpec.maxLines) && Intrinsics.areEqual((Object) this.maxHeightPx, (Object) textWindowSpec.maxHeightPx) && Intrinsics.areEqual(this.fontRelativePath, textWindowSpec.fontRelativePath) && Intrinsics.areEqual(this.fontFamilyOverride, textWindowSpec.fontFamilyOverride) && Intrinsics.areEqual((Object) this.leftXPx, (Object) textWindowSpec.leftXPx) && Intrinsics.areEqual(this.fallbackFontRelativePath, textWindowSpec.fallbackFontRelativePath) && Intrinsics.areEqual(this.fontSha256, textWindowSpec.fontSha256) && Intrinsics.areEqual(this.inkColorHex, textWindowSpec.inkColorHex) && Intrinsics.areEqual(this.reliefColorHex, textWindowSpec.reliefColorHex) && this.skipAutoWhatsappPrefix == textWindowSpec.skipAutoWhatsappPrefix && this.firstNonEmptyBinding == textWindowSpec.firstNonEmptyBinding && this.declaredWeight == textWindowSpec.declaredWeight && Double.compare(this.trackingPx, textWindowSpec.trackingPx) == 0 && Intrinsics.areEqual((Object) this.minFontSizePx, (Object) textWindowSpec.minFontSizePx) && Intrinsics.areEqual(this.sourceMotionName, textWindowSpec.sourceMotionName) && Intrinsics.areEqual(this.motionGroupId, textWindowSpec.motionGroupId) && Intrinsics.areEqual(this.overrideStyle, textWindowSpec.overrideStyle) && Intrinsics.areEqual(this.textKind, textWindowSpec.textKind) && Intrinsics.areEqual(this.whiteTextTemplate, textWindowSpec.whiteTextTemplate) && Intrinsics.areEqual(this.accentTextTemplate, textWindowSpec.accentTextTemplate) && Intrinsics.areEqual(this.whiteColorHex, textWindowSpec.whiteColorHex) && Intrinsics.areEqual(this.accentColorHex, textWindowSpec.accentColorHex) && Intrinsics.areEqual((Object) this.beforePriceFontPx, (Object) textWindowSpec.beforePriceFontPx) && Intrinsics.areEqual((Object) this.afterPriceFontPx, (Object) textWindowSpec.afterPriceFontPx) && Intrinsics.areEqual(this.conditionTextTemplate, textWindowSpec.conditionTextTemplate) && Intrinsics.areEqual((Object) this.conditionFontPx, (Object) textWindowSpec.conditionFontPx) && Intrinsics.areEqual(this.appendCurrencyWhenAbsent, textWindowSpec.appendCurrencyWhenAbsent) && this.groupNumericPrice == textWindowSpec.groupNumericPrice && Intrinsics.areEqual(this.priceCurrencyFontRelativePath, textWindowSpec.priceCurrencyFontRelativePath) && Intrinsics.areEqual((Object) this.priceCurrencySizePx, (Object) textWindowSpec.priceCurrencySizePx) && Double.compare(this.priceCurrencyGapPx, textWindowSpec.priceCurrencyGapPx) == 0 && Intrinsics.areEqual(this.pricePrefixWhenAbsent, textWindowSpec.pricePrefixWhenAbsent) && Intrinsics.areEqual(this.joinSeparator, textWindowSpec.joinSeparator);
    }

    public int hashCode() {
        int iHashCode = ((((this.startFrame * 31) + this.endFrameExcluded) * 31) + this.fieldKey.hashCode()) * 31;
        List<String> list = this.templateLines;
        int iHashCode2 = (((((iHashCode + (list == null ? 0 : list.hashCode())) * 31) + this.entryAnim.hashCode()) * 31) + this.exitFadeFrames) * 31;
        Integer num = this.enterFrames;
        int iHashCode3 = (((iHashCode2 + (num == null ? 0 : num.hashCode())) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.strikethrough)) * 31;
        Double d = this.customY;
        int iHashCode4 = (iHashCode3 + (d == null ? 0 : d.hashCode())) * 31;
        Double d2 = this.centerX;
        int iHashCode5 = (iHashCode4 + (d2 == null ? 0 : d2.hashCode())) * 31;
        Integer num2 = this.maxLines;
        int iHashCode6 = (iHashCode5 + (num2 == null ? 0 : num2.hashCode())) * 31;
        Double d3 = this.maxHeightPx;
        int iHashCode7 = (iHashCode6 + (d3 == null ? 0 : d3.hashCode())) * 31;
        String str = this.fontRelativePath;
        int iHashCode8 = (iHashCode7 + (str == null ? 0 : str.hashCode())) * 31;
        String str2 = this.fontFamilyOverride;
        int iHashCode9 = (iHashCode8 + (str2 == null ? 0 : str2.hashCode())) * 31;
        Double d4 = this.leftXPx;
        int iHashCode10 = (iHashCode9 + (d4 == null ? 0 : d4.hashCode())) * 31;
        String str3 = this.fallbackFontRelativePath;
        int iHashCode11 = (iHashCode10 + (str3 == null ? 0 : str3.hashCode())) * 31;
        String str4 = this.fontSha256;
        int iHashCode12 = (iHashCode11 + (str4 == null ? 0 : str4.hashCode())) * 31;
        String str5 = this.inkColorHex;
        int iHashCode13 = (iHashCode12 + (str5 == null ? 0 : str5.hashCode())) * 31;
        String str6 = this.reliefColorHex;
        int iHashCode14 = (((((((((iHashCode13 + (str6 == null ? 0 : str6.hashCode())) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.skipAutoWhatsappPrefix)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.firstNonEmptyBinding)) * 31) + this.declaredWeight) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.trackingPx)) * 31;
        Double d5 = this.minFontSizePx;
        int iHashCode15 = (((((iHashCode14 + (d5 == null ? 0 : d5.hashCode())) * 31) + this.sourceMotionName.hashCode()) * 31) + this.motionGroupId.hashCode()) * 31;
        TextStyleSpec textStyleSpec = this.overrideStyle;
        int iHashCode16 = (iHashCode15 + (textStyleSpec == null ? 0 : textStyleSpec.hashCode())) * 31;
        String str7 = this.textKind;
        int iHashCode17 = (iHashCode16 + (str7 == null ? 0 : str7.hashCode())) * 31;
        String str8 = this.whiteTextTemplate;
        int iHashCode18 = (iHashCode17 + (str8 == null ? 0 : str8.hashCode())) * 31;
        String str9 = this.accentTextTemplate;
        int iHashCode19 = (iHashCode18 + (str9 == null ? 0 : str9.hashCode())) * 31;
        String str10 = this.whiteColorHex;
        int iHashCode20 = (iHashCode19 + (str10 == null ? 0 : str10.hashCode())) * 31;
        String str11 = this.accentColorHex;
        int iHashCode21 = (iHashCode20 + (str11 == null ? 0 : str11.hashCode())) * 31;
        Double d6 = this.beforePriceFontPx;
        int iHashCode22 = (iHashCode21 + (d6 == null ? 0 : d6.hashCode())) * 31;
        Double d7 = this.afterPriceFontPx;
        int iHashCode23 = (iHashCode22 + (d7 == null ? 0 : d7.hashCode())) * 31;
        String str12 = this.conditionTextTemplate;
        int iHashCode24 = (iHashCode23 + (str12 == null ? 0 : str12.hashCode())) * 31;
        Double d8 = this.conditionFontPx;
        int iHashCode25 = (iHashCode24 + (d8 == null ? 0 : d8.hashCode())) * 31;
        String str13 = this.appendCurrencyWhenAbsent;
        int iHashCode26 = (((iHashCode25 + (str13 == null ? 0 : str13.hashCode())) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.groupNumericPrice)) * 31;
        String str14 = this.priceCurrencyFontRelativePath;
        int iHashCode27 = (iHashCode26 + (str14 == null ? 0 : str14.hashCode())) * 31;
        Double d9 = this.priceCurrencySizePx;
        int iHashCode28 = (((iHashCode27 + (d9 == null ? 0 : d9.hashCode())) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.priceCurrencyGapPx)) * 31;
        String str15 = this.pricePrefixWhenAbsent;
        return ((iHashCode28 + (str15 != null ? str15.hashCode() : 0)) * 31) + this.joinSeparator.hashCode();
    }

    public String toString() {
        return "TextWindowSpec(startFrame=" + this.startFrame + ", endFrameExcluded=" + this.endFrameExcluded + ", fieldKey=" + this.fieldKey + ", templateLines=" + this.templateLines + ", entryAnim=" + this.entryAnim + ", exitFadeFrames=" + this.exitFadeFrames + ", enterFrames=" + this.enterFrames + ", strikethrough=" + this.strikethrough + ", customY=" + this.customY + ", centerX=" + this.centerX + ", maxLines=" + this.maxLines + ", maxHeightPx=" + this.maxHeightPx + ", fontRelativePath=" + this.fontRelativePath + ", fontFamilyOverride=" + this.fontFamilyOverride + ", leftXPx=" + this.leftXPx + ", fallbackFontRelativePath=" + this.fallbackFontRelativePath + ", fontSha256=" + this.fontSha256 + ", inkColorHex=" + this.inkColorHex + ", reliefColorHex=" + this.reliefColorHex + ", skipAutoWhatsappPrefix=" + this.skipAutoWhatsappPrefix + ", firstNonEmptyBinding=" + this.firstNonEmptyBinding + ", declaredWeight=" + this.declaredWeight + ", trackingPx=" + this.trackingPx + ", minFontSizePx=" + this.minFontSizePx + ", sourceMotionName=" + this.sourceMotionName + ", motionGroupId=" + this.motionGroupId + ", overrideStyle=" + this.overrideStyle + ", textKind=" + this.textKind + ", whiteTextTemplate=" + this.whiteTextTemplate + ", accentTextTemplate=" + this.accentTextTemplate + ", whiteColorHex=" + this.whiteColorHex + ", accentColorHex=" + this.accentColorHex + ", beforePriceFontPx=" + this.beforePriceFontPx + ", afterPriceFontPx=" + this.afterPriceFontPx + ", conditionTextTemplate=" + this.conditionTextTemplate + ", conditionFontPx=" + this.conditionFontPx + ", appendCurrencyWhenAbsent=" + this.appendCurrencyWhenAbsent + ", groupNumericPrice=" + this.groupNumericPrice + ", priceCurrencyFontRelativePath=" + this.priceCurrencyFontRelativePath + ", priceCurrencySizePx=" + this.priceCurrencySizePx + ", priceCurrencyGapPx=" + this.priceCurrencyGapPx + ", pricePrefixWhenAbsent=" + this.pricePrefixWhenAbsent + ", joinSeparator=" + this.joinSeparator + ")";
    }

    public TextWindowSpec(int i, int i2, String fieldKey, List<String> list, TextEntryAnim entryAnim, int i3, Integer num, boolean z, Double d, Double d2, Integer num2, Double d3, String str, String str2, Double d4, String str3, String str4, String str5, String str6, boolean z2, boolean z3, int i4, double d5, Double d6, String sourceMotionName, String motionGroupId, TextStyleSpec textStyleSpec, String str7, String str8, String str9, String str10, String str11, Double d7, Double d8, String str12, Double d9, String str13, boolean z4, String str14, Double d10, double d11, String str15, String joinSeparator) {
        Intrinsics.checkNotNullParameter(fieldKey, "fieldKey");
        Intrinsics.checkNotNullParameter(entryAnim, "entryAnim");
        Intrinsics.checkNotNullParameter(sourceMotionName, "sourceMotionName");
        Intrinsics.checkNotNullParameter(motionGroupId, "motionGroupId");
        Intrinsics.checkNotNullParameter(joinSeparator, "joinSeparator");
        this.startFrame = i;
        this.endFrameExcluded = i2;
        this.fieldKey = fieldKey;
        this.templateLines = list;
        this.entryAnim = entryAnim;
        this.exitFadeFrames = i3;
        this.enterFrames = num;
        this.strikethrough = z;
        this.customY = d;
        this.centerX = d2;
        this.maxLines = num2;
        this.maxHeightPx = d3;
        this.fontRelativePath = str;
        this.fontFamilyOverride = str2;
        this.leftXPx = d4;
        this.fallbackFontRelativePath = str3;
        this.fontSha256 = str4;
        this.inkColorHex = str5;
        this.reliefColorHex = str6;
        this.skipAutoWhatsappPrefix = z2;
        this.firstNonEmptyBinding = z3;
        this.declaredWeight = i4;
        this.trackingPx = d5;
        this.minFontSizePx = d6;
        this.sourceMotionName = sourceMotionName;
        this.motionGroupId = motionGroupId;
        this.overrideStyle = textStyleSpec;
        this.textKind = str7;
        this.whiteTextTemplate = str8;
        this.accentTextTemplate = str9;
        this.whiteColorHex = str10;
        this.accentColorHex = str11;
        this.beforePriceFontPx = d7;
        this.afterPriceFontPx = d8;
        this.conditionTextTemplate = str12;
        this.conditionFontPx = d9;
        this.appendCurrencyWhenAbsent = str13;
        this.groupNumericPrice = z4;
        this.priceCurrencyFontRelativePath = str14;
        this.priceCurrencySizePx = d10;
        this.priceCurrencyGapPx = d11;
        this.pricePrefixWhenAbsent = str15;
        this.joinSeparator = joinSeparator;
    }

    public /* synthetic */ TextWindowSpec(int i, int i2, String str, List list, TextEntryAnim textEntryAnim, int i3, Integer num, boolean z, Double d, Double d2, Integer num2, Double d3, String str2, String str3, Double d4, String str4, String str5, String str6, String str7, boolean z2, boolean z3, int i4, double d5, Double d6, String str8, String str9, TextStyleSpec textStyleSpec, String str10, String str11, String str12, String str13, String str14, Double d7, Double d8, String str15, Double d9, String str16, boolean z4, String str17, Double d10, double d11, String str18, String str19, int i5, int i6, DefaultConstructorMarker defaultConstructorMarker) {
        this(i, i2, str, (i5 & 8) != 0 ? null : list, textEntryAnim, (i5 & 32) != 0 ? 0 : i3, (i5 & 64) != 0 ? null : num, (i5 & 128) != 0 ? false : z, (i5 & 256) != 0 ? null : d, (i5 & 512) != 0 ? null : d2, (i5 & 1024) != 0 ? null : num2, (i5 & 2048) != 0 ? null : d3, (i5 & 4096) != 0 ? null : str2, (i5 & 8192) != 0 ? null : str3, (i5 & 16384) != 0 ? null : d4, (32768 & i5) != 0 ? null : str4, (65536 & i5) != 0 ? null : str5, (131072 & i5) != 0 ? null : str6, (262144 & i5) != 0 ? null : str7, (524288 & i5) != 0 ? false : z2, (1048576 & i5) != 0 ? false : z3, (2097152 & i5) != 0 ? 0 : i4, (4194304 & i5) != 0 ? 0.0d : d5, (8388608 & i5) != 0 ? null : d6, (16777216 & i5) != 0 ? "" : str8, (33554432 & i5) != 0 ? "" : str9, (67108864 & i5) != 0 ? null : textStyleSpec, (134217728 & i5) != 0 ? null : str10, (268435456 & i5) != 0 ? null : str11, (536870912 & i5) != 0 ? null : str12, (1073741824 & i5) != 0 ? null : str13, (i5 & Integer.MIN_VALUE) != 0 ? null : str14, (i6 & 1) != 0 ? null : d7, (i6 & 2) != 0 ? null : d8, (i6 & 4) != 0 ? null : str15, (i6 & 8) != 0 ? null : d9, (i6 & 16) != 0 ? null : str16, (i6 & 32) != 0 ? false : z4, (i6 & 64) != 0 ? null : str17, (i6 & 128) != 0 ? null : d10, (i6 & 256) != 0 ? 0.0d : d11, (i6 & 512) != 0 ? null : str18, (i6 & 1024) != 0 ? "\n" : str19);
    }

    public final int getStartFrame() {
        return this.startFrame;
    }

    public final int getEndFrameExcluded() {
        return this.endFrameExcluded;
    }

    public final String getFieldKey() {
        return this.fieldKey;
    }

    public final List<String> getTemplateLines() {
        return this.templateLines;
    }

    public final TextEntryAnim getEntryAnim() {
        return this.entryAnim;
    }

    public final int getExitFadeFrames() {
        return this.exitFadeFrames;
    }

    public final Integer getEnterFrames() {
        return this.enterFrames;
    }

    public final boolean getStrikethrough() {
        return this.strikethrough;
    }

    public final Double getCustomY() {
        return this.customY;
    }

    public final Double getCenterX() {
        return this.centerX;
    }

    public final Integer getMaxLines() {
        return this.maxLines;
    }

    public final Double getMaxHeightPx() {
        return this.maxHeightPx;
    }

    public final String getFontRelativePath() {
        return this.fontRelativePath;
    }

    public final String getFontFamilyOverride() {
        return this.fontFamilyOverride;
    }

    public final Double getLeftXPx() {
        return this.leftXPx;
    }

    public final String getFallbackFontRelativePath() {
        return this.fallbackFontRelativePath;
    }

    public final String getFontSha256() {
        return this.fontSha256;
    }

    public final String getInkColorHex() {
        return this.inkColorHex;
    }

    public final String getReliefColorHex() {
        return this.reliefColorHex;
    }

    public final boolean getSkipAutoWhatsappPrefix() {
        return this.skipAutoWhatsappPrefix;
    }

    public final boolean getFirstNonEmptyBinding() {
        return this.firstNonEmptyBinding;
    }

    public final int getDeclaredWeight() {
        return this.declaredWeight;
    }

    public final double getTrackingPx() {
        return this.trackingPx;
    }

    public final Double getMinFontSizePx() {
        return this.minFontSizePx;
    }

    public final String getSourceMotionName() {
        return this.sourceMotionName;
    }

    public final String getMotionGroupId() {
        return this.motionGroupId;
    }

    public final TextStyleSpec getOverrideStyle() {
        return this.overrideStyle;
    }

    public final String getTextKind() {
        return this.textKind;
    }

    public final String getWhiteTextTemplate() {
        return this.whiteTextTemplate;
    }

    public final String getAccentTextTemplate() {
        return this.accentTextTemplate;
    }

    public final String getWhiteColorHex() {
        return this.whiteColorHex;
    }

    public final String getAccentColorHex() {
        return this.accentColorHex;
    }

    public final Double getBeforePriceFontPx() {
        return this.beforePriceFontPx;
    }

    public final Double getAfterPriceFontPx() {
        return this.afterPriceFontPx;
    }

    public final String getConditionTextTemplate() {
        return this.conditionTextTemplate;
    }

    public final Double getConditionFontPx() {
        return this.conditionFontPx;
    }

    public final String getAppendCurrencyWhenAbsent() {
        return this.appendCurrencyWhenAbsent;
    }

    public final boolean getGroupNumericPrice() {
        return this.groupNumericPrice;
    }

    public final String getPriceCurrencyFontRelativePath() {
        return this.priceCurrencyFontRelativePath;
    }

    public final Double getPriceCurrencySizePx() {
        return this.priceCurrencySizePx;
    }

    public final double getPriceCurrencyGapPx() {
        return this.priceCurrencyGapPx;
    }

    public final String getPricePrefixWhenAbsent() {
        return this.pricePrefixWhenAbsent;
    }

    public final String getJoinSeparator() {
        return this.joinSeparator;
    }
}
