package app.zaxor.extension.instagram;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Built-in Arabic UI strings for Instagram X0R.
 *
 * Unknown strings deliberately fall back to English; this avoids showing unrelated or
 * machine-generated translations for technical labels that have not been reviewed yet.
 */
final class InstagramArabicDictionary {
    private static final Map<String, String> STRINGS;

    static {
        Map<String, String> values = new HashMap<>();

        // Core hub labels and settings dialogs (Arabic).
        values.put("Instagram X0R", "إنستغرام X0R");
        values.put("Search features...", "ابحث في الميزات...");
        values.put("All", "الكل");
        values.put("Active", "مفعّل");
        values.put("Inactive", "غير مفعّل");
        values.put("★ Favorites", "★ المفضلة");
        values.put("◷ Recent", "◷ الأخيرة");
        values.put("No matching features found.", "لم يتم العثور على ميزات مطابقة.");
        values.put(" [Build-time]", " [مدمجة أثناء البناء]");
        values.put(" [Restart]", " [تتطلب إعادة التشغيل]");
        values.put("1-TAP QUICK PRESETS", "إعدادات سريعة بلمسة واحدة");
        values.put("Ghost", "التخفي");
        values.put("Clean", "تنظيف");
        values.put("Creator", "إنشاء المحتوى");
        values.put("Focus", "التركيز");
        values.put("Undo last preset", "التراجع عن آخر إعداد سريع");
        values.put("Master Pause", "إيقاف جميع الميزات مؤقتاً");
        values.put("Temporarily restore stock behavior (never bypasses PIN Lock or Focus Lock).", "استعادة سلوك إنستغرام الأصلي مؤقتاً (لا يتجاوز قفل PIN أو قفل التركيز).");
        values.put("Show floating X0R quick pill", "إظهار زر X0R العائم السريع");
        values.put("Turn off if you prefer launching via Settings or shortcut.", "عطّله إذا كنت تفضّل فتح الإعدادات من القائمة الأصلية أو من الاختصار.");
        values.put("POWER TOOLS & LEGAL", "الأدوات المتقدمة والمعلومات القانونية");
        values.put("PIN Lock, Recents Shield & Proxy", "قفل PIN وحماية شاشة التطبيقات الحديثة والوكيل");
        values.put("Save", "حفظ");
        values.put("Apply", "تطبيق");
        values.put("Cancel", "إلغاء");
        values.put("Close", "إغلاق");
        values.put("Confirm", "تأكيد");
        values.put("Clear", "مسح");
        values.put("Copy", "نسخ");
        values.put("Copied", "تم النسخ");
        values.put("Reset", "إعادة ضبط");
        values.put("Applied", "مطبّق");
        values.put("Not patched", "غير مرقّع");
        values.put("Enter current PIN", "أدخل رمز PIN الحالي");
        values.put("Confirm Disabling PIN Lock", "تأكيد تعطيل قفل PIN");
        values.put("Incorrect PIN.", "رمز PIN غير صحيح.");
        values.put("Exit Safe Mode", "الخروج من الوضع الآمن");
        values.put("Reverted to previous configuration.", "تمت استعادة الإعدادات السابقة.");
        values.put("Cleaning media caches...", "جارٍ تنظيف ذاكرة الوسائط المؤقتة...");
        values.put("Reset All to Defaults", "إعادة جميع الإعدادات إلى الافتراضية");
        values.put("Restore default switch values (preserves PIN Lock)", "استعادة القيم الافتراضية للمفاتيح مع الإبقاء على قفل PIN");
        values.put("Current PIN (required to change PIN / weaken lock)", "رمز PIN الحالي (مطلوب لتغيير الرمز أو تخفيف الحماية)");
        values.put("Set / Change PIN (4–16 digits, blank to keep)", "تعيين / تغيير رمز PIN (من 4 إلى 16 رقماً، اتركه فارغاً للإبقاء عليه)");
        values.put("Unlock grace window (seconds)", "مدة السماح قبل طلب رمز PIN مجدداً (بالثواني)");
        values.put("Hide Recents preview (FLAG_SECURE)", "إخفاء معاينة التطبيقات الحديثة (FLAG_SECURE)");
        values.put("Allow Strong Biometric unlock (opt-in)", "السماح بفتح القفل بالقياسات الحيوية القوية");
        values.put("Proxy type (HTTP or SOCKS5)", "نوع الوكيل (HTTP أو SOCKS5)");
        values.put("Proxy host (blank to disable)", "عنوان خادم الوكيل (اتركه فارغاً للتعطيل)");
        values.put("Settings saved.", "تم حفظ الإعدادات.");
        values.put("Security & Proxy saved.", "تم حفظ إعدادات الأمان والوكيل.");
        values.put("Invalid proxy host or port.", "عنوان خادم الوكيل أو المنفذ غير صالح.");
        values.put("Invalid sharing domain.", "نطاق المشاركة غير صالح.");
        values.put("Invalid override JSON.", "بيانات JSON البديلة غير صالحة.");
        values.put("Reset to defaults?", "هل تريد استعادة الإعدادات الافتراضية؟");
        values.put("About, Changelog & Open-Source", "حول التطبيق وسجل التغييرات والمصدر المفتوح");
        values.put("Open-Source Licenses (GPLv3 / MIT / Apache-2.0)", "تراخيص المصادر المفتوحة (GPLv3 / MIT / Apache-2.0)");
        values.put("Instagram X0R Diagnostics", "تشخيص Instagram X0R");
        values.put("Local Vaults & Insights", "المحفوظات المحلية والإحصاءات");
        values.put("Backup / Restore Settings (JSON)", "نسخ الإعدادات احتياطياً واستعادتها (JSON)");
        values.put("Privacy & Ghost Mode", "الخصوصية ووضع التخفي");
        values.put("Ads & Meta AI", "الإعلانات وذكاء Meta الاصطناعي");
        values.put("Feed & Focus", "الخلاصة والتركيز");
        values.put("Reels Controls", "إعدادات Reels");
        values.put("Stories Controls", "إعدادات القصص");
        values.put("Direct Messages", "الرسائل المباشرة");
        values.put("Media & Creation", "الوسائط وإنشاء المحتوى");
        values.put("Appearance & Display", "المظهر والعرض");
        values.put("Power Tools", "الأدوات المتقدمة");
        values.put("Telemetry & System", "القياس عن بُعد والنظام");
        values.put("Setup & Compatibility", "الإعداد والتوافق");

        values.put("Search features...", "ابحث في الميزات...");
        values.put("All", "الكل");
        values.put("Active", "مفعّل");
        values.put("Inactive", "غير مفعّل");
        values.put("★ Favorites", "★ المفضلة");
        values.put("◷ Recent", "◷ الأخيرة");
        values.put("No matching features found.", "لم يتم العثور على ميزات مطابقة.");
        values.put(" [Build-time]", " [مدمجة أثناء البناء]");
        values.put(" [Restart]", " [تتطلب إعادة التشغيل]");
        values.put("1-TAP QUICK PRESETS", "إعدادات سريعة بلمسة واحدة");
        values.put("Ghost", "التخفي");
        values.put("Clean", "تنظيف");
        values.put("Creator", "إنشاء المحتوى");
        values.put("Focus", "التركيز");
        values.put("Undo last preset", "التراجع عن آخر إعداد سريع");
        values.put("Master Pause", "إيقاف الكل مؤقتاً");
        values.put("Show floating X0R quick pill", "إظهار زر X0R العائم السريع");
        values.put("POWER TOOLS & LEGAL", "الأدوات المتقدمة والمعلومات القانونية");
        values.put("PIN Lock, Recents Shield & Proxy", "قفل PIN وحماية التطبيقات الحديثة والوكيل");
        values.put("Save", "حفظ");
        values.put("Apply", "تطبيق");
        values.put("Cancel", "إلغاء");
        values.put("Close", "إغلاق");
        values.put("Confirm", "تأكيد");
        values.put("Clear", "مسح");
        values.put("Copy", "نسخ");
        values.put("Copied", "تم النسخ");
        values.put("Reset", "إعادة ضبط");
        values.put("Open-Source Licenses (GPLv3 / MIT / Apache-2.0)", "تراخيص المصادر المفتوحة (GPLv3 / MIT / Apache-2.0)");
        values.put("About, Changelog & Open-Source", "حول التطبيق وسجل التغييرات والمصدر المفتوح");
        values.put("Instagram X0R Diagnostics", "تشخيص Instagram X0R");
        values.put("Local Vaults & Insights", "المحفوظات المحلية والإحصاءات");
        values.put("Backup / Restore Settings (JSON)", "نسخ الإعدادات احتياطياً واستعادتها (JSON)");
        values.put("Security & Proxy saved.", "تم حفظ إعدادات الأمان والوكيل.");
        values.put("Settings saved.", "تم حفظ الإعدادات.");
        values.put("Incorrect PIN.", "رمز PIN غير صحيح.");
        values.put("Invalid proxy host or port.", "عنوان الوكيل أو المنفذ غير صالح.");
        values.put("Invalid sharing domain.", "نطاق المشاركة غير صالح.");
        values.put("Invalid override JSON.", "بيانات JSON البديلة غير صالحة.");
        values.put("Reset to defaults?", "هل تريد استعادة الإعدادات الافتراضية؟");
        values.put("Restore default switch values (preserves PIN Lock)", "استعادة القيم الافتراضية للمفاتيح مع الإبقاء على قفل PIN");
        values.put("Privacy & Ghost Mode", "الخصوصية ووضع التخفي");
        values.put("Ads & Meta AI", "الإعلانات وذكاء Meta الاصطناعي");
        values.put("Feed & Focus", "الخلاصة والتركيز");
        values.put("Reels Controls", "إعدادات Reels");
        values.put("Stories Controls", "إعدادات القصص");
        values.put("Direct Messages", "الرسائل المباشرة");
        values.put("Media & Creation", "الوسائط وإنشاء المحتوى");
        values.put("Appearance & Display", "المظهر والعرض");
        values.put("Power Tools", "الأدوات المتقدمة");
        values.put("Telemetry & System", "القياس عن بُعد والنظام");
        values.put("Setup & Compatibility", "الإعداد والتوافق");
        STRINGS = Collections.unmodifiableMap(values);
    }

    private InstagramArabicDictionary() {
    }

    static String translate(String english) {
        if (english == null) {
            return "";
        }
        String translated = STRINGS.get(english);
        return translated != null ? translated : english;
    }
}
