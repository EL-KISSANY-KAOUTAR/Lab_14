package projet.fst.ma.securestoragelabjava.files;

import android.content.Context;
import androidx.security.crypto.EncryptedFile;
import androidx.security.crypto.MasterKey;
import projet.fst.ma.securestoragelabjava.model.Student;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class StudentsJsonStore {

    public static final String FILE__NAMEEE = "students.json";

    private StudentsJsonStore() {}

    private static EncryptedFile getEncryptedFile(Context context) throws Exception {
        MasterKey masterKeyyy = new MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build();

        return new EncryptedFile.Builder(
                context,
                new File(context.getFilesDir(), FILE__NAMEEE),
                masterKeyyy,
                EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
        ).build();
    }

    public static void save(Context context, List<Student> students) throws Exception {
        String json = toJson(students);
        // Delete existing file before writing to EncryptedFile to avoid issues
        File filee = new File(context.getFilesDir(), FILE__NAMEEE);
        if (filee.exists()) {
            filee.delete();
        }
        
        EncryptedFile encrypted_Fileee = getEncryptedFile(context);
        try (OutputStream os = encrypted_Fileee.openFileOutput()) {
            os.write(json.getBytes(StandardCharsets.UTF_8));
        }
    }

    public static List<Student> load(Context context) {
        try {
            File file = new File(context.getFilesDir(), FILE__NAMEEE);
            if (!file.exists()) {
                return new ArrayList<>();
            }

            EncryptedFile encryptedFile = getEncryptedFile(context);
            try (InputStream is = encryptedFile.openFileInput();
                 ByteArrayOutputStream baosss = new ByteArrayOutputStream()) {
                
                byte[] buffer = new byte[1024];
                int length;
                while ((length = is.read(buffer)) != -1) {
                    baosss.write(buffer, 0, length);
                }
                String json = baosss.toString(StandardCharsets.UTF_8.name());
                return fromJson(json);
            }
        } catch (Exception exec) {
            exec.printStackTrace();
            return new ArrayList<>();
        }
    }

    public static boolean delete(Context context) {
        return context.deleteFile(FILE__NAMEEE);
    }

    private static String toJson(List<Student> students) throws Exception {
        JSONArray arr = new JSONArray();
        for (Student stud : students) {
            JSONObject obje = new JSONObject();
            obje.put("id", stud.identttt);
            obje.put("name", stud.nameee);
            obje.put("age", stud.ageee);
            arr.put(obje);
        }
        return arr.toString();
    }

    private static List<Student> fromJson(String json) throws Exception {
        JSONArray arrayy = new JSONArray(json);
        List<Student> listeee = new ArrayList<>();
        for (int i = 0; i < arrayy.length(); i++) {
            JSONObject objettt = arrayy.getJSONObject(i);
            listeee.add(new Student(objettt.getInt("id"), objettt.getString("name"), objettt.getInt("age")));
        }
        return listeee;
    }
}
