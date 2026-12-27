package com.vitrinevideo.app.bridge;

import android.content.Context;
import android.content.res.AssetManager;
import android.net.Uri;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import com.google.common.net.HttpHeaders;
import java.io.ByteArrayInputStream;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;

/* compiled from: AssetWebRequestHandler.kt */
@Metadata(d1 = {"\u0000F\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\u0018\u0000 \u001a2\u00020\u0001:\u0001\u001aB\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\f\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005¢\u0006\u0004\b\u0007\u0010\bJ\u001c\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u00122\b\u0010\u0013\u001a\u0004\u0018\u00010\u0014H\u0016J\u001e\u0010\u0015\u001a\u0004\u0018\u00010\u00162\b\u0010\u0011\u001a\u0004\u0018\u00010\u00122\b\u0010\u0013\u001a\u0004\u0018\u00010\u0014H\u0016J\u001c\u0010\u0017\u001a\u00020\u00062\b\u0010\u0011\u001a\u0004\u0018\u00010\u00122\b\u0010\u0018\u001a\u0004\u0018\u00010\u0019H\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u001b\u0010\t\u001a\u00020\n8BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b\r\u0010\u000e\u001a\u0004\b\u000b\u0010\f¨\u0006\u001b"}, d2 = {"Lcom/vitrinevideo/app/bridge/AssetWebViewClient;", "Landroid/webkit/WebViewClient;", "context", "Landroid/content/Context;", "onPageReady", "Lkotlin/Function0;", "", "<init>", "(Landroid/content/Context;Lkotlin/jvm/functions/Function0;)V", "responseBuilder", "Lcom/vitrinevideo/app/bridge/AssetResponseBuilder;", "getResponseBuilder", "()Lcom/vitrinevideo/app/bridge/AssetResponseBuilder;", "responseBuilder$delegate", "Lkotlin/Lazy;", "shouldOverrideUrlLoading", "", "view", "Landroid/webkit/WebView;", "request", "Landroid/webkit/WebResourceRequest;", "shouldInterceptRequest", "Landroid/webkit/WebResourceResponse;", "onPageFinished", "url", "", "Companion", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class AssetWebViewClient extends WebViewClient {
    public static final String ENTRY_URL = "https://appassets.vitrinevideo.local/mockup/vitrine-video-maquette.html";
    public static final String HOST = "appassets.vitrinevideo.local";
    private final Context context;
    private final Function0<Unit> onPageReady;

    /* renamed from: responseBuilder$delegate, reason: from kotlin metadata */
    private final Lazy responseBuilder;

    public AssetWebViewClient(Context context, Function0<Unit> onPageReady) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(onPageReady, "onPageReady");
        this.context = context;
        this.onPageReady = onPageReady;
        this.responseBuilder = LazyKt.lazy(new Function0() { // from class: com.vitrinevideo.app.bridge.AssetWebViewClient$$ExternalSyntheticLambda0
            @Override // kotlin.jvm.functions.Function0
            public final Object invoke() {
                return AssetWebViewClient.responseBuilder_delegate$lambda$0(this.f$0);
            }
        });
    }

    private final AssetResponseBuilder getResponseBuilder() {
        return (AssetResponseBuilder) this.responseBuilder.getValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final AssetResponseBuilder responseBuilder_delegate$lambda$0(AssetWebViewClient assetWebViewClient) {
        AssetManager assets = assetWebViewClient.context.getAssets();
        Intrinsics.checkNotNullExpressionValue(assets, "getAssets(...)");
        return new AssetResponseBuilder(new AndroidAssetDataSource(assets));
    }

    @Override // android.webkit.WebViewClient
    public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
        Uri url;
        if (request == null || (url = request.getUrl()) == null) {
            return true;
        }
        return true ^ Intrinsics.areEqual(url.getHost(), HOST);
    }

    @Override // android.webkit.WebViewClient
    public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
        Uri url;
        String path;
        String strTrimStart;
        Set<Map.Entry<String, String>> setEntrySet;
        Object next;
        String str = null;
        if (request == null || (url = request.getUrl()) == null || !Intrinsics.areEqual(url.getScheme(), "https") || !Intrinsics.areEqual(url.getHost(), HOST) || (path = url.getPath()) == null || (strTrimStart = StringsKt.trimStart(path, '/')) == null) {
            return null;
        }
        String str2 = strTrimStart;
        if (StringsKt.contains$default((CharSequence) str2, (CharSequence) "..", false, 2, (Object) null)) {
            return null;
        }
        if (str2.length() == 0) {
            str2 = "mockup/vitrine-video-maquette.html";
        }
        String str3 = str2;
        Map<String, String> requestHeaders = request.getRequestHeaders();
        if (requestHeaders != null && (setEntrySet = requestHeaders.entrySet()) != null) {
            Iterator<T> it = setEntrySet.iterator();
            while (true) {
                if (!it.hasNext()) {
                    next = null;
                    break;
                }
                next = it.next();
                if (StringsKt.equals((String) ((Map.Entry) next).getKey(), HttpHeaders.RANGE, true)) {
                    break;
                }
            }
            Map.Entry entry = (Map.Entry) next;
            if (entry != null) {
                str = (String) entry.getValue();
            }
        }
        String method = request.getMethod();
        if (method == null) {
            method = "GET";
        }
        try {
            AssetHttpPayload assetHttpPayloadBuild = getResponseBuilder().build(str3, method, str);
            return new WebResourceResponse(assetHttpPayloadBuild.getMimeType(), assetHttpPayloadBuild.getEncoding(), assetHttpPayloadBuild.getStatusCode(), assetHttpPayloadBuild.getReasonPhrase(), assetHttpPayloadBuild.getHeaders(), assetHttpPayloadBuild.getBody());
        } catch (Throwable unused) {
            Map mapEmptyMap = MapsKt.emptyMap();
            byte[] bytes = ("Asset not found: " + str3).getBytes(Charsets.UTF_8);
            Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
            return new WebResourceResponse("text/plain", "UTF-8", 404, "Not Found", mapEmptyMap, new ByteArrayInputStream(bytes));
        }
    }

    @Override // android.webkit.WebViewClient
    public void onPageFinished(WebView view, String url) {
        super.onPageFinished(view, url);
        this.onPageReady.invoke();
    }
}
