package app.freedev.mochi;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.webkit.WebViewAssetLoader;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

/* Mochi (offline): the whole app is inside this APK (the "assets" folder). No website, no hosting, no internet.
   Photos and notes are stored on the phone by the page itself (IndexedDB). */
public class MainActivity extends Activity {

    private static final String START_URL = "https://appassets.androidplatform.net/assets/index.html";
    private static final String HOST = "appassets.androidplatform.net";
    private static final int REQ_FILE = 1;

    private WebView web;
    private ValueCallback<Uri[]> filePicker;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        getWindow().setStatusBarColor(Color.parseColor("#FFE3EA"));
        if (Build.VERSION.SDK_INT >= 23) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }

        web = new WebView(this);
        setContentView(web);

        // Serves the files from the assets folder as if they were a website
        final WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setUserAgentString(s.getUserAgentString() + " MochiApp/2.0");

        web.addJavascriptInterface(new Bridge(), "Android");

        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return loader.shouldInterceptRequest(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri u = request.getUrl();
                if (HOST.equals(u.getHost())) return false;
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, u));
                } catch (ActivityNotFoundException e) {
                    // nothing can open it
                }
                return true;
            }
        });

        // Lets the page pick photos and videos from the phone, and shows its alert/confirm boxes
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (filePicker != null) filePicker.onReceiveValue(null);
                filePicker = callback;
                // For photos and videos, open the phone's own file picker (Images / Videos on this phone),
                // not Google Photos, because files from Google Photos often cannot be read by the app.
                boolean media = false;
                for (String t : params.getAcceptTypes()) {
                    if (t != null && (t.startsWith("image/") || t.startsWith("video/"))) media = true;
                }
                Intent intent;
                if (media) {
                    /*
                     * Use Android's normal content chooser instead of ACTION_OPEN_DOCUMENT.
                     * ACTION_OPEN_DOCUMENT can show cloud providers (including Google Photos)
                     * as the primary picker. ACTION_GET_CONTENT lets Android offer the
                     * phone's installed Gallery/Files apps and supports multi-selection.
                     * The HTML input already has `multiple`, so return every selected URI.
                     */
                    intent = new Intent(Intent.ACTION_GET_CONTENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType("*/*");
                    intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"});
                    intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,
                            params.getMode() == FileChooserParams.MODE_OPEN_MULTIPLE);
                    intent = Intent.createChooser(intent, "Choose photos or videos from your phone");
                } else {
                    intent = params.createIntent();
                }
                try {
                    startActivityForResult(intent, REQ_FILE);
                } catch (ActivityNotFoundException e) {
                    filePicker = null;
                    return false;
                }
                return true;
            }
        });

        if (state != null) web.restoreState(state);
        else web.loadUrl(START_URL);
    }

    /* Saves the backup file into the phone's Downloads folder, a piece at a time. */
    private class Bridge {
        private OutputStream out;
        private String result = "Could not save the backup";

        @JavascriptInterface
        public void begin(String name) {
            closeQuietly();
            try {
                if (Build.VERSION.SDK_INT >= 29) {
                    ContentValues v = new ContentValues();
                    v.put(MediaStore.Downloads.DISPLAY_NAME, name);
                    v.put(MediaStore.Downloads.MIME_TYPE, "application/octet-stream");
                    v.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                    Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                    out = getContentResolver().openOutputStream(uri);
                } else {
                    File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                    dir.mkdirs();
                    out = new FileOutputStream(new File(dir, name));
                }
                result = "Backup saved in Downloads: " + name;
            } catch (Exception e) {
                out = null;
                result = "Could not save the backup";
            }
        }

        @JavascriptInterface
        public void chunk(String base64) {
            try {
                if (out != null) out.write(Base64.decode(base64, Base64.DEFAULT));
            } catch (Exception e) {
                result = "Could not save the backup";
                closeQuietly();
            }
        }

        @JavascriptInterface
        public String end() {
            closeQuietly();
            return result;
        }

        private void closeQuietly() {
            try {
                if (out != null) out.close();
            } catch (Exception e) {
                // ignore
            }
            out = null;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQ_FILE && filePicker != null) {
            filePicker.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(resultCode, data));
            filePicker = null;
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    protected void onPause() {
        super.onPause();
        web.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
    }

    @Override
    public void onBackPressed() {
        // Ask the page first (close the viewer, leave select mode, go back to Home). If it says no, close the app.
        web.evaluateJavascript("window.mochiBack ? window.mochiBack() : false", value -> {
            if (!"true".equals(value)) finish();
        });
    }
}
