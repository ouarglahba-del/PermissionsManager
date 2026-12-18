package com.example.scanner

import com.example.ui.i18n.AppLanguage

enum class PermissionFilter(val label: String, val simpleExplanation: String) {
    RISKY_ONLY(
        label = "الخطرة",
        simpleExplanation = "يعرض التطبيقات الخطيرة أو التي تحتاج مراجعة (بما فيها التحكم بالشاشة) حسب وضع الفلترة المختار."
    ),
    ALL(
        label = "الكل",
        simpleExplanation = "يعرض جميع التطبيقات التي يغطيها الفحص الحالي."
    ),
    ACCESSIBILITY(
        label = "التحكم بالشاشة",
        simpleExplanation = "أخطر صلاحية في الهاتف: تتيح قراءة كل الشاشة والضغط على الأزرار والتحكم بالهاتف عن بُعد. خطر جداً إن لم تكن على ثقة تامة بالتطبيق."
    ),
    DEVICE_ADMIN(
        label = "مدير الهاتف",
        simpleExplanation = "تطبيقات تملك صلاحية مدير الجهاز ويصعب حذفها قبل إيقاف الصلاحية."
    ),
    OVERLAY(
        label = "الظهور فوق التطبيقات",
        simpleExplanation = "تطبيقات تطلب الظهور كنافذة فوق بقية التطبيقات الأخرى."
    ),
    SMS(
        label = "الرسائل (SMS)",
        simpleExplanation = "تطبيقات تطلب قراءة أو استقبال أو إرسال رسائلك النصية القصيرة."
    ),
    NOTIFICATIONS(
        label = "قراءة الإشعارات",
        simpleExplanation = "تطبيقات تقرأ إشعاراتك الواردة مثل رموز التحقق والرسائل."
    ),
    INSTALL_PACKAGES(
        label = "تثبيت برامج",
        simpleExplanation = "تطبيقات تطلب السماح لها بتثبيت برامج إضافية على الهاتف."
    ),
    CAMERA_MIC(
        label = "الكاميرا والصوت",
        simpleExplanation = "تطبيقات تطلب تشغيل الكاميرا أو الميكروفون."
    ),
    LOCATION(
        label = "الموقع",
        simpleExplanation = "تطبيقات تطلب معرفة موقعك الجغرافي."
    ),
    CONTACTS_CALLS(
        label = "الأسماء والمكالمات",
        simpleExplanation = "تطبيقات تطلب الوصول إلى جهات اتصالك أو سجل المكالمات."
    ),
    SIDELOADED(
        label = "من خارج المتجر",
        simpleExplanation = "تطبيقات لم تُثبّت من متجر رسمي بل من ملف خارجي."
    )
}

enum class PermissionSeverity {
    CRITICAL,
    SENSITIVE,
    NORMAL
}

enum class PermissionGrantState(
    val shortLabel: String,
    val simpleExplanation: String
) {
    GRANTED(
        shortLabel = "مسموح له الآن",
        simpleExplanation = "الصلاحية الممنوحة للتطبيق فعلياً: أي أنك وافقت عليها أو أن الهاتف يسمح للتطبيق باستخدامها الآن."
    ),
    SPECIAL_UNVERIFIED(
        shortLabel = "تحقّق يدوياً",
        simpleExplanation = "صلاحية خاصة يتحكم بها النظام: لا يكشف أندرويد للتطبيقات الأخرى إن كانت مفعّلة أم لا، لذا افتح إعداداتها للتأكد بنفسك."
    ),
    NOT_GRANTED(
        shortLabel = "مطلوبة ولم تُمنح",
        simpleExplanation = "صلاحية مطلوبة ولم تُمنح للتطبيق: التطبيق يذكرها في ملفاته لكنه لا يستطيع استخدامها حالياً لأنك لم تسمح له بها."
    )
}

data class TranslatedPermission(
    val rawName: String,
    val arabicTitle: String,
    val arabicDescription: String,
    val severity: PermissionSeverity,
    val grantState: PermissionGrantState
) {
    val isGranted: Boolean get() = grantState == PermissionGrantState.GRANTED
}

enum class ResponsibilityCategory(
    val arabicTitle: String,
    val arabicSubtitle: String,
    val baseSeverity: PermissionSeverity,
    val rawPermissions: Set<String>
) {
    ACCESSIBILITY(
        arabicTitle = "التحكم بشاشة الهاتف عن بُعد",
        arabicSubtitle = "خطر جداً إن لم تثق بالتطبيق تماماً: يقرأ شاشتك ويضغط الأزرار ويتحكم بالهاتف عن بُعد",
        baseSeverity = PermissionSeverity.CRITICAL,
        rawPermissions = setOf(PermissionCatalog.PSEUDO_ACCESSIBILITY)
    ),
    DEVICE_ADMIN(
        arabicTitle = "مدير الهاتف (منع الحذف)",
        arabicSubtitle = "تطبيقات تملك صلاحية إدارية ويصعب إلغاء تثبيتها",
        baseSeverity = PermissionSeverity.CRITICAL,
        rawPermissions = setOf(PermissionCatalog.PSEUDO_DEVICE_ADMIN)
    ),
    OVERLAY(
        arabicTitle = "الظهور فوق التطبيقات الأخرى",
        arabicSubtitle = "تطبيقات يمكنها عرض شاشة مزيفة فوق التطبيقات البنكية",
        baseSeverity = PermissionSeverity.CRITICAL,
        rawPermissions = setOf("android.permission.SYSTEM_ALERT_WINDOW")
    ),
    SMS(
        arabicTitle = "الرسائل النصية (SMS)",
        arabicSubtitle = "تطبيقات تقرأ أو تستقبل رسائل البنك ورموز التفعيل",
        baseSeverity = PermissionSeverity.CRITICAL,
        rawPermissions = setOf(
            "android.permission.READ_SMS",
            "android.permission.RECEIVE_SMS",
            "android.permission.SEND_SMS",
            "android.permission.RECEIVE_MMS"
        )
    ),
    NOTIFICATIONS(
        arabicTitle = "قراءة كل الإشعارات",
        arabicSubtitle = "تطبيقات تقرأ إشعاراتك الواردة بما فيها الأكواد السرية",
        baseSeverity = PermissionSeverity.CRITICAL,
        rawPermissions = setOf(PermissionCatalog.PSEUDO_NOTIFICATION_LISTENER)
    ),
    INSTALL_PACKAGES(
        arabicTitle = "تثبيت تطبيقات أخرى",
        arabicSubtitle = "تطبيقات تستطيع تثبيت برامج إضافية على هاتفك",
        baseSeverity = PermissionSeverity.CRITICAL,
        rawPermissions = setOf(
            "android.permission.REQUEST_INSTALL_PACKAGES",
            "android.permission.INSTALL_PACKAGES"
        )
    ),
    LOCATION(
        arabicTitle = "معرفة موقعك الجغرافي",
        arabicSubtitle = "تطبيقات تعرف مكان تواجدك أو تتابعه في الخلفية",
        baseSeverity = PermissionSeverity.SENSITIVE,
        rawPermissions = setOf(
            "android.permission.ACCESS_BACKGROUND_LOCATION",
            "android.permission.ACCESS_FINE_LOCATION",
            "android.permission.ACCESS_COARSE_LOCATION"
        )
    ),
    CAMERA_MIC(
        arabicTitle = "الكاميرا والميكروفون",
        arabicSubtitle = "تطبيقات تستطيع التصوير أو الاستماع عبر الميكروفون",
        baseSeverity = PermissionSeverity.SENSITIVE,
        rawPermissions = setOf(
            "android.permission.CAMERA",
            "android.permission.RECORD_AUDIO"
        )
    ),
    CONTACTS_CALLS(
        arabicTitle = "الأسماء وسجل المكالمات",
        arabicSubtitle = "تطبيقات تصل إلى جهات اتصالك أو سجل المكالمات",
        baseSeverity = PermissionSeverity.SENSITIVE,
        rawPermissions = setOf(
            "android.permission.READ_CONTACTS",
            "android.permission.WRITE_CONTACTS",
            "android.permission.READ_CALL_LOG",
            "android.permission.WRITE_CALL_LOG",
            "android.permission.CALL_PHONE",
            "android.permission.ANSWER_PHONE_CALLS"
        )
    ),
    STORAGE_FILES(
        arabicTitle = "الملفات والصور",
        arabicSubtitle = "تطبيقات تصل إلى صورك وفيديوهاتك وملفات هاتفك",
        baseSeverity = PermissionSeverity.SENSITIVE,
        rawPermissions = setOf(
            "android.permission.MANAGE_EXTERNAL_STORAGE",
            "android.permission.READ_EXTERNAL_STORAGE",
            "android.permission.WRITE_EXTERNAL_STORAGE",
            "android.permission.READ_MEDIA_IMAGES",
            "android.permission.READ_MEDIA_VIDEO",
            "android.permission.READ_MEDIA_AUDIO"
        )
    )
}

data class ResponsibilityAppEntry(
    val app: ScannedAppInfo,
    val isGranted: Boolean,
    val hasUnverifiedSpecial: Boolean,
    val matchedPermissions: List<TranslatedPermission>,
    val primaryRawPermission: String
)

data class ResponsibilityGroup(
    val category: ResponsibilityCategory,
    val entries: List<ResponsibilityAppEntry>,
    val grantedCount: Int,
    val grantedRiskyCount: Int,
    val grantedSafeCount: Int,
    val unverifiedSpecialCount: Int,
    val requestedOnlyCount: Int
)

private data class PermissionDefinition(
    val arabicTitle: String,
    val arabicDescription: String,
    val severity: PermissionSeverity
)

object PermissionCatalog {

    const val PSEUDO_ACCESSIBILITY = "android.permission.BIND_ACCESSIBILITY_SERVICE"
    const val PSEUDO_DEVICE_ADMIN = "android.permission.BIND_DEVICE_ADMIN"
    const val PSEUDO_NOTIFICATION_LISTENER = "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE"

    private val directTogglePermissions = setOf(
        PSEUDO_ACCESSIBILITY,
        PSEUDO_DEVICE_ADMIN,
        PSEUDO_NOTIFICATION_LISTENER,
        "android.permission.SYSTEM_ALERT_WINDOW",
        "android.permission.REQUEST_INSTALL_PACKAGES",
        "android.permission.INSTALL_PACKAGES",
        "android.permission.WRITE_SETTINGS",
        "android.permission.MANAGE_EXTERNAL_STORAGE",
        "android.permission.PACKAGE_USAGE_STATS"
    )

    val specialAppOpPermissions: Set<String> = setOf(
        "android.permission.SYSTEM_ALERT_WINDOW",
        "android.permission.REQUEST_INSTALL_PACKAGES",
        "android.permission.INSTALL_PACKAGES",
        "android.permission.WRITE_SETTINGS",
        "android.permission.MANAGE_EXTERNAL_STORAGE",
        "android.permission.PACKAGE_USAGE_STATS"
    )

    fun hasDirectSystemToggle(rawName: String): Boolean = rawName in directTogglePermissions

    private val definitions: Map<String, PermissionDefinition> = mapOf(
        PSEUDO_ACCESSIBILITY to PermissionDefinition(
            arabicTitle = "التحكم بشاشة الهاتف عن بُعد",
            arabicDescription = "تتيح قراءة كل ما يظهر على شاشتك، الضغط على الأزرار، والتحكم بالهاتف عن بُعد نيابةً عنك. هذا التطبيق خطر جداً إن لم تكن على ثقة تامة به.",
            severity = PermissionSeverity.CRITICAL
        ),
        PSEUDO_DEVICE_ADMIN to PermissionDefinition(
            arabicTitle = "صلاحية مدير الهاتف",
            arabicDescription = "يمنع حذف التطبيق بسهولة ويعطيه تحكماً كبيراً بالجهاز.",
            severity = PermissionSeverity.CRITICAL
        ),
        PSEUDO_NOTIFICATION_LISTENER to PermissionDefinition(
            arabicTitle = "قراءة كل الإشعارات",
            arabicDescription = "يستطيع قراءة إشعاراتك الواردة مثل رموز التحقق البنكية والرسائل.",
            severity = PermissionSeverity.CRITICAL
        ),
        "android.permission.SYSTEM_ALERT_WINDOW" to PermissionDefinition(
            arabicTitle = "الظهور فوق التطبيقات الأخرى",
            arabicDescription = "يمكنه وضع شاشة وهمية فوق تطبيقك البنكي لسرقة كلمة المرور.",
            severity = PermissionSeverity.CRITICAL
        ),
        "android.permission.REQUEST_INSTALL_PACKAGES" to PermissionDefinition(
            arabicTitle = "تثبيت تطبيقات أخرى",
            arabicDescription = "يستطيع أن يطلب تثبيت برامج إضافية على هاتفك من خارج المتجر.",
            severity = PermissionSeverity.CRITICAL
        ),
        "android.permission.INSTALL_PACKAGES" to PermissionDefinition(
            arabicTitle = "تثبيت برامج تلقائياً",
            arabicDescription = "صلاحية متقدمة لتثبيت تطبيقات أخرى على الهاتف.",
            severity = PermissionSeverity.CRITICAL
        ),
        "android.permission.READ_SMS" to PermissionDefinition(
            arabicTitle = "قراءة رسائلك النصية (SMS)",
            arabicDescription = "يقرأ رسائلك القصيرة بما فيها رسائل البنك وأرقام التأكيد.",
            severity = PermissionSeverity.CRITICAL
        ),
        "android.permission.RECEIVE_SMS" to PermissionDefinition(
            arabicTitle = "استقبال الرسائل النصية (SMS)",
            arabicDescription = "يطلع على أي رسالة نصية جديدة تصل لهاتفك فوراً.",
            severity = PermissionSeverity.CRITICAL
        ),
        "android.permission.SEND_SMS" to PermissionDefinition(
            arabicTitle = "إرسال رسائل نصية من رقمك",
            arabicDescription = "يمكنه إرسال رسائل SMS من رصيدك دون أن تشعر.",
            severity = PermissionSeverity.CRITICAL
        ),
        "android.permission.RECEIVE_MMS" to PermissionDefinition(
            arabicTitle = "استقبال رسائل الوسائط",
            arabicDescription = "يطلع على رسائل الصور والوسائط الواردة.",
            severity = PermissionSeverity.CRITICAL
        ),
        "android.permission.ACCESS_BACKGROUND_LOCATION" to PermissionDefinition(
            arabicTitle = "معرفة مكانك طوال الوقت",
            arabicDescription = "يتابع موقعك الجغرافي باستمرار حتى عندما تغلق التطبيق.",
            severity = PermissionSeverity.CRITICAL
        ),
        "android.permission.MANAGE_EXTERNAL_STORAGE" to PermissionDefinition(
            arabicTitle = "فتح كل ملفات الهاتف",
            arabicDescription = "يصل إلى جميع الملفات والمستندات والصور في ذاكرة هاتفك.",
            severity = PermissionSeverity.CRITICAL
        ),
        "android.permission.PACKAGE_USAGE_STATS" to PermissionDefinition(
            arabicTitle = "معرفة التطبيقات التي تفتحها",
            arabicDescription = "يراقب أي تطبيق تستخدمه الآن وكم تقضي فيه من وقت.",
            severity = PermissionSeverity.CRITICAL
        ),
        "android.permission.CAMERA" to PermissionDefinition(
            arabicTitle = "استخدام الكاميرا",
            arabicDescription = "التقاط صور أو تسجيل فيديو بكاميرا هاتفك.",
            severity = PermissionSeverity.SENSITIVE
        ),
        "android.permission.RECORD_AUDIO" to PermissionDefinition(
            arabicTitle = "تسجيل الصوت (الميكروفون)",
            arabicDescription = "تشغيل الميكروفون والاستماع أو تسجيل الصوت.",
            severity = PermissionSeverity.SENSITIVE
        ),
        "android.permission.ACCESS_FINE_LOCATION" to PermissionDefinition(
            arabicTitle = "معرفة موقعك بدقة",
            arabicDescription = "تحديد مكانك الجغرافي بدقة أثناء فتح التطبيق.",
            severity = PermissionSeverity.SENSITIVE
        ),
        "android.permission.ACCESS_COARSE_LOCATION" to PermissionDefinition(
            arabicTitle = "معرفة منطقتك التقريبية",
            arabicDescription = "تحديد المدينة أو الحي الذي تتواجد فيه تقريباً.",
            severity = PermissionSeverity.SENSITIVE
        ),
        "android.permission.READ_CONTACTS" to PermissionDefinition(
            arabicTitle = "قراءة الأسماء وجهات الاتصال",
            arabicDescription = "الاطلاع على أسماء وأرقام الأشخاص المسجلين في هاتفك.",
            severity = PermissionSeverity.SENSITIVE
        ),
        "android.permission.WRITE_CONTACTS" to PermissionDefinition(
            arabicTitle = "تعديل الأسماء في الهاتف",
            arabicDescription = "إضافة أو تغيير الأرقام في دفتر الأسماء.",
            severity = PermissionSeverity.SENSITIVE
        ),
        "android.permission.READ_CALL_LOG" to PermissionDefinition(
            arabicTitle = "قراءة سجل المكالمات",
            arabicDescription = "معرفة من اتصلت به ومن اتصل بك.",
            severity = PermissionSeverity.SENSITIVE
        ),
        "android.permission.WRITE_CALL_LOG" to PermissionDefinition(
            arabicTitle = "تعديل سجل المكالمات",
            arabicDescription = "حذف أو تعديل سجل مكالماتك.",
            severity = PermissionSeverity.SENSITIVE
        ),
        "android.permission.CALL_PHONE" to PermissionDefinition(
            arabicTitle = "إجراء مكالمات هاتفية",
            arabicDescription = "إجراء اتصال هاتفي من رقمك.",
            severity = PermissionSeverity.SENSITIVE
        ),
        "android.permission.ANSWER_PHONE_CALLS" to PermissionDefinition(
            arabicTitle = "الرد على المكالمات",
            arabicDescription = "قبول أو إنهاء المكالمات الواردة.",
            severity = PermissionSeverity.SENSITIVE
        ),
        "android.permission.READ_PHONE_STATE" to PermissionDefinition(
            arabicTitle = "معرفة حالة المكالمة والهاتف",
            arabicDescription = "معرفة وقت رنين الهاتف وبعض معلومات الشبكة.",
            severity = PermissionSeverity.SENSITIVE
        ),
        "android.permission.READ_PHONE_NUMBERS" to PermissionDefinition(
            arabicTitle = "قراءة رقم هاتفك",
            arabicDescription = "معرفة رقم شريحة الهاتف.",
            severity = PermissionSeverity.SENSITIVE
        ),
        "android.permission.READ_EXTERNAL_STORAGE" to PermissionDefinition(
            arabicTitle = "قراءة الملفات والصور",
            arabicDescription = "الوصول إلى الصور والملفات المحفوظة في الهاتف.",
            severity = PermissionSeverity.SENSITIVE
        ),
        "android.permission.WRITE_EXTERNAL_STORAGE" to PermissionDefinition(
            arabicTitle = "حفظ ملفات على الهاتف",
            arabicDescription = "تخزين أو تعديل ملفات في ذاكرة الهاتف.",
            severity = PermissionSeverity.SENSITIVE
        ),
        "android.permission.READ_MEDIA_IMAGES" to PermissionDefinition(
            arabicTitle = "الوصول إلى الصور",
            arabicDescription = "عرض الصور الموجودة في الاستوديو.",
            severity = PermissionSeverity.SENSITIVE
        ),
        "android.permission.READ_MEDIA_VIDEO" to PermissionDefinition(
            arabicTitle = "الوصول إلى الفيديوهات",
            arabicDescription = "عرض مقاطع الفيديو الموجودة في الهاتف.",
            severity = PermissionSeverity.SENSITIVE
        ),
        "android.permission.READ_MEDIA_AUDIO" to PermissionDefinition(
            arabicTitle = "الوصول إلى الصوتيات",
            arabicDescription = "قراءة الملفات الصوتية والتسجيلات.",
            severity = PermissionSeverity.SENSITIVE
        ),
        "android.permission.GET_ACCOUNTS" to PermissionDefinition(
            arabicTitle = "معرفة حسابات البريد المسجلة",
            arabicDescription = "رؤية حسابات جوجل أو البريد المربوطة بهاتفك.",
            severity = PermissionSeverity.SENSITIVE
        ),
        "android.permission.WRITE_SETTINGS" to PermissionDefinition(
            arabicTitle = "تغيير إعدادات الهاتف",
            arabicDescription = "تعديل السطوع أو الصوت أو إعدادات النظام.",
            severity = PermissionSeverity.SENSITIVE
        ),
        "android.permission.POST_NOTIFICATIONS" to PermissionDefinition(
            arabicTitle = "إظهار الإشعارات",
            arabicDescription = "إرسال تنبيهات لك في شريط الإشعارات.",
            severity = PermissionSeverity.NORMAL
        ),
        "android.permission.RECEIVE_BOOT_COMPLETED" to PermissionDefinition(
            arabicTitle = "التشغيل عند فتح الهاتف",
            arabicDescription = "تشغيل التطبيق تلقائياً عند إعادة تشغيل الهاتف.",
            severity = PermissionSeverity.NORMAL
        ),
        "android.permission.INTERNET" to PermissionDefinition(
            arabicTitle = "الاتصال بالإنترنت",
            arabicDescription = "استخدام الواي فاي أو بيانات الهاتف للاتصال بالشبكة.",
            severity = PermissionSeverity.NORMAL
        ),
        "android.permission.ACCESS_NETWORK_STATE" to PermissionDefinition(
            arabicTitle = "معرفة توفر الإنترنت",
            arabicDescription = "التأكد من وجود اتصال بالشبكة.",
            severity = PermissionSeverity.NORMAL
        ),
        "android.permission.ACCESS_WIFI_STATE" to PermissionDefinition(
            arabicTitle = "معرفة حالة الواي فاي",
            arabicDescription = "التعرف على اتصال شبكة الواي فاي.",
            severity = PermissionSeverity.NORMAL
        ),
        "android.permission.BLUETOOTH" to PermissionDefinition(
            arabicTitle = "استخدام البلوتوث",
            arabicDescription = "الاتصال بسماعات أو أجهزة قريبة عبر البلوتوث.",
            severity = PermissionSeverity.NORMAL
        ),
        "android.permission.BLUETOOTH_CONNECT" to PermissionDefinition(
            arabicTitle = "الربط بأجهزة البلوتوث",
            arabicDescription = "التوصيل بالسماعات أو الساعة الذكية.",
            severity = PermissionSeverity.NORMAL
        ),
        "android.permission.BLUETOOTH_SCAN" to PermissionDefinition(
            arabicTitle = "البحث عن أجهزة بلوتوث",
            arabicDescription = "اكتشاف الأجهزة القريبة عبر البلوتوث.",
            severity = PermissionSeverity.NORMAL
        ),
        "android.permission.VIBRATE" to PermissionDefinition(
            arabicTitle = "اهتزاز الهاتف",
            arabicDescription = "تشغيل الهزاز عند التنبيهات.",
            severity = PermissionSeverity.NORMAL
        ),
        "android.permission.WAKE_LOCK" to PermissionDefinition(
            arabicTitle = "إبقاء الشاشة نشطة",
            arabicDescription = "منع انطفاء الشاشة أثناء الاستخدام.",
            severity = PermissionSeverity.NORMAL
        ),
        "android.permission.FOREGROUND_SERVICE" to PermissionDefinition(
            arabicTitle = "العمل في الخلفية بإشعار",
            arabicDescription = "تشغيل خدمة ظاهرة في الإشعارات أثناء العمل.",
            severity = PermissionSeverity.NORMAL
        ),
        "android.permission.USE_BIOMETRIC" to PermissionDefinition(
            arabicTitle = "استخدام البصمة",
            arabicDescription = "التحقق ببصمة الإصبع أو الوجه عند الدخول.",
            severity = PermissionSeverity.NORMAL
        )
    )

    fun translate(
        rawName: String,
        grantState: PermissionGrantState,
        language: AppLanguage = AppLanguage.ARABIC
    ): TranslatedPermission {
        val def = definitions[rawName]
        if (def != null) {
            val localized = PermissionLocalization.permissionText(
                rawName = rawName,
                arabicTitle = def.arabicTitle,
                arabicDescription = def.arabicDescription,
                language = language
            )
            return TranslatedPermission(
                rawName = rawName,
                arabicTitle = localized.primary,
                arabicDescription = localized.secondary,
                severity = def.severity,
                grantState = grantState
            )
        }
        val shortName = rawName.substringAfterLast('.')
        val fallback = PermissionLocalization.permissionText(
            rawName = rawName,
            arabicTitle = "صلاحية إضافية: $shortName",
            arabicDescription = "صلاحية مساعدة يطلبها التطبيق للتشغيل ($shortName).",
            language = language
        )
        return TranslatedPermission(
            rawName = rawName,
            arabicTitle = fallback.primary,
            arabicDescription = fallback.secondary,
            severity = PermissionSeverity.NORMAL,
            grantState = grantState
        )
    }

    fun buildAppPermissions(
        requestedPermissions: List<String>,
        grantStates: List<PermissionGrantState>?,
        hasAccessibilityEnabled: Boolean,
        hasDeviceAdminEnabled: Boolean,
        hasNotificationListenerEnabled: Boolean,
        hasAccessibilityDeclared: Boolean = hasAccessibilityEnabled,
        hasDeviceAdminDeclared: Boolean = hasDeviceAdminEnabled,
        hasNotificationListenerDeclared: Boolean = hasNotificationListenerEnabled,
        language: AppLanguage = AppLanguage.ARABIC
    ): List<TranslatedPermission> {
        val map = linkedMapOf<String, TranslatedPermission>()

        if (hasAccessibilityEnabled) {
            map[PSEUDO_ACCESSIBILITY] = translate(PSEUDO_ACCESSIBILITY, PermissionGrantState.GRANTED, language)
        } else if (hasAccessibilityDeclared) {
            map[PSEUDO_ACCESSIBILITY] = translate(PSEUDO_ACCESSIBILITY, PermissionGrantState.NOT_GRANTED, language)
        }
        if (hasDeviceAdminEnabled) {
            map[PSEUDO_DEVICE_ADMIN] = translate(PSEUDO_DEVICE_ADMIN, PermissionGrantState.GRANTED, language)
        } else if (hasDeviceAdminDeclared) {
            map[PSEUDO_DEVICE_ADMIN] = translate(PSEUDO_DEVICE_ADMIN, PermissionGrantState.NOT_GRANTED, language)
        }
        if (hasNotificationListenerEnabled) {
            map[PSEUDO_NOTIFICATION_LISTENER] = translate(PSEUDO_NOTIFICATION_LISTENER, PermissionGrantState.GRANTED, language)
        } else if (hasNotificationListenerDeclared) {
            map[PSEUDO_NOTIFICATION_LISTENER] = translate(PSEUDO_NOTIFICATION_LISTENER, PermissionGrantState.NOT_GRANTED, language)
        }

        requestedPermissions.forEachIndexed { index, raw ->
            if (!map.containsKey(raw)) {
                val state = grantStates?.getOrNull(index) ?: PermissionGrantState.NOT_GRANTED
                map[raw] = translate(raw, state, language)
            }
        }

        return map.values.sortedWith(
            compareBy<TranslatedPermission> {
                when (it.severity) {
                    PermissionSeverity.CRITICAL -> 0
                    PermissionSeverity.SENSITIVE -> 1
                    PermissionSeverity.NORMAL -> 2
                }
            }.thenBy {
                when (it.grantState) {
                    PermissionGrantState.GRANTED -> 0
                    PermissionGrantState.SPECIAL_UNVERIFIED -> 1
                    PermissionGrantState.NOT_GRANTED -> 2
                }
            }.thenBy {
                criticalPriorityRank(it.rawName)
            }.thenBy { it.arabicTitle }
        )
    }

    private fun criticalPriorityRank(rawName: String): Int = when (rawName) {
        PSEUDO_ACCESSIBILITY -> 0
        PSEUDO_DEVICE_ADMIN -> 1
        PSEUDO_NOTIFICATION_LISTENER -> 2
        "android.permission.SYSTEM_ALERT_WINDOW" -> 3
        "android.permission.REQUEST_INSTALL_PACKAGES",
        "android.permission.INSTALL_PACKAGES" -> 4
        "android.permission.READ_SMS",
        "android.permission.RECEIVE_SMS",
        "android.permission.SEND_SMS",
        "android.permission.RECEIVE_MMS" -> 5
        else -> 6
    }

    fun buildResponsibilityGroups(apps: List<ScannedAppInfo>): List<ResponsibilityGroup> {
        val groups = ResponsibilityCategory.entries.map { category ->
            val entries = apps.mapNotNull { app ->
                val matched = app.translatedPermissions.filter { it.rawName in category.rawPermissions }
                if (matched.isEmpty()) {
                    null
                } else {
                    val sortedMatched = matched.sortedWith(
                        compareBy<TranslatedPermission> {
                            when (it.grantState) {
                                PermissionGrantState.GRANTED -> 0
                                PermissionGrantState.SPECIAL_UNVERIFIED -> 1
                                PermissionGrantState.NOT_GRANTED -> 2
                            }
                        }.thenBy {
                            when (it.severity) {
                                PermissionSeverity.CRITICAL -> 0
                                PermissionSeverity.SENSITIVE -> 1
                                PermissionSeverity.NORMAL -> 2
                            }
                        }
                    )
                    ResponsibilityAppEntry(
                        app = app,
                        isGranted = sortedMatched.any { it.grantState == PermissionGrantState.GRANTED },
                        hasUnverifiedSpecial = sortedMatched.any {
                            it.grantState == PermissionGrantState.SPECIAL_UNVERIFIED
                        },
                        matchedPermissions = sortedMatched,
                        primaryRawPermission = sortedMatched.first().rawName
                    )
                }
            }.sortedWith(
                compareByDescending<ResponsibilityAppEntry> { it.isGranted }
                    .thenByDescending { it.hasUnverifiedSpecial }
                    .thenBy {
                        when (it.app.riskLevel) {
                            RiskLevel.CRITICAL -> 0
                            RiskLevel.WARNING -> 1
                            RiskLevel.SAFE -> 2
                        }
                    }
                    .thenByDescending { it.app.riskScore }
                    .thenBy { it.app.appName }
            )

            val grantedEntries = entries.filter { it.isGranted }
            val grantedRiskyCount = grantedEntries.count { it.app.riskLevel != RiskLevel.SAFE }
            val grantedSafeCount = grantedEntries.count { it.app.riskLevel == RiskLevel.SAFE }

            ResponsibilityGroup(
                category = category,
                entries = entries,
                grantedCount = grantedEntries.size,
                grantedRiskyCount = grantedRiskyCount,
                grantedSafeCount = grantedSafeCount,
                unverifiedSpecialCount = entries.count { !it.isGranted && it.hasUnverifiedSpecial },
                requestedOnlyCount = entries.count { !it.isGranted && !it.hasUnverifiedSpecial }
            )
        }

        return groups.sortedWith(
            compareByDescending<ResponsibilityGroup> { it.grantedRiskyCount > 0 }
                .thenByDescending { it.grantedCount > 0 }
                .thenBy {
                    when (it.category.baseSeverity) {
                        PermissionSeverity.CRITICAL -> 0
                        PermissionSeverity.SENSITIVE -> 1
                        PermissionSeverity.NORMAL -> 2
                    }
                }
                .thenBy {
                    when (it.category) {
                        ResponsibilityCategory.ACCESSIBILITY -> 0
                        ResponsibilityCategory.DEVICE_ADMIN -> 1
                        else -> 2
                    }
                }
                .thenByDescending { it.grantedRiskyCount }
                .thenByDescending { it.grantedCount }
                .thenByDescending { it.entries.size }
        )
    }

    fun computeMatchingFilters(
        permissions: List<TranslatedPermission>,
        riskLevel: RiskLevel,
        installOrigin: InstallOrigin,
        hasAccessibilityEnabled: Boolean,
        hasDeviceAdminEnabled: Boolean,
        hasNotificationListenerEnabled: Boolean,
        onlyGranted: Boolean
    ): Set<PermissionFilter> {
        val relevant = if (onlyGranted) {
            permissions.filter { it.grantState == PermissionGrantState.GRANTED }
        } else {
            permissions
        }
        val rawSet = relevant.map { it.rawName }.toSet()
        val matched = mutableSetOf<PermissionFilter>()

        val hasAccessibilityInScope = hasAccessibilityEnabled || PSEUDO_ACCESSIBILITY in rawSet
        val hasAnyRelevantSensitiveOrCritical = relevant.any { it.severity != PermissionSeverity.NORMAL }
        if (!onlyGranted || hasAnyRelevantSensitiveOrCritical || hasAccessibilityEnabled || hasDeviceAdminEnabled || hasNotificationListenerEnabled) {
            matched += PermissionFilter.ALL
        }

        if (riskLevel == RiskLevel.CRITICAL || riskLevel == RiskLevel.WARNING || hasAccessibilityInScope) {
            if (!onlyGranted || hasAnyRelevantSensitiveOrCritical || hasAccessibilityEnabled || hasDeviceAdminEnabled || hasNotificationListenerEnabled) {
                matched += PermissionFilter.RISKY_ONLY
            }
        }
        if (hasAccessibilityInScope) {
            matched += PermissionFilter.ACCESSIBILITY
        }
        if (rawSet.any {
                it == "android.permission.READ_SMS" ||
                    it == "android.permission.RECEIVE_SMS" ||
                    it == "android.permission.SEND_SMS" ||
                    it == "android.permission.RECEIVE_MMS"
            }
        ) {
            matched += PermissionFilter.SMS
        }
        if ("android.permission.SYSTEM_ALERT_WINDOW" in rawSet) {
            matched += PermissionFilter.OVERLAY
        }
        if ("android.permission.REQUEST_INSTALL_PACKAGES" in rawSet ||
            "android.permission.INSTALL_PACKAGES" in rawSet
        ) {
            matched += PermissionFilter.INSTALL_PACKAGES
        }
        if (hasNotificationListenerEnabled || PSEUDO_NOTIFICATION_LISTENER in rawSet) {
            matched += PermissionFilter.NOTIFICATIONS
        }
        if (hasDeviceAdminEnabled || PSEUDO_DEVICE_ADMIN in rawSet) {
            matched += PermissionFilter.DEVICE_ADMIN
        }
        if ("android.permission.CAMERA" in rawSet || "android.permission.RECORD_AUDIO" in rawSet) {
            matched += PermissionFilter.CAMERA_MIC
        }
        if ("android.permission.ACCESS_FINE_LOCATION" in rawSet ||
            "android.permission.ACCESS_COARSE_LOCATION" in rawSet ||
            "android.permission.ACCESS_BACKGROUND_LOCATION" in rawSet
        ) {
            matched += PermissionFilter.LOCATION
        }
        if ("android.permission.READ_CONTACTS" in rawSet ||
            "android.permission.WRITE_CONTACTS" in rawSet ||
            "android.permission.READ_CALL_LOG" in rawSet ||
            "android.permission.CALL_PHONE" in rawSet ||
            "android.permission.ANSWER_PHONE_CALLS" in rawSet
        ) {
            matched += PermissionFilter.CONTACTS_CALLS
        }
        if (installOrigin == InstallOrigin.SIDELOADED_APK) {
            if (!onlyGranted || hasAnyRelevantSensitiveOrCritical) {
                matched += PermissionFilter.SIDELOADED
            }
        }

        return matched
    }
}
