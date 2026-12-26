package app.freedev.mochi;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.util.Size;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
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
                Uri u = request.getUrl();
                if (HOST.equals(u.getHost()) && u.getPath().startsWith("/g/")) return gallery(u);
                return loader.shouldInterceptRequest(u);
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
                    intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType("*/*");
                    intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"});
                    intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, params.getMode() == FileChooserParams.MODE_OPEN_MULTIPLE);
                } else {
                    intent = params.createIntent();
                    intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, params.getMode() == FileChooserParams.MODE_OPEN_MULTIPLE);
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

    private String[] perms() {
        return Build.VERSION.SDK_INT >= 33
                ? new String[]{"android.permission.READ_MEDIA_IMAGES", "android.permission.READ_MEDIA_VIDEO"}
                : new String[]{"android.permission.READ_EXTERNAL_STORAGE"};
    }

    private WebResourceResponse gallery(Uri u) {
        try {
            String key = u.getLastPathSegment();
            boolean video = key.startsWith("v");
            long id = Long.parseLong(key.substring(1));
            Uri item = ContentUris.withAppendedId(video ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                    : MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id);
            if (u.getPath().startsWith("/g/f/"))
                return new WebResourceResponse(getContentResolver().getType(item), null, getContentResolver().openInputStream(item));
            Bitmap b = Build.VERSION.SDK_INT >= 29 ? getContentResolver().loadThumbnail(item, new Size(300, 300), null)
                    : video ? MediaStore.Video.Thumbnails.getThumbnail(getContentResolver(), id, MediaStore.Video.Thumbnails.MINI_KIND, null)
                    : MediaStore.Images.Thumbnails.getThumbnail(getContentResolver(), id, MediaStore.Images.Thumbnails.MINI_KIND, null);
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            b.compress(Bitmap.CompressFormat.JPEG, 80, o);
            return new WebResourceResponse("image/jpeg", null, new ByteArrayInputStream(o.toByteArray()));
        } catch (Exception e) {
            return new WebResourceResponse("text/plain", "utf-8", 404, "Not found", null, new ByteArrayInputStream(new byte[0]));
        }
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] p, int[] results) {
        for (int r : results) {
            if (r == PackageManager.PERMISSION_GRANTED) {
                web.evaluateJavascript("window.openGallery()", null);
                return;
            }
        }
    }

    /* Saves the backup file into the phone's Downloads folder, a piece at a time. */
    private class Bridge {
        private OutputStream out;
        private String result = "Could not save the backup";

        @JavascriptInterface
        public boolean galleryAllowed() {
            for (String p : perms()) if (checkSelfPermission(p) == PackageManager.PERMISSION_GRANTED) return true;
            return false;
        }

        @JavascriptInterface
        public void askGallery() {
            requestPermissions(perms(), 2);
        }

        @JavascriptInterface
        public String galleryList() {
            JSONArray list = new JSONArray();
            String[] cols = {"_id", "media_type", "mime_type", "_display_name", "datetaken", "date_modified"};
            try (Cursor c = getContentResolver().query(MediaStore.Files.getContentUri("external"), cols,
                    "media_type IN (1,3)", null, "date_modified DESC")) {
                while (c != null && c.moveToNext()) {
                    JSONObject o = new JSONObject();
                    o.put("k", (c.getInt(1) == 3 ? "v" : "i") + c.getLong(0));
                    o.put("m", c.getString(2));
                    o.put("n", c.getString(3));
                    o.put("d", c.getLong(4) > 0 ? c.getLong(4) : c.getLong(5) * 1000);
                    list.put(o);
                }
            } catch (Exception e) {
                // show what was read
            }
            return list.toString();
        }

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
            Uri[] picked = WebChromeClient.FileChooserParams.parseResult(resultCode, data);
            if (resultCode == RESULT_OK && data != null && data.getClipData() != null) {
                picked = new Uri[data.getClipData().getItemCount()];
                for (int i = 0; i < picked.length; i++) picked[i] = data.getClipData().getItemAt(i).getUri();
            }
            filePicker.onReceiveValue(picked);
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
