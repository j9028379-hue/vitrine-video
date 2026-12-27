package com.vitrinevideo.engine.graphics;

import com.vitrinevideo.engine.interpreter.TextOverlaySpec;
import com.vitrinevideo.engine.interpreter.TextWindowSpec;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;

/* compiled from: TextFieldResolver.kt */
@Metadata(d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010$\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010 \n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J*\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\t2\u0012\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00050\u000bJ\"\u0010\f\u001a\u00020\u00052\u0006\u0010\r\u001a\u00020\u00052\b\u0010\u000e\u001a\u0004\u0018\u00010\u00052\u0006\u0010\u0006\u001a\u00020\u0007H\u0002Jd\u0010\u000f\u001a\u0004\u0018\u00010\u00102\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\t2\u0012\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00050\u000b26\u0010\u0011\u001a2\u0012\u0013\u0012\u00110\u0005¢\u0006\f\b\u0013\u0012\b\b\u0014\u0012\u0004\b\b(\u0015\u0012\u0013\u0012\u00110\u0016¢\u0006\f\b\u0013\u0012\b\b\u0014\u0012\u0004\b\b(\u0017\u0012\u0004\u0012\u00020\u00160\u0012JH\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\u00050\u00192\u0006\u0010\u0015\u001a\u00020\u00052\u0006\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u0017\u001a\u00020\u00162\u0006\u0010\u001c\u001a\u00020\u00162\u0018\u0010\u0011\u001a\u0014\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u0016\u0012\u0004\u0012\u00020\u00160\u0012H\u0002¨\u0006\u001d"}, d2 = {"Lcom/vitrinevideo/engine/graphics/TextFieldResolver;", "", "<init>", "()V", "resolveFieldText", "", "window", "Lcom/vitrinevideo/engine/interpreter/TextWindowSpec;", "spec", "Lcom/vitrinevideo/engine/interpreter/TextOverlaySpec;", "responses", "", "displayValue", "key", "raw", "layoutWindow", "Lcom/vitrinevideo/engine/graphics/ResolvedTextWindow;", "measureWidth", "Lkotlin/Function2;", "Lkotlin/ParameterName;", "name", "text", "", "fontSizePx", "splitBalancedLines", "", "maxLines", "", "maxWidthPx", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class TextFieldResolver {
    public static final TextFieldResolver INSTANCE = new TextFieldResolver();

    /* JADX INFO: Access modifiers changed from: private */
    public static final String resolveFieldText$lambda$2(String it) {
        Intrinsics.checkNotNullParameter(it, "it");
        return it;
    }

    private TextFieldResolver() {
    }

    public final String resolveFieldText(final TextWindowSpec window, TextOverlaySpec spec, final Map<String, String> responses) {
        Intrinsics.checkNotNullParameter(window, "window");
        Intrinsics.checkNotNullParameter(spec, "spec");
        Intrinsics.checkNotNullParameter(responses, "responses");
        if (window.getWhiteTextTemplate() != null || window.getAccentTextTemplate() != null) {
            Function1 function1 = StringsKt.equals(spec.getCaseMode(), "majuscules", true) ? new Function1() { // from class: com.vitrinevideo.engine.graphics.TextFieldResolver$$ExternalSyntheticLambda0
                @Override // kotlin.jvm.functions.Function1
                public final Object invoke(Object obj) {
                    return TextFieldResolver.resolveFieldText$lambda$1((String) obj);
                }
            } : new Function1() { // from class: com.vitrinevideo.engine.graphics.TextFieldResolver$$ExternalSyntheticLambda1
                @Override // kotlin.jvm.functions.Function1
                public final Object invoke(Object obj) {
                    return TextFieldResolver.resolveFieldText$lambda$2((String) obj);
                }
            };
            List listListOf = CollectionsKt.listOf((Object[]) new String[]{(String) function1.invoke(resolveFieldText$render(responses, window.getWhiteTextTemplate())), (String) function1.invoke(resolveFieldText$render(responses, window.getAccentTextTemplate()))});
            ArrayList arrayList = new ArrayList();
            for (Object obj : listListOf) {
                if (!StringsKt.isBlank((String) obj)) {
                    arrayList.add(obj);
                }
            }
            return CollectionsKt.joinToString$default(arrayList, " ", null, null, 0, null, null, 62, null);
        }
        List<String> templateLines = window.getTemplateLines();
        if (templateLines != null) {
            List<String> list = templateLines;
            ArrayList arrayList2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
            Iterator<T> it = list.iterator();
            while (it.hasNext()) {
                arrayList2.add(StringsKt.trim((CharSequence) new Regex("\\{([a-zA-Z0-9_]+)\\}").replace((String) it.next(), new Function1() { // from class: com.vitrinevideo.engine.graphics.TextFieldResolver$$ExternalSyntheticLambda2
                    @Override // kotlin.jvm.functions.Function1
                    public final Object invoke(Object obj2) {
                        return TextFieldResolver.resolveFieldText$lambda$5$lambda$4(responses, window, (MatchResult) obj2);
                    }
                })).toString());
            }
            ArrayList arrayList3 = new ArrayList();
            for (Object obj2 : arrayList2) {
                if (((String) obj2).length() > 0) {
                    arrayList3.add(obj2);
                }
            }
            return CollectionsKt.joinToString$default(arrayList3, "\n", null, null, 0, null, null, 62, null);
        }
        List<String> list2 = spec.getFieldBindings().get(window.getFieldKey());
        if (list2 == null) {
            return displayValue(window.getFieldKey(), responses.get(window.getFieldKey()), window);
        }
        ArrayList arrayList4 = new ArrayList();
        for (String str : list2) {
            String strDisplayValue = INSTANCE.displayValue(str, responses.get(str), window);
            if (strDisplayValue.length() <= 0) {
                strDisplayValue = null;
            }
            if (strDisplayValue != null) {
                arrayList4.add(strDisplayValue);
            }
        }
        ArrayList arrayListTake = arrayList4;
        if (window.getFirstNonEmptyBinding()) {
            arrayListTake = CollectionsKt.take(arrayListTake, 1);
        }
        if (arrayListTake.isEmpty()) {
            return "";
        }
        String strJoinToString$default = CollectionsKt.joinToString$default(arrayListTake, window.getJoinSeparator(), null, null, 0, null, null, 62, null);
        if (window.getSkipAutoWhatsappPrefix()) {
            return strJoinToString$default;
        }
        if ((!Intrinsics.areEqual(window.getFieldKey(), "contact") && !Intrinsics.areEqual(window.getFieldKey(), "whatsapp")) || StringsKt.startsWith(strJoinToString$default, "WhatsApp", true)) {
            return strJoinToString$default;
        }
        return "WhatsApp\n" + strJoinToString$default;
    }

    private static final String resolveFieldText$render(final Map<String, String> map, String str) {
        if (str == null) {
            str = "";
        }
        return StringsKt.trim((CharSequence) new Regex("\\{([a-zA-Z0-9_]+)\\}").replace(str, new Function1() { // from class: com.vitrinevideo.engine.graphics.TextFieldResolver$$ExternalSyntheticLambda3
            @Override // kotlin.jvm.functions.Function1
            public final Object invoke(Object obj) {
                return TextFieldResolver.resolveFieldText$render$lambda$0(map, (MatchResult) obj);
            }
        })).toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final CharSequence resolveFieldText$render$lambda$0(Map map, MatchResult m) {
        Intrinsics.checkNotNullParameter(m, "m");
        String str = (String) map.get(m.getGroupValues().get(1));
        String string = str != null ? StringsKt.trim((CharSequence) str).toString() : null;
        if (string == null) {
            string = "";
        }
        return string;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final String resolveFieldText$lambda$1(String it) {
        Intrinsics.checkNotNullParameter(it, "it");
        Locale ROOT = Locale.ROOT;
        Intrinsics.checkNotNullExpressionValue(ROOT, "ROOT");
        String upperCase = it.toUpperCase(ROOT);
        Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
        return upperCase;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final CharSequence resolveFieldText$lambda$5$lambda$4(Map map, TextWindowSpec textWindowSpec, MatchResult m) {
        Intrinsics.checkNotNullParameter(m, "m");
        return INSTANCE.displayValue(m.getGroupValues().get(1), (String) map.get(m.getGroupValues().get(1)), textWindowSpec);
    }

    private final String displayValue(String key, String raw, TextWindowSpec window) {
        String string = raw != null ? StringsKt.trim((CharSequence) raw).toString() : null;
        if (string == null) {
            string = "";
        }
        if (Intrinsics.areEqual(key, "prix") && window.getGroupNumericPrice()) {
            String str = string;
            if (str.length() > 0 && new Regex("^[0-9]+$|^[0-9]{1,3}(?:[  ,.'’][0-9]{3})+$").matches(str)) {
                string = StringsKt.reversed((CharSequence) CollectionsKt.joinToString$default(StringsKt.chunked(StringsKt.reversed((CharSequence) new Regex("[  ,.'’]").replace(str, "")).toString(), 3), " ", null, null, 0, null, null, 62, null)).toString();
            }
        }
        String pricePrefixWhenAbsent = window.getPricePrefixWhenAbsent();
        if (Intrinsics.areEqual(key, "prix") && pricePrefixWhenAbsent != null && string.length() > 0 && !StringsKt.startsWith(string, pricePrefixWhenAbsent, true)) {
            string = pricePrefixWhenAbsent + " " + string;
        }
        String appendCurrencyWhenAbsent = window.getAppendCurrencyWhenAbsent();
        if (!Intrinsics.areEqual(key, "prix") || appendCurrencyWhenAbsent == null) {
            return string;
        }
        String str2 = string;
        if (str2.length() <= 0 || StringsKt.contains((CharSequence) str2, (CharSequence) appendCurrencyWhenAbsent, true)) {
            return string;
        }
        return string + " " + appendCurrencyWhenAbsent;
    }

    /* JADX WARN: Code restructure failed: missing block: B:44:0x00df, code lost:
    
        r14 = r14 - 1.0f;
        r1 = splitBalancedLines(r9, r12, r14, r13, r21);
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public final com.vitrinevideo.engine.graphics.ResolvedTextWindow layoutWindow(com.vitrinevideo.engine.interpreter.TextWindowSpec r18, com.vitrinevideo.engine.interpreter.TextOverlaySpec r19, java.util.Map<java.lang.String, java.lang.String> r20, kotlin.jvm.functions.Function2<? super java.lang.String, ? super java.lang.Float, java.lang.Float> r21) {
        /*
            Method dump skipped, instructions count: 338
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.engine.graphics.TextFieldResolver.layoutWindow(com.vitrinevideo.engine.interpreter.TextWindowSpec, com.vitrinevideo.engine.interpreter.TextOverlaySpec, java.util.Map, kotlin.jvm.functions.Function2):com.vitrinevideo.engine.graphics.ResolvedTextWindow");
    }

    /* JADX WARN: Removed duplicated region for block: B:74:0x02b1  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private final java.util.List<java.lang.String> splitBalancedLines(java.lang.String r26, int r27, float r28, float r29, kotlin.jvm.functions.Function2<? super java.lang.String, ? super java.lang.Float, java.lang.Float> r30) {
        /*
            Method dump skipped, instructions count: 741
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.engine.graphics.TextFieldResolver.splitBalancedLines(java.lang.String, int, float, float, kotlin.jvm.functions.Function2):java.util.List");
    }
}
