package com.vitrinevideo.engine.graphics;

import androidx.media3.extractor.text.ttml.TtmlNode;
import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import kotlin.Metadata;
import kotlin.Triple;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;

/* compiled from: TrueTypeFontInspector.kt */
@Metadata(d1 = {"\u0000F\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0012\n\u0000\n\u0002\u0010$\n\u0002\u0010\b\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0005\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u000b\n\u0002\u0010\u0007\n\u0002\b\b\bÆ\u0002\u0018\u00002\u00020\u0001:\u0001\u001dB\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007J,\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\u000b0\t2\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\n2\u0006\u0010\u000f\u001a\u00020\nH\u0002J \u0010\u0010\u001a\u00020\u00112\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u0012\u001a\u00020\n2\u0006\u0010\u000f\u001a\u00020\nH\u0002JG\u0010\u0013\u001a\u001a\u0012\u0004\u0012\u00020\u0015\u0012\u0006\u0012\u0004\u0018\u00010\u0016\u0012\u0006\u0012\u0004\u0018\u00010\u0016\u0018\u00010\u00142\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\n2\u0006\u0010\u000f\u001a\u00020\n2\b\u0010\u0017\u001a\u0004\u0018\u00010\nH\u0002¢\u0006\u0002\u0010\u0018J \u0010\u0019\u001a\u00020\u00072\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u001a\u001a\u00020\n2\u0006\u0010\u001b\u001a\u00020\nH\u0002J\u0014\u0010\u001c\u001a\u00020\n*\u00020\r2\u0006\u0010\u0012\u001a\u00020\nH\u0002¨\u0006\u001e"}, d2 = {"Lcom/vitrinevideo/engine/graphics/TrueTypeFontInspector;", "", "<init>", "()V", "inspect", "Lcom/vitrinevideo/engine/graphics/TrueTypeFontInspector$Info;", "bytes", "", "parseNames", "", "", "", "bb", "Ljava/nio/ByteBuffer;", "table", "size", "bytesAt", "", "index", "parseFvar", "Lkotlin/Triple;", "", "", "statTable", "(Ljava/nio/ByteBuffer;IILjava/lang/Integer;)Lkotlin/Triple;", "bytesAtArray", TtmlNode.START, "length", "getUShort", "Info", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class TrueTypeFontInspector {
    public static final TrueTypeFontInspector INSTANCE = new TrueTypeFontInspector();

    /* compiled from: TrueTypeFontInspector.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0007\n\u0002\b%\b\u0086\b\u0018\u00002\u00020\u0001B]\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0003\u0012\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\u0006\u0012\b\u0010\b\u001a\u0004\u0018\u00010\u0006\u0012\b\u0010\t\u001a\u0004\u0018\u00010\u0006\u0012\u0006\u0010\n\u001a\u00020\u000b\u0012\b\u0010\f\u001a\u0004\u0018\u00010\r\u0012\b\u0010\u000e\u001a\u0004\u0018\u00010\r¢\u0006\u0004\b\u000f\u0010\u0010J\t\u0010#\u001a\u00020\u0003HÆ\u0003J\u0010\u0010$\u001a\u0004\u0018\u00010\u0003HÆ\u0003¢\u0006\u0002\u0010\u0014J\u000b\u0010%\u001a\u0004\u0018\u00010\u0006HÆ\u0003J\u000b\u0010&\u001a\u0004\u0018\u00010\u0006HÆ\u0003J\u000b\u0010'\u001a\u0004\u0018\u00010\u0006HÆ\u0003J\u000b\u0010(\u001a\u0004\u0018\u00010\u0006HÆ\u0003J\t\u0010)\u001a\u00020\u000bHÆ\u0003J\u0010\u0010*\u001a\u0004\u0018\u00010\rHÆ\u0003¢\u0006\u0002\u0010\u001eJ\u0010\u0010+\u001a\u0004\u0018\u00010\rHÆ\u0003¢\u0006\u0002\u0010\u001eJv\u0010,\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u00032\n\b\u0002\u0010\u0005\u001a\u0004\u0018\u00010\u00062\n\b\u0002\u0010\u0007\u001a\u0004\u0018\u00010\u00062\n\b\u0002\u0010\b\u001a\u0004\u0018\u00010\u00062\n\b\u0002\u0010\t\u001a\u0004\u0018\u00010\u00062\b\b\u0002\u0010\n\u001a\u00020\u000b2\n\b\u0002\u0010\f\u001a\u0004\u0018\u00010\r2\n\b\u0002\u0010\u000e\u001a\u0004\u0018\u00010\rHÆ\u0001¢\u0006\u0002\u0010-J\u0013\u0010.\u001a\u00020\u000b2\b\u0010/\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u00100\u001a\u00020\u0003HÖ\u0001J\t\u00101\u001a\u00020\u0006HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012R\u0015\u0010\u0004\u001a\u0004\u0018\u00010\u0003¢\u0006\n\n\u0002\u0010\u0015\u001a\u0004\b\u0013\u0010\u0014R\u0013\u0010\u0005\u001a\u0004\u0018\u00010\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0017R\u0013\u0010\u0007\u001a\u0004\u0018\u00010\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0017R\u0013\u0010\b\u001a\u0004\u0018\u00010\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u0017R\u0013\u0010\t\u001a\u0004\u0018\u00010\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u0017R\u0011\u0010\n\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u001cR\u0015\u0010\f\u001a\u0004\u0018\u00010\r¢\u0006\n\n\u0002\u0010\u001f\u001a\u0004\b\u001d\u0010\u001eR\u0015\u0010\u000e\u001a\u0004\u0018\u00010\r¢\u0006\n\n\u0002\u0010\u001f\u001a\u0004\b \u0010\u001eR\u0011\u0010!\u001a\u00020\u000b8F¢\u0006\u0006\u001a\u0004\b\"\u0010\u001c¨\u00062"}, d2 = {"Lcom/vitrinevideo/engine/graphics/TrueTypeFontInspector$Info;", "", "sfntVersion", "", "weightClass", "familyName", "", "subfamilyName", "fullName", "weightName", "hasWeightAxis", "", "weightAxisMin", "", "weightAxisMax", "<init>", "(ILjava/lang/Integer;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZLjava/lang/Float;Ljava/lang/Float;)V", "getSfntVersion", "()I", "getWeightClass", "()Ljava/lang/Integer;", "Ljava/lang/Integer;", "getFamilyName", "()Ljava/lang/String;", "getSubfamilyName", "getFullName", "getWeightName", "getHasWeightAxis", "()Z", "getWeightAxisMin", "()Ljava/lang/Float;", "Ljava/lang/Float;", "getWeightAxisMax", "canRenderDeclaredBlack", "getCanRenderDeclaredBlack", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "copy", "(ILjava/lang/Integer;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZLjava/lang/Float;Ljava/lang/Float;)Lcom/vitrinevideo/engine/graphics/TrueTypeFontInspector$Info;", "equals", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public static final /* data */ class Info {
        private final String familyName;
        private final String fullName;
        private final boolean hasWeightAxis;
        private final int sfntVersion;
        private final String subfamilyName;
        private final Float weightAxisMax;
        private final Float weightAxisMin;
        private final Integer weightClass;
        private final String weightName;

        /* renamed from: component1, reason: from getter */
        public final int getSfntVersion() {
            return this.sfntVersion;
        }

        /* renamed from: component2, reason: from getter */
        public final Integer getWeightClass() {
            return this.weightClass;
        }

        /* renamed from: component3, reason: from getter */
        public final String getFamilyName() {
            return this.familyName;
        }

        /* renamed from: component4, reason: from getter */
        public final String getSubfamilyName() {
            return this.subfamilyName;
        }

        /* renamed from: component5, reason: from getter */
        public final String getFullName() {
            return this.fullName;
        }

        /* renamed from: component6, reason: from getter */
        public final String getWeightName() {
            return this.weightName;
        }

        /* renamed from: component7, reason: from getter */
        public final boolean getHasWeightAxis() {
            return this.hasWeightAxis;
        }

        /* renamed from: component8, reason: from getter */
        public final Float getWeightAxisMin() {
            return this.weightAxisMin;
        }

        /* renamed from: component9, reason: from getter */
        public final Float getWeightAxisMax() {
            return this.weightAxisMax;
        }

        public final Info copy(int sfntVersion, Integer weightClass, String familyName, String subfamilyName, String fullName, String weightName, boolean hasWeightAxis, Float weightAxisMin, Float weightAxisMax) {
            return new Info(sfntVersion, weightClass, familyName, subfamilyName, fullName, weightName, hasWeightAxis, weightAxisMin, weightAxisMax);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Info)) {
                return false;
            }
            Info info = (Info) other;
            return this.sfntVersion == info.sfntVersion && Intrinsics.areEqual(this.weightClass, info.weightClass) && Intrinsics.areEqual(this.familyName, info.familyName) && Intrinsics.areEqual(this.subfamilyName, info.subfamilyName) && Intrinsics.areEqual(this.fullName, info.fullName) && Intrinsics.areEqual(this.weightName, info.weightName) && this.hasWeightAxis == info.hasWeightAxis && Intrinsics.areEqual((Object) this.weightAxisMin, (Object) info.weightAxisMin) && Intrinsics.areEqual((Object) this.weightAxisMax, (Object) info.weightAxisMax);
        }

        public int hashCode() {
            int i = this.sfntVersion * 31;
            Integer num = this.weightClass;
            int iHashCode = (i + (num == null ? 0 : num.hashCode())) * 31;
            String str = this.familyName;
            int iHashCode2 = (iHashCode + (str == null ? 0 : str.hashCode())) * 31;
            String str2 = this.subfamilyName;
            int iHashCode3 = (iHashCode2 + (str2 == null ? 0 : str2.hashCode())) * 31;
            String str3 = this.fullName;
            int iHashCode4 = (iHashCode3 + (str3 == null ? 0 : str3.hashCode())) * 31;
            String str4 = this.weightName;
            int iHashCode5 = (((iHashCode4 + (str4 == null ? 0 : str4.hashCode())) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.hasWeightAxis)) * 31;
            Float f = this.weightAxisMin;
            int iHashCode6 = (iHashCode5 + (f == null ? 0 : f.hashCode())) * 31;
            Float f2 = this.weightAxisMax;
            return iHashCode6 + (f2 != null ? f2.hashCode() : 0);
        }

        public String toString() {
            return "Info(sfntVersion=" + this.sfntVersion + ", weightClass=" + this.weightClass + ", familyName=" + this.familyName + ", subfamilyName=" + this.subfamilyName + ", fullName=" + this.fullName + ", weightName=" + this.weightName + ", hasWeightAxis=" + this.hasWeightAxis + ", weightAxisMin=" + this.weightAxisMin + ", weightAxisMax=" + this.weightAxisMax + ")";
        }

        public Info(int i, Integer num, String str, String str2, String str3, String str4, boolean z, Float f, Float f2) {
            this.sfntVersion = i;
            this.weightClass = num;
            this.familyName = str;
            this.subfamilyName = str2;
            this.fullName = str3;
            this.weightName = str4;
            this.hasWeightAxis = z;
            this.weightAxisMin = f;
            this.weightAxisMax = f2;
        }

        public final int getSfntVersion() {
            return this.sfntVersion;
        }

        public final Integer getWeightClass() {
            return this.weightClass;
        }

        public final String getFamilyName() {
            return this.familyName;
        }

        public final String getSubfamilyName() {
            return this.subfamilyName;
        }

        public final String getFullName() {
            return this.fullName;
        }

        public final String getWeightName() {
            return this.weightName;
        }

        public final boolean getHasWeightAxis() {
            return this.hasWeightAxis;
        }

        public final Float getWeightAxisMin() {
            return this.weightAxisMin;
        }

        public final Float getWeightAxisMax() {
            return this.weightAxisMax;
        }

        public final boolean getCanRenderDeclaredBlack() {
            Float f;
            if (this.hasWeightAxis && (f = this.weightAxisMax) != null) {
                Intrinsics.checkNotNull(f);
                if (f.floatValue() >= 900.0f) {
                    return true;
                }
            }
            return false;
        }
    }

    private TrueTypeFontInspector() {
    }

    /* JADX WARN: Removed duplicated region for block: B:27:0x009b  */
    /* JADX WARN: Removed duplicated region for block: B:32:0x00b5  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public final com.vitrinevideo.engine.graphics.TrueTypeFontInspector.Info inspect(byte[] r14) {
        /*
            Method dump skipped, instructions count: 314
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.engine.graphics.TrueTypeFontInspector.inspect(byte[]):com.vitrinevideo.engine.graphics.TrueTypeFontInspector$Info");
    }

    private final Map<Integer, String> parseNames(ByteBuffer bb, int table, int size) {
        char c;
        String strTrim;
        TrueTypeFontInspector trueTypeFontInspector = this;
        int i = table + 6;
        if (i > size) {
            return MapsKt.emptyMap();
        }
        getUShort(bb, table);
        int uShort = trueTypeFontInspector.getUShort(bb, table + 2);
        int uShort2 = trueTypeFontInspector.getUShort(bb, table + 4);
        HashMap map = new HashMap();
        char c2 = 0;
        int i2 = 0;
        while (i2 < uShort) {
            int i3 = (i2 * 12) + i;
            if (i3 + 12 > size) {
                break;
            }
            int uShort3 = trueTypeFontInspector.getUShort(bb, i3);
            int uShort4 = trueTypeFontInspector.getUShort(bb, i3 + 2);
            int uShort5 = trueTypeFontInspector.getUShort(bb, i3 + 6);
            int uShort6 = trueTypeFontInspector.getUShort(bb, i3 + 8);
            int uShort7 = table + uShort2 + trueTypeFontInspector.getUShort(bb, i3 + 10);
            if (uShort7 + uShort6 <= size) {
                Integer[] numArr = new Integer[4];
                numArr[c2] = 1;
                numArr[1] = 2;
                numArr[2] = 4;
                int i4 = 3;
                numArr[3] = 17;
                if (SetsKt.setOf((Object[]) numArr).contains(Integer.valueOf(uShort5))) {
                    byte[] bArr = new byte[uShort6];
                    int i5 = 0;
                    while (i5 < uShort6) {
                        bArr[i5] = INSTANCE.bytesAt(bb, uShort7 + i5, size);
                        i5++;
                        i4 = 3;
                    }
                    if (uShort3 == i4 || (uShort3 == 0 && uShort4 >= 4)) {
                        c = 0;
                        strTrim = StringsKt.trim(new String(bArr, Charsets.UTF_16BE), 0);
                    } else {
                        c = 0;
                        strTrim = StringsKt.trim(new String(bArr, Charsets.ISO_8859_1), 0);
                    }
                    if (!StringsKt.isBlank(strTrim) && !map.containsKey(Integer.valueOf(uShort5))) {
                        map.put(Integer.valueOf(uShort5), strTrim);
                    }
                } else {
                    c = 0;
                }
            } else {
                c = c2;
            }
            i2++;
            trueTypeFontInspector = this;
            c2 = c;
        }
        return map;
    }

    private final byte bytesAt(ByteBuffer bb, int index, int size) {
        if (index < 0 || index >= size) {
            return (byte) 0;
        }
        return bb.get(index);
    }

    private final Triple<Boolean, Float, Float> parseFvar(ByteBuffer bb, int table, int size, Integer statTable) {
        Integer next;
        int i = table + 16;
        if (i > size) {
            return null;
        }
        int uShort = getUShort(bb, table + 8);
        int uShort2 = getUShort(bb, table + 10);
        Iterator<Integer> it = RangesKt.until(0, uShort).iterator();
        while (true) {
            if (!it.hasNext()) {
                next = null;
                break;
            }
            next = it.next();
            int iIntValue = (next.intValue() * uShort2) + i;
            if (iIntValue + 20 <= size && Intrinsics.areEqual(new String(INSTANCE.bytesAtArray(bb, iIntValue, 4), Charsets.US_ASCII), "wght")) {
                break;
            }
        }
        Integer num = next;
        if (num == null) {
            return new Triple<>(false, null, null);
        }
        if (i + (num.intValue() * uShort2) + 20 > size) {
            return null;
        }
        return new Triple<>(true, Float.valueOf(bb.getInt(r12 + 4) / 65536.0f), Float.valueOf(bb.getInt(r12 + 12) / 65536.0f));
    }

    private final byte[] bytesAtArray(ByteBuffer bb, int start, int length) {
        byte[] bArr = new byte[length];
        for (int i = 0; i < length; i++) {
            bArr[i] = INSTANCE.bytesAt(bb, start + i, Integer.MAX_VALUE);
        }
        return bArr;
    }

    private final int getUShort(ByteBuffer byteBuffer, int i) {
        return (byteBuffer.get(i + 1) & 255) | ((byteBuffer.get(i) & 255) << 8);
    }
}
