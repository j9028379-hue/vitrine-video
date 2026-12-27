package com.vitrinevideo.engine.video;

import androidx.media3.extractor.text.ttml.TtmlNode;
import com.vitrinevideo.engine.interpreter.TransitionSpec;
import com.vitrinevideo.engine.interpreter.TransitionType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Metadata;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;

/* compiled from: TransitionGeometry.kt */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0005\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0005J\u0018\u0010\u0007\u001a\u0004\u0018\u00010\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fJ\u001e\u0010\r\u001a\u00020\u00052\u0006\u0010\u000e\u001a\u00020\b2\u0006\u0010\u000f\u001a\u00020\u00052\u0006\u0010\u0010\u001a\u00020\u0005¨\u0006\u0011"}, d2 = {"Lcom/vitrinevideo/engine/video/TransitionGeometry;", "", "<init>", "()V", "smoothstep", "", "t", "evaluate", "Lcom/vitrinevideo/engine/video/TransitionMaskState;", "spec", "Lcom/vitrinevideo/engine/interpreter/TransitionSpec;", "frame", "", "sampleIncomingAlpha", "state", "nx", "ny", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class TransitionGeometry {
    public static final TransitionGeometry INSTANCE = new TransitionGeometry();

    /* compiled from: TransitionGeometry.kt */
    @Metadata(k = 3, mv = {2, 0, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[TransitionType.values().length];
            try {
                iArr[TransitionType.QUATRE_VOLETS.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[TransitionType.CASE_VERS_PLEIN_CADRE.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                iArr[TransitionType.BALAYAGE_DIAGONAL.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                iArr[TransitionType.WIPE_DIRECTIONNEL.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                iArr[TransitionType.CROSSFADE.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                iArr[TransitionType.RADIAL_IRIS.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                iArr[TransitionType.DIAGONAL_PUSH.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                iArr[TransitionType.SPLIT_SLIDE.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                iArr[TransitionType.CUT.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
            try {
                iArr[TransitionType.PUNCH.ordinal()] = 10;
            } catch (NoSuchFieldError unused10) {
            }
            try {
                iArr[TransitionType.LAMELLES_OUVERTURE.ordinal()] = 11;
            } catch (NoSuchFieldError unused11) {
            }
            try {
                iArr[TransitionType.LAMELLES_FERMETURE.ordinal()] = 12;
            } catch (NoSuchFieldError unused12) {
            }
            try {
                iArr[TransitionType.ECLAT_COLORE.ordinal()] = 13;
            } catch (NoSuchFieldError unused13) {
            }
            try {
                iArr[TransitionType.PAPIER_OBLIQUE.ordinal()] = 14;
            } catch (NoSuchFieldError unused14) {
            }
            try {
                iArr[TransitionType.POUSSEE_VOILE.ordinal()] = 15;
            } catch (NoSuchFieldError unused15) {
            }
            try {
                iArr[TransitionType.FENTE_HORIZONTALE.ordinal()] = 16;
            } catch (NoSuchFieldError unused16) {
            }
            try {
                iArr[TransitionType.TRANCHE_PIP.ordinal()] = 17;
            } catch (NoSuchFieldError unused17) {
            }
            try {
                iArr[TransitionType.BANDE_OBLIQUE_RECUL.ordinal()] = 18;
            } catch (NoSuchFieldError unused18) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    private TransitionGeometry() {
    }

    public final float smoothstep(float t) {
        float fMax = Math.max(0.0f, Math.min(1.0f, t));
        return fMax * fMax * (3.0f - (fMax * 2.0f));
    }

    public final TransitionMaskState evaluate(TransitionSpec spec, int frame) {
        TransitionMaskState transitionMaskState;
        NormalizedRect normalizedRect;
        Intrinsics.checkNotNullParameter(spec, "spec");
        if (frame < spec.getStartFrame() || frame >= spec.getStartFrame() + spec.getDurationFrames()) {
            return null;
        }
        if (spec.getDurationFrames() <= 1 || spec.getType() == TransitionType.CUT || spec.getType() == TransitionType.PUNCH) {
            return new TransitionMaskState(spec.getType(), 1.0f, CollectionsKt.listOf(new NormalizedRect(0.0f, 0.0f, 1.0f, 1.0f)), 0.0f, 0.0f, 1.0f, null, false, 0.0f, 0.0f, 984, null);
        }
        float startFrame = (frame - spec.getStartFrame()) / (spec.getDurationFrames() - 1);
        float fSmoothstep = smoothstep(startFrame);
        switch (WhenMappings.$EnumSwitchMapping$0[spec.getType().ordinal()]) {
            case 1:
                IntRange intRangeUntil = RangesKt.until(0, 4);
                ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRangeUntil, 10));
                Iterator<Integer> it = intRangeUntil.iterator();
                while (it.hasNext()) {
                    int iNextInt = ((IntIterator) it).nextInt();
                    float fSmoothstep2 = INSTANCE.smoothstep((startFrame - (iNextInt * 0.07f)) / 0.79f);
                    int i = iNextInt % 2;
                    arrayList.add(new NormalizedRect((i * 0.5f) + (i != 0 ? 0.0f : (1.0f - fSmoothstep2) * 0.5f), (iNextInt / 2) * 0.5f, fSmoothstep2 * 0.5f, 0.5f));
                }
                return new TransitionMaskState(spec.getType(), fSmoothstep, arrayList, 0.0f, 0.0f, 0.0f, null, false, 0.0f, 0.0f, 1016, null);
            case 2:
                float f = (fSmoothstep * 0.5f) + 0.5f;
                transitionMaskState = new TransitionMaskState(spec.getType(), fSmoothstep, CollectionsKt.listOf(new NormalizedRect(0.0f, (1.0f - fSmoothstep) * 0.5f, f, f)), 0.0f, 0.0f, 0.0f, null, false, 0.0f, 0.0f, 1016, null);
                break;
            case 3:
                float f2 = (1.24f * fSmoothstep) - 0.24f;
                return new TransitionMaskState(spec.getType(), fSmoothstep, null, f2 + 0.24f, f2, 0.0f, null, false, 0.0f, 0.0f, 996, null);
            case 4:
                if (spec.getSlideWhip()) {
                    return new TransitionMaskState(spec.getType(), fSmoothstep, null, 0.0f, 0.0f, 0.0f, spec.getDirection(), true, fSmoothstep, RangesKt.coerceIn((float) ((spec.getWhipBlurPx() / 720.0d) * (1.0f - Math.abs((startFrame * 2.0f) - 1.0f))), 0.0f, 0.02f), 60, null);
                }
                if (StringsKt.equals(spec.getDirection(), TtmlNode.LEFT, true)) {
                    normalizedRect = new NormalizedRect(1.0f - fSmoothstep, 0.0f, fSmoothstep, 1.0f);
                } else {
                    normalizedRect = new NormalizedRect(0.0f, 0.0f, fSmoothstep, 1.0f);
                }
                transitionMaskState = new TransitionMaskState(spec.getType(), fSmoothstep, CollectionsKt.listOf(normalizedRect), 0.0f, 0.0f, 0.0f, spec.getDirection(), false, 0.0f, 0.0f, 952, null);
                break;
            case 5:
                return new TransitionMaskState(spec.getType(), fSmoothstep, null, 0.0f, 0.0f, fSmoothstep, null, false, 0.0f, 0.0f, 988, null);
            case 6:
                return new TransitionMaskState(spec.getType(), startFrame, null, 0.0f, 0.0f, 0.0f, null, false, 0.0f, 0.0f, 1020, null);
            case 7:
            case 8:
                return new TransitionMaskState(spec.getType(), fSmoothstep, null, 0.0f, 0.0f, 0.0f, null, false, 0.0f, 0.0f, 1020, null);
            case 9:
            case 10:
                return new TransitionMaskState(spec.getType(), 1.0f, CollectionsKt.listOf(new NormalizedRect(0.0f, 0.0f, 1.0f, 1.0f)), 0.0f, 0.0f, 0.0f, null, false, 0.0f, 0.0f, 1016, null);
            case 11:
            case 12:
            case 13:
            case 14:
            case 15:
            case 16:
            case 17:
            case 18:
                return new TransitionMaskState(spec.getType(), fSmoothstep, null, 0.0f, 0.0f, 0.0f, null, false, 0.0f, 0.0f, 1020, null);
            default:
                throw new NoWhenBranchMatchedException();
        }
        return transitionMaskState;
    }

    public final float sampleIncomingAlpha(TransitionMaskState state, float nx, float ny) {
        Intrinsics.checkNotNullParameter(state, "state");
        int i = WhenMappings.$EnumSwitchMapping$0[state.getType().ordinal()];
        if (i != 3) {
            if (i == 5) {
                return state.getAlphaIncoming();
            }
            if (i == 8) {
                float progressQ = 1.0f - state.getProgressQ();
                if (ny >= 0.5f) {
                    progressQ = -progressQ;
                }
                float f = nx + progressQ;
                if (0.0f > f || f > 1.0f) {
                    return 0.0f;
                }
            } else {
                List<NormalizedRect> rects = state.getRects();
                if ((rects instanceof Collection) && rects.isEmpty()) {
                    return 0.0f;
                }
                for (NormalizedRect normalizedRect : rects) {
                    if (nx < normalizedRect.getX() || nx > normalizedRect.getX() + normalizedRect.getW() || ny < normalizedRect.getY() || ny > normalizedRect.getY() + normalizedRect.getH()) {
                    }
                }
                return 0.0f;
            }
        } else if (nx > state.getDiagonalTopX() + ((state.getDiagonalBottomX() - state.getDiagonalTopX()) * ny)) {
            return 0.0f;
        }
        return 1.0f;
    }
}
