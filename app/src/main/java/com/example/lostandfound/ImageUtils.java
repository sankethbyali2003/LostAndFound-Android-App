package com.example.lostandfound;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class ImageUtils {

    /** Copies the picked image into the app's private storage and returns its path. */
    public static String saveImage(Context ctx, Uri uri) {
        try (InputStream in = ctx.getContentResolver().openInputStream(uri)) {
            if (in == null) return null;
            File f = new File(ctx.getFilesDir(), "img_" + System.currentTimeMillis() + ".jpg");
            try (FileOutputStream out = new FileOutputStream(f)) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            }
            return f.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }

    /** Loads a down-sampled bitmap (so big photos do not crash the app). */
    public static Bitmap load(String path, int reqSize) {
        if (path == null || path.isEmpty()) return null;
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, o);
        int sample = 1;
        while (o.outWidth / (sample * 2) >= reqSize && o.outHeight / (sample * 2) >= reqSize) {
            sample *= 2;
        }
        o.inJustDecodeBounds = false;
        o.inSampleSize = sample;
        Bitmap bmp = BitmapFactory.decodeFile(path, o);
        if (bmp == null) return null;

        int rotation = 0;
        try {
            ExifInterface exif = new ExifInterface(path);
            int orient = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, 1);
            if (orient == 6) rotation = 90;
            else if (orient == 3) rotation = 180;
            else if (orient == 8) rotation = 270;
        } catch (IOException ignored) { }

        if (rotation != 0) {
            Matrix m = new Matrix();
            m.postRotate(rotation);
            bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);
        }
        return bmp;
    }
}
