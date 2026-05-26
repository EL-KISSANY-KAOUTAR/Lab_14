package projet.fst.ma.securestoragelabjava.prefs;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;
import java.io.IOException;
import java.security.GeneralSecurityException;

public final class AppPrefs {

    private static final String PREFSS_NAMEE = "secure_prefs";
    private static final String KEYY_NAMEE = "pref_name";
    private static final String KEYY_LANGG = "pref_lang";
    private static final String KEYY_THEMEE = "pref_theme";

    private AppPrefs() {}

    private static SharedPreferences getEncryptedPrefs(Context context) throws GeneralSecurityException, IOException {
        MasterKey masterKey = new MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build();

        return EncryptedSharedPreferences.create(
                context,
                PREFSS_NAMEE,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        );
    }

    public static boolean save(Context contextoo, String name, String langg, String themeee, boolean synchro) {
        try {
            SharedPreferences prefs = getEncryptedPrefs(contextoo);
            SharedPreferences.Editor editor = prefs.edit()
                    .putString(KEYY_NAMEE, name)
                    .putString(KEYY_LANGG, langg)
                    .putString(KEYY_THEMEE, themeee);

            if (synchro) {
                return editor.commit();
            } else {
                editor.apply();
                return true;
            }
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static Triple load(Context context) {
        try {
            SharedPreferences prefs = getEncryptedPrefs(context);
            String name = prefs.getString(KEYY_NAMEE, "");
            String lang = prefs.getString(KEYY_LANGG, "fr");
            String theme = prefs.getString(KEYY_THEMEE, "system");
            return new Triple(name, lang, theme);
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
            return new Triple("", "fr", "system");
        }
    }

    public static void clear(Context contextee) {
        try {
            SharedPreferences prefs = getEncryptedPrefs(contextee);
            prefs.edit().clear().apply();
        } catch (GeneralSecurityException | IOException exce) {
            exce.printStackTrace();
        }
    }

    public static final class Triple {
        public final String name;
        public final String lang;
        public final String theme;

        public Triple(String nom, String language, String themeee) {
            this.name = nom;
            this.lang = language;
            this.theme = themeee;
        }

        @Override
        public String toString() {
            return name + "/" + lang + "/" + theme;
        }
    }
}
