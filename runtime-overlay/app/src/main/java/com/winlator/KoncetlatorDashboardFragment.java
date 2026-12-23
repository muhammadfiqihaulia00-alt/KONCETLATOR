package com.winlator;

import android.content.Intent;
import android.net.Uri;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.view.View;
import android.view.ViewGroup;
import android.os.Bundle;
import android.database.Cursor;
import android.provider.OpenableColumns;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.winlator.container.Container;
import com.winlator.container.ContainerManager;
import com.winlator.core.Callback;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class KoncetlatorDashboardFragment extends Fragment {
    private WebView webView;
    private ContainerManager manager;

    @Nullable
    @Override
    public View onCreateView(@NonNull android.view.LayoutInflater inflater, @Nullable ViewGroup parent, @Nullable Bundle state) {
        manager = new ContainerManager(requireContext());
        webView = new WebView(requireContext());
        webView.setBackgroundColor(0xFF090E18);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient());
        webView.addJavascriptInterface(new NativeBridge(), "Koncetlator");
        webView.loadUrl("file:///android_asset/koncetlator-dashboard.html");
        return webView;
    }

    private void refreshPage() {
        if (webView == null) return;
        JSONArray array = new JSONArray();
        for (Container c : manager.getContainers()) {
            JSONObject item = new JSONObject();
            try {
                item.put("id", c.id);
                item.put("name", c.getName());
                item.put("screenSize", c.getScreenSize());
                array.put(item);
            } catch (Exception ignored) { }
        }
        String json = array.toString();
        requireActivity().runOnUiThread(() -> {
            if (webView != null) webView.evaluateJavascript("window.onNativeContainers(" + JSONObject.quote(json) + ")", null);
        });
    }

    private void message(String value) {
        requireActivity().runOnUiThread(() -> {
            if (webView != null) webView.evaluateJavascript("window.onNativeMessage(" + JSONObject.quote(value) + ")", null);
            else Toast.makeText(requireContext(), value, Toast.LENGTH_LONG).show();
        });
    }

    private class NativeBridge {
        @JavascriptInterface
        public String listContainers() {
            JSONArray array = new JSONArray();
            for (Container c : manager.getContainers()) {
                JSONObject item = new JSONObject();
                try {
                    item.put("id", c.id);
                    item.put("name", c.getName());
                    item.put("screenSize", c.getScreenSize());
                    array.put(item);
                } catch (Exception ignored) { }
            }
            return array.toString();
        }

        @JavascriptInterface
        public void createContainer(String configJson) {
            try {
                JSONObject data = new JSONObject(configJson);
                if (data.optString("name").trim().isEmpty()) {
                    message("Nama container wajib diisi.");
                    return;
                }
                if (!data.has("screenSize")) data.put("screenSize", Container.DEFAULT_SCREEN_SIZE);
                if (!data.has("graphicsDriver")) data.put("graphicsDriver", "vortek,gladio");
                if (!data.has("dxwrapper")) data.put("dxwrapper", Container.DEFAULT_DXWRAPPER);
                if (!data.has("audioDriver")) data.put("audioDriver", Container.DEFAULT_AUDIO_DRIVER);
                if (!data.has("box64Preset")) data.put("box64Preset", com.winlator.box64.Box64Preset.DEFAULT);
                if (!data.has("startupSelection")) data.put("startupSelection", Container.STARTUP_SELECTION_ESSENTIAL);
                manager.createContainerAsync(data, container -> {
                    if (container == null) message("Container gagal dibuat. Periksa rootfs dan ruang penyimpanan.");
                    else message("Container " + container.getName() + " berhasil dibuat dengan konfigurasi pilihan.");
                    refreshPage();
                });
            } catch (Exception e) {
                message("Gagal membuat container: " + e.getMessage());
            }
        }

        @JavascriptInterface
        public void editContainer(int id) {
            requireActivity().runOnUiThread(() -> {
                Container c = manager.getContainerById(id);
                if (c == null) { message("Container tidak ditemukan."); return; }
                ((MainActivity) requireActivity()).showFragment(new ContainerDetailFragment(id));
            });
        }

        @JavascriptInterface
        public void activateContainer(int id) {
            Container c = manager.getContainerById(id);
            if (c != null) manager.activateContainer(c);
        }

        @JavascriptInterface
        public void deleteContainer(int id) {
            Container c = manager.getContainerById(id);
            if (c == null) { refreshPage(); return; }
            manager.removeContainerAsync(c, () -> {
                message("Container berhasil dihapus.");
                refreshPage();
            });
        }

        @JavascriptInterface
        public void launchContainer(int id) {
            requireActivity().runOnUiThread(() -> {
                Container c = manager.getContainerById(id);
                if (c == null) { message("Container tidak ditemukan."); return; }
                manager.activateContainer(c);
                Intent intent = new Intent(requireActivity(), XServerDisplayActivity.class);
                intent.putExtra("container_id", id);
                startActivity(intent);
            });
        }

        @JavascriptInterface
        public void openFiles(int id) {
            requireActivity().runOnUiThread(() -> {
                Container c = manager.getContainerById(id);
                if (c == null) { message("Container tidak ditemukan."); return; }
                ((MainActivity) requireActivity()).showFragment(new ContainerFileManagerFragment(id, c.getRootDir().getAbsolutePath()));
            });
        }

        @JavascriptInterface
        public void openNativeContainers() {
            requireActivity().runOnUiThread(() -> ((MainActivity) requireActivity()).showFragment(new ContainersFragment()));
        }

        @JavascriptInterface
        public void pickExe(int containerId) {
            requireActivity().runOnUiThread(() -> {
                Container c = manager.getContainerById(containerId);
                if (c == null) { message("Pilih container yang valid."); return; }
                MainActivity activity = (MainActivity) requireActivity();
                activity.setOpenFileCallback(uri -> copyAndLaunch(c, uri));
                Intent picker = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                picker.addCategory(Intent.CATEGORY_OPENABLE);
                picker.setType("*/*");
                picker.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/octet-stream", "application/x-msdownload", "application/x-msi"});
                activity.startActivityForResult(picker, MainActivity.OPEN_FILE_REQUEST_CODE);
            });
        }
    }

    private void copyAndLaunch(Container container, Uri uri) {
        try {
            String filename = getDisplayName(uri);
            if (filename == null || !(filename.toLowerCase().endsWith(".exe") || filename.toLowerCase().endsWith(".msi"))) {
                message("Pilih file .EXE atau .MSI.");
                return;
            }
            File downloads = new File(container.getUserDir(), "Downloads");
            if (!downloads.exists() && !downloads.mkdirs()) throw new IllegalStateException("Folder Downloads tidak dapat dibuat");
            File target = new File(downloads, filename);
            try (InputStream in = requireContext().getContentResolver().openInputStream(uri);
                 FileOutputStream out = new FileOutputStream(target)) {
                if (in == null) throw new IllegalStateException("File tidak dapat dibaca");
                byte[] buffer = new byte[65536];
                int count;
                while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
            }
            manager.activateContainer(container);
            Intent intent = new Intent(requireActivity(), XServerDisplayActivity.class);
            intent.putExtra("container_id", container.id);
            intent.putExtra("exec_path", target.getAbsolutePath());
            startActivity(intent);
        } catch (Exception e) {
            message("Impor atau peluncuran gagal: " + e.getMessage());
        }
    }

    private String getDisplayName(Uri uri) {
        String result = null;
        try (Cursor cursor = requireContext().getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (index >= 0) result = cursor.getString(index);
            }
        } catch (Exception ignored) { }
        if (result == null) result = uri.getLastPathSegment();
        return result;
    }

    @Override
    public void onDestroyView() {
        if (webView != null) {
            webView.removeJavascriptInterface("Koncetlator");
            webView.destroy();
            webView = null;
        }
        super.onDestroyView();
    }
}
