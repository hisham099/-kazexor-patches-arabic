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

        values.put("CrashGuard Safe Mode is active after repeated startup crashes. Optional hooks are paused.", "وضع CrashGuard الآمن مفعّل بسبب تكرار تعطل بدء التشغيل. تم إيقاف الخطافات الاختيارية مؤقتاً.");
        values.put("Cannot pause while PIN Lock or Focus Lock is active.", "لا يمكن الإيقاف المؤقت أثناء تفعيل قفل PIN أو قفل التركيز.");
        values.put("Focus Lock cooldown is active; cannot disable early.", "فترة قفل التركيز الإلزامية سارية؛ لا يمكن تعطيله قبل انتهائها.");
        values.put("Aurora X0R Theme & Performance Studio", "استوديو سمات وأداء Aurora X0R");
        values.put("14 themes, 0.25× AGSL Aurora, Glass, Custom Colors & 5 Adaptive Perf Modes", "14 سمة، وتأثير Aurora بتقنية AGSL، والزجاج، وألوان مخصصة، و5 أوضاع أداء تكيفية");
        values.put("Configure PBKDF2 PIN, recents FLAG_SECURE shield, and HTTP/SOCKS5 proxy", "إعداد رمز PIN بتقنية PBKDF2، وحماية شاشة التطبيقات الحديثة عبر FLAG_SECURE، ووكيل HTTP/SOCKS5");
        values.put("Sharing Domain & Home Header", "نطاق المشاركة وعنوان الصفحة الرئيسية");
        values.put("Accent Color, Night Dimmer & Focus Lock", "اللون المميز وخافت الإضاءة الليلي وقفل التركيز");
        values.put("Limit ", "الحد ");
        values.put("MobileConfig Overrides (JSON)", "تجاوزات MobileConfig (JSON)");
        values.put("Edit portable local boolean/long/double/string override table", "تحرير جدول التجاوزات المحلية لقيم true/false والأعداد الصحيحة والعشرية والنصوص");
        values.put("Diagnostics & CrashGuard Log", "التشخيص وسجل CrashGuard");
        values.put("Inspect runtime status and copy bounded diagnostics", "عرض حالة التشغيل ونسخ تقرير تشخيصي محدود");
        values.put("Quick X0R Profiles & Wave T Controls", "ملفات X0R السريعة وعناصر تحكم Wave T");
        values.put("One-tap profiles, Reels budget, mute keywords, Story time & Like style", "ملفات تعريف بلمسة واحدة، وحد Reels اليومي، وكلمات مكتومة، ووقت القصص، ونمط الإعجاب");
        values.put("Private Unsent DMs & Hidden Vault", "الرسائل الخاصة غير المرسلة والخزنة المخفية");
        values.put("Inspect locally archived unsent DMs, hidden chats & one-tap wipe", "عرض الرسائل غير المرسلة المؤرشفة محلياً والمحادثات المخفية ومسحها بلمسة واحدة");
        values.put("Offline Vaults, Storage & Instagram X0R Hub", "الخزائن غير المتصلة والتخزين ومركز Instagram X0R");
        values.put("Inspect Hook Health, cache breakdown, offline bookmarks, story likes & collections", "فحص سلامة الخطافات وتفاصيل الذاكرة المؤقتة والإشارات المرجعية وإعجابات القصص والمجموعات");
        values.put("Live metrics, integrated changelog & GPL-3.0 attribution", "إحصاءات مباشرة وسجل تغييرات مدمج وإشعارات ترخيص GPL-3.0");
        values.put("GPL-3.0 §0 legal notice & upstream ecosystem attributions", "الإشعار القانوني GPL-3.0 §0 وإسناد المكونات والمشروعات الأصلية");
        values.put("Proxy port (1–65535)", "منفذ الوكيل (1–65535)");
        values.put("PIN App Lock & Proxy", "قفل التطبيق برمز PIN والوكيل");
        values.put("Current PIN is required to modify lock settings.", "يلزم إدخال رمز PIN الحالي لتعديل إعدادات القفل.");
        values.put("PIN must be 4–16 digits.", "يجب أن يتكون رمز PIN من 4 إلى 16 رقماً.");
        values.put("Clear PIN", "مسح رمز PIN");
        values.put("Enter current PIN to clear", "أدخل رمز PIN الحالي لمسحه");
        values.put("Confirm Clear PIN", "تأكيد مسح رمز PIN");
        values.put("PIN removed.", "تمت إزالة رمز PIN.");
        values.put("Custom sharing domain", "نطاق مشاركة مخصص");
        values.put("Custom Home header text", "نص مخصص لعنوان الصفحة الرئيسية");
        values.put("Hidden nav tabs CSV (e.g. reels,explore,create)", "تبويبات التنقل المخفية بصيغة CSV (مثل reels,explore,create)");
        values.put("Default startup tab (feed, direct, explore, reels, profile)", "تبويب بدء التشغيل الافتراضي (feed, direct, explore, reels, profile)");
        values.put("Share Domain, Header & Tabs", "نطاق المشاركة والعنوان والتبويبات");
        values.put("Accent hex color (#RRGGBB)", "اللون المميز بصيغة HEX (#RRGGBB)");
        values.put("Night dimmer intensity (0–180)", "شدة خافت الإضاءة الليلي (0–180)");
        values.put("Conscious Gate limit (minutes/day)", "حد بوابة الاستخدام الواعي (دقيقة/يوم)");
        values.put("Display & Focus Lock", "العرض وقفل التركيز");
        values.put("Accent must match #RRGGBB.", "يجب أن يطابق اللون المميز الصيغة #RRGGBB.");
        values.put("Display settings updated.", "تم تحديث إعدادات العرض.");
        values.put("Lock Focus 24h", "تفعيل قفل التركيز لمدة 24 ساعة");
        values.put("24-hour Focus Lock enabled.", "تم تفعيل قفل التركيز لمدة 24 ساعة.");
        values.put("Local vaults cleared.", "تم مسح الخزائن المحلية.");
        values.put("Enter JSON overrides {\"specifier\": value}", "أدخل تجاوزات JSON بالصيغة {\"specifier\": value}");
        values.put("Local overrides reloaded.", "تمت إعادة تحميل التجاوزات المحلية.");
        values.put("Paste backup JSON payload to restore", "الصق بيانات النسخة الاحتياطية JSON لاستعادتها");
        values.put("Backup & Restore Settings", "نسخ الإعدادات احتياطياً واستعادتها");
        values.put("Copy Export JSON", "نسخ ملف JSON المُصدّر");
        values.put("Backup JSON copied to clipboard.", "تم نسخ النسخة الاحتياطية JSON إلى الحافظة.");
        values.put("Import JSON", "استيراد JSON");
        values.put("Settings imported successfully.", "تم استيراد الإعدادات بنجاح.");
        values.put("Invalid or malformed JSON payload.", "بيانات JSON غير صالحة أو ذات تنسيق خاطئ.");
        values.put("Diagnostics copied.", "تم نسخ تقرير التشخيص.");
        values.put("Instagram X0R Hub", "مركز Instagram X0R");
        values.put("X0R Hub report copied.", "تم نسخ تقرير مركز X0R.");
        values.put("Unlock your X0R App PIN first.", "افتح قفل تطبيق X0R برمز PIN أولاً.");
        values.put("Private X0R DM Vault", "خزنة X0R الخاصة بالرسائل");
        values.put("Clear Unsent DMs", "مسح الرسائل غير المرسلة");
        values.put("Cleared local DM archive & media playlist.", "تم مسح أرشيف الرسائل المحلي وقائمة الوسائط.");
        values.put("Balanced X0R", "X0R المتوازن");
        values.put("Minimalist Focus", "التركيز البسيط");
        values.put("Stealth Ghost Max", "التخفي الكامل");
        values.put("Creator HD Studio", "استوديو صانع المحتوى عالي الدقة");
        values.put("Daily Reels Time Budget (5–240 min)", "الحد اليومي لوقت Reels (5–240 دقيقة)");
        values.put("Muted comment/caption keywords (comma-separated)", "كلمات مكتومة في التعليقات/الوصف (افصل بينها بفواصل)");
        values.put("Story timestamp format (24h | 12h | iso | dual)", "تنسيق وقت القصة (24h | 12h | iso | dual)");
        values.put("Like animation preset (classic | minimal_pulse | accent_glow | instant_none)", "نمط حركة الإعجاب (classic | minimal_pulse | accent_glow | instant_none)");
        values.put("Toggle Hidden Chat Vault thread ID (optional)", "معرّف محادثة خزنة المحادثات المخفية (اختياري)");
        values.put("Save Controls", "حفظ عناصر التحكم");
        values.put("Wave T controls saved.", "تم حفظ عناصر تحكم Wave T.");
        values.put("Switch Profile / Rollback", "تبديل الملف الشخصي / التراجع");
        values.put("↩ Rollback to Snapshot", "↩ الرجوع إلى النسخة المحفوظة");
        values.put("Switch X0R Quick Profile", "تبديل ملف X0R السريع");
        values.put("Profile change blocked (Focus Lock or App PIN active).", "تم منع تغيير الملف الشخصي (قفل التركيز أو PIN التطبيق مفعّل).");
        values.put("Licenses & Open-Source Notices", "التراخيص وإشعارات المصادر المفتوحة");
        values.put("All optional switches will return to defaults. Your App Lock PIN is preserved.", "ستعود جميع المفاتيح الاختيارية إلى إعداداتها الافتراضية، وسيظل رمز PIN لقفل التطبيق محفوظاً.");
        values.put("Defaults restored.", "تمت استعادة الإعدادات الافتراضية.");
        values.put("Focus Lock active; reset blocked.", "قفل التركيز مفعّل؛ تم منع إعادة الضبط.");
        values.put("Preset applied.", "تم تطبيق الإعداد السريع.");
        values.put("Cannot pause while PIN Lock or Focus Lock is active.", "لا يمكن الإيقاف المؤقت أثناء تفعيل قفل PIN أو قفل التركيز.");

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
