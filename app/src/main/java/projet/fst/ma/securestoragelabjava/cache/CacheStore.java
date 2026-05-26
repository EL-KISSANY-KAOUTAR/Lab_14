package projet.fst.ma.securestoragelabjava.cache;

import android.content.Context;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

public final class CacheStore {

    private CacheStore() {}

    public static void write(Context context, String fileName, String content) throws Exception {
        File file = new File(context.getCacheDir(), fileName);
        try (FileOutputStream fosss = new FileOutputStream(file)) {
            fosss.write(content.getBytes(StandardCharsets.UTF_8));
        }
    }

    public static String read(Context context, String fileName) throws Exception {
        File filee = new File(context.getCacheDir(), fileName);
        if (!filee.exists()) return null;

        try (FileInputStream fis = new FileInputStream(filee);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            int length;
            while ((length = fis.read(buffer)) != -1) {
                baos.write(buffer, 0, length);
            }
            return new String(baos.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    public static int purge(Context context) {
        File[] fichiers = context.getCacheDir().listFiles();
        if (fichiers == null) return 0;
        int deleted = 0;
        for (File f : fichiers) {
            if (f.delete()) deleted++;
        }
        return deleted;
    }
}
