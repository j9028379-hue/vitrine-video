package com.vitrinevideo.engine.server;

import androidx.media3.common.C;
import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: ServerSyncContract.kt */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0012\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001B7\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0007\u001a\u00020\b\u0012\b\b\u0002\u0010\t\u001a\u00020\u0005¢\u0006\u0004\b\n\u0010\u000bJ\t\u0010\u0014\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0015\u001a\u00020\u0005HÆ\u0003J\t\u0010\u0016\u001a\u00020\u0005HÆ\u0003J\t\u0010\u0017\u001a\u00020\bHÆ\u0003J\t\u0010\u0018\u001a\u00020\u0005HÆ\u0003J;\u0010\u0019\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00052\b\b\u0002\u0010\u0007\u001a\u00020\b2\b\b\u0002\u0010\t\u001a\u00020\u0005HÆ\u0001J\u0013\u0010\u001a\u001a\u00020\u001b2\b\u0010\u001c\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u001d\u001a\u00020\u0005HÖ\u0001J\t\u0010\u001e\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u0011\u0010\u0006\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u000fR\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012R\u0011\u0010\t\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u000f¨\u0006\u001f"}, d2 = {"Lcom/vitrinevideo/engine/server/ServerEndpointConfig;", "", "apiBaseUrl", "", "connectTimeoutMs", "", "uploadTimeoutMs", "pollIntervalMs", "", "maxPollAttempts", "<init>", "(Ljava/lang/String;IIJI)V", "getApiBaseUrl", "()Ljava/lang/String;", "getConnectTimeoutMs", "()I", "getUploadTimeoutMs", "getPollIntervalMs", "()J", "getMaxPollAttempts", "component1", "component2", "component3", "component4", "component5", "copy", "equals", "", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class ServerEndpointConfig {
    private final String apiBaseUrl;
    private final int connectTimeoutMs;
    private final int maxPollAttempts;
    private final long pollIntervalMs;
    private final int uploadTimeoutMs;

    public static /* synthetic */ ServerEndpointConfig copy$default(ServerEndpointConfig serverEndpointConfig, String str, int i, int i2, long j, int i3, int i4, Object obj) {
        if ((i4 & 1) != 0) {
            str = serverEndpointConfig.apiBaseUrl;
        }
        if ((i4 & 2) != 0) {
            i = serverEndpointConfig.connectTimeoutMs;
        }
        int i5 = i;
        if ((i4 & 4) != 0) {
            i2 = serverEndpointConfig.uploadTimeoutMs;
        }
        int i6 = i2;
        if ((i4 & 8) != 0) {
            j = serverEndpointConfig.pollIntervalMs;
        }
        long j2 = j;
        if ((i4 & 16) != 0) {
            i3 = serverEndpointConfig.maxPollAttempts;
        }
        return serverEndpointConfig.copy(str, i5, i6, j2, i3);
    }

    /* renamed from: component1, reason: from getter */
    public final String getApiBaseUrl() {
        return this.apiBaseUrl;
    }

    /* renamed from: component2, reason: from getter */
    public final int getConnectTimeoutMs() {
        return this.connectTimeoutMs;
    }

    /* renamed from: component3, reason: from getter */
    public final int getUploadTimeoutMs() {
        return this.uploadTimeoutMs;
    }

    /* renamed from: component4, reason: from getter */
    public final long getPollIntervalMs() {
        return this.pollIntervalMs;
    }

    /* renamed from: component5, reason: from getter */
    public final int getMaxPollAttempts() {
        return this.maxPollAttempts;
    }

    public final ServerEndpointConfig copy(String apiBaseUrl, int connectTimeoutMs, int uploadTimeoutMs, long pollIntervalMs, int maxPollAttempts) {
        Intrinsics.checkNotNullParameter(apiBaseUrl, "apiBaseUrl");
        return new ServerEndpointConfig(apiBaseUrl, connectTimeoutMs, uploadTimeoutMs, pollIntervalMs, maxPollAttempts);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ServerEndpointConfig)) {
            return false;
        }
        ServerEndpointConfig serverEndpointConfig = (ServerEndpointConfig) other;
        return Intrinsics.areEqual(this.apiBaseUrl, serverEndpointConfig.apiBaseUrl) && this.connectTimeoutMs == serverEndpointConfig.connectTimeoutMs && this.uploadTimeoutMs == serverEndpointConfig.uploadTimeoutMs && this.pollIntervalMs == serverEndpointConfig.pollIntervalMs && this.maxPollAttempts == serverEndpointConfig.maxPollAttempts;
    }

    public int hashCode() {
        return (((((((this.apiBaseUrl.hashCode() * 31) + this.connectTimeoutMs) * 31) + this.uploadTimeoutMs) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.pollIntervalMs)) * 31) + this.maxPollAttempts;
    }

    public String toString() {
        return "ServerEndpointConfig(apiBaseUrl=" + this.apiBaseUrl + ", connectTimeoutMs=" + this.connectTimeoutMs + ", uploadTimeoutMs=" + this.uploadTimeoutMs + ", pollIntervalMs=" + this.pollIntervalMs + ", maxPollAttempts=" + this.maxPollAttempts + ")";
    }

    public ServerEndpointConfig(String apiBaseUrl, int i, int i2, long j, int i3) {
        Intrinsics.checkNotNullParameter(apiBaseUrl, "apiBaseUrl");
        this.apiBaseUrl = apiBaseUrl;
        this.connectTimeoutMs = i;
        this.uploadTimeoutMs = i2;
        this.pollIntervalMs = j;
        this.maxPollAttempts = i3;
    }

    public /* synthetic */ ServerEndpointConfig(String str, int i, int i2, long j, int i3, int i4, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, (i4 & 2) != 0 ? 15000 : i, (i4 & 4) != 0 ? 120000 : i2, (i4 & 8) != 0 ? C.DEFAULT_MAX_SEEK_TO_PREVIOUS_POSITION_MS : j, (i4 & 16) != 0 ? 120 : i3);
    }

    public final String getApiBaseUrl() {
        return this.apiBaseUrl;
    }

    public final int getConnectTimeoutMs() {
        return this.connectTimeoutMs;
    }

    public final int getUploadTimeoutMs() {
        return this.uploadTimeoutMs;
    }

    public final long getPollIntervalMs() {
        return this.pollIntervalMs;
    }

    public final int getMaxPollAttempts() {
        return this.maxPollAttempts;
    }
}
