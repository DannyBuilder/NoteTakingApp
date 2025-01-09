package client;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Locale;
import java.util.ResourceBundle;
import java.util.prefs.Preferences;

public class LanguageManager {
    private static final String LANGUAGE_KEY = "language";
    private static Locale currentLocale;
    private static final Preferences prefs = Preferences.userNodeForPackage(LanguageManager.class);

    public static void loadLanguage(Stage stage, String langCode) {
        Locale locale = new Locale(langCode);
        currentLocale = locale;
        prefs.put(LANGUAGE_KEY, langCode);

        ResourceBundle bundle = ResourceBundle.getBundle("languages", locale);
        try {
            FXMLLoader loader = new FXMLLoader(LanguageManager.class.getResource("scenes/note.fxml"));
            loader.setResources(bundle);
            Parent root = loader.load();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void loadSavedLanguage(Stage stage) {
        String savedLang = prefs.get(LANGUAGE_KEY, "en");
        loadLanguage(stage, savedLang);
    }

    public static Locale getCurrentLocale() {
        return currentLocale;
    }
}
