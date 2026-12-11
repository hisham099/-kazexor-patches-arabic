package app.zaxor.extension.instagram;

import app.zaxor.aurora.AuroraI18n;

/**
 * Vietnamese / Turkish / English / Arabic localization helper with diacritic-insensitive search folding.
 */
public final class InstagramI18n {
    private InstagramI18n() {
    }

    public static boolean isVietnamese() {
        String lang = InstagramSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return AuroraI18n.isVietnamese(lang);
    }

    public static boolean isArabic() {
        String lang = InstagramSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return "ar".equals(AuroraI18n.resolveEffective(lang).split("-")[0]);
    }

    public static boolean isTurkish() {
        String lang = InstagramSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return AuroraI18n.isTurkish(lang);
    }

    public static String t(String vi, String en) {
        String lang = InstagramSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        if (isArabic()) {
            return InstagramArabicDictionary.translate(en);
        }
        return AuroraI18n.selectEnViOrTr(lang, en, vi);
    }

    public static String featureTitle(String id, String vi, String en) {
        String lang = InstagramSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        if (isArabic()) {
            String translated = InstagramArabicFeatures.title(id);
            return translated != null ? translated : InstagramArabicDictionary.translate(en);
        }
        return AuroraI18n.selectEnViOrTr(lang, en, vi);
    }

    public static String featureDescription(String id, String vi, String en) {
        String lang = InstagramSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        if (isArabic()) {
            String translated = InstagramArabicFeatures.description(id);
            return translated != null ? translated : InstagramArabicDictionary.translate(en);
        }
        return AuroraI18n.selectEnViOrTr(lang, en, vi);
    }

    /**
     * Folds Vietnamese & Turkish diacritics (including đ/Đ and ı/İ) and lowercases for instant search.
     */
    public static String fold(String input) {
        return AuroraI18n.foldForSearch(input);
    }

    public static boolean containsFolded(String haystack, String foldedNeedle) {
        if (foldedNeedle == null || foldedNeedle.isEmpty()) {
            return true;
        }
        if (haystack == null || haystack.isEmpty()) {
            return false;
        }
        return fold(haystack).contains(foldedNeedle);
    }
}
