package com.example.kti_pms.util;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class ImageHelper {

    /**
     * Save image Uri to internal storage folder "tree_photos" and return absolute path.
     * Returns null on failure.
     */
    public static String saveImageToInternal(Context ctx, Uri imageUri, String filename) {
        if (ctx == null || imageUri == null || filename == null) return null;

        File folder = new File(ctx.getFilesDir(), "tree_photos");
        if (!folder.exists()) {
            if (!folder.mkdirs()) {
                Log.e("ImageHelper", "Failed to create folder: " + folder.getAbsolutePath());
                // still continue attempt to write (may fail)
            }
        }

        File outFile = new File(folder, filename);

        InputStream in = null;
        OutputStream out = null;
        try {
            in = ctx.getContentResolver().openInputStream(imageUri);
            if (in == null) {
                Log.e("ImageHelper", "InputStream is null for uri: " + imageUri);
                return null;
            }

            out = new FileOutputStream(outFile);

            byte[] buffer = new byte[4096];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            out.flush();

            Log.d("ImageHelper", "Saved image to " + outFile.getAbsolutePath());
            return outFile.getAbsolutePath();
        } catch (Exception e) {
            Log.e("ImageHelper", "saveImageToInternal error: ", e);
            return null;
        } finally {
            try {
                if (in != null) in.close();
            } catch (Exception ignored) {}
            try {
                if (out != null) out.close();
            } catch (Exception ignored) {}
        }
    }
}
