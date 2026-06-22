package services;

import java.util.Locale;
import java.util.ResourceBundle;

public class LanguageManager {
    private static Locale currentLocale = new Locale("vi");

    public static void setLocale(String lang) {
        currentLocale = new Locale(lang);
    }

    public static void setLanguage(String lang) {
        currentLocale = new Locale(lang);
    }

    public static String get(String key) {
        try {
            return ResourceBundle.getBundle("messages", currentLocale).getString(key);
        } catch (Exception e) {
            return key;
        }
    }
}