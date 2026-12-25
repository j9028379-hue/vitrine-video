package com.vitrinevideo.engine.video

/**
 * GLSL of the original montage engines. Each shader names the function it reproduces; every number
 * comes from that function. `p` is the position from the top left, `px` the pixel index at the
 * output size, colours are 0..1 RGB.
 */
internal object MontageLookShaders {
    const val VERTEX = """
        attribute vec4 aFramePosition;
        varying vec2 vUv;
        void main() {
            gl_Position = aFramePosition;
            vUv = aFramePosition.xy * 0.5 + 0.5;
        }
    """

    private const val HEAD = """
        #ifdef GL_FRAGMENT_PRECISION_HIGH
        precision highp float;
        #else
        precision mediump float;
        #endif
        varying vec2 vUv;
        uniform sampler2D uTex;
        vec3 at(sampler2D s, vec2 p) { return texture2D(s, vec2(p.x, 1.0 - p.y)).rgb; }
        vec2 topDown() { return vec2(vUv.x, 1.0 - vUv.y); }
        float gray(vec3 c) { return dot(c, vec3(0.299, 0.587, 0.114)); }
    """

    const val COPY = HEAD + """
        void main() { gl_FragColor = vec4(at(uTex, topDown()), 1.0); }
    """

    /** Picture read from a take: rows are stored from the top. uCrop = centre and size of the crop. */
    const val STILL = HEAD + """
        uniform vec4 uCrop;
        void main() {
            gl_FragColor = vec4(texture2D(uTex, clamp(uCrop.xy + (topDown() - 0.5) * uCrop.zw, 0.0, 1.0)).rgb, 1.0);
        }
    """

    /** Text laid over a still picture. uBand = top edge and height, as fractions of the frame. */
    const val TEXT_OVER = HEAD + """
        uniform sampler2D uText;
        uniform vec2 uBand;
        void main() {
            vec2 p = topDown();
            vec3 base = at(uTex, p);
            float y = (p.y - uBand.x) / uBand.y;
            vec4 text = y >= 0.0 && y <= 1.0 ? texture2D(uText, vec2(p.x, y)) : vec4(0.0);
            gl_FragColor = vec4(base * (1.0 - text.a) + text.rgb, 1.0);
        }
    """

    /** Gaussian along uStep (one pixel in x or y); TAPS on each side. */
    private const val BLUR = HEAD + """
        uniform vec2 uStep;
        uniform float uSigma;
        void main() {
            vec2 p = topDown();
            vec3 sum = at(uTex, p);
            float total = 1.0;
            for (int i = 1; i <= TAPS; i++) {
                float k = float(i);
                float w = exp(-0.5 * k * k / (uSigma * uSigma));
                sum += w * (at(uTex, p + uStep * k) + at(uTex, p - uStep * k));
                total += 2.0 * w;
            }
            gl_FragColor = vec4(sum / total, 1.0);
        }
    """

    fun blur(taps: Int): String = BLUR.replace("TAPS", taps.toString())

    /** `eq=contrast=1.045:saturation=1.09:brightness=0.008, unsharp=5:5:0.32` (R-T3, on limited-range luma). */
    const val PREPARE_T3 = HEAD + """
        uniform vec2 uPixel;
        float luma(vec3 c) { return dot(c, vec3(0.2126, 0.7152, 0.0722)); }
        vec3 eq(vec3 c) {
            float y = luma(c);
            return (c - vec3(y)) * 1.09 + vec3(y * 1.045 - 0.0136);
        }
        void main() {
            vec2 p = topDown();
            vec3 c = eq(at(uTex, p));
            // 1-4-6-4-1 kernel in both directions, read through bilinear taps.
            vec2 d = uPixel * 1.2;
            float soft = luma(eq(at(uTex, p))) * 0.140625;
            soft += (luma(eq(at(uTex, p + vec2(d.x, 0.0)))) + luma(eq(at(uTex, p - vec2(d.x, 0.0)))) +
                luma(eq(at(uTex, p + vec2(0.0, d.y)))) + luma(eq(at(uTex, p - vec2(0.0, d.y))))) * 0.1171875;
            soft += (luma(eq(at(uTex, p + d))) + luma(eq(at(uTex, p - d))) +
                luma(eq(at(uTex, p + vec2(d.x, -d.y)))) + luma(eq(at(uTex, p + vec2(-d.x, d.y))))) * 0.09765625;
            gl_FragColor = vec4(clamp(c + 0.32 * (luma(c) - soft), 0.0, 1.0), 1.0);
        }
    """

    /** `warm_grade` (R-T2). */
    const val GRADE_T2 = HEAD + """
        void main() {
            vec3 c = ((at(uTex, topDown()) - 0.5) * 1.07 + 0.5) * vec3(1.055, 1.01, 0.94);
            float g = gray(clamp(c, 0.0, 1.0));
            gl_FragColor = vec4(clamp(vec3(g) + (c - vec3(g)) * 1.08, 0.0, 1.0), 1.0);
        }
    """

    /** `apply_cinematic_grade` up to the selective saturation (R-T1). uGain = white balance × exposure. */
    const val GRADE_T1 = HEAD + """
        uniform vec4 uGain;
        float film(float x) {
            if (x < 0.05) return x * 0.44;
            if (x < 0.18) return mix(0.022, 0.13, (x - 0.05) / 0.13);
            if (x < 0.50) return mix(0.13, 0.49, (x - 0.18) / 0.32);
            if (x < 0.82) return mix(0.49, 0.87, (x - 0.50) / 0.32);
            return mix(0.87, 0.985, (x - 0.82) / 0.18);
        }
        void main() {
            vec3 c = clamp(at(uTex, topDown()) * uGain.rgb * vec3(1.055, 1.005, 0.945), 0.0, 1.0);
            c = vec3(film(c.r), film(c.g), film(c.b));
            float y = dot(c, vec3(0.2126, 0.7152, 0.0722));
            c *= 1.0 + clamp((0.35 - y) / 0.35, 0.0, 1.0) * (vec3(0.985, 1.005, 1.018) - 1.0);
            c *= 1.0 + clamp((y - 0.62) / 0.38, 0.0, 1.0) * (vec3(1.030, 1.010, 0.970) - 1.0);
            c = clamp(c, 0.0, 1.0);
            float v = max(c.r, max(c.g, c.b));
            float d = v - min(c.r, min(c.g, c.b));
            if (d > 0.0001) {
                float h = v == c.r ? (c.g - c.b) / d : (v == c.g ? 2.0 + (c.b - c.r) / d : 4.0 + (c.r - c.g) / d);
                // OpenCV hue: half degrees, 0 to 179.
                float hue = floor(mod(h * 30.0 + 180.0, 180.0) + 0.5);
                float k = 1.06;
                if (hue <= 24.0 || hue >= 170.0) k *= 1.10;
                else if (hue >= 35.0 && hue <= 88.0) k *= 0.90;
                else if (hue >= 89.0 && hue <= 135.0) k *= 0.94;
                c = vec3(v) - (vec3(v) - c) * min(k, v / d);
            }
            gl_FragColor = vec4(clamp(c, 0.0, 1.0), 1.0);
        }
    """

    /** End of `apply_cinematic_grade`: local contrast, vignette 0.16, luma grain sigma 0.006 at a quarter size. */
    const val FINISH_T1 = HEAD + """
        uniform sampler2D uSoft;
        uniform sampler2D uGrain;
        uniform vec2 uSize;
        float grain(vec2 cell) { return texture2D(uGrain, (cell + 0.5) / (uSize * 0.25)).r - 0.5; }
        vec4 cubic(float t) {
            // OpenCV INTER_CUBIC weights, A = -0.75.
            float a = -0.75;
            float x0 = ((a * (t + 1.0) - 5.0 * a) * (t + 1.0) + 8.0 * a) * (t + 1.0) - 4.0 * a;
            float x1 = ((a + 2.0) * t - (a + 3.0)) * t * t + 1.0;
            float u = 1.0 - t;
            float x2 = ((a + 2.0) * u - (a + 3.0)) * u * u + 1.0;
            return vec4(x0, x1, x2, 1.0 - x0 - x1 - x2);
        }
        float row(vec2 cell, vec4 w) {
            return dot(w, vec4(grain(cell + vec2(-1.0, 0.0)), grain(cell), grain(cell + vec2(1.0, 0.0)), grain(cell + vec2(2.0, 0.0))));
        }
        void main() {
            vec2 p = topDown();
            vec3 c = clamp(at(uTex, p) * 1.12 - at(uSoft, p) * 0.12, 0.0, 1.0);
            vec2 px = p * uSize - 0.5;
            vec2 n = (px / (uSize - 1.0) - vec2(0.5, 0.48)) / vec2(0.50, 0.62);
            c *= 1.0 - 0.16 * smoothstep(0.48, 0.95, length(n));
            vec2 g = p * uSize * 0.25 - 0.5;
            vec2 cell = floor(g);
            vec4 wx = cubic(g.x - cell.x);
            vec4 wy = cubic(g.y - cell.y);
            float noise = dot(wy, vec4(row(cell + vec2(0.0, -1.0), wx), row(cell, wx),
                row(cell + vec2(0.0, 1.0), wx), row(cell + vec2(0.0, 2.0), wx)));
            // The grain texture stores ±4 sigma.
            gl_FragColor = vec4(clamp(c + noise * 0.048, 0.0, 1.0), 1.0);
        }
    """

    /**
     * `transitions.py` (R-T2), one shape per uShape 1..6. uTex = outgoing (or only) picture,
     * uNext = arriving picture, uSoft = outgoing blurred by 4, uMove = (progress, smoothstep of it).
     */
    const val SHAPES_T2 = HEAD + """
        uniform sampler2D uNext;
        uniform sampler2D uSoft;
        uniform vec2 uSize;
        uniform vec2 uMove;
        uniform int uShape;
        float ease(float x) { x = clamp(x, 0.0, 1.0); return x * x * (3.0 - 2.0 * x); }
        // Hard mask blurred by a gaussian: share of the kernel on the inner side, d and s in pixels.
        float edge(float d, float s) {
            float x = abs(d) / (s * 1.41421356);
            float t = 1.0 / (1.0 + 0.47047 * x);
            float erf = 1.0 - t * (0.3480242 + t * (-0.0958798 + t * 0.7478556)) * exp(-x * x);
            return 0.5 + 0.5 * sign(d) * erf;
        }
        float between(float v, float a, float b, float s) { return edge(v - a, s) * edge(b - v, s); }
        void main() {
            vec2 p = topDown();
            vec2 px = p * uSize - 0.5;
            float w = uSize.x;
            float h = uSize.y;
            float u = uMove.x;
            float q = uMove.y;
            vec3 a = at(uTex, p);
            vec3 b = at(uNext, p);
            vec3 c = a;
            if (uShape == 1) {
                float first = abs(px.x - 0.16 * (px.y - h * 0.5) - w * 0.47) <= q * w * 0.68 ? 1.0 : 0.0;
                float second = abs(px.x + 0.11 * px.y - w * 0.58) <= ease((u - 0.13) / 0.87) * w * 0.58 ? 1.0 : 0.0;
                c = a * max(first, second);
            } else if (uShape == 2) {
                vec2 size = max(vec2(2.0), floor(uSize * vec2(0.12 + 0.88 * q, 0.18 + 0.82 * q)));
                vec2 lo = floor((uSize - size) * 0.5);
                vec2 hi = lo + size;
                vec3 muted = mix(vec3(gray(at(uSoft, p))), a, 0.32);
                c = mix(muted, b, between(px.x, lo.x - 0.5, hi.x + 0.5, 1.4) * between(px.y, lo.y - 0.5, hi.y + 0.5, 1.4));
                vec2 out2 = step(lo - 2.5, px) * step(px, hi + 2.5);
                vec2 in2 = step(lo + 2.5, px) * step(px, hi - 2.5);
                if (q < 0.98 && out2.x * out2.y > 0.5 && in2.x * in2.y < 0.5) c = vec3(255.0, 180.0, 105.0) / 255.0;
            } else if (uShape == 3) {
                float k = ease(1.0 - abs(2.0 * u - 1.0));
                float r = clamp(1.15 - 1.8 * length((px - uSize * vec2(0.72, 0.38)) / uSize), 0.0, 1.0);
                c = a * (1.0 + 0.22 * k) + vec3(255.0, 130.0, 30.0) / 255.0 * r * 0.62 * k;
            } else if (uShape == 4) {
                float y1 = floor(h * 0.31) - 0.5;
                float y2 = floor(h * 0.69) - 0.5;
                float slope = 0.20 * (px.y - h * 0.5);
                float s = 1.2;
                float n = 1.0198039;
                float m1 = edge((-w * 0.2 + ease(u) * w * 1.45 - slope - px.x) / n, s) * edge(y1 - px.y, s);
                float m2 = edge((-w * 0.2 + ease((u - 0.12) / 0.88) * w * 1.45 - slope - px.x) / n, s) * between(px.y, y1, y2, s);
                float m3 = edge((-w * 0.2 + ease((u - 0.23) / 0.77) * w * 1.45 - slope - px.x) / n, s) * edge(px.y - y2, s);
                c = mix(a, b, clamp(m1 + m2 + m3, 0.0, 1.0));
            } else if (uShape == 5) {
                float k = ease(1.0 - abs(2.0 * u - 1.0));
                float e1 = floor(h * 0.29);
                float e2 = floor(h * 0.67);
                float shift = px.y < e1 - 0.5 ? -floor(k * w * 0.075)
                    : (px.y < e2 - 0.5 ? floor(k * w * 0.093) : -floor(k * w * 0.111));
                c = at(uTex, vec2(fract((p.x * w - shift) / w), p.y));
                float gap = floor(4.0 * k);
                if ((px.y > e1 - gap - 0.5 && px.y < e1 + gap - 0.5) || (px.y > e2 - gap - 0.5 && px.y < e2 + gap - 0.5))
                    c = vec3(9.0, 10.0, 12.0) / 255.0;
            } else {
                float d = -w * 0.22 + q * w * 1.44 + 0.21 * (px.y - h * 0.5) - px.x;
                c = mix(vec3(gray(a)), b, edge(d / 1.0218121, 2.0));
            }
            gl_FragColor = vec4(clamp(c, 0.0, 1.0), 1.0);
        }
    """

    /** `_translate_reflect` then `_directional_blur` (R-T1, B-T4). uTravel = (shift, blur) in pixels, signed. */
    const val ACCENT_TRAVEL = HEAD + """
        uniform vec2 uSize;
        uniform vec2 uTravel;
        // BORDER_REFLECT_101
        float mirrored(float x) {
            float last = uSize.x - 1.0;
            return last - abs(last - abs(x));
        }
        // The travel is applied first, then each blur sample moves the already mirrored picture.
        vec3 moved(vec2 p, float shift, float blur) {
            float x = mirrored(mirrored(p.x * uSize.x - 0.5 - blur) - shift);
            return at(uTex, vec2((x + 0.5) / uSize.x, p.y));
        }
        void main() {
            vec2 p = topDown();
            float s = uTravel.x;
            float b = uTravel.y;
            gl_FragColor = vec4(moved(p, s, 0.0) * 0.10 + moved(p, s, b * 0.25) * 0.17 + moved(p, s, b * 0.5) * 0.26 +
                moved(p, s, b * 0.75) * 0.27 + moved(p, s, b) * 0.20, 1.0);
        }
    """

    /** Softness mix then `_chromatic_shift`. uSplit = (soft share, red shift in pixels, width). */
    const val ACCENT_SPLIT = HEAD + """
        uniform sampler2D uSoft;
        uniform vec4 uSplit;
        vec2 beside(vec2 p, float dx) {
            float last = uSplit.z - 1.0;
            return vec2((last - abs(last - abs(p.x * uSplit.z - 0.5 - dx)) + 0.5) / uSplit.z, p.y);
        }
        vec3 lens(vec2 p) { return mix(at(uTex, p), at(uSoft, p), uSplit.x); }
        void main() {
            vec2 p = topDown();
            vec3 c = lens(p);
            if (uSplit.y != 0.0) {
                c.r = lens(beside(p, uSplit.y)).r;
                c.b = lens(beside(p, -uSplit.y)).b;
            }
            gl_FragColor = vec4(c, 1.0);
        }
    """

    const val HIGHLIGHTS = HEAD + """
        void main() {
            gl_FragColor = vec4(vec3(clamp((gray(at(uTex, topDown())) * 255.0 - 150.0) / 105.0, 0.0, 1.0)), 1.0);
        }
    """

    /**
     * Bloom, warm flash and gold sweep of `apply_impact_transition`.
     * uLight = (bloom alpha, flash alpha, sweep alpha, sweep centre); uAxis = sweep axis and offset.
     */
    const val ACCENT_LIGHT = HEAD + """
        uniform sampler2D uSoft;
        uniform vec2 uSize;
        uniform vec4 uLight;
        uniform vec4 uAxis;
        uniform vec4 uFlash;
        void main() {
            vec2 p = topDown();
            vec3 c = at(uTex, p);
            c = mix(c, vec3(1.0, 235.0 / 255.0, 205.0 / 255.0), uLight.x * at(uSoft, p).r);
            c = mix(c, uFlash.rgb, uLight.y);
            vec2 n = (p * uSize - 0.5) / (uSize - 1.0);
            float d = (dot(n, uAxis.xy) + uAxis.z - uLight.w) / 0.10;
            c = mix(c, vec3(1.0, 196.0 / 255.0, 80.0 / 255.0), uLight.z * exp(-0.5 * d * d));
            gl_FragColor = vec4(clamp(c, 0.0, 1.0), 1.0);
        }
    """

    /** Protected subject of `background_fade` (R-T3), before its blur of 18. */
    const val SUBJECT = HEAD + """
        void main() {
            vec2 d = (topDown() - vec2(0.5, 0.47)) / vec2(0.43, 0.39);
            gl_FragColor = vec4(vec3(1.0 - clamp(dot(d, d), 0.0, 1.0)), 1.0);
        }
    """

    /** `background_fade` with the declared luma, saturation, blur and floor. uFade = (luma, saturation, protection, floor). */
    const val BACKGROUND_FADE = HEAD + """
        uniform sampler2D uSoft;
        uniform sampler2D uNext;
        uniform vec4 uFade;
        void main() {
            vec2 p = topDown();
            vec3 dark = at(uSoft, p);
            dark = max(mix(vec3(gray(dark)), dark, uFade.y) * uFade.x, vec3(uFade.w));
            gl_FragColor = vec4(mix(dark, at(uTex, p), at(uNext, p).r * uFade.z), 1.0);
        }
    """

    /**
     * What lies between the picture and the texts. uTone = (closing dim, T3 vignette, T5 gradient).
     * A scrim is (1, top, bottom, top reach) + (bottom start) or (2, centre y, strength, sigma y) + (sigma x).
     */
    const val UNDER_TEXT = HEAD + """
        uniform vec2 uSize;
        uniform vec4 uTone;
        uniform vec4 uScrimA0;
        uniform vec4 uScrimB0;
        uniform vec4 uScrimA1;
        uniform vec4 uScrimB1;
        uniform vec4 uScrimA2;
        uniform vec4 uScrimB2;
        float scrim(vec2 n, vec4 a, vec4 b) {
            if (a.x < 0.5) return 1.0;
            if (a.x < 1.5) return 1.0 - max(clamp(1.0 - n.y / a.w, 0.0, 1.0) * a.y,
                clamp((n.y - b.x) / (1.0 - b.x), 0.0, 1.0) * a.z);
            vec2 d = vec2((n.x - 0.5) / b.x, (n.y - a.y) / a.w);
            return 1.0 - a.z * exp(-0.5 * dot(d, d));
        }
        void main() {
            vec2 p = topDown();
            vec2 px = p * uSize - 0.5;
            vec3 c = at(uTex, p) * uTone.x;
            // vignette_mask (R-T3)
            float r = length((px - uSize * 0.5) / (uSize * 0.5));
            c *= mix(1.0, clamp(1.02 - 0.18 * max(0.0, r - 0.38), 0.78, 1.0), uTone.y);
            // _readability_gradient (R-T5)
            float g = clamp((px.y / uSize.y * 1280.0 - 680.0) / 599.0, 0.0, 1.0);
            c = mix(c, vec3(6.0, 5.0, 4.0) / 255.0, uTone.z * 150.0 / 255.0 * pow(g + 0.000001, 1.25));
            vec2 n = px / (uSize - 1.0);
            c *= scrim(n, uScrimA0, uScrimB0) * scrim(n, uScrimA1, uScrimB1) * scrim(n, uScrimA2, uScrimB2);
            gl_FragColor = vec4(clamp(c, 0.0, 1.0), 1.0);
        }
    """

    /** `apply_transition` (R-T5): two still pictures side by side. uSlide = (travel in pixels, +1 left / -1 right). */
    const val WHIP = HEAD + """
        uniform sampler2D uNext;
        uniform vec2 uSize;
        uniform vec2 uSlide;
        void main() {
            vec2 p = topDown();
            float x = p.x + uSlide.y * uSlide.x / uSize.x;
            vec3 c = x >= 0.0 && x < 1.0 ? at(uTex, vec2(x, p.y)) : at(uNext, vec2(x - uSlide.y, p.y));
            gl_FragColor = vec4(c, 1.0);
        }
    """
}
