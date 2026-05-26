package projet.fst.ma.securestoragelabjava;

import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import projet.fst.ma.securestoragelabjava.cache.CacheStore;
import projet.fst.ma.securestoragelabjava.files.InternalTextStore;
import projet.fst.ma.securestoragelabjava.files.StudentsJsonStore;
import projet.fst.ma.securestoragelabjava.model.Student;
import projet.fst.ma.securestoragelabjava.prefs.AppPrefs;
import projet.fst.ma.securestoragelabjava.prefs.SecurePrefs;

import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String VAULT_TAG = "SecureStorageJava";
    private final List<String> availableLangs = Arrays.asList("fr", "en", "ar");

    private EditText inputUsername;
    private EditText inputSecretKey;
    private Spinner langSelector;
    private SwitchCompat darkModeToggle;
    private TextView outputDisplay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputUsername = findViewById(R.id.etName);
        inputSecretKey = findViewById(R.id.etToken);
        langSelector = findViewById(R.id.spLang);
        darkModeToggle = findViewById(R.id.swDark);
        outputDisplay = findViewById(R.id.tvResult);

        initLangSelector();

        Button btnEnregistrer = findViewById(R.id.btnSavePrefs);
        Button btnCharger = findViewById(R.id.btnLoadPrefs);
        Button btnExporterJson = findViewById(R.id.btnSaveJson);
        Button btnImporterJson = findViewById(R.id.btnLoadJson);
        Button btnReinitialiser = findViewById(R.id.btnClear);

        btnEnregistrer.setOnClickListener(v -> enregistrerPreferences());
        btnCharger.setOnClickListener(v -> chargerPreferences());
        btnExporterJson.setOnClickListener(v -> exporterFichierJson());
        btnImporterJson.setOnClickListener(v -> importerFichierJson());
        btnReinitialiser.setOnClickListener(v -> toutEffacer());

        chargerPreferences();
    }

    private void initLangSelector() {
        ArrayAdapter<String> langAdapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, availableLangs);
        langSelector.setAdapter(langAdapter);
    }

    private void enregistrerPreferences() {
        String nomUtilisateur = inputUsername.getText().toString().trim();
        String langueChoisie = availableLangs.get(Math.max(0, langSelector.getSelectedItemPosition()));
        String themeChoisi = darkModeToggle.isChecked() ? "dark" : "light";

        boolean succes = AppPrefs.save(this, nomUtilisateur, langueChoisie, themeChoisi, false);

        String cleSecrete = inputSecretKey.getText().toString().trim();
        if (!cleSecrete.isEmpty()) {
            try {
                SecurePrefs.saveToken(this, cleSecrete);
            } catch (Exception erreur) {
                outputDisplay.setText("Erreur chiffrement : " + erreur.getMessage());
                return;
            }
        }

        Log.d(VAULT_TAG, "Enregistrement ok=" + succes + ", user=" + nomUtilisateur + ", lang=" + langueChoisie + ", theme=" + themeChoisi);

        try {
            CacheStore.write(this, "last_ui.txt", "user=" + nomUtilisateur + ", lang=" + langueChoisie + ", theme=" + themeChoisi);
        } catch (Exception ignored) {}

        outputDisplay.setText("✅ Sauvegarde réussie !\n" + nomUtilisateur + " / " + langueChoisie + " / " + themeChoisi);
    }

    private void chargerPreferences() {
        AppPrefs.Triple donneesChargees = AppPrefs.load(this);

        inputUsername.setText(donneesChargees.name);
        darkModeToggle.setChecked("dark".equals(donneesChargees.theme));

        int indexLang = availableLangs.indexOf(donneesChargees.lang);
        langSelector.setSelection(Math.max(0, indexLang));

        int longueurCle = 0;
        try {
            String cleChargee = SecurePrefs.loadToken(this);
            longueurCle = (cleChargee != null) ? cleChargee.length() : 0;
        } catch (Exception ignored) {}

        outputDisplay.setText("📂 Données chargées :\n" + donneesChargees.name + " / " + donneesChargees.lang + " / " + donneesChargees.theme + "\nToken length: " + longueurCle);

        Log.d(VAULT_TAG, "Chargement : user=" + donneesChargees.name + ", lang=" + donneesChargees.lang + ", theme=" + donneesChargees.theme + ", tokenLength=" + longueurCle);
    }

    private void exporterFichierJson() {
        List<Student> listeEtudiants = Arrays.asList(
                new Student(1, "Amina", 20),
                new Student(2, "Omar", 21),
                new Student(3, "Sara", 19)
        );

        try {
            StudentsJsonStore.save(this, listeEtudiants);
            InternalTextStore.writeUtf8(this, "note.txt", "Export JSON effectué.");
        } catch (Exception erreur) {
            outputDisplay.setText("Erreur export JSON : " + erreur.getMessage());
            return;
        }

        outputDisplay.setText("📝 JSON exporté (" + listeEtudiants.size() + " étudiants)");
    }

    private void importerFichierJson() {
        List<Student> listeImportee = StudentsJsonStore.load(this);

        StringBuilder affichage = new StringBuilder();
        affichage.append("📋 JSON importé (").append(listeImportee.size()).append(")\n");
        for (Student etudiant : listeImportee) {
            affichage.append("- ").append(etudiant.nameee)
                    .append(" (").append(etudiant.ageee).append(" ans)\n");
        }

        outputDisplay.setText(affichage.toString());
    }

    private void toutEffacer() {
        AppPrefs.clear(this);
        try { SecurePrefs.clear(this); } catch (Exception ignored) {}
        StudentsJsonStore.delete(this);
        InternalTextStore.delete(this, "note.txt");
        CacheStore.purge(this);

        inputUsername.setText("");
        inputSecretKey.setText("");
        darkModeToggle.setChecked(false);
        langSelector.setSelection(0);

        outputDisplay.setText("🗑️ Toutes les données ont été effacées.");
        Log.d(VAULT_TAG, "Réinitialisation complète effectuée.");
    }
}