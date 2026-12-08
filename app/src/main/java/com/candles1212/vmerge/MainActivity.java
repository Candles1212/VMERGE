package com.candles1212.vmerge;

import android.app.Activity;
import android.os.Bundle;
import android.view.WindowManager;
import android.webkit.*;
import android.content.Intent;
import android.net.Uri;
import android.provider.MediaStore;
import android.content.ContentValues;
import android.os.Build;
import android.util.Base64;
import android.widget.Toast;
import java.io.OutputStream;
import java.io.IOException;

public class MainActivity extends Activity {
  private WebView web;
  private Uri saveUri;
  private OutputStream saveStream;
  private String saveName = "VMERGE-video.webm";
  private ValueCallback<Uri[]> chooser;
  private static final int PICK_VIDEO = 41;

  @Override public void onCreate(Bundle state) {
    super.onCreate(state);
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    web = new WebView(this);
    setContentView(web);
    WebSettings s = web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setAllowFileAccess(true);
    s.setAllowContentAccess(true);
    s.setMediaPlaybackRequiresUserGesture(false);
    web.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> cb, FileChooserParams params) {
        if (chooser != null) chooser.onReceiveValue(null);
        chooser = cb;
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("video/*");
        i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        startActivityForResult(i, PICK_VIDEO);
        return true;
      }
    });
    web.addJavascriptInterface(new AndroidSave(), "AndroidSave");
    web.loadUrl("file:///android_asset/index.html");
  }

  public class AndroidSave {
    @JavascriptInterface public void begin(String name, String mime) {
      try {
        saveName = name == null ? "VMERGE-video.webm" : name.replaceAll("[^a-zA-Z0-9._-]", "_");
        ContentValues values = new ContentValues();
        values.put(MediaStore.Downloads.DISPLAY_NAME, saveName);
        values.put(MediaStore.Downloads.MIME_TYPE, mime == null ? "video/webm" : mime);
        values.put(MediaStore.Downloads.RELATIVE_PATH, "Download/VMERGE");
        saveUri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
        if (saveUri == null) throw new IOException("Cannot create file in Downloads");
        saveStream = getContentResolver().openOutputStream(saveUri);
        if (saveStream == null) throw new IOException("Cannot open output file");
      } catch (Exception e) { abort(); throw new RuntimeException(e.getMessage()); }
    }
    @JavascriptInterface public void chunk(String base64) {
      try {
        if (saveStream == null) throw new IOException("Save session not started");
        saveStream.write(Base64.decode(base64, Base64.DEFAULT));
      } catch (Exception e) { abort(); throw new RuntimeException(e.getMessage()); }
    }
    @JavascriptInterface public void finish() {
      try { if (saveStream != null) saveStream.close(); saveStream = null; Toast.makeText(MainActivity.this, "Saved in Downloads/VMERGE", Toast.LENGTH_LONG).show(); }
      catch (Exception e) { abort(); throw new RuntimeException(e.getMessage()); }
    }
    @JavascriptInterface public void abort() {
      try { if (saveStream != null) saveStream.close(); } catch (Exception ignored) {}
      saveStream = null;
      if (saveUri != null) { try { getContentResolver().delete(saveUri, null, null); } catch (Exception ignored) {} }
      saveUri = null;
    }
  }

  @Override protected void onActivityResult(int request, int result, Intent data) {
    super.onActivityResult(request, result, data);
    if (request == PICK_VIDEO && chooser != null) {
      Uri[] uris = null;
      if (result == RESULT_OK && data != null) {
        if (data.getClipData() != null) {
          int n = data.getClipData().getItemCount(); uris = new Uri[n];
          for (int i=0;i<n;i++) uris[i]=data.getClipData().getItemAt(i).getUri();
        } else if (data.getData() != null) uris = new Uri[]{data.getData()};
      }
      chooser.onReceiveValue(uris); chooser = null;
    }
  }
  @Override public void onBackPressed() { if (web.canGoBack()) web.goBack(); else super.onBackPressed(); }
}
