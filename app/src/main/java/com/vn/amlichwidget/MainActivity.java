package com.vn.amlichwidget;

import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WebView webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);

        webView.addJavascriptInterface(new WidgetBridge(), "AndroidWidget");
        webView.setWebViewClient(new WebViewClient());
        webView.loadUrl("file:///android_asset/index.html");
    }

    @Override
    protected void onResume() {
        super.onResume();
        DateWidgetProvider.updateAll(this);
        SummaryWidgetProvider.updateAll(this);
    }

    public class WidgetBridge {
        @JavascriptInterface
        public void syncData(String nextEvent, String weatherShort, String quote) {
            SharedPreferences.Editor editor = getSharedPreferences("WidgetData", MODE_PRIVATE).edit();
            if (nextEvent != null && !nextEvent.isEmpty()) editor.putString("next_event", nextEvent);
            if (weatherShort != null && !weatherShort.isEmpty()) editor.putString("weather_short", weatherShort);
            if (quote != null && !quote.isEmpty()) editor.putString("daily_quote", quote);
            editor.apply();

            runOnUiThread(() -> {
                DateWidgetProvider.updateAll(MainActivity.this);
                SummaryWidgetProvider.updateAll(MainActivity.this);
            });
        }
    }
}
