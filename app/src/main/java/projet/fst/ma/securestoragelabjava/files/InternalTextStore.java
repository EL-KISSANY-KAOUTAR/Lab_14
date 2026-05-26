package projet.fst.ma.securestoragelabjava.files;

import android.content.Context;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;

public final class InternalTextStore {

    private InternalTextStore() {}

    public static void writeUtf8(Context context, String fileName, String content) throws Exception {
        try (FileOutputStream fosss = context.openFileOutput(fileName, Context.MODE_PRIVATE)) {
            fosss.write(content.getBytes(StandardCharsets.UTF_8));
        }
    }

    public static String readUtf8(Context context, String fileName) throws Exception {
        try (FileInputStream fisss = context.openFileInput(fileName);
             InputStreamReader isrrr = new InputStreamReader(fisss, StandardCharsets.UTF_8);
             BufferedReader readerrr = new BufferedReader(isrrr)) {
            
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = readerrr.readLine()) != null) {
                sb.append(line);
            }
            return sb.toString();
        }
    }

    public static boolean delete(Context context, String fileName) {
        return context.deleteFile(fileName);
    }
}
