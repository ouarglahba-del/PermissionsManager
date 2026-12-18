package com.example.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.scanner.PermissionSeverity
import com.example.scanner.RiskLevel
import com.example.scanner.SignalActionType
import com.example.ui.theme.AppColorPalette
import com.example.ui.theme.AppThemeMode

data class AppStrings(
    val language: AppLanguage,
    val appTitle: String,
    val offlinePrivacyBadge: String,
    val refreshScanDesc: String,
    val quickGuideDesc: String,
    val languageButtonDesc: String,
    val themeSettingsDesc: String,
    val tabByApps: String,
    val tabByResponsibilities: String,
    val gotItButton: String,
    val chooseLanguageTitle: String,
    val chooseLanguageSubtitle: String,
    val languageSectionTitle: String,
    val themeSheetTitle: String,
    val themeSheetSubtitle: String,
    val welcomeTitle: String,
    val welcomeDescription: String,
    val startUsingApp: String,
    val paletteSectionTitle: String,
    val modeSectionTitle: String,
    val selectedDesc: String,
    val tourStep1Title: String,
    val tourStep1Desc: String,
    val tourStep1Tip: String,
    val tourStep2Title: String,
    val tourStep2Desc: String,
    val tourStep2Tip: String,
    val tourStep3Title: String,
    val tourStep3Desc: String,
    val tourStep3Tip: String,
    val tourPrev: String,
    val tourNext: String,
    val tourFinish: String,
    val tourSkip: String,
    val scanNow: String,
    val scanningInProgress: String,
    val scanErrorFallback: String,
    val verdictCriticalTitle: String,
    val verdictCriticalSubtitle: String,
    val verdictWarningTitle: String,
    val verdictWarningSubtitle: String,
    val verdictSafeTitle: String,
    val verdictSafeSubtitle: String,
    val metricRiskyPrefix: String,
    val metricReviewPrefix: String,
    val metricScannedPrefix: String,
    val appsSearchPlaceholder: String,
    val clearSearchDesc: String,
    val grantedOnlyLabel: String,
    val allPermissionsToggleLabel: String,
    val grantedOnlyAppsTitle: String,
    val grantedOnlyAppsBody: String,
    val choosePermissionFilterPrompt: String,
    val longPressHint: String,
    val appsAndResponsibilitiesHeader: String,
    val resetToDefault: String,
    val noSensitiveGranted: String,
    val whyThisRating: String,
    val openAppSettingsOrUninstall: String,
    val permissionsHintAfterOpen: String,
    val removeFromTrusted: String,
    val iTrustThisApp: String,
    val addedToTrustedFeedback: String,
    val removedFromTrustedFeedback: String,
    val permissionsHeading: String,
    val permissionsSubHint: String,
    val noRecordedPermissions: String,
    val collapseListLabel: String,
    val goToDisablePermissionDirectly: String,
    val editPermissionInSettings: String,
    val directToggleHint: String,
    val appSettingsToggleHint: String,
    val emptyGrantedFilterTitle: String,
    val emptyAllFilterTitle: String,
    val emptyGrantedFilterBody: String,
    val emptyAllFilterBody: String,
    val showRequestedAppsToo: String,
    val showAllApps: String,
    val respIntroTitle: String,
    val respIntroBody: String,
    val respSearchPlaceholder: String,
    val grantedOnlyRespTitle: String,
    val grantedOnlyRespBody: String,
    val respEmptyTitle: String,
    val respEmptyBody: String,
    val showSpecialAndRequested: String,
    val respSpecialNoticeTitle: String,
    val respSpecialNoticeBody: String,
    val showSpecialAndRequestedAction: String,
    val noActiveAppsForResp: String,
    val natureCriticalLabel: String,
    val natureSensitiveLabel: String,
    val natureExplanation: String,
    val badgeNeedsReviewPrefix: String,
    val badgeEnabledSafePrefix: String,
    val badgeNeedsCheckPrefix: String,
    val badgeNotGrantedPrefix: String,
    val revokeNowButton: String,
    val reviewSpecialButton: String,
    val reviewSettingButton: String,
    val appSafetySafe: String,
    val appSafetyWarning: String,
    val appSafetyCritical: String,
    val appSafetySafeExplain: String,
    val appSafetyWarningExplain: String,
    val appSafetyCriticalExplain: String,
    val riskCriticalPill: String,
    val riskWarningPill: String,
    val riskSafePill: String,
    val sevCritical: String,
    val sevSensitive: String,
    val sevNormal: String,
    val statusPrefix: String,
    val closeDetailsPrefix: String,
    val openDetailsPrefix: String,
    val collapseRespPrefix: String,
    val expandRespPrefix: String,
    val collapseListPrefix: String,
    val collapsePermPrefix: String,
    val expandPermPrefix: String,
    val moreCountFormat: String,
    val iconPrefix: String,
    val updatesSectionTitle: String,
    val currentVersionFormat: String,
    val checkUpdatesNow: String,
    val checkingUpdates: String,
    val openReleasesPage: String,
    val updateAvailableTitle: String,
    val mandatoryUpdateTitle: String,
    val updateAvailableSubtitle: String,
    val mandatoryUpdateSubtitle: String,
    val updateNowButton: String,
    val updateLaterButton: String,
    val upToDateFeedback: String,
    val updateCheckOfflineFeedback: String,
    val updateNotesHeader: String,
    val updateBannerAction: String,
    val supportTopChipText: String,
    val supportDialogTitle: String,
    val supportDialogBody: String,
    val contactFacebookButton: String,
    val contactEmailButton: String,
    val emailSubject: String,
    val emailCopiedFeedback: String,
    val closeButton: String,
    val menuButtonDesc: String,
    val menuHeaderSubtitle: String,
    val menuUpdatesItem: String,
    val menuUpdatesBadgeNew: String,
    val menuThemeItem: String,
    val menuLanguageItem: String,
    val menuGuideItem: String,
    val menuRescanItem: String,
    val menuSupportItem: String
) {
    fun paletteLabel(palette: AppColorPalette): String = when (language) {
        AppLanguage.ARABIC -> palette.arabicName
        AppLanguage.ENGLISH -> when (palette) {
            AppColorPalette.EMERALD -> "Emerald Shield"
            AppColorPalette.OCEAN -> "Trust Blue"
            AppColorPalette.INDIGO -> "Modern Indigo"
            AppColorPalette.SLATE -> "Classic Slate"
        }
        AppLanguage.FRENCH -> when (palette) {
            AppColorPalette.EMERALD -> "Vert Protection"
            AppColorPalette.OCEAN -> "Bleu Confiance"
            AppColorPalette.INDIGO -> "Indigo Moderne"
            AppColorPalette.SLATE -> "Ardoise Sobre"
        }
    }

    fun modeLabel(mode: AppThemeMode): String = when (language) {
        AppLanguage.ARABIC -> mode.arabicName
        AppLanguage.ENGLISH -> when (mode) {
            AppThemeMode.SYSTEM -> "Auto"
            AppThemeMode.LIGHT -> "Light"
            AppThemeMode.DARK -> "Dark"
        }
        AppLanguage.FRENCH -> when (mode) {
            AppThemeMode.SYSTEM -> "Auto"
            AppThemeMode.LIGHT -> "Clair"
            AppThemeMode.DARK -> "Sombre"
        }
    }

    fun riskLabel(level: RiskLevel): String = when (level) {
        RiskLevel.CRITICAL -> riskCriticalPill
        RiskLevel.WARNING -> riskWarningPill
        RiskLevel.SAFE -> riskSafePill
    }

    fun severityLabel(severity: PermissionSeverity): String = when (severity) {
        PermissionSeverity.CRITICAL -> sevCritical
        PermissionSeverity.SENSITIVE -> sevSensitive
        PermissionSeverity.NORMAL -> sevNormal
    }

    fun signalActionLabel(actionType: SignalActionType): String = when (language) {
        AppLanguage.ARABIC -> when (actionType) {
            SignalActionType.ACCESSIBILITY_SETTINGS -> "إيقاف التحكم بالشاشة"
            SignalActionType.DEVICE_ADMIN_SETTINGS -> "إلغاء مدير الهاتف"
            SignalActionType.NOTIFICATION_LISTENER_SETTINGS -> "إيقاف قراءة الإشعارات"
            SignalActionType.APP_DETAILS_SETTINGS -> "تعديل صلاحيات التطبيق"
        }
        AppLanguage.ENGLISH -> when (actionType) {
            SignalActionType.ACCESSIBILITY_SETTINGS -> "Turn off Screen Control"
            SignalActionType.DEVICE_ADMIN_SETTINGS -> "Remove Device Admin"
            SignalActionType.NOTIFICATION_LISTENER_SETTINGS -> "Disable Notification Access"
            SignalActionType.APP_DETAILS_SETTINGS -> "Edit App Permissions"
        }
        AppLanguage.FRENCH -> when (actionType) {
            SignalActionType.ACCESSIBILITY_SETTINGS -> "Désactiver contrôle d'écran"
            SignalActionType.DEVICE_ADMIN_SETTINGS -> "Retirer admin appareil"
            SignalActionType.NOTIFICATION_LISTENER_SETTINGS -> "Désactiver accès notif."
            SignalActionType.APP_DETAILS_SETTINGS -> "Modifier les autorisations"
        }
    }

    fun formatAppCount(count: Int): String = when (language) {
        AppLanguage.ARABIC -> when {
            count == 1 -> "تطبيق واحد"
            count == 2 -> "تطبيقان"
            count in 3..10 -> "$count تطبيقات"
            else -> "$count تطبيقاً"
        }
        AppLanguage.ENGLISH -> if (count == 1) "1 app" else "$count apps"
        AppLanguage.FRENCH -> if (count == 1) "1 appli" else "$count applis"
    }

    fun formatResponsibilityVerdict(
        isCritical: Boolean,
        grantedCount: Int,
        grantedRiskyCount: Int,
        grantedSafeCount: Int,
        unverifiedSpecialCount: Int,
        requestedOnlyCount: Int
    ): String {
        return when (language) {
            AppLanguage.ARABIC -> {
                val nature = if (isCritical) "هذه المسؤولية خطيرة بطبعها" else "هذه المسؤولية حساسة بطبعها"
                when {
                    grantedCount > 0 -> when {
                        grantedRiskyCount > 0 && grantedSafeCount == 0 ->
                            "$nature، ويستعملها فعلياً ${formatAppCount(grantedRiskyCount)} تحتاج مراجعتك الآن."
                        grantedRiskyCount > 0 && grantedSafeCount > 0 ->
                            "$nature، ويستعملها فعلياً ${formatAppCount(grantedCount)}: ${formatAppCount(grantedRiskyCount)} تحتاج مراجعة، و${formatAppCount(grantedSafeCount)} تبدو آمنة."
                        grantedCount == 1 ->
                            "$nature، لكن التطبيق الوحيد الذي يستعملها فعلياً يبدو آمناً."
                        else ->
                            "$nature، لكن يستعملها فعلياً ${formatAppCount(grantedSafeCount)} وكلها تبدو آمنة."
                    }
                    unverifiedSpecialCount > 0 ->
                        "$nature، وتوجد ${formatAppCount(unverifiedSpecialCount)} تطلبها وتحتاج تحققاً يدوياً منك."
                    else ->
                        "$nature، ولا يستعملها أي تطبيق فعلياً الآن (${formatAppCount(requestedOnlyCount)} تطلبها ولم تُمنح)."
                }
            }
            AppLanguage.ENGLISH -> {
                val nature = if (isCritical) {
                    "This permission is inherently dangerous"
                } else {
                    "This permission is inherently sensitive"
                }
                when {
                    grantedCount > 0 -> when {
                        grantedRiskyCount > 0 && grantedSafeCount == 0 ->
                            "$nature, and it is currently granted to ${formatAppCount(grantedRiskyCount)} that need your review."
                        grantedRiskyCount > 0 && grantedSafeCount > 0 ->
                            "$nature, currently granted to ${formatAppCount(grantedCount)}: ${formatAppCount(grantedRiskyCount)} need review and ${formatAppCount(grantedSafeCount)} look safe."
                        grantedCount == 1 ->
                            "$nature, but the 1 app currently using it looks safe."
                        else ->
                            "$nature, but all ${formatAppCount(grantedSafeCount)} currently using it look safe."
                    }
                    unverifiedSpecialCount > 0 ->
                        "$nature, and ${formatAppCount(unverifiedSpecialCount)} request it and require a manual check."
                    else ->
                        "$nature, and no app actively uses it right now (${formatAppCount(requestedOnlyCount)} requested it but were denied)."
                }
            }
            AppLanguage.FRENCH -> {
                val nature = if (isCritical) {
                    "Cet accès est sensible et risqué par nature"
                } else {
                    "Cet accès est sensible par nature"
                }
                when {
                    grantedCount > 0 -> when {
                        grantedRiskyCount > 0 && grantedSafeCount == 0 ->
                            "$nature, et il est actuellement accordé à ${formatAppCount(grantedRiskyCount)} qui nécessitent votre attention."
                        grantedRiskyCount > 0 && grantedSafeCount > 0 ->
                            "$nature, actuellement accordé à ${formatAppCount(grantedCount)} : ${formatAppCount(grantedRiskyCount)} à vérifier et ${formatAppCount(grantedSafeCount)} semblent sûres."
                        grantedCount == 1 ->
                            "$nature, mais la seule appli qui l'utilise semble sûre."
                        else ->
                            "$nature, mais les ${formatAppCount(grantedSafeCount)} qui l'utilisent semblent toutes sûres."
                    }
                    unverifiedSpecialCount > 0 ->
                        "$nature, et ${formatAppCount(unverifiedSpecialCount)} le demandent et nécessitent une vérification manuelle."
                    else ->
                        "$nature, et aucune appli ne l'utilise actuellement (${formatAppCount(requestedOnlyCount)} le demandent sans autorisation)."
                }
            }
        }
    }
}

val ArabicStrings = AppStrings(
    language = AppLanguage.ARABIC,
    appTitle = "فحص الصلاحيات",
    offlinePrivacyBadge = "فحص محلي آمن 100%",
    refreshScanDesc = "إعادة فحص الهاتف",
    quickGuideDesc = "شرح سريع لكيفية الاستخدام",
    languageButtonDesc = "تغيير اللغة",
    themeSettingsDesc = "إعدادات المظهر والألوان",
    tabByApps = "حسب التطبيقات",
    tabByResponsibilities = "حسب المسؤوليات",
    gotItButton = "فهمت",
    chooseLanguageTitle = "اختيار اللغة",
    chooseLanguageSubtitle = "اختر لغة العرض المناسبة لك",
    languageSectionTitle = "لغة التطبيق",
    themeSheetTitle = "إعدادات المظهر واللغة",
    themeSheetSubtitle = "اختر اللغة واللون والوضع المريح لعينيك",
    welcomeTitle = "مرحباً بك في فحص الصلاحيات",
    welcomeDescription = "اختر اللغة ولون الواجهة ووضع الإضاءة المفضل لديك الآن. يمكنك تغييرها لاحقاً من أعلى الشاشة.",
    startUsingApp = "بدء استخدام التطبيق",
    paletteSectionTitle = "لون الواجهة",
    modeSectionTitle = "وضع الإضاءة",
    selectedDesc = "محدد",
    tourStep1Title = "1. فحص سريع بالألوان",
    tourStep1Desc = "التطبيق يفحص هاتفك ويرتّب التطبيقات الخطرة في الأعلى تلقائياً، ويعرض أولاً الصلاحيات الممنوحة فعلياً لكل تطبيق.",
    tourStep1Tip = "الأحمر يعني خطر • الأصفر للمراجعة • الأخضر آمن",
    tourStep2Title = "2. تبويب خاص بالمسؤوليات",
    tourStep2Desc = "في الصفحتين يظهر خيار «فلترة حسب الصلاحيات الممنوحة فعلياً للتطبيقات» مفعّلاً بشكل افتراضي، ويمكنك التبديل إلى «فلترة حسب الصلاحيات التي سمحت بها والتي لم تسمح بها» أو الضغط مطولاً لقراءة الشرح.",
    tourStep2Tip = "تظهر التطبيقات المسموح لها فعلياً والأخطر في المقدمة دائماً",
    tourStep3Title = "3. أسهم الشرح والتعديل والإغلاق",
    tourStep3Desc = "اضغط على السهم بجانب أي تطبيق أو صلاحية أو مسؤولية لتقرأ شرحها وتفتح صفحة إيقافها. وفي أسفل القائمة تجد سهماً لإغلاقها فوراً.",
    tourStep3Tip = "كل الفحص يتم محلياً على هاتفك وبخصوصية تامة 100%",
    tourPrev = "السابق",
    tourNext = "التالي",
    tourFinish = "ابدأ الآن",
    tourSkip = "تخطي الشرح",
    scanNow = "فحص هاتفي الآن",
    scanningInProgress = "جارٍ الفحص...",
    scanErrorFallback = "تعذر إتمام فحص التطبيقات.",
    verdictCriticalTitle = "انتبه: توجد تطبيقات خطيرة جداً في هاتفك",
    verdictCriticalSubtitle = "رتّبنا التطبيقات الخطيرة جداً في الأعلى. اضغط على السهم بجانب أي تطبيق لتعرف السبب وتوقف صلاحياته.",
    verdictWarningTitle = "تطبيقات تملك صلاحيات حساسة",
    verdictWarningSubtitle = "نعرض لك أولاً التطبيقات التي مُنحت صلاحيات حساسة فعلياً. اضغط مطولاً على أي فلتر أو حالة صلاحية لشرحها.",
    verdictSafeTitle = "وضع هاتفك مطمئن حالياً",
    verdictSafeSubtitle = "كل التطبيقات مرتبة في الأسفل، وتظهر الصلاحيات الممنوحة فعلياً والأخطر أولاً.",
    metricRiskyPrefix = "خطير جداً",
    metricReviewPrefix = "للمراجعة",
    metricScannedPrefix = "المفحوصة",
    appsSearchPlaceholder = "اكتب اسم التطبيق أو الصلاحية للبحث...",
    clearSearchDesc = "مسح البحث",
    grantedOnlyLabel = "فلترة حسب الصلاحيات الممنوحة فعلياً للتطبيقات",
    allPermissionsToggleLabel = "فلترة حسب الصلاحيات التي سمحت بها والتي لم تسمح بها",
    grantedOnlyAppsTitle = "شرح فلاتر الصلاحيات",
    grantedOnlyAppsBody = "• فلترة حسب الصلاحيات الممنوحة فعلياً للتطبيقات: تعرض فقط التطبيقات التي سمحتَ لها فعلياً بهذه الصلاحية وتعمل الآن.\n• فلترة حسب الصلاحيات التي سمحت بها والتي لم تسمح بها: تعرض جميع التطبيقات التي تطلب الصلاحية سواء سمحت بها أم لم تسمح بها.",
    choosePermissionFilterPrompt = "اختر صلاحية لعرض تطبيقاتها:",
    longPressHint = "اضغط مطولاً على أي فلتر أو حالة صلاحية لقراءة شرحها ببساطة",
    appsAndResponsibilitiesHeader = "التطبيقات ومسؤولياتها",
    resetToDefault = "الافتراضي",
    noSensitiveGranted = "لا يملك صلاحيات حساسة مفعّلة",
    whyThisRating = "لماذا ظهر بهذا التقييم؟",
    openAppSettingsOrUninstall = "فتح إعدادات صلاحيات التطبيق أو حذفه",
    permissionsHintAfterOpen = "عند فتح الصفحة، اضغط على «الأذونات» لإيقاف أي صلاحية لا تريدها.",
    removeFromTrusted = "إزالة من الموثوقة",
    iTrustThisApp = "أنا أثق بهذا التطبيق",
    addedToTrustedFeedback = "تمت إضافة %s إلى القائمة الموثوقة",
    removedFromTrustedFeedback = "تمت إزالة %s من القائمة الموثوقة",
    permissionsHeading = "الصلاحيات — الأخطر أولاً (ممنوحة: %1\$d • أخرى: %2\$d)",
    permissionsSubHint = "اضغط على السهم لتفهم الصلاحية وتعدّلها، أو اضغط مطولاً على الحالة لشرحها.",
    noRecordedPermissions = "لا يطلب هذا التطبيق أي صلاحيات مسجلة.",
    collapseListLabel = "طي وإغلاق القائمة",
    goToDisablePermissionDirectly = "الانتقال لإيقاف هذه الصلاحية مباشرة",
    editPermissionInSettings = "تعديل الصلاحية من إعدادات التطبيق",
    directToggleHint = "سيفتح لك هذا الزر صفحة إيقاف الصلاحية مباشرة.",
    appSettingsToggleHint = "بعد الفتح، اضغط على «الأذونات» ثم أوقف «%s».",
    emptyGrantedFilterTitle = "لا يوجد تطبيق مسموح له فعلياً بـ «%s»",
    emptyAllFilterTitle = "لا توجد تطبيقات تطلب «%s»",
    emptyGrantedFilterBody = "بعض الصلاحيات الخاصة (مثل الظهور فوق التطبيقات) تتطلب التبديل إلى «فلترة حسب الصلاحيات التي سمحت بها والتي لم تسمح بها» لمراجعة كل التطبيقات.",
    emptyAllFilterBody = "جرّب اختيار مسؤولية أخرى من الأعلى أو عرض جميع التطبيقات.",
    showRequestedAppsToo = "إظهار التطبيقات التي تطلبها أيضاً",
    showAllApps = "عرض كل التطبيقات",
    respIntroTitle = "إدارة التطبيقات حسب المسؤوليات",
    respIntroBody = "تظهر المسؤوليات التي يستعملها تطبيق مشبوه أولاً. نوضّح لك هنا خطورة الصلاحية نفسها، وهل التطبيقات التي تستعملها فعلياً آمنة أم تحتاج مراجعة.",
    respSearchPlaceholder = "ابحث باسم المسؤولية أو اسم التطبيق...",
    grantedOnlyRespTitle = "شرح فلاتر الصلاحيات",
    grantedOnlyRespBody = "• فلترة حسب الصلاحيات الممنوحة فعلياً للتطبيقات: تعرض فقط المسؤوليات والتطبيقات الممنوحة فعلياً الآن.\n• فلترة حسب الصلاحيات التي سمحت بها والتي لم تسمح بها: تعرض أيضاً الصلاحيات الخاصة والطلبات التي لم تسمح بها بعد.",
    respEmptyTitle = "لا توجد مسؤوليات مسموح بها تطابق البحث حالياً",
    respEmptyBody = "ملاحظة: بعض الصلاحيات الخاصة (مثل الظهور فوق التطبيقات) يخفي نظام أندرويد حالتها التلقائية؛ بدّل إلى «فلترة حسب الصلاحيات التي سمحت بها والتي لم تسمح بها» لمراجعتها.",
    showSpecialAndRequested = "إظهار الصلاحيات المسموحة وغير المسموحة",
    respSpecialNoticeTitle = "هل تبحث عن «الظهور فوق التطبيقات» أو «تثبيت برامج»؟",
    respSpecialNoticeBody = "بسبب قيود الخصوصية في أندرويد، لا يمكن معرفة هل هذه الصلاحيات الخاصة مفعّلة تلقائياً من الخارج؛ بدّل إلى «فلترة حسب الصلاحيات التي سمحت بها والتي لم تسمح بها» لمراجعة جميع التطبيقات التي تطلبها.",
    showSpecialAndRequestedAction = "عرض التي سمحت بها والتي لم تسمح بها",
    noActiveAppsForResp = "لا توجد تطبيقات مفعّلة لهذه المسؤولية حالياً.",
    natureCriticalLabel = "صلاحية خطيرة بطبعها",
    natureSensitiveLabel = "صلاحية حساسة بطبعها",
    natureExplanation = "هذه الصلاحية خطيرة إذا حصل عليها تطبيق خبيث؛ لكن وجودها مع تطبيق معروف وموثوق (مثل تطبيق الرسائل أو الكاميرا) أمر طبيعي ويظل التطبيق نفسه آمناً.",
    badgeNeedsReviewPrefix = "تحتاج مراجعة",
    badgeEnabledSafePrefix = "مفعّلة وتبدو آمنة",
    badgeNeedsCheckPrefix = "تحتاج تحقق",
    badgeNotGrantedPrefix = "لم تُمنح",
    revokeNowButton = "إيقاف هذه الصلاحية الآن",
    reviewSpecialButton = "تحقّق من التفعيل في الإعدادات",
    reviewSettingButton = "مراجعة الصلاحية في الإعدادات",
    appSafetySafe = "آمن",
    appSafetyWarning = "يحتاج مراجعة",
    appSafetyCritical = "خطير جداً",
    appSafetySafeExplain = "تقييم التطبيق نفسه (آمن): هذا التطبيق معروف ولا يحمل علامات احتيال، لكنه يملك هذه الصلاحية الآن. يمكنك تركه أو إيقاف الصلاحية إن لم تعد تحتاجها.",
    appSafetyWarningExplain = "تقييم التطبيق نفسه (يحتاج مراجعة): هذا التطبيق يجمع عدة صلاحيات حساسة أو غير مألوفة، لذا يُنصح بالتأكد من حاجته فعلاً لهذه المسؤولية.",
    appSafetyCriticalExplain = "تقييم التطبيق نفسه (خطير جداً): هذا التطبيق يحمل مؤشرات خطر شديدة (مثل إمكانية التحكم عن بُعد أو صلاحيات مدير الهاتف أو مصدر تثبيت خارجي مع صلاحيات خطيرة)، ويُنصح بإيقاف الصلاحية عنه فوراً.",
    riskCriticalPill = "خطير جداً",
    riskWarningPill = "يحتاج مراجعة",
    riskSafePill = "آمن",
    sevCritical = "خطيرة",
    sevSensitive = "حساسة",
    sevNormal = "عادية",
    statusPrefix = "الحالة:",
    closeDetailsPrefix = "إغلاق تفاصيل",
    openDetailsPrefix = "فتح سبب الخطورة وصلاحيات",
    collapseRespPrefix = "طي",
    expandRespPrefix = "عرض تطبيقات",
    collapseListPrefix = "طي قائمة",
    collapsePermPrefix = "طي شرح",
    expandPermPrefix = "توسيع شرح",
    moreCountFormat = "+%d أخرى",
    iconPrefix = "أيقونة",
    updatesSectionTitle = "التحديثات والإصدار (GitHub)",
    currentVersionFormat = "الإصدار الحالي: %s",
    checkUpdatesNow = "التحقق من وجود تحديث الآن",
    checkingUpdates = "جارٍ التحقق من التحديثات...",
    openReleasesPage = "فتح صفحة الإصدارات على GitHub",
    updateAvailableTitle = "يتوفر تحديث جديد للتطبيق (%s)",
    mandatoryUpdateTitle = "تحديث إلزامي مطلوب (%s)",
    updateAvailableSubtitle = "تتوفر نسخة أحدث من تطبيق «فحص الصلاحيات» على صفحة الإصدارات الرسمية.",
    mandatoryUpdateSubtitle = "يجب تحديث «فحص الصلاحيات» إلى هذا الإصدار المهم لضمان استمرار الحماية ودقة الفحص.",
    updateNowButton = "تحديث الآن (فتح GitHub)",
    updateLaterButton = "لاحقاً",
    upToDateFeedback = "أنت تستخدم أحدث إصدار بالفعل (%s)",
    updateCheckOfflineFeedback = "تعذر الاتصال بـ GitHub؛ تحقق من الإنترنت أو افتح صفحة الإصدارات.",
    updateNotesHeader = "تفاصيل الإصدار:",
    updateBannerAction = "تحديث",
    supportTopChipText = "لا تنسونا من صالح دعائكم • للتواصل والدعم",
    supportDialogTitle = "لا تنسونا وأهلنا من صالح دعائكم",
    supportDialogBody = "هذا التطبيق عملٌ خالص لوجه الله؛ فإن نفعكم فلا تنسونا وأهلنا من صالح دعائكم.\n\nلكل من صادفه مشكل في التطبيق أو لاحظ خللاً أو لديه اقتراح، يسعدنا تواصلك معنا مع ذكر نوع هاتفك ووصف المشكلة:",
    contactFacebookButton = "المراسلة عبر فيسبوك",
    contactEmailButton = "مراسلة عبر البريد: bnkrnhssm@gmail.com",
    emailSubject = "استفسار أو مشكلة في تطبيق فحص الصلاحيات",
    emailCopiedFeedback = "تم نسخ البريد الإلكتروني: bnkrnhssm@gmail.com",
    closeButton = "إغلاق",
    menuButtonDesc = "فتح القائمة",
    menuHeaderSubtitle = "فحص محلي آمن • الإصدار %s",
    menuUpdatesItem = "التحديثات والإصدار",
    menuUpdatesBadgeNew = "تحديث متاح",
    menuThemeItem = "الألوان والمظهر",
    menuLanguageItem = "اللغة",
    menuGuideItem = "شرح الاستخدام",
    menuRescanItem = "إعادة فحص الهاتف",
    menuSupportItem = "الدعاء والتواصل والدعم"
)

val EnglishStrings = AppStrings(
    language = AppLanguage.ENGLISH,
    appTitle = "Permissions Scanner",
    offlinePrivacyBadge = "100% Local Private Scan",
    refreshScanDesc = "Rescan phone",
    quickGuideDesc = "Quick guide",
    languageButtonDesc = "Change language",
    themeSettingsDesc = "Appearance & language settings",
    tabByApps = "By Apps",
    tabByResponsibilities = "By Access",
    gotItButton = "Got it",
    chooseLanguageTitle = "Choose Language",
    chooseLanguageSubtitle = "Select your preferred display language",
    languageSectionTitle = "App Language",
    themeSheetTitle = "Appearance & Language",
    themeSheetSubtitle = "Choose language, theme color, and brightness",
    welcomeTitle = "Welcome to Permissions Scanner",
    welcomeDescription = "Pick your language, theme color, and lighting mode. You can change them anytime from the top bar.",
    startUsingApp = "Start Using App",
    paletteSectionTitle = "Theme Color",
    modeSectionTitle = "Brightness Mode",
    selectedDesc = "Selected",
    tourStep1Title = "1. Color-Coded Safety Scan",
    tourStep1Desc = "Scans your device locally and places risky apps at the top, showing actively granted permissions first.",
    tourStep1Tip = "Red = High Risk • Amber = Review • Green = Safe",
    tourStep2Title = "2. Dedicated Access Tab",
    tourStep2Desc = "Both tabs default to «Filter by permissions actually granted to apps». Switch anytime to «Filter by permissions you allowed and didn't allow» or long-press for details.",
    tourStep2Tip = "Granted and riskiest apps always appear at the top",
    tourStep3Title = "3. Simple Arrows to Review & Revoke",
    tourStep3Desc = "Tap the arrow on any app, permission, or access group to read why and open its settings. Tap the bottom arrow to close.",
    tourStep3Tip = "All app scanning stays 100% local and private on your device",
    tourPrev = "Back",
    tourNext = "Next",
    tourFinish = "Get Started",
    tourSkip = "Skip Tour",
    scanNow = "Scan My Phone Now",
    scanningInProgress = "Scanning...",
    scanErrorFallback = "Unable to complete app scan.",
    verdictCriticalTitle = "Warning: Very dangerous apps found",
    verdictCriticalSubtitle = "Very dangerous apps are placed at the top. Tap any app arrow to see why and turn off permissions.",
    verdictWarningTitle = "Apps with sensitive access",
    verdictWarningSubtitle = "Showing apps with actively granted permissions first. Long-press any filter or badge to learn what it means.",
    verdictSafeTitle = "Your phone looks safe",
    verdictSafeSubtitle = "Apps are listed below with actively granted and sensitive permissions shown first.",
    metricRiskyPrefix = "Very dangerous",
    metricReviewPrefix = "Review",
    metricScannedPrefix = "Scanned",
    appsSearchPlaceholder = "Search by app name or permission...",
    clearSearchDesc = "Clear search",
    grantedOnlyLabel = "Filter by permissions actually granted to apps",
    allPermissionsToggleLabel = "Filter by permissions you allowed and didn't allow",
    grantedOnlyAppsTitle = "Permission filter explanation",
    grantedOnlyAppsBody = "• Filter by permissions actually granted to apps: shows only apps currently allowed to use each permission.\n• Filter by permissions you allowed and didn't allow: shows all requested permissions, both allowed and denied.",
    choosePermissionFilterPrompt = "Filter apps by permission:",
    longPressHint = "Long-press any filter or permission badge for a simple explanation",
    appsAndResponsibilitiesHeader = "Apps & Permissions",
    resetToDefault = "Default",
    noSensitiveGranted = "No active sensitive permissions",
    whyThisRating = "Why this rating?",
    openAppSettingsOrUninstall = "Open app settings or uninstall",
    permissionsHintAfterOpen = "Once opened, tap «Permissions» to revoke any access you don't want.",
    removeFromTrusted = "Remove from trusted",
    iTrustThisApp = "I trust this app",
    addedToTrustedFeedback = "Added %s to trusted apps",
    removedFromTrustedFeedback = "Removed %s from trusted apps",
    permissionsHeading = "Permissions — Riskiest first (Granted: %1\$d • Other: %2\$d)",
    permissionsSubHint = "Tap the arrow to read & adjust a permission, or long-press its badge to explain.",
    noRecordedPermissions = "This app requests no listed permissions.",
    collapseListLabel = "Collapse & close list",
    goToDisablePermissionDirectly = "Go directly to disable this permission",
    editPermissionInSettings = "Adjust in app settings",
    directToggleHint = "Opens the direct system toggle page for this permission.",
    appSettingsToggleHint = "Once opened, tap «Permissions» and turn off «%s».",
    emptyGrantedFilterTitle = "No app currently granted «%s»",
    emptyAllFilterTitle = "No apps request «%s»",
    emptyGrantedFilterBody = "Some special permissions (like Display over apps) require switching to «Filter by permissions you allowed and didn't allow» to inspect requesting apps.",
    emptyAllFilterBody = "Try picking another filter above or reset to view all apps.",
    showRequestedAppsToo = "Show requesting apps too",
    showAllApps = "Show all apps",
    respIntroTitle = "Manage Apps by Access Type",
    respIntroBody = "Access types used by suspicious apps appear first. We clearly show whether the permission itself is dangerous and whether the apps using it are safe or need review.",
    respSearchPlaceholder = "Search by access type or app name...",
    grantedOnlyRespTitle = "Permission filter explanation",
    grantedOnlyRespBody = "• Filter by permissions actually granted to apps: shows only access currently enabled for apps.\n• Filter by permissions you allowed and didn't allow: shows special toggles and denied permission requests too.",
    respEmptyTitle = "No active access groups match your search",
    respEmptyBody = "Note: Android hides live status of some special permissions (like Display over apps). Switch to «Filter by permissions you allowed and didn't allow» to inspect them.",
    showSpecialAndRequested = "Show allowed and not-allowed permissions",
    respSpecialNoticeTitle = "Looking for «Display over apps» or «Install apps»?",
    respSpecialNoticeBody = "Due to Android privacy limits, apps cannot automatically read whether these special toggles are ON. Switch to «Filter by permissions you allowed and didn't allow» to check requesting apps.",
    showSpecialAndRequestedAction = "Show allowed & not-allowed permissions",
    noActiveAppsForResp = "No apps actively have this permission right now.",
    natureCriticalLabel = "Inherently dangerous",
    natureSensitiveLabel = "Inherently sensitive",
    natureExplanation = "This capability is dangerous if abused by a malicious app, but when held by a trusted app (like your SMS or Camera app) it is normal and the app remains safe.",
    badgeNeedsReviewPrefix = "Needs review",
    badgeEnabledSafePrefix = "Active & looks safe",
    badgeNeedsCheckPrefix = "Needs check",
    badgeNotGrantedPrefix = "Not granted",
    revokeNowButton = "Turn off this permission now",
    reviewSpecialButton = "Check status in Settings",
    reviewSettingButton = "Review permission in Settings",
    appSafetySafe = "Safe",
    appSafetyWarning = "Review",
    appSafetyCritical = "Very dangerous",
    appSafetySafeExplain = "App rating (Safe): this app itself looks safe and reputable, though it currently holds this permission. You can keep it or turn it off anytime.",
    appSafetyWarningExplain = "App rating (Needs review): this app combines multiple sensitive permissions or unusual traits; confirm it truly needs this access.",
    appSafetyCriticalExplain = "App rating (Very dangerous): this app shows severe risk signals (such as remote screen control, device admin, or sideloading with dangerous permissions). Revoking access is strongly recommended.",
    riskCriticalPill = "Very dangerous",
    riskWarningPill = "Review",
    riskSafePill = "Safe",
    sevCritical = "Critical",
    sevSensitive = "Sensitive",
    sevNormal = "Normal",
    statusPrefix = "Status:",
    closeDetailsPrefix = "Collapse details for",
    openDetailsPrefix = "Expand risk reason and permissions for",
    collapseRespPrefix = "Collapse",
    expandRespPrefix = "Expand apps for",
    collapseListPrefix = "Collapse list for",
    collapsePermPrefix = "Collapse details for",
    expandPermPrefix = "Expand details for",
    moreCountFormat = "+%d more",
    iconPrefix = "Icon for",
    updatesSectionTitle = "Updates & Version (GitHub)",
    currentVersionFormat = "Current version: %s",
    checkUpdatesNow = "Check for updates now",
    checkingUpdates = "Checking for updates...",
    openReleasesPage = "Open GitHub Releases page",
    updateAvailableTitle = "New update available (%s)",
    mandatoryUpdateTitle = "Mandatory update required (%s)",
    updateAvailableSubtitle = "A newer release of Permissions Scanner is ready on the official GitHub Releases page.",
    mandatoryUpdateSubtitle = "Please update Permissions Scanner to this important release to keep your protection accurate.",
    updateNowButton = "Update now (Open GitHub)",
    updateLaterButton = "Later",
    upToDateFeedback = "You are already on the latest version (%s)",
    updateCheckOfflineFeedback = "Could not reach GitHub. Check your connection or open the Releases page.",
    updateNotesHeader = "Release notes:",
    updateBannerAction = "Update",
    supportTopChipText = "Keep us in your prayers • Contact & Support",
    supportDialogTitle = "Keep us and our families in your prayers",
    supportDialogBody = "This app is a sincere charitable effort; if it helps you, please keep us and our families in your prayers.\n\nIf you encounter any issue with the app or have a question or suggestion, feel free to message us below and include your phone model and details of the problem:",
    contactFacebookButton = "Message on Facebook",
    contactEmailButton = "Email: bnkrnhssm@gmail.com",
    emailSubject = "Permissions Scanner App Support",
    emailCopiedFeedback = "Email copied: bnkrnhssm@gmail.com",
    closeButton = "Close",
    menuButtonDesc = "Open menu",
    menuHeaderSubtitle = "100% Local Scan • v%s",
    menuUpdatesItem = "Updates & Version",
    menuUpdatesBadgeNew = "Update ready",
    menuThemeItem = "Colors & Theme",
    menuLanguageItem = "Language",
    menuGuideItem = "Quick Guide",
    menuRescanItem = "Rescan Phone",
    menuSupportItem = "Prayers, Contact & Support"
)

val FrenchStrings = AppStrings(
    language = AppLanguage.FRENCH,
    appTitle = "Contrôle des accès",
    offlinePrivacyBadge = "Analyse locale privée à 100%",
    refreshScanDesc = "Analyser à nouveau",
    quickGuideDesc = "Guide rapide",
    languageButtonDesc = "Changer de langue",
    themeSettingsDesc = "Apparence et langue",
    tabByApps = "Par applis",
    tabByResponsibilities = "Par accès",
    gotItButton = "Compris",
    chooseLanguageTitle = "Choisir la langue",
    chooseLanguageSubtitle = "Sélectionnez votre langue d'affichage",
    languageSectionTitle = "Langue de l'application",
    themeSheetTitle = "Apparence et langue",
    themeSheetSubtitle = "Choisissez la langue, la couleur et le thème",
    welcomeTitle = "Bienvenue dans Contrôle des accès",
    welcomeDescription = "Choisissez votre langue, votre couleur et le mode d'affichage. Modifiable à tout moment en haut de l'écran.",
    startUsingApp = "Commencer",
    paletteSectionTitle = "Couleur du thème",
    modeSectionTitle = "Mode d'affichage",
    selectedDesc = "Sélectionné",
    tourStep1Title = "1. Analyse rapide par couleurs",
    tourStep1Desc = "Analyse votre téléphone hors ligne, place les applis à risque en haut et affiche d'abord les accès réellement accordés.",
    tourStep1Tip = "Rouge = Risqué • Ambre = À vérifier • Vert = Sûr",
    tourStep2Title = "2. Onglet dédié par accès",
    tourStep2Desc = "Les deux onglets utilisent par défaut « Filtrer selon les autorisations réellement accordées ». Basculez vers « Filtrer selon les autorisations accordées et non accordées » pour tout vérifier.",
    tourStep2Tip = "Les applis autorisées et les plus risquées apparaissent en premier",
    tourStep3Title = "3. Flèches simples pour agir",
    tourStep3Desc = "Touchez la flèche d'une appli, d'une permission ou d'un accès pour lire le détail et l'ajuster. La flèche du bas referme la liste.",
    tourStep3Tip = "Toute l'analyse reste 100% locale sur votre téléphone",
    tourPrev = "Précédent",
    tourNext = "Suivant",
    tourFinish = "Démarrer",
    tourSkip = "Passer",
    scanNow = "Analyser mon téléphone",
    scanningInProgress = "Analyse en cours...",
    scanErrorFallback = "Impossible de terminer l'analyse.",
    verdictCriticalTitle = "Attention : applis très risquées détectées",
    verdictCriticalSubtitle = "Les applis très risquées sont en haut. Touchez une flèche pour voir pourquoi et couper ses accès.",
    verdictWarningTitle = "Applis avec accès sensibles",
    verdictWarningSubtitle = "Affichage prioritaire des applis ayant un accès actif. Maintenez appuyé un filtre ou badge pour le comprendre.",
    verdictSafeTitle = "Votre téléphone semble sûr",
    verdictSafeSubtitle = "Toutes les applis sont listées ci-dessous, avec les accès actifs les plus sensibles en premier.",
    metricRiskyPrefix = "Très risquées",
    metricReviewPrefix = "À vérifier",
    metricScannedPrefix = "Analysées",
    appsSearchPlaceholder = "Rechercher une appli ou un accès...",
    clearSearchDesc = "Effacer la recherche",
    grantedOnlyLabel = "Filtrer selon les autorisations réellement accordées",
    allPermissionsToggleLabel = "Filtrer selon les autorisations accordées et non accordées",
    grantedOnlyAppsTitle = "Explication des filtres",
    grantedOnlyAppsBody = "• Filtrer selon les autorisations réellement accordées : affiche uniquement les applis actuellement autorisées.\n• Filtrer selon les autorisations accordées et non accordées : affiche aussi les demandes refusées.",
    choosePermissionFilterPrompt = "Filtrer par type d'accès :",
    longPressHint = "Appui long sur un filtre ou badge pour une explication simple",
    appsAndResponsibilitiesHeader = "Applis et responsabilités",
    resetToDefault = "Par défaut",
    noSensitiveGranted = "Aucun accès sensible actif",
    whyThisRating = "Pourquoi ce niveau ?",
    openAppSettingsOrUninstall = "Ouvrir les paramètres ou désinstaller",
    permissionsHintAfterOpen = "Dans la page, touchez « Autorisations » pour retirer un accès.",
    removeFromTrusted = "Retirer de la liste fiable",
    iTrustThisApp = "Je fais confiance à cette appli",
    addedToTrustedFeedback = "%s ajoutée aux applis fiables",
    removedFromTrustedFeedback = "%s retirée des applis fiables",
    permissionsHeading = "Autorisations — Risques d'abord (Actives : %1\$d • Autres : %2\$d)",
    permissionsSubHint = "Touchez la flèche pour modifier, ou appui long sur le badge pour expliquer.",
    noRecordedPermissions = "Cette appli ne demande aucune permission listée.",
    collapseListLabel = "Replier la liste",
    goToDisablePermissionDirectly = "Aller désactiver cet accès directement",
    editPermissionInSettings = "Modifier dans les paramètres",
    directToggleHint = "Ouvre directement l'interrupteur système de cet accès.",
    appSettingsToggleHint = "Après ouverture, touchez « Autorisations » puis coupez « %s ».",
    emptyGrantedFilterTitle = "Aucune appli n'a l'accès « %s » actif",
    emptyAllFilterTitle = "Aucune appli ne demande « %s »",
    emptyGrantedFilterBody = "Certains accès spéciaux (comme Superposition) demandent de passer à « Filtrer selon les autorisations accordées et non accordées » pour les vérifier.",
    emptyAllFilterBody = "Essayez un autre filtre ci-dessus ou affichez toutes les applis.",
    showRequestedAppsToo = "Afficher aussi les demandes",
    showAllApps = "Afficher toutes les applis",
    respIntroTitle = "Gérer les applis par type d'accès",
    respIntroBody = "Les accès utilisés par des applis suspectes apparaissent en premier. Nous distinguons la dangerosité de l'accès de la sûreté de l'appli.",
    respSearchPlaceholder = "Rechercher un accès ou une appli...",
    grantedOnlyRespTitle = "Explication des filtres",
    grantedOnlyRespBody = "• Filtrer selon les autorisations réellement accordées : affiche uniquement les accès actifs.\n• Filtrer selon les autorisations accordées et non accordées : affiche aussi les accès spéciaux et refusés.",
    respEmptyTitle = "Aucun accès actif ne correspond",
    respEmptyBody = "Note : Android masque l'état de certains accès spéciaux (Superposition). Passez à « Filtrer selon les autorisations accordées et non accordées » pour les vérifier.",
    showSpecialAndRequested = "Afficher accordées et non accordées",
    respSpecialNoticeTitle = "Vous cherchez « Superposition » ou « Installer applis » ?",
    respSpecialNoticeBody = "Par confidentialité Android, cet état spécial ne peut pas être lu automatiquement. Passez à « Filtrer selon les autorisations accordées et non accordées » pour vérifier ces applis.",
    showSpecialAndRequestedAction = "Voir accordées et non accordées",
    noActiveAppsForResp = "Aucune appli n'utilise activement cet accès actuellement.",
    natureCriticalLabel = "Accès risqué par nature",
    natureSensitiveLabel = "Accès sensible par nature",
    natureExplanation = "Cet accès est risqué s'il est exploité par une appli malveillante, mais il reste normal pour une appli fiable (SMS, Caméra) qui demeure sûre.",
    badgeNeedsReviewPrefix = "À vérifier",
    badgeEnabledSafePrefix = "Actif et semble sûr",
    badgeNeedsCheckPrefix = "Vérification requise",
    badgeNotGrantedPrefix = "Non accordé",
    revokeNowButton = "Désactiver cet accès",
    reviewSpecialButton = "Vérifier dans Paramètres",
    reviewSettingButton = "Vérifier l'autorisation",
    appSafetySafe = "Sûr",
    appSafetyWarning = "À vérifier",
    appSafetyCritical = "Très risqué",
    appSafetySafeExplain = "Évaluation de l'appli (Sûre) : cette appli semble fiable et sûre, bien qu'elle possède cet accès actuellement. Vous pouvez le garder ou le retirer.",
    appSafetyWarningExplain = "Évaluation de l'appli (À vérifier) : elle combine plusieurs accès sensibles ; vérifiez qu'elle en a vraiment besoin.",
    appSafetyCriticalExplain = "Évaluation de l'appli (Très risquée) : signaux critiques détectés (contrôle à distance, admin appareil ou source externe). Il est conseillé de retirer cet accès.",
    riskCriticalPill = "Très risqué",
    riskWarningPill = "À vérifier",
    riskSafePill = "Sûr",
    sevCritical = "Critique",
    sevSensitive = "Sensible",
    sevNormal = "Normal",
    statusPrefix = "État :",
    closeDetailsPrefix = "Fermer les détails de",
    openDetailsPrefix = "Ouvrir les détails de",
    collapseRespPrefix = "Replier",
    expandRespPrefix = "Afficher les applis de",
    collapseListPrefix = "Replier la liste de",
    collapsePermPrefix = "Replier le détail de",
    expandPermPrefix = "Ouvrir le détail de",
    moreCountFormat = "+%d autres",
    iconPrefix = "Icône de",
    updatesSectionTitle = "Mises à jour et version (GitHub)",
    currentVersionFormat = "Version actuelle : %s",
    checkUpdatesNow = "Vérifier les mises à jour",
    checkingUpdates = "Vérification en cours...",
    openReleasesPage = "Ouvrir les versions sur GitHub",
    updateAvailableTitle = "Nouvelle mise à jour (%s)",
    mandatoryUpdateTitle = "Mise à jour obligatoire (%s)",
    updateAvailableSubtitle = "Une nouvelle version de Contrôle des accès est disponible sur GitHub Releases.",
    mandatoryUpdateSubtitle = "Veuillez installer cette mise à jour importante de Contrôle des accès.",
    updateNowButton = "Mettre à jour (GitHub)",
    updateLaterButton = "Plus tard",
    upToDateFeedback = "Vous utilisez déjà la dernière version (%s)",
    updateCheckOfflineFeedback = "Impossible de joindre GitHub. Vérifiez votre connexion ou ouvrez la page.",
    updateNotesHeader = "Notes de version :",
    updateBannerAction = "Mettre à jour",
    supportTopChipText = "Ne nous oubliez pas dans vos prières • Contact",
    supportDialogTitle = "Ne nous oubliez pas, ni nos familles, dans vos prières",
    supportDialogBody = "Cette application est une initiative bénévole ; si elle vous aide, ne nous oubliez pas ni nos familles dans vos prières.\n\nSi vous rencontrez un problème ou avez une suggestion, contactez-nous ci-dessous en indiquant votre modèle de téléphone et le souci rencontré :",
    contactFacebookButton = "Contacter sur Facebook",
    contactEmailButton = "E-mail : bnkrnhssm@gmail.com",
    emailSubject = "Support application Contrôle des accès",
    emailCopiedFeedback = "E-mail copié : bnkrnhssm@gmail.com",
    closeButton = "Fermer",
    menuButtonDesc = "Ouvrir le menu",
    menuHeaderSubtitle = "Analyse locale • v%s",
    menuUpdatesItem = "Mises à jour et version",
    menuUpdatesBadgeNew = "Mise à jour",
    menuThemeItem = "Couleurs et thème",
    menuLanguageItem = "Langue",
    menuGuideItem = "Guide rapide",
    menuRescanItem = "Analyser à nouveau",
    menuSupportItem = "Prières, Contact et Support"
)

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.ARABIC -> ArabicStrings
    AppLanguage.ENGLISH -> EnglishStrings
    AppLanguage.FRENCH -> FrenchStrings
}

val LocalAppStrings = staticCompositionLocalOf { ArabicStrings }
