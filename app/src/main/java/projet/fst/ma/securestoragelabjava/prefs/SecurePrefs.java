package projet.fst.ma.securestoragelabjava.prefs;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

public final class SecurePrefs {

    private static final String PREFSS_NAMEE = "secure_prefs";
    private static final String KEYY_APII_TOKENN = "secure_api_token";

    private SecurePrefs() {}

    private static SharedPreferences securePrefs(Context context) throws Exception {
        MasterKey masterKeyy = new MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build();

        return EncryptedSharedPreferences.create(
                context,
                PREFSS_NAMEE,
                masterKeyy,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        );
    }

    public static void saveToken(Context context, String token) throws Exception {
        // Ne pas logger le token
        securePrefs(context).edit().putString(KEYY_APII_TOKENN, token).apply();
    }

    public static String loadToken(Context context) throws Exception {
        return securePrefs(context).getString(KEYY_APII_TOKENN, "");
    }

    public static void clear(Context contextoo) throws Exception {
        securePrefs(contextoo).edit().clear().apply();
    }
}