package com.vitrinevideo.app;

/**
 * Keeps the Kotlin stdlib facade reachable from the minified candidate test APK.
 * AndroidX Test's runner initializes TestDirCalculator before the target app
 * classloader is available and otherwise fails on kotlin.LazyKt.
 */
public final class KotlinRuntimeAnchor {
    public static final Class<?> LAZY_KT = kotlin.LazyKt.class;

    private KotlinRuntimeAnchor() {
    }
}
