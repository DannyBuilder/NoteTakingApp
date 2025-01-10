package client.utils;

import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Properties;
import java.util.ResourceBundle;

public class LocalizationManager {
    private static LocalizationManager instance;
    private Locale currentLocale;
    private ResourceBundle bundle;

    private LocalizationManager() {
        // Load saved language or default to English
        Locale savedLocale = loadSavedLanguage();
        currentLocale = savedLocale != null ? savedLocale : Locale.ENGLISH;
        bundle = ResourceBundle.getBundle("languages", currentLocale);
    }

    public static LocalizationManager getInstance() {
        if (instance == null) {
            instance = new LocalizationManager();
        }
        return instance;
    }

    public ResourceBundle getBundle() {
        return bundle;
    }

    public Locale getCurrentLocale() {
        return currentLocale;
    }

    public void switchLanguage(Locale newLocale) {
        if (currentLocale.equals(newLocale)) return;

        currentLocale = newLocale;
        bundle = ResourceBundle.getBundle("languages", newLocale);
        saveLanguagePreference(newLocale);
        notifyControllers();
    }

    private void notifyControllers() {
        // Notify all scenes to reload with the new language
        SceneManager.reloadAllScenes();
    }

    private void saveLanguagePreference(Locale locale) {
        try (FileWriter writer = new FileWriter("config.properties")) {
            Properties props = new Properties();
            props.setProperty("language", locale.toString());
            props.store(writer, null);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private Locale loadSavedLanguage() {
        try (InputStream input = new FileInputStream("config.properties")) {
            Properties props = new Properties();
            props.load(input);
            String lang = props.getProperty("language");
            return Locale.forLanguageTag(lang.replace('_', '-'));
        } catch (IOException e) {
            return null;
        }
    }
}
