package app.flip7.scorecard;

import android.app.Activity;
import android.os.Bundle;
import android.view.ViewGroup;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** Shows the score card web app, served entirely from the APK's assets/www folder. */
public class MainActivity extends Activity {
    // Reserved by Google for in-app content, so it never points at a real site.
    // Saved games belong to this address: changing it would lose them.
    private static final String HOST = "appassets.androidplatform.net";
    private static final String START_URL = "https://" + HOST + "/";

    private static final Map<String, String> MIME = new HashMap<>();
    static {
        MIME.put("html", "text/html");
        MIME.put("js", "text/javascript");
        MIME.put("css", "text/css");
        MIME.put("json", "application/json");
        MIME.put("wasm", "application/wasm");
        MIME.put("woff2", "font/woff2");
        MIME.put("png", "image/png");
    }

    private WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        web = new WebView(this);
        web.setBackgroundColor(getColor(R.color.teal));
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true); // the saved game lives in localStorage
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        web.setWebViewClient(new Client());
        setContentView(web);
        web.loadUrl(START_URL);
    }

    /** Back leaves the app but keeps it as it was, so half-typed scores survive. */
    @Override
    public void onBackPressed() {
        moveTaskToBack(true);
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }

    private class Client extends WebViewClient {
        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            String path = request.getUrl().getPath();
            if (HOST.equals(request.getUrl().getHost()) && path != null) {
                String name = path.equals("/") ? "index.html" : path.substring(1);
                try {
                    String type = MIME.get(name.substring(name.lastIndexOf('.') + 1));
                    return new WebResourceResponse(
                            type == null ? "application/octet-stream" : type,
                            type != null && type.startsWith("text/") ? "utf-8" : null,
                            getAssets().open("www/" + name));
                } catch (IOException missing) {
                    // Falls through to the 404 below.
                }
            }
            return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found",
                    Collections.<String, String>emptyMap(), new ByteArrayInputStream(new byte[0]));
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            return !HOST.equals(request.getUrl().getHost());
        }

        /** Android may kill the page's process to free memory: reopen from the saved game. */
        @Override
        public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
            if (view == web) {
                ((ViewGroup) view.getParent()).removeView(view);
                view.destroy();
                web = null;
                recreate();
            }
            return true;
        }
    }
}
