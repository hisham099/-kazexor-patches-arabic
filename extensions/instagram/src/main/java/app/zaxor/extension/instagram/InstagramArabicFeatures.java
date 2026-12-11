package app.zaxor.extension.instagram;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** Native Arabic feature catalog. Keys are stable feature IDs, never English display strings. */
public final class InstagramArabicFeatures {
    private static final Map<String, String> TITLES;
    private static final Map<String, String> DESCRIPTIONS;

    static {
        Map<String, String> t = new HashMap<>();
        Map<String, String> d = new HashMap<>();
        put(t, d, "RESTORE_TRUST", "استعادة الثقة في النسخ المعاد توقيعها", "يسمح باجتياز فحوص الشهادة الداخلية وتشغيل الروابط العميقة في النسخة المعدّلة، مع الحفاظ على نطاق التوقيع.");
        put(t, d, "INSTALL_BESIDE_META_APPS", "التثبيت بجانب تطبيقات Meta", "يعزل صلاحيات التوقيع المشتركة لتجنب تعارض التثبيت مع Messenger وFacebook وThreads.");
        put(t, d, "REMOVE_BUILD_EXPIRED_POPUP", "إزالة تنبيه انتهاء صلاحية الإصدار", "يمنع نوافذ التنبيه الخاصة بقدم الإصدار ورسائل فرض التحديث.");
        put(t, d, "DISABLE_PLAY_AUTO_UPDATES", "منع متجر Play من استبدال النسخة المعدّلة", "يرفع رقم إصدار الحزمة ويعرض الرقم الداخلي الأصلي لمنع متجر Play من استبدال النسخة المعدّلة.");
        put(t, d, "CLONE_INSTAGRAM", "استنساخ Instagram للتثبيت بجانب الأصلي", "يغيّر اسم الحزمة ومزوّدي المحتوى والصلاحيات اللازمة لتثبيت نسخة مستقلة بجانب التطبيق الأصلي.");
        put(t, d, "GMSCORE_SUPPORT", "دعم microG وGmsCore", "يوجّه خدمات Google وخدمات المراسلة السحابية إلى microG على الأجهزة التي لا تتضمن خدمات Google.");
        put(t, d, "CUSTOM_APP_NAME", "تخصيص اسم التطبيق", "يعيّن اسماً مخصصاً يظهر للتطبيق على الشاشة الرئيسية بعد التعديل.");
        put(t, d, "TRANSLATED_START_X86", "تشغيل مستقر على أجهزة x86", "يتجاوز حماية صفحات ARM عند التشغيل عبر الترجمة الثنائية على أجهزة x86، مع إبقائها على هواتف ARM الأصلية.");
        put(t, d, "UNLOCK_DEVELOPER_OPTIONS", "فتح خيارات المطوّر الداخلية", "يفتح قائمة التجارب الداخلية وخيارات المطوّر المخفية في التطبيق.");
        put(t, d, "MOBILECONFIG_OVERRIDE_ENGINE", "محرك تجاوز إعدادات MobileConfig", "يعترض قراءة القيم المنطقية والعددية والنصية ويستبدلها بإعدادات JSON محلية أثناء التشغيل.");
        put(t, d, "CLEAR_MEDIA_CACHE_TOOL", "تنظيف ذاكرة الصور والفيديو المؤقتة", "يعرض حجم الملفات المؤقتة وينظف ذاكرة الصور والفيديو في الخلفية دون المساس ببيانات تسجيل الدخول.");
        put(t, d, "OFFLINE_USAGE_INSIGHTS", "إحصاءات الاستخدام دون اتصال", "يسجل يومياً مدة استخدام التطبيق وعدد الجلسات على الجهاز فقط، دون إرسال بيانات للخارج.");
        put(t, d, "GHOST_STORIES", "مشاهدة القصص دون الظهور", "يمنع إرسال إشعار مشاهدة القصة إلى الخادم حتى لا يظهر حسابك ضمن قائمة المشاهدين.");
        put(t, d, "GHOST_LIVE", "مشاهدة البث المباشر دون الظهور", "يمنع إشارات الانضمام ونبضات تحديث عدد المشاهدين عند مشاهدة البث المباشر.");
        put(t, d, "GHOST_DM_SEEN", "إخفاء علامة قراءة الرسائل", "يمنع إرسال إشعارات القراءة للطرف الآخر، مع تحديث حالة القراءة محلياً على جهازك.");
        put(t, d, "MARK_READ_AFTER_REPLY", "تحديد الرسالة كمقروءة بعد الرد", "يسمح بإرسال إشعار قراءة واحد فور إرسال رد فعلي داخل المحادثة، حتى عند تفعيل إخفاء القراءة.");
        put(t, d, "GHOST_TYPING", "إخفاء مؤشر الكتابة", "يمنع إرسال إشارات تفيد بأنك تكتب رسالة أثناء إعدادها في المحادثة.");
        put(t, d, "GHOST_ONLINE_STATUS", "إخفاء حالة النشاط الآن", "يمنع طلبات تحديث حالة الاتصال التي تكشف ظهور حسابك متصلاً.");
        put(t, d, "GHOST_INSTANTS", "مشاهدة الصور السريعة دون الظهور", "يمنع تسجيل مشاهدة الصور السريعة الواردة عند فتحها.");
        put(t, d, "GHOST_DM_VISUAL_MEDIA", "مشاهدة وسائط الرسائل ذاتية الاختفاء دون الظهور", "يمنع إشعارات فتح الصور ومقاطع الفيديو المرسلة بنمط العرض لمرة واحدة أو إعادة مشاهدتها.");
        put(t, d, "GHOST_FEED_HISTORY", "منع تسجيل سجل مشاهدة المنشورات والريلز", "يمنع إرسال بيانات مدة التوقف ومشاهدات المنشورات والريلز إلى خوادم التوصيات.");
        put(t, d, "BLOCK_SCREENSHOT_DETECTION", "منع اكتشاف لقطات الشاشة وتسجيلها", "يعطّل مراقبة لقطات الشاشة ومجلدها وإشعارات الالتقاط، بما في ذلك آليات Android 14 وما بعده.");
        put(t, d, "ALLOW_SCREENSHOTS", "السماح بلقطات الشاشة في كل المواضع", "يزيل قيود منع لقطات الشاشة عن الوسائط المحمية، مع حماية تلقائية عند تفعيل قفل التطبيق.");
        put(t, d, "SANITIZE_SHARE_LINKS", "تنظيف روابط المشاركة من أدوات التتبع", "يحذف معاملات التتبع مثل igsh وutm عند نسخ روابط المنشورات أو مشاركتها.");
        put(t, d, "CUSTOM_SHARING_DOMAIN", "تخصيص نطاق روابط المشاركة", "يعيد كتابة روابط المشاركة إلى نطاق مخصص ومتوافق مع عرض المحتوى المضمّن.");
        put(t, d, "OPEN_LINKS_EXTERNALLY", "فتح الروابط في متصفح خارجي", "يتجاوز المتصفح الداخلي ويفك تحويلات الروابط الوسيطة، ولا يسمح إلا بعناوين الويب الآمنة.");
        put(t, d, "APP_BIOMETRIC_LOCK", "قفل التطبيق برمز PIN وحماية شاشة المهام", "يحمي Instagram ولوحة X0R برمز PIN مخزّن بتجزئة PBKDF2، مع خيار إخفاء محتوى التطبيق في شاشة التطبيقات الأخيرة.");
        put(t, d, "APP_PROXY_ROUTER", "توجيه اتصال التطبيق عبر Proxy خاص", "يوجّه اتصالات HTTP والمقابس داخل التطبيق عبر خادم Proxy من نوع HTTP أو SOCKS5 دون صلاحيات root.");
        put(t, d, "CONFIRM_BEFORE_FOLLOW", "طلب التأكيد قبل المتابعة", "يعرض تأكيداً قبل متابعة حساب جديد ويتجاوز نوافذ المراجعة المتكررة غير الضرورية.");
        put(t, d, "DONT_SAVE_RECENT_SEARCHES", "عدم حفظ عمليات البحث الأخيرة", "يمنع حفظ كلمات البحث والحسابات التي بحثت عنها محلياً أو تسجيلها على الخادم.");
        put(t, d, "HIDE_GALLERY_LOCATIONS", "منع Instagram من الوصول إلى مواقع الصور", "يمنع قراءة إحداثيات GPS من صور وفيديوهات المعرض عبر MediaStore وبيانات EXIF.");
        put(t, d, "GHOST_BLEND_VISITS", "عدم الإبلاغ عن زيارات Blend", "يمنع إشعارات فتح Blend وتحديث وقت آخر زيارة عند الدخول إليه.");
        TITLES = Collections.unmodifiableMap(t);
        DESCRIPTIONS = Collections.unmodifiableMap(d);
    }

    private InstagramArabicFeatures() { }

    private static void put(Map<String, String> titles, Map<String, String> descriptions,
                            String id, String title, String description) {
        titles.put(id, title);
        descriptions.put(id, description);
    }

    public static String title(String id) { return TITLES.get(id); }
    public static String description(String id) { return DESCRIPTIONS.get(id); }
    public static int translatedTitleCount() { return TITLES.size(); }
    public static int translatedDescriptionCount() { return DESCRIPTIONS.size(); }
}
