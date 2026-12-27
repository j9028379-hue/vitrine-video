package com.vitrinevideo.delivery;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import com.vitrinevideo.app.BuildConfig;

/**
 * Read-only Debug/QA preview of the existing V17 end-of-subscription screen.
 *
 * This class and its manifest declaration live only in src/debug. There is no
 * JavascriptInterface, delivery adapter, DeliverySession or CreditLedger here:
 * the preview cannot pay, grant credits, debit a ledger or alter a commercial
 * session. Non-local navigation is refused as a second, defense-in-depth guard.
 */
public final class QaSubscriptionPreviewActivity extends Activity {
    private static final String QA_URL =
            "file:///android_asset/mockup/v17/etapes/index.html?ecran=expire&lang=fr";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Keep an explicit runtime fail-closed guard in addition to the debug
        // source-set and manifest boundary. Release cannot compile this class.
        if (!BuildConfig.DEBUG) {
            finish();
            return;
        }
        WebView webView = new WebView(this);
        webView.setBackgroundColor(Color.WHITE);
        setContentView(webView);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(false);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        settings.setAllowFileAccessFromFileURLs(false);
        // Deliberately do not call addJavascriptInterface and do not inject any
        // of livraison-moteur-*.js. The real etapes.js only renders the V17 view.
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                return !url.startsWith("file:///android_asset/mockup/v17/");
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return !url.startsWith("file:///android_asset/mockup/v17/");
            }
        });
        webView.loadUrl(QA_URL);
    }
}
