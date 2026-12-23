package com.example.i18n

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.LayoutDirection

enum class AppLanguage(
    val code: String,
    val displayName: String,
    val layoutDirection: LayoutDirection
) {
    AR("ar", "العربية", LayoutDirection.Rtl),
    EN("en", "English", LayoutDirection.Ltr);

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: AR
    }
}

@Immutable
interface SakinaStrings {
    val appName: String
    val appTagline: String
    val disclaimerBadge: String
    val medicalDisclaimer: String
    val continueBtn: String
    val goalTitle: String
    val goalSubtitle: String
    val goalSleep: String
    val goalAnxiety: String
    val goalMood: String
    val goalRoutine: String
    val goalStartBtn: String
    val navHome: String
    val navMood: String
    val navSleep: String
    val navSounds: String
    val navTools: String
    val navAssessments: String
    val navSettings: String
    val sosBadge: String
    val sosTitle: String
    val enterPin: String
    val unlock: String
    val useBiometric: String
    val wrongPin: String
    val lockoutWaitTemplate: String
    val tempLocked: String
    val homeWelcomeTitle: String
    val homeWelcomeSubtitle: String
    val logMoodAction: String
    val sleepMode: String
    val quickSummary: String
    val noMoodYet: String
    val noSleepYet: String
    val streakLabel: String
    val daysUnit: String
    val responseReadsLabel: String
    val responseExercisesLabel: String
    val pmrNowLabel: String
    val storyListenLabel: String
    val streakStartHint: String
    val hoursUnit: String
    val recommendedForYou: String
    val recLowMoodTitle: String
    val recLowMoodSubtitle: String
    val recNeutralTitle: String
    val recNeutralSubtitle: String
    val recPositiveTitle: String
    val recPositiveSubtitle: String
    val recBreath478Title: String
    val recBreath478Desc: String
    val recBreath46Title: String
    val recBreath46Desc: String
    val recCbtTitle: String
    val recCbtDesc: String
    val recSoundCalmTitle: String
    val recSoundCalmDesc: String
    val recGratitudeTitle: String
    val recGratitudeDesc: String
    val recActivationTitle: String
    val recActivationDesc: String
    val recSleepPrepTitle: String
    val recSleepPrepDesc: String
    val openTool: String
    val insightsTitle: String
    val insightsEmpty: String
    val moodPrompt: String
    val anxietyLevel: String
    val energyLevel: String
    val tagsLabel: String
    val tagWork: String
    val tagFamily: String
    val tagHealth: String
    val tagSleep: String
    val noteOptional: String
    val notePlaceholder: String
    val save: String
    val updateBtn: String
    val savedGently: String
    val moodTrendTitle: String
    val moodChartLegendMood: String
    val moodChartLegendAnxiety: String
    val emptyChartMood: String
    val recentEntries: String
    val loadMoreLabel: String
    val selectDate: String
    val todayLabel: String
    val edit: String
    val delete: String
    val cancelEdit: String
    val sleepLogTitle: String
    val bedTime: String
    val wakeTime: String
    val awakenings: String
    val sleepQuality: String
    val caffeineBefore: String
    val phoneBefore: String
    val sleepChartTitle: String
    val weekly: String
    val monthly: String
    val emptyChartSleep: String
    val sleepModeHint: String
    val exitSleepMode: String
    val cancelTimer: String
    val timerMinutes: String
    val breathTitle: String
    val breath46: String
    val breathBox: String
    val breath478: String
    val breathIn: String
    val breathHold: String
    val breathOut: String
    val breathReady: String
    val vibrateCue: String
    val chimeCue: String
    val breathDurationLabel: String
    val breathDur2: String
    val breathDur5: String
    val breathDur10: String
    val breathDurContinuous: String
    val breathCompletedMsg: String
    val distressBefore: String
    val distressAfter: String
    val start: String
    val stop: String
    val soundMixerTitle: String
    val guidedTitle: String
    val guidedSubtitle: String
    val soundDisclaimer: String
    val stopAll: String
    val headphoneHint: String
    val groupNature: String
    val groupFreq: String
    val groupBinaural: String
    val play: String
    val pause: String
    val savedPresetsTitle: String
    val savePresetBtn: String
    val presetNameLabel: String
    val noPresetsYet: String
    val cbtTitle: String
    val cbtSituation: String
    val cbtThought: String
    val cbtFeeling: String
    val cbtBalanced: String
    val cbtDistortionsTitle: String
    val cbtDistortionsHint: String
    val cbtGuideQuestionsTitle: String
    val cbtGuideEvidence: String
    val cbtGuideFriend: String
    val cbtPastRecords: String
    val worryTitle: String
    val worrySubtitle: String
    val worryPlaceholder: String
    val worryControllable: String
    val worryUncontrollable: String
    val worryTimerStart: String
    val worryTimerPause: String
    val worryTimerDone: String
    val worryStepOne: String
    val worryQuestionOne: String
    val worryYes: String
    val worryNo: String
    val worryQuestionTwo: String
    val worryQuestionTwoHint: String
    val sosGroundingHint: String
    val sosGroundingDone: String
    val activationTitle: String
    val activationSubtitle: String
    val addCustomTask: String
    val add: String
    val defaultTaskPairs: List<Pair<String, String>>
    val defaultTasks: List<String>
    val gratitudeTitle: String
    val gratitudeSubtitle: String
    val gratitudePlaceholder: String
    val gratitudeHistory: String
    val pmrTitle: String
    val pmrSubtitle: String
    val pmrStart: String
    val pmrStop: String
    val pmrTenseLabel: String
    val pmrReleaseLabel: String
    val pmrDone: String
    val sosSafeHeadline: String
    val sosSafeSub: String
    val sosGroundingTitle: String
    val sosGroundingSteps: List<String>
    val sosFastBreath: String
    val emergencyTitle: String
    val emergencySupportMsg: String
    val selectCountry: String
    val callNow: String
    val gentleCareTitle: String
    val lowMoodAlertText: String
    val viewHelplines: String
    val close: String
    val reportTitle: String
    val reportMonthlyTitle: String
    val reportSubtitle: String
    val avgMood: String
    val avgAnxiety: String
    val avgSleep: String
    val avgQuality: String
    val topTags: String
    val reportPrivacyToggle: String
    val reportAssessmentsTitle: String
    val exportPdf: String
    val exportImage: String
    val reportNotice: String
    val assessmentsTitle: String
    val assessmentsSubtitle: String
    val assessmentDisclaimer: String
    val assessmentDisclaimerTitle: String
    val assessmentNoticeAck: String
    val assessmentNoticeReopen: String
    val assessmentStart: String
    val assessmentNext: String
    val assessmentFinish: String
    val assessmentSkip: String
    val assessmentResultTitle: String
    val assessmentHistoryTitle: String
    val assessmentTrendsTitle: String
    val assessmentFilterAll: String
    val assessmentRetake: String
    val assessmentCitationLabel: String
    val assessmentUnofficialTitle: String
    val assessmentProvisionalBadge: String
    val assessmentTranslationOursBadge: String
    val phq9ImmediateSupport: String
    val settingsTitle: String
    val languageLabel: String
    val themeLabel: String
    val themeMidnight: String
    val themeTwilight: String
    val themeLight: String
    val themeAmoled: String
    val themeWarm: String
    val guidedComingSoon: String
    val guidedSoonChip: String
    val readingTitle: String
    val readingFontNormal: String
    val readingFontLarge: String
    val readingFontHuge: String
    val readingComfortLabel: String
    val readingComfortHint: String
    val librarySearchTitle: String
    val librarySearchHint: String
    val searchNoResults: String
    val searchResultsLabel: String
    val openExercise: String
    val summaryLabel: String
    val pressBackAgain: String
    val doctorReportButton: String
    val assessmentNotDiagnosis: String
    val doctorReportHint: String
    val remindersTitle: String
    val remindersSub: String
    val remBedtime: String
    val remMood: String
    val remMeds: String
    val remBreathing: String
    val remActivation: String
    val remGratitude: String
    val remActivationTitle: String
    val remActivationBody: String
    val remGratitudeTitle: String
    val remGratitudeBody: String
    val reminderAddTime: String
    val saveReminders: String
    val privacyTitle: String
    val privacySub: String
    val setPinLabel: String
    val setPinBtn: String
    val clearPinBtn: String
    val biometricEnable: String
    val blockScreenshotsLabel: String
    val privacyNotifLabel: String
    val exportBackup: String
    val importBackup: String
    val backupPasswordTitle: String
    val backupPasswordHint: String
    val backupEncryptBtn: String
    val backupPlainBtn: String
    val backupEnterPassword: String
    val backupImportTitle: String
    val backupMergeBtn: String
    val backupReplaceBtn: String
    val backupInvalidMsg: String
    val wipeAllData: String
    val wipeConfirmTitle: String
    val wipeConfirmBody: String
    val confirmDelete: String
    val cancel: String
    val privacyPolicyTitle: String
    val privacyPolicyBody: String
    val aboutAppTitle: String
    val backLabel: String
    val audioTest: String
    val audioBackgroundHint: String
    val audioErrorTitle: String
    val tapPointHint: String
    val minutesUnit: String
    val micSleepTitle: String
    val micSleepSubtitle: String
    val micSleepPrivacyNote: String
    val micSleepStartBtn: String
    val micSleepStopBtn: String
    val micSleepRunningLabel: String
    val micSleepLastNight: String
    val micSleepAwakeningsLabel: String
    val micSleepBatteryNote: String
    val micSleepStartedNotice: String
    val micSleepStoppedNotice: String
    val micSleepPermissionTitle: String
    val micSleepPermissionBody: String
    val micSleepPermissionAllow: String
    val micSleepPermissionDenied: String
    val healthConnectTitle: String
    val healthConnectSubtitle: String
    val healthConnectAllowBtn: String
    val healthConnectImportBtn: String
    val healthConnectGrantedNotice: String
    val healthConnectPermissionDenied: String
    val healthConnectImportedTemplate: String
    val healthConnectNothingNew: String
    val healthConnectImportFailed: String
    val healthConnectNotInstalled: String
    val healthConnectNeedsUpdate: String
    val healthConnectUnsupported: String
    val healthConnectWatchNote: String
    val safetyPlanTitle: String
    val safetyPlanSubtitle: String
    val safetyPlanSignsTitle: String
    val safetyPlanSignsHint: String
    val safetyPlanHelpsTitle: String
    val safetyPlanHelpsHint: String
    val safetyPlanContactsTitle: String
    val safetyPlanContactsHint: String
    val safetyPlanProTitle: String
    val safetyPlanProHint: String
    val safetyPlanSave: String
    val safetyPlanSaved: String
    val safetyPlanPrivacy: String
    val safetyPlanOpen: String
    val safetyPlanCall: String
    val medsLogTitle: String
    val medsLogSubtitle: String
    val medsTodayTitle: String
    val medsTakenBtn: String
    val medsSkippedBtn: String
    val medsTakenLabel: String
    val medsSkippedLabel: String
    val medsNotLogged: String
    val medsAdherenceTitle: String
    val daySat: String
    val daySun: String
    val dayMon: String
    val dayTue: String
    val dayWed: String
    val dayThu: String
    val dayFri: String
    val worryOneBoxBtn: String
    val worryFollowUpAsk: String
    val worryFollowUpSkip: String
    val stateLoading: String
    val stateErrorTitle: String
    val stateErrorBody: String
    val stateRetry: String
    val safetyPlanEmptyHint: String
    val medsWeekEmpty: String
    val moodPromptBefore: String
    val moodPromptAfter: String
    val moodPromptBetterTemplate: String
    val moodPromptSame: String
    val moodPromptHeavier: String
    val impactTitle: String
    val impactSubtitle: String
    val impactEmpty: String
    val impactSessionsTemplate: String
    val articlesTitle: String
    val articlesIntro: String
    val articleMinutesTemplate: String
    val articleNotTreatment: String
    val articleSeeProfessional: String
    val storiesTitle: String
    val storiesIntro: String
    val storyMinutesTemplate: String
    val storyAudioPending: String
    val storyGoodNight: String
    val guideTopicsLabel: String
    val guideExercisesLabel: String
    val angerSectionTitle: String
    val stressSectionTitle: String
    val timeoutPlanTitle: String
    val timeoutPlanIntro: String
    val timeoutSignsTitle: String
    val timeoutSignsHint: String
    val timeoutLineTitle: String
    val timeoutLineHint: String
    val timeoutPlaceTitle: String
    val timeoutPlaceHint: String
    val timeoutMinutesTitle: String
    val timeoutCalmTitle: String
    val timeoutCalmHint: String
    val timeoutReturnTitle: String
    val timeoutReturnHint: String
    val timeoutPlanSave: String
    val timeoutPlanSaved: String
    val angerLogTitle: String
    val angerLogIntro: String
    val angerLogSituation: String
    val angerLogIntensity: String
    val angerLogThoughts: String
    val angerLogBody: String
    val angerLogAction: String
    val angerLogBetter: String
    val angerLogAdd: String
    val angerLogClear: String
    val angerLogEmpty: String
    val angerLogEntriesLabel: String
    val dbUnsafeTitle: String
    val dbUnsafeBody: String
    val dbUnsafeRetry: String

    fun localizedTaskTitle(taskKey: String, fallback: String): String =
        defaultTaskPairs.firstOrNull { it.first == taskKey }?.second ?: fallback
}

object Localization {
    private object ArSakinaStrings : SakinaStrings {
        override val appName = "سكينة"
        override val appTagline = "مساحتك الهادية للدعم النفسي والنوم"
        override val disclaimerBadge = "تنبيه مهم"
        override val medicalDisclaimer = "تطبيق «سكينة» معمول عشان يساعدك تهدى وتتابع نفسك بس، ومش علاج طبي ولا بديل أبداً عن الدكتور أو المختص النفسي. التطبيق مش بيشخّص أي مرض ومش بيوصف أي دوا أو جرعة."
        override val continueBtn = "تمام فهمت، يلا نكمل"
        override val goalTitle = "إيه الحاجات اللي نفسك تهتم بيها؟"
        override val goalSubtitle = "اختار حاجة أو أكتر، والشاشة الرئيسية هتترتب على حسب اللي تختاره. تقدر تغيّر في أي وقت."
        override val goalSleep = "نوم أهدى وأعمق"
        override val goalAnxiety = "تهدئة القلق والتوتر"
        override val goalMood = "متابعة المزاج والمشاعر"
        override val goalRoutine = "بناء روتين يومي بسيط"
        override val goalStartBtn = "ابدأ مساحتك"
        override val navHome = "الرئيسية"
        override val navMood = "المزاج"
        override val navSleep = "النوم"
        override val navSounds = "الأصوات"
        override val navTools = "التمارين"
        override val navAssessments = "التقييمات"
        override val navSettings = "الإعدادات"
        override val sosBadge = "تهدئة SOS"
        override val sosTitle = "تهدئة سريعة (SOS)"
        override val enterPin = "اكتب رمز القفل"
        override val unlock = "فتح"
        override val useBiometric = "افتح بالبصمة"
        override val wrongPin = "الرمز غلط، جرب تاني"
        override val lockoutWaitTemplate = "محاولات غلط كتير. استنى %d ثانية..."
        override val tempLocked = "مقفول مؤقتاً"
        override val homeWelcomeTitle = "أهلاً بيك في مساحتك الهادية"
        override val homeWelcomeSubtitle = "خد نفس بالراحة. أي خطوة صغيرة بتعملها عشان تهتم بنفسك بتفرق بجد."
        override val logMoodAction = "سجّل مزاجك"
        override val sleepMode = "وضع النوم"
        override val quickSummary = "ملخص سريع ليومك"
        override val noMoodYet = "لسه مسجلتش مزاجك النهارده"
        override val noSleepYet = "لسه مسجلتش نومك"
        override val streakLabel = "أيام الاستمرار"
        override val daysUnit = "أيام"
        override val responseReadsLabel = "اقرا"
        override val responseExercisesLabel = "جرب"
        override val pmrNowLabel = "دلوقتي"
        override val storyListenLabel = "اسمع الحكاية"
        override val streakStartHint = "النهاردة أول يوم. سجل مزاجك والسلسلة تبدأ."
        override val hoursUnit = "ساعة"
        override val recommendedForYou = "مقترح ليك دلوقتي"
        override val recLowMoodTitle = "حاجات هادية تسندك دلوقتي"
        override val recLowMoodSubtitle = "حسب آخر تسجيل ليك، التمارين دي ممكن تريحك وتهدّي بالك:"
        override val recNeutralTitle = "خطوات بسيطة تنشط يومك"
        override val recNeutralSubtitle = "مزاجك متوازن دلوقتي — جرب حاجة لطيفة من دول:"
        override val recPositiveTitle = "حافظ على هدوءك"
        override val recPositiveSubtitle = "إنت في حالة كويسة، كملها بالامتنان أو جهّز نفسك لنوم مريح:"
        override val recBreath478Title = "تمرين تنفس 4-7-8"
        override val recBreath478Desc = "بيهدّي الأعصاب ويفك التوتر والقلق بسرعة."
        override val recBreath46Title = "تمرين تنفس 4-6 الهادي"
        override val recBreath46Desc = "الزفير الأطول بيريح الجسم ويقلل الضغط بالتدريج."
        override val recCbtTitle = "سجل الأفكار (CBT)"
        override val recCbtDesc = "فصّص الفكرة اللي مضايقاك وبدّلها بنظرة أهدى وأقرب للواقع."
        override val recSoundCalmTitle = "أصوات هادية (432 هرتز + مطر)"
        override val recSoundCalmDesc = "ميكس صوتي مريح يصفّي دماغك ويقلل الدوشة."
        override val recGratitudeTitle = "يوميات الامتنان"
        override val recGratitudeDesc = "اكتب 3 حاجات بسيطة مبسوط بوجودهم النهارده."
        override val recActivationTitle = "تنشيط سلوكي بسيط"
        override val recActivationDesc = "خطوة صغيرة زي مشي 10 دقايق أو قعدة في الشمس ترفع طاقتك."
        override val recSleepPrepTitle = "وضع النوم الهادي"
        override val recSleepPrepDesc = "شاشة سودا خافتة بمؤقت يطفّي الصوت بالراحة عشان تنام أعمق."
        override val openTool = "ابدأ"
        override val insightsTitle = "أنماط وملاحظات من سجلاتك"
        override val insightsEmpty = "سجّل مزاجك ونومك كام يوم عشان تبان لك الأنماط المرتبطة براحتك هنا."
        override val moodPrompt = "إزيك دلوقتي؟ حاسس بإيه؟"
        override val anxietyLevel = "مستوى القلق (1 - 10)"
        override val energyLevel = "مستوى الطاقة (1 - 10)"
        override val tagsLabel = "إيه السبب أو الجو العام؟"
        override val tagWork = "شغل"
        override val tagFamily = "عيلة"
        override val tagHealth = "صحة"
        override val tagSleep = "نوم"
        override val noteOptional = "كلمة لنفسك (اختياري)"
        override val notePlaceholder = "فضفض براحتك، كل ده محفوظ على موبايلك بس..."
        override val save = "احفظ"
        override val updateBtn = "تحديث"
        override val savedGently = "اتحفظ بالراحة ✓"
        override val moodTrendTitle = "تغيّر المزاج والقلق"
        override val moodChartLegendMood = "المزاج (1-5)"
        override val moodChartLegendAnxiety = "القلق (1-10)"
        override val emptyChartMood = "سجّل مزاجك عشان الرسم البياني يظهر هنا"
        override val recentEntries = "السجلات الأخيرة"
        override val loadMoreLabel = "اعرض المزيد"
        override val selectDate = "تاريخ التسجيل"
        override val todayLabel = "النهارده"
        override val edit = "تعديل"
        override val delete = "حذف"
        override val cancelEdit = "إلغاء التعديل"
        override val sleepLogTitle = "متابعة النوم"
        override val bedTime = "نمت الساعة كام"
        override val wakeTime = "صحيت الساعة كام"
        override val awakenings = "صحيت كام مرة بالليل"
        override val sleepQuality = "جودة نومك (1 - 5)"
        override val caffeineBefore = "شربت قهوة أو كافيين قبل النوم"
        override val phoneBefore = "استخدمت الموبايل قبل النوم"
        override val sleepChartTitle = "رسم النوم البياني"
        override val weekly = "أسبوعي"
        override val monthly = "شهري"
        override val emptyChartSleep = "سجّل نومك عشان تشوف الرسم الأسبوعي والشهري"
        override val sleepModeHint = "شاشة خافتة جداً — الصوت هيوطى ويقفل لوحده لما الوقت يخلص"
        override val exitSleepMode = "اخرج من وضع النوم"
        override val cancelTimer = "إلغاء المؤقت"
        override val timerMinutes = "دقيقة"
        override val breathTitle = "تنفس وتهدئة"
        override val breath46 = "تنفّس استرخاء"
        override val breathBox = "تنفّس توازن"
        override val breath478 = "تنفّس تفريغ الضغط"
        override val breathIn = "خد نفس بالراحة"
        override val breathHold = "احبس النفس بهدوء"
        override val breathOut = "طلّع النفس بهدوء"
        override val breathReady = "جاهز"
        override val vibrateCue = "هزة خفيفة مع كل خطوة"
        override val chimeCue = "نغمة هادية عند تغيير المرحلة"
        override val breathDurationLabel = "مدة الجلسة"
        override val breathDur2 = "2 د"
        override val breathDur5 = "5 د"
        override val breathDur10 = "10 د"
        override val breathDurContinuous = "مفتوح"
        override val breathCompletedMsg = "عاش! خلّصت الجلسة بالراحة ✓"
        override val distressBefore = "التوتر قبل التمرين (1-10)"
        override val distressAfter = "التوتر بعد التمرين (1-10)"
        override val start = "ابدأ"
        override val stop = "وقّف"
        override val soundMixerTitle = "مازج الأصوات الهادية"
        override val guidedTitle = "جلسات بصوت حقيقي"
        override val guidedComingSoon = "التسجيلات دي هتكون بصوتي أنا. لسه بتتسجل، وأول ما توصل هتلاقيها هنا."
        override val guidedSoonChip = "قريب"
        override val readingTitle = "القراية"
        override val readingFontNormal = "خط عادي"
        override val readingFontLarge = "خط أكبر"
        override val readingFontHuge = "خط كبير أوي"
        override val readingComfortLabel = "وضع القراية المريح"
        override val readingComfortHint = "سطور أبعد ومسافة أريح لما تقرا كتير"
        override val librarySearchTitle = "دوّر في المكتبة"
        override val librarySearchHint = "اكتب كلمة: نوم، غضب، ضغط، قلق"
        override val searchNoResults = "مفيش نتيجة بالكلمة دي. جرب كلمة أقصر أو مختلفة."
        override val searchResultsLabel = "النتايج"
        override val openExercise = "افتح التمرين"
        override val summaryLabel = "باختصار"
        override val pressBackAgain = "اضغط رجوع تاني عشان تقفل التطبيق"
        override val doctorReportButton = "تقرير للدكتور (PDF)"
        override val assessmentNotDiagnosis = "النتيجة دي مقياس للمشاعر في الفترة اللي اتسألت عنها، ومش تشخيص ولا علاج. التطبيق مبيعالجش حاجة، وبيساعدك تشوف الخطوة اللي بعدها."
        override val doctorReportHint = "ملخص من بياناتك تشاركه مع دكتورك."
        override val guidedSubtitle = "صوت بشري بيوجهك خطوة خطوة، مش نغمات. كلهم بنفس الجودة ومفيش طقطقة."
        override val soundDisclaimer = "الترددات دي للاسترخاء بس، ومش مثبت إنها بتعالج أي مرض."
        override val stopAll = "وقّف الكل"
        override val headphoneHint = "الأحسن تلبس سماعات الأذن عشان تسمع موجات Binaural Beats صح."
        override val groupNature = "أصوات طبيعية وضوضاء هادية"
        override val groupFreq = "نغمات نقية بترددات معينة"
        override val groupBinaural = "موجات Binaural Beats"
        override val play = "شغّل"
        override val pause = "وقّف"
        override val savedPresetsTitle = "ميكساتك المحفوظة"
        override val savePresetBtn = "احفظ الميكس الحالي"
        override val presetNameLabel = "اسم الميكس"
        override val noPresetsYet = "شغّل صوت أو أكتر واضغط حفظ عشان ترجعله بضغطة واحدة."
        override val cbtTitle = "تمارين تغيير الأفكار"
        override val cbtSituation = "إيه اللي حصل؟ (الموقف)"
        override val cbtThought = "إيه الفكرة اللي جت في دماغك علطول؟"
        override val cbtFeeling = "حسيت بإيه وقتها؟"
        override val cbtBalanced = "إيه الفكرة الأهدى والأكتر توازناً؟"
        override val cbtDistortionsTitle = "أخطاء التفكير المنتشرة (اختر لو منطبقة)"
        override val cbtDistortionsHint = "اختيار نمط التفكير بيساعدك تفصل نفسك عن الفكرة المزعجة."
        override val cbtGuideQuestionsTitle = "أسئلة تساعدك تهدّي الفكرة:"
        override val cbtGuideEvidence = "• إيه الدليل الواقعي اللي عكس الفكرة دي؟"
        override val cbtGuideFriend = "• لو صاحبك في نفس الموقف، هتقوله إيه بلطف؟"
        override val cbtPastRecords = "اللي سجلته قبل كده"
        override val worryTitle = "فضفضة القلق"
        override val worrySubtitle = "اكتب اللي مقلقك، وبعدها هنسألك سؤالين بسيطين يساعدوك تشوفه أوضح."
        override val worryPlaceholder = "إيه اللي شاغل بالك ومقلقك دلوقتي؟"
        override val worryControllable = "أقدر أتحكم فيه"
        override val worryUncontrollable = "مش في إيدي"
        override val worryTimerStart = "ابدأ 10 دقايق"
        override val worryTimerPause = "وقّف مؤقت"
        override val worryTimerDone = "الوقت خلص — سيب القلق دلوقتي وارتاح"
        override val worryStepOne = "١. اكتب اللي مقلقك بكلامك العادي"
        override val worryQuestionOne = "٢. تقدر تعمل حاجة في الموضوع ده؟"
        override val worryYes = "أيوه، أقدر أعمل حاجة"
        override val worryNo = "لأ، مش في إيدي"
        override val worryQuestionTwo = "٣. حصل إيه قبل كده في موقف زي ده؟ (اختياري)"
        override val worryQuestionTwoHint = "مثلًا: عدّى، أو عملت حاجة معينة..."
        override val sosGroundingHint = "اكتب حاجة أو حاجتين، مش لازم بالتفصيل"
        override val sosGroundingDone = "تمام. خد نفس عميق، إنت رجعت للحاضر."
        override val activationTitle = "خطوات صغيرة كل يوم"
        override val activationSubtitle = "حاجات صغيرة بتكسر الكسل من غير أي ضغط."
        override val addCustomTask = "زوّد مهمة صغيرة من عندك"
        override val add = "إضافة"
        override val defaultTaskPairs = listOf(
            "walk_10" to "تمشية 10 دقايق بالراحة",
            "call_friend" to "تكلم صاحبك أو حد بتحبه",
            "tidy_corner" to "تروّق ركن صغير في أوضتك",
            "sunlight_10" to "تقعد في الشمس 10 دقايق",
            "water_stretch" to "تشرب كوباية مية وتفرد جسمك"
        )
        override val defaultTasks = listOf(
            "تمشية 10 دقايق بالراحة",
            "تكلم صاحبك أو حد بتحبه",
            "تروّق ركن صغير في أوضتك",
            "تقعد في الشمس 10 دقايق",
            "تشرب كوباية مية وتفرد جسمك"
        )
        override val gratitudeTitle = "يوميات الامتنان"
        override val gratitudeSubtitle = "اكتب 3 حاجات حلوة أو بسيطة مبسوط بيهم النهارده:"
        override val gratitudePlaceholder = "حاجة ممتن ليها..."
        override val gratitudeHistory = "أيام الامتنان اللي فاتت"
        override val pmrTitle = "إرخاء الجسم بالتدريج"
        override val pmrSubtitle = "هشدّ عضلة خفيف 5 ثواني وأسيبها 10 ثواني، من الكتفين للقدمين."
        override val pmrStart = "ابدأ الجلسة"
        override val pmrStop = "إنهاء"
        override val pmrTenseLabel = "شد خفيف بالراحة"
        override val pmrReleaseLabel = "سيب الشد واتنفس بعمق"
        override val pmrDone = "انتهى تمرين استرخاء الجسم ✓"
        override val sosSafeHeadline = "اطمن، إنت في أمان دلوقتي"
        override val sosSafeSub = "نوبة القلق أو الضيق مؤقتة وهتعدي زي ما غيرها عدى. ركز على اللي حواليك دلوقتي."
        override val sosGroundingTitle = "خلّي دماغك ترجع للحاضر"
        override val sosGroundingSteps = listOf(
            "5 حاجات شايفها بعينك حواليك دلوقتي",
            "4 حاجات تقدر تلمسها بإيدك",
            "3 أصوات سامعها حواليك",
            "ريحتين تقدر تشمهم",
            "حاجة واحدة تحس بطعمها أو إحساسها"
        )
        override val sosFastBreath = "تنفس سريع 4-6"
        override val emergencyTitle = "أرقام الطوارئ والمساعدة"
        override val emergencySupportMsg = "إنك تطلب مساعدة دي شجاعة مش ضعف أبداً. مش لازم تشيل كل ده لوحدك — كلم حد قريب منك أو مختص."
        override val selectCountry = "اختار البلد"
        override val callNow = "اتصل دلوقتي"
        override val gentleCareTitle = "إحنا جنبك وبنهتم بيك"
        override val lowMoodAlertText = "لاحظنا إن مزاجك كان نازل أوي كام يوم ورا بعض. مفيش أي مشكلة إنك تطلب مساندة — الكلام مع حد بتثق فيه أو دكتور ممكن يفرق معاك كتير."
        override val viewHelplines = "شوف أرقام المساعدة"
        override val close = "اقفل"
        override val reportTitle = "التقرير الأسبوعي"
        override val reportMonthlyTitle = "التقرير الشهري"
        override val reportSubtitle = "ملخص آخر 7 أيام عشان تشاركه مع دكتورك"
        override val avgMood = "متوسط المزاج"
        override val avgAnxiety = "متوسط القلق"
        override val avgSleep = "متوسط النوم"
        override val avgQuality = "جودة النوم"
        override val topTags = "أكتر الحاجات المتكررة"
        override val reportPrivacyToggle = "إخفاء الملاحظات الحساسة والتفاصيل الشخصية عند التصدير"
        override val reportAssessmentsTitle = "ملخص المقاييس الاسترشادية الأخيرة"
        override val exportPdf = "تصدير ومشاركة PDF"
        override val exportImage = "تصدير ومشاركة صورة PNG"
        override val reportNotice = "الملخص ده للمتابعة الشخصية مع الدكتور ومش تشخيص طبي."
        override val assessmentsTitle = "اختبارات سريعة"
        override val assessmentsSubtitle = "أسئلة بسيطة بتوريك وضعك الحالي. مش تشخيص ومش بديل عن دكتور."
        override val assessmentDisclaimer = "تنبيه مهم: الاستبيانات دي أدوات فرز استرشادية لمتابعة نفسك ومش تشخيص طبي أبداً، ولا بتوصف أي دوا. لو النتيجة مرتفعة يفضل تستشير مختص مؤهل."
        override val assessmentDisclaimerTitle = "قبل ما تبدأ"
        override val assessmentNoticeAck = "فهمت، يلا نبدأ"
        override val assessmentNoticeReopen = "التنبيه"
        override val assessmentStart = "ابدأ"
        override val assessmentNext = "السؤال اللي بعده"
        override val assessmentFinish = "عرض النتيجة"
        override val assessmentSkip = "تخطي السؤال"
        override val assessmentResultTitle = "نتيجتك الاسترشادية"
        override val assessmentHistoryTitle = "نتائجك السابقة"
        override val assessmentTrendsTitle = "تطوّر النتائج بمرور الوقت"
        override val assessmentFilterAll = "الكل"
        override val assessmentRetake = "إعادة"
        override val assessmentCitationLabel = "المرجع والمصدر:"
        override val assessmentUnofficialTitle = "ملاحظة حول الفئات:"
        override val assessmentProvisionalBadge = "ملاحظة: صيغة التعليمة الافتتاحية غير موثّقة من الورقة الأصلية (معلّمة كصيغة تمهيدية)."
        override val assessmentTranslationOursBadge = "ملاحظة: الترجمة العربية لهذا المقياس مُعدّة داخل التطبيق وليست نصاً منشوراً رسمياً."
        override val phq9ImmediateSupport = "ملاحظة دافئة: إجابتك في السؤال التاسع تستحق دعم لطيف وفوري. إنت مش لوحدك — تقدر تشوف أرقام الدعم المتاحة في بلدك من هنا."
        override val settingsTitle = "الإعدادات"
        override val languageLabel = "اللغة"
        override val themeLabel = "شكل الألوان"
        override val themeMidnight = "أزرق ليلي غامق (افتراضي)"
        override val themeTwilight = "بنفسجي هادي"
        override val themeLight = "نهاري ناعم"
        override val themeAmoled = "أسود كامل (أوفر)"
        override val themeWarm = "ليلي دافي للقراية"
        override val remindersTitle = "تذكيرات لطيفة"
        override val remindersSub = "من غير إزعاج. تذكير الدوا بيفكرك بس بميعاد الدوا اللي كاتبهولك الدكتور من غير أي توصية مننا."
        override val remBedtime = "ميعاد النوم"
        override val remMood = "تسجيل المزاج"
        override val remMeds = "ميعاد الدوا (حسب كلام الدكتور)"
        override val remBreathing = "استراحة تنفس هادية"
        override val remActivation = "خطوة صغيرة كل يوم"
        override val remGratitude = "حاجة حلوة من يومك"
        override val remActivationTitle = "خطوة صغيرة النهارده"
        override val remActivationBody = "خطوة واحدة بس بتفرق. افتح التطبيق واختار حاجة صغيرة."
        override val remGratitudeTitle = "حاجة حلوة من يومك"
        override val remGratitudeBody = "اكتب حاجة واحدة حلوة حصلت النهارده."
        override val reminderAddTime = "زوّد وقت"
        override val saveReminders = "احفظ التذكيرات"
        override val privacyTitle = "الخصوصية والأمان"
        override val privacySub = "بياناتك بتتخزن على تليفونك إنت بس، وقاعدة البيانات متشفرة. مفيش حساب ومفيش تتبع، ومفيش حاجة بتطلع من الجهاز."
        override val setPinLabel = "رمز القفل (4 لـ 6 أرقام)"
        override val setPinBtn = "احفظ الرمز"
        override val clearPinBtn = "الغي القفل"
        override val biometricEnable = "افتح ببصمة الصباع"
        override val blockScreenshotsLabel = "منع تصوير الشاشة (FLAG_SECURE)"
        override val privacyNotifLabel = "إخفاء التفاصيل الحساسة من إشعارات شاشة القفل"
        override val exportBackup = "تصدير نسخة احتياطية مشفّرة"
        override val importBackup = "استرجاع نسخة احتياطية"
        override val backupPasswordTitle = "حماية النسخة الاحتياطية"
        override val backupPasswordHint = "كلمة سر اختيارية لتشفير الملف بـ AES-256"
        override val backupEncryptBtn = "تصدير مشفّر"
        override val backupPlainBtn = "تصدير JSON عادي"
        override val backupEnterPassword = "ادخل كلمة سر النسخة الاحتياطية"
        override val backupImportTitle = "طريقة الاسترجاع"
        override val backupMergeBtn = "دمج مع بياناتي الحالية"
        override val backupReplaceBtn = "استبدال البيانات بالكامل"
        override val backupInvalidMsg = "ملف النسخة الاحتياطية مش سليم أو كلمة السر غلط"
        override val wipeAllData = "امسح كل البيانات نهائياً"
        override val wipeConfirmTitle = "متأكد إنك عايز تمسح كله؟"
        override val wipeConfirmBody = "كل سجلات المزاج والنوم والاختبارات واليوميات هتتمسح من الموبايل نهائياً."
        override val confirmDelete = "أيوة، امسح الكل"
        override val cancel = "إلغاء"
        override val privacyPolicyTitle = "سياسة الخصوصية"
        override val privacyPolicyBody = "سكينة بتشتغل على تليفونك بس: مفيش حساب، ومفيش سيرفرات، ومفيش تتبع ولا إعلانات، وقاعدة البيانات متشفرة على الجهاز. خلي بالك من حاجة واحدة: النسخة الاحتياطية بتتشفر لما تحط باسورد، ولو صدّرتها من غير باسورد بتطلع ملف JSON عادي، فالملف ده لازم يتحفظ في مكان أمين."
        override val aboutAppTitle = "عن التطبيق"
        override val backLabel = "رجوع"
        override val audioTest = "تجربة الصوت"
        override val audioBackgroundHint = "الصوت بيكمل لو الشاشة قفلت أو التطبيق في الخلفية."
        override val audioErrorTitle = "مشكلة في الصوت"
        override val tapPointHint = "اضغط على أي نقطة في الرسم لعرض تفاصيلها"
        override val minutesUnit = "دقيقة"
        override val micSleepTitle = "تتبع النوم بالصوت"
        override val micSleepSubtitle = "سيب الموبايل جنبك على السرير واضغط ابدأ قبل ما تنام. سكينة بتقيس الصوت اللي في الأوضة وتستنتج منه إنت نمت إمتى وصحيت إمتى، وبعدين تكتب الليلة في متابعة النوم لوحدها."
        override val micSleepPrivacyNote = "مفيش أي تسجيل للكلام: الأرقام بس (مستوى الصوت في كل دقيقة) هي اللي بتتخزن على تليفونك ومش بتطلع منه."
        override val micSleepStartBtn = "ابدأ تتبع نومي"
        override val micSleepStopBtn = "وقف التتبع واحفظ الليلة"
        override val micSleepRunningLabel = "التتبع شغال"
        override val micSleepLastNight = "آخر ليلة اتقاست"
        override val micSleepAwakeningsLabel = "مرات الصحوة"
        override val micSleepBatteryNote = "يفضّل توصّل الشاحن، التتبع بياخد من البطارية طول الليل."
        override val micSleepStartedNotice = "تمام، التتبع بدأ. هتلاقي إشعار ثابت تقدر توقفه منه في أي وقت."
        override val micSleepStoppedNotice = "وقفنا التتبع وحفظنا الليلة في متابعة النوم."
        override val micSleepPermissionTitle = "سكينة محتاجة إذن المايك"
        override val micSleepPermissionBody = "عشان نعرف إنت نمت إمتى وصحيت إمتى، سكينة بتقيس مستوى الصوت في الأوضة. مفيش أي تسجيل للكلام ولا للأصوات، الأرقام بس هي اللي بتتخزن على تليفونك ومش بتطلع منه."
        override val micSleepPermissionAllow = "تمام، اسمح بالمايك"
        override val micSleepPermissionDenied = "من غير إذن المايك مش هنقدر نقيس الصوت. تقدر تسمح بيه من إعدادات التليفون."
        override val healthConnectTitle = "نوم الساعة الصحية"
        override val healthConnectSubtitle = "لو ساعتك بتسجل نومك، سكينة تقدر تقرا اللي اتسجل في Health Connect وتضيفه في متابعة النوم."
        override val healthConnectAllowBtn = "اسمح لسكينة تقرا نومك"
        override val healthConnectImportBtn = "استورد نوم الساعة"
        override val healthConnectGrantedNotice = "تمام، الإذن اتاخد. اضغط استورد نوم الساعة."
        override val healthConnectPermissionDenied = "من غير إذن القراءة مش هنقدر نجيب نوم الساعة."
        override val healthConnectImportedTemplate = "ضفنا %d ليلة في متابعة النوم."
        override val healthConnectNothingNew = "مفيش ليالي جديدة في Health Connect. لو الساعة لسه مسجلتش، افتح تطبيق الساعة وسجّل النوم الأول."
        override val healthConnectImportFailed = "حصلت مشكلة وإحنا بنقرا من Health Connect. جرب تاني."
        override val healthConnectNotInstalled = "تطبيق Health Connect مش متثبت على تليفونك. نزّله من Google Play وارجع تاني."
        override val healthConnectNeedsUpdate = "تطبيق Health Connect محتاج تحديث من Google Play."
        override val healthConnectUnsupported = "الميزة دي محتاجة أندرويد 9 أو أحدث."
        override val healthConnectWatchNote = "لازم تطبيق الساعة يكون مسموح له يكتب نومه في Health Connect. سامسونج هيلث بيعمل كده من إعداداته."
        override val safetyPlanTitle = "خطة الأمان"
        override val safetyPlanSubtitle = "املاها وإنت هادي، عشان تلاقيها جاهزة في اللحظة اللي محتاجها فيها."
        override val safetyPlanSignsTitle = "إزاي أعرف إني تعبان؟"
        override val safetyPlanSignsHint = "زي إيه؟ مابنامش، بسكت عن الناس، أفكاري تلف في نفس المكان…"
        override val safetyPlanHelpsTitle = "إيه اللي بيساعدني؟"
        override val safetyPlanHelpsHint = "مشي، دش سخن، أكلم حد، أخرج من الأوضة…"
        override val safetyPlanContactsTitle = "أكلم مين؟"
        override val safetyPlanContactsHint = "اسم ورقم تليفون، واحد أو اتنين قريبين منك"
        override val safetyPlanProTitle = "أروح لمين من المتخصصين؟"
        override val safetyPlanProHint = "دكتور أو مركز، ورقمه، أو رقم الطوارئ"
        override val safetyPlanSave = "احفظ الخطة"
        override val safetyPlanSaved = "الخطة اتحفظت على تليفونك."
        override val safetyPlanPrivacy = "الخطة بتتخزن على تليفونك بس، مفيش حد بيشوفها غيرك."
        override val safetyPlanOpen = "افتح خطة الأمان"
        override val safetyPlanCall = "اتصل"
        override val medsLogTitle = "سجل الدوا"
        override val medsLogSubtitle = "علّم على كل جرعة، وشوف التزامك آخر أسبوع من غير أي لوم."
        override val medsTodayTitle = "النهاردة"
        override val medsTakenBtn = "خدته"
        override val medsSkippedBtn = "مخدتوش"
        override val medsTakenLabel = "اتاخد"
        override val medsSkippedLabel = "ماتاخدش"
        override val medsNotLogged = "لسه مسجلناش"
        override val medsAdherenceTitle = "آخر ٧ أيام"
        override val daySat = "السبت"
        override val daySun = "الحد"
        override val dayMon = "الاتنين"
        override val dayTue = "التلات"
        override val dayWed = "الأربع"
        override val dayThu = "الخميس"
        override val dayFri = "الجمعة"
        override val worryOneBoxBtn = "رميتها هنا"
        override val worryFollowUpAsk = "تحب تسأل نفسك سؤال صغير؟"
        override val worryFollowUpSkip = "خلاص، كفاية كده"
        override val stateLoading = "لحظة… بنجهز حاجتك."
        override val stateErrorTitle = "حصلت مشكلة"
        override val stateErrorBody = "جرّب تاني، ولو المشكلة فضلت اقفل التطبيق وافتحه."
        override val stateRetry = "جرّب تاني"
        override val safetyPlanEmptyHint = "لسه فاضية. املاها وإنت هادي، وهتلاقيها جاهزة لما تحتاجها."
        override val medsWeekEmpty = "لسه مفيش جرعات مسجلة. أول ما تسجل جرعة، الأسبوع هيبان هنا."
        override val moodPromptBefore = "قبل ما تبدأ… إزاي حاسس دلوقتي؟"
        override val moodPromptAfter = "خلصت؟ إزاي حاسس دلوقتي؟"
        override val moodPromptBetterTemplate = "أحسن من قبله بـ %d"
        override val moodPromptSame = "زي ما كنت"
        override val moodPromptHeavier = "حسّيت إنه تقل شوية"
        override val impactTitle = "أي تمرين بينفع معاك"
        override val impactSubtitle = "الأرقام دي من قراياتك إنت، مش كلام عام. كل مرة تدّي قراية قبل التمرين وبعده، الصورة تبقى أوضح."
        override val impactEmpty = "لسه مفيش قرايات. جرّب أي تمرين واقرا مزاجك قبله وبعده."
        override val impactSessionsTemplate = "%d مرة"
        override val articlesTitle = "مقالات قصيرة"
        override val articlesIntro = "دقيقتين تقرا فيهم إيه اللي بيحصل في جسمك ودماغك، بكلام بسيط من غير تعقيد."
        override val articleMinutesTemplate = "%d دقايق قراية"
        override val articleNotTreatment = "الكلام ده للفهم بس، ومش تشخيص ولا علاج."
        override val articleSeeProfessional = "لو الحالة مأثرة على يومك، اكلم دكتور أو مختص نفسي."
        override val storiesTitle = "قصص قبل النوم"
        override val storiesIntro = "قصص قصيرة هادية، مفيش فيها حاجة تحصل، وآخرها كله يهدى."
        override val storyMinutesTemplate = "%d دقايق"
        override val storyAudioPending = "التسجيل الصوتي لسه مجاش. اقراها دلوقتي، وأول ما يوصل التسجيل هيبقى هنا."
        override val storyGoodNight = "تصبح على خير."
        override val guideTopicsLabel = "المواضيع"
        override val guideExercisesLabel = "تمارين القسم"
        override val angerSectionTitle = "إدارة الغضب"
        override val stressSectionTitle = "إدارة الضغط"
        override val timeoutPlanTitle = "خطة الوقت المستقطع"
        override val timeoutPlanIntro = "اكتبها وإنت هادي، عشان تلاقيها جاهزة لما تحتاجها."
        override val timeoutSignsTitle = "علاماتك البدري"
        override val timeoutSignsHint = "مثال: الفك بيتقفل، صوتي بيعلى، إحساس سخونة في الوش"
        override val timeoutLineTitle = "الجملة اللي هتقولها"
        override val timeoutLineHint = "مثال: أنا محتاج خمس دقايق أرجع بعدها وأكمل"
        override val timeoutPlaceTitle = "هتروح فين"
        override val timeoutPlaceHint = "مثال: البلكونة، أو مشي حول البيت"
        override val timeoutMinutesTitle = "المدة بالدقايق"
        override val timeoutCalmTitle = "هتعمل إيه عشان تهدى"
        override val timeoutCalmHint = "مثال: نفس بطيء ٦ مرات، وبعدها مشي"
        override val timeoutReturnTitle = "أول حاجة هتقولها لما ترجع"
        override val timeoutReturnHint = "مثال: شكرًا إنك استنيت. عايز أفهم إيه اللي حصل من وجهة نظرك"
        override val timeoutPlanSave = "احفظ خطة الوقت المستقطع"
        override val timeoutPlanSaved = "الخطة اتحفظت ✓"
        override val angerLogTitle = "سجل الغضب"
        override val angerLogIntro = "موقف واحد في كل مرة. بعد أسبوعين هتشوف النمط: نفس الوقت، نفس الشخص، نفس نوع الكلام."
        override val angerLogSituation = "الموقف"
        override val angerLogIntensity = "شدة الغضب من ١٠"
        override val angerLogThoughts = "الأفكار اللي عدّت في دماغك"
        override val angerLogBody = "إحساس جسمك"
        override val angerLogAction = "عملت إيه"
        override val angerLogBetter = "اللي كان ينفع تعمله"
        override val angerLogAdd = "أضف للملف"
        override val angerLogClear = "امسح السجل"
        override val angerLogEmpty = "لسه مفيش مواقف متسجلة. أول موقف تكتبه هو أول خطوة."
        override val angerLogEntriesLabel = "المواقف المسجلة"
        override val dbUnsafeTitle = "مش قادرين نأمّن بياناتك"
        override val dbUnsafeBody = "قاعدة بياناتك القديمة لسه موجودة على تليفونك زي ما هي، بس تحويلها لقاعدة مشفرة مكمّلش. سكينة مش هتشتغل على نسخة غير مشفرة ومش هتكتب أي بيانات جديدة، عشان مفيش حاجة تتلخبط. اقفل التطبيق وافتحه تاني، ولو المشكلة فضلت متعملش أي حاجة قبل ما تاخد نسخة من بياناتك."
        override val dbUnsafeRetry = "جرب تاني"
    }

    private object EnSakinaStrings : SakinaStrings {
        override val appName = "Sakina"
        override val appTagline = "Your calm space for mental wellness & sleep"
        override val disclaimerBadge = "Important Notice"
        override val medicalDisclaimer = "Sakina is a self-support and relaxation tool only. It is NOT a medical treatment or a substitute for a doctor or therapist. It does not diagnose conditions or recommend any medication or dosage."
        override val continueBtn = "I Understand, Continue"
        override val goalTitle = "What would you like to work on?"
        override val goalSubtitle = "Pick one or more. Home adapts to what you choose, and you can change it anytime."
        override val goalSleep = "Better & Deeper Sleep"
        override val goalAnxiety = "Calm Anxiety & Stress"
        override val goalMood = "Track Mood & Emotions"
        override val goalRoutine = "Build a Gentle Daily Routine"
        override val goalStartBtn = "Enter Your Space"
        override val navHome = "Home"
        override val navMood = "Mood"
        override val navSleep = "Sleep"
        override val navSounds = "Sounds"
        override val navTools = "Tools"
        override val navAssessments = "Check-ins"
        override val navSettings = "Settings"
        override val sosBadge = "SOS Calm"
        override val sosTitle = "Instant Calm (SOS)"
        override val enterPin = "Enter PIN"
        override val unlock = "Unlock"
        override val useBiometric = "Unlock with Biometrics"
        override val wrongPin = "Incorrect PIN"
        override val lockoutWaitTemplate = "Too many attempts. Please wait %d seconds..."
        override val tempLocked = "Temporarily Locked"
        override val homeWelcomeTitle = "Welcome to your calm space"
        override val homeWelcomeSubtitle = "Take a slow breath. Small daily steps toward caring for yourself matter."
        override val logMoodAction = "Log Mood"
        override val sleepMode = "Sleep Mode"
        override val quickSummary = "Quick Summary"
        override val noMoodYet = "No mood logged today yet"
        override val noSleepYet = "No sleep logged yet"
        override val streakLabel = "Streak"
        override val daysUnit = "days"
        override val responseReadsLabel = "Read"
        override val responseExercisesLabel = "Try"
        override val pmrNowLabel = "now"
        override val storyListenLabel = "Listen to the story"
        override val streakStartHint = "Today is day one. Log your mood and the streak starts."
        override val hoursUnit = "h"
        override val recommendedForYou = "Recommended for you"
        override val recLowMoodTitle = "Gentle support for how you feel"
        override val recLowMoodSubtitle = "Based on your latest check-in, these calming tools may help:"
        override val recNeutralTitle = "Steady steps to lift your day"
        override val recNeutralSubtitle = "Your mood is balanced — try one of these gentle habits:"
        override val recPositiveTitle = "Nurture your calm"
        override val recPositiveSubtitle = "Keep your peaceful momentum with gratitude or restful sleep prep:"
        override val recBreath478Title = "4-7-8 Breathing"
        override val recBreath478Desc = "Calms your nervous system and eases high anxiety."
        override val recBreath46Title = "4-6 Gentle Breathing"
        override val recBreath46Desc = "A longer exhale helps soothe low mood and tension."
        override val recCbtTitle = "CBT Thought Record"
        override val recCbtDesc = "Reframe heavy thoughts into a balanced perspective."
        override val recSoundCalmTitle = "Calm Soundscape (432 Hz + Rain)"
        override val recSoundCalmDesc = "Synthesized soothing tones to quiet a busy mind."
        override val recGratitudeTitle = "Gratitude Journal"
        override val recGratitudeDesc = "Write 3 small things you appreciate today."
        override val recActivationTitle = "Behavioral Activation"
        override val recActivationDesc = "Pick one tiny achievable step like a 10-min walk or sunlight."
        override val recSleepPrepTitle = "Dim Sleep Mode"
        override val recSleepPrepDesc = "Near-black screen with gentle audio fade-out timer."
        override val openTool = "Open"
        override val insightsTitle = "Insights & Patterns"
        override val insightsEmpty = "Log mood and sleep across a few days to discover offline personal patterns here."
        override val moodPrompt = "How are you feeling right now?"
        override val anxietyLevel = "Anxiety Level (1 - 10)"
        override val energyLevel = "Energy Level (1 - 10)"
        override val tagsLabel = "Tags"
        override val tagWork = "Work"
        override val tagFamily = "Family"
        override val tagHealth = "Health"
        override val tagSleep = "Sleep"
        override val noteOptional = "Optional note"
        override val notePlaceholder = "Write freely in your private local space..."
        override val save = "Save"
        override val updateBtn = "Update"
        override val savedGently = "Saved gently ✓"
        override val moodTrendTitle = "Mood & Anxiety Trend"
        override val moodChartLegendMood = "Mood (1-5)"
        override val moodChartLegendAnxiety = "Anxiety (1-10)"
        override val emptyChartMood = "Log your mood to see your trend chart"
        override val recentEntries = "Recent Entries"
        override val loadMoreLabel = "Load more"
        override val selectDate = "Entry Date"
        override val todayLabel = "Today"
        override val edit = "Edit"
        override val delete = "Delete"
        override val cancelEdit = "Cancel edit"
        override val sleepLogTitle = "Sleep Tracker"
        override val bedTime = "Bedtime"
        override val wakeTime = "Wake time"
        override val awakenings = "Night awakenings"
        override val sleepQuality = "Sleep quality (1 - 5)"
        override val caffeineBefore = "Caffeine before bed"
        override val phoneBefore = "Used phone before bed"
        override val sleepChartTitle = "Sleep Chart"
        override val weekly = "Weekly"
        override val monthly = "Monthly"
        override val emptyChartSleep = "Log sleep entries to see weekly and monthly charts"
        override val sleepModeHint = "Dim screen — audio fades out smoothly when timer ends"
        override val exitSleepMode = "Exit Sleep Mode"
        override val cancelTimer = "Cancel timer"
        override val timerMinutes = "min"
        override val breathTitle = "Breathing & Calm"
        override val breath46 = "Calming breath"
        override val breathBox = "Balanced breath"
        override val breath478 = "Release tension"
        override val breathIn = "Inhale slowly"
        override val breathHold = "Hold gently"
        override val breathOut = "Exhale slowly"
        override val breathReady = "Ready"
        override val vibrateCue = "Gentle vibration on phase change"
        override val chimeCue = "Soft transition chime"
        override val breathDurationLabel = "Session length"
        override val breathDur2 = "2m"
        override val breathDur5 = "5m"
        override val breathDur10 = "10m"
        override val breathDurContinuous = "Open"
        override val breathCompletedMsg = "Well done! Session finished calmly ✓"
        override val distressBefore = "Distress before (1-10)"
        override val distressAfter = "Distress after (1-10)"
        override val start = "Start"
        override val stop = "Stop"
        override val soundMixerTitle = "Calm Sound Mixer"
        override val guidedTitle = "Guided voice sessions"
        override val guidedComingSoon = "These will be in my own voice. They are still being recorded and will appear here when they arrive."
        override val guidedSoonChip = "Soon"
        override val readingTitle = "Reading"
        override val readingFontNormal = "Normal text"
        override val readingFontLarge = "Larger text"
        override val readingFontHuge = "Much larger text"
        override val readingComfortLabel = "Comfortable reading mode"
        override val readingComfortHint = "Wider lines and more space for long reads"
        override val librarySearchTitle = "Search the library"
        override val librarySearchHint = "Try a word: sleep, anger, stress, anxiety"
        override val searchNoResults = "Nothing matched that word. Try a shorter or different word."
        override val searchResultsLabel = "Results"
        override val openExercise = "Open the exercise"
        override val summaryLabel = "In short"
        override val pressBackAgain = "Press back again to close the app"
        override val doctorReportButton = "Doctor report (PDF)"
        override val assessmentNotDiagnosis = "This score measures how you have felt over the period it asks about. It is not a diagnosis and not treatment. The app treats nothing; it helps you see the next step."
        override val doctorReportHint = "A summary of your own data to share with your doctor."
        override val guidedSubtitle = "A real voice walking you through it, not tones. Same quality across all of them."
        override val soundDisclaimer = "These frequencies are for relaxation and are not proven to treat any disease."
        override val stopAll = "Stop All"
        override val headphoneHint = "Use headphones for Binaural Beats."
        override val groupNature = "Synthesized Noise & Nature"
        override val groupFreq = "Pure Tone Frequencies"
        override val groupBinaural = "Binaural Beats"
        override val play = "Play"
        override val pause = "Stop"
        override val savedPresetsTitle = "Saved Mix Presets"
        override val savePresetBtn = "Save current mix"
        override val presetNameLabel = "Preset name"
        override val noPresetsYet = "Play one or more sounds and save your favorite mix for 1-tap replay."
        override val cbtTitle = "Changing your thoughts"
        override val cbtSituation = "Situation"
        override val cbtThought = "Automatic Thought"
        override val cbtFeeling = "Feeling"
        override val cbtBalanced = "More Balanced Alternative Thought"
        override val cbtDistortionsTitle = "Cognitive Distortions (tap any that apply)"
        override val cbtDistortionsHint = "Spotting thinking patterns creates gentle distance from heavy thoughts."
        override val cbtGuideQuestionsTitle = "Guiding prompts for a balanced thought:"
        override val cbtGuideEvidence = "• What real evidence contradicts this thought?"
        override val cbtGuideFriend = "• What kind thing would you tell a close friend in this spot?"
        override val cbtPastRecords = "Recent Records"
        override val worryTitle = "Worry dump"
        override val worrySubtitle = "Write what is on your mind, then two simple questions to see it more clearly."
        override val worryPlaceholder = "What is worrying you right now?"
        override val worryControllable = "I can control this"
        override val worryUncontrollable = "Outside my control"
        override val worryTimerStart = "Start 10 min"
        override val worryTimerPause = "Pause"
        override val worryTimerDone = "Worry time finished — let it rest now"
        override val worryStepOne = "1. Write what is worrying you in your own words"
        override val worryQuestionOne = "2. Can you do something about it?"
        override val worryYes = "Yes, I can act"
        override val worryNo = "No, it is not up to me"
        override val worryQuestionTwo = "3. What happened last time in a similar situation? (optional)"
        override val worryQuestionTwoHint = "e.g. it passed, or I did something specific..."
        override val sosGroundingHint = "Write one or two things, detail is not needed"
        override val sosGroundingDone = "Good. Take one deep breath, you are back in the present."
        override val activationTitle = "Small steps every day"
        override val activationSubtitle = "Tiny actions that break the stall without pressure."
        override val addCustomTask = "Add your own small task"
        override val add = "Add"
        override val defaultTaskPairs = listOf(
            "walk_10" to "10-minute gentle walk",
            "call_friend" to "Call a friend or loved one",
            "tidy_corner" to "Tidy one small corner of your room",
            "sunlight_10" to "Sit in sunlight for 10 minutes",
            "water_stretch" to "Drink a glass of water & stretch"
        )
        override val defaultTasks = listOf(
            "10-minute gentle walk",
            "Call a friend or loved one",
            "Tidy one small corner of your room",
            "Sit in sunlight for 10 minutes",
            "Drink a glass of water & stretch"
        )
        override val gratitudeTitle = "Gratitude Journal"
        override val gratitudeSubtitle = "Write 3 small things you feel grateful for today:"
        override val gratitudePlaceholder = "Something I appreciate..."
        override val gratitudeHistory = "Past Gratitude Entries"
        override val pmrTitle = "Progressive body relaxation"
        override val pmrSubtitle = "Tense one muscle gently for 5s, let go for 10s, from shoulders to feet."
        override val pmrStart = "Start Session"
        override val pmrStop = "Finish"
        override val pmrTenseLabel = "Gently tense"
        override val pmrReleaseLabel = "Release & breathe out"
        override val pmrDone = "Body relaxation session complete ✓"
        override val sosSafeHeadline = "You are safe right now"
        override val sosSafeSub = "Panic and intense anxiety are temporary and will pass. Anchor to your senses."
        override val sosGroundingTitle = "Bring your mind back to now"
        override val sosGroundingSteps = listOf(
            "5 things you can see around you",
            "4 things you can physically touch",
            "3 sounds you can hear",
            "2 scents you can smell",
            "1 thing you can taste or feel"
        )
        override val sosFastBreath = "Fast 4-6 Breathing"
        override val emergencyTitle = "Emergency & Helplines"
        override val emergencySupportMsg = "Reaching out takes courage. You do not have to carry everything alone."
        override val selectCountry = "Select Country"
        override val callNow = "Call"
        override val gentleCareTitle = "We care about you"
        override val lowMoodAlertText = "We noticed your mood has been very low for several consecutive days. Talking with someone close to you or a qualified specialist can help."
        override val viewHelplines = "View Helplines"
        override val close = "Close"
        override val reportTitle = "Weekly Report"
        override val reportMonthlyTitle = "Monthly Report"
        override val reportSubtitle = "Last 7 days summary to share with your doctor"
        override val avgMood = "Avg Mood"
        override val avgAnxiety = "Avg Anxiety"
        override val avgSleep = "Avg Sleep"
        override val avgQuality = "Sleep Quality"
        override val topTags = "Top Tags"
        override val reportPrivacyToggle = "Hide sensitive personal notes & triggers on export"
        override val reportAssessmentsTitle = "Recent Self-Check Scores"
        override val exportPdf = "Export & Share PDF"
        override val exportImage = "Export & Share PNG"
        override val reportNotice = "Personal self-tracking summary for clinical discussion — not a diagnosis."
        override val assessmentsTitle = "Quick check-ins"
        override val assessmentsSubtitle = "Simple questions that show where you are. Not a diagnosis."
        override val assessmentDisclaimer = "Important: These questionnaires are screening tools only—NOT medical diagnoses and do not recommend medication. Seek qualified evaluation for elevated scores."
        override val assessmentDisclaimerTitle = "Before you start"
        override val assessmentNoticeAck = "Got it, let's start"
        override val assessmentNoticeReopen = "Notice"
        override val assessmentStart = "Start"
        override val assessmentNext = "Next"
        override val assessmentFinish = "See Result"
        override val assessmentSkip = "Skip item"
        override val assessmentResultTitle = "Your Self-Check Summary"
        override val assessmentHistoryTitle = "Past Results"
        override val assessmentTrendsTitle = "Score Trends Over Time"
        override val assessmentFilterAll = "All"
        override val assessmentRetake = "Retake"
        override val assessmentCitationLabel = "Source & Citation:"
        override val assessmentUnofficialTitle = "Bands Note:"
        override val assessmentProvisionalBadge = "Note: Introductory instruction wording is provisional (not verified from original paper)."
        override val assessmentTranslationOursBadge = "Note: Arabic wording for this scale was prepared in-app rather than an openly published Arabic validation."
        override val phq9ImmediateSupport = "Gentle care note: Your response on item 9 deserves immediate, kind support. You are not alone — local support helplines are right here."
        override val settingsTitle = "Settings"
        override val languageLabel = "Language"
        override val themeLabel = "Appearance"
        override val themeMidnight = "Midnight Blue Dark (Default)"
        override val themeTwilight = "Soft Purple Twilight"
        override val themeLight = "Calm Soft Light"
        override val themeAmoled = "True Black (AMOLED)"
        override val themeWarm = "Warm Night Reading"
        override val remindersTitle = "Gentle Reminders"
        override val remindersSub = "No annoying alerts. Medication reminder only reminds you of what your doctor prescribed."
        override val remBedtime = "Bedtime"
        override val remMood = "Mood Check-in"
        override val remMeds = "Doctor-Prescribed Medication"
        override val remBreathing = "Calm Breathing Break"
        override val remActivation = "One small step a day"
        override val remGratitude = "Something good from your day"
        override val remActivationTitle = "One small step today"
        override val remActivationBody = "One step is enough. Open the app and pick a small one."
        override val remGratitudeTitle = "Something good from your day"
        override val remGratitudeBody = "Write one good thing that happened today."
        override val reminderAddTime = "Add a time"
        override val saveReminders = "Save Reminders"
        override val privacyTitle = "Privacy & Security"
        override val privacySub = "Your data lives on your phone only, and the database is encrypted. No account, no tracking, nothing leaves the device."
        override val setPinLabel = "PIN Lock (4-6 digits)"
        override val setPinBtn = "Set PIN"
        override val clearPinBtn = "Remove Lock"
        override val biometricEnable = "Enable Biometric Unlock"
        override val blockScreenshotsLabel = "Block Screenshots (FLAG_SECURE)"
        override val privacyNotifLabel = "Hide sensitive details on lock-screen notifications"
        override val exportBackup = "Export Encrypted Backup"
        override val importBackup = "Restore Backup"
        override val backupPasswordTitle = "Protect Your Backup"
        override val backupPasswordHint = "Optional password for AES-256 encryption"
        override val backupEncryptBtn = "Export Encrypted"
        override val backupPlainBtn = "Export Plain JSON"
        override val backupEnterPassword = "Enter backup password"
        override val backupImportTitle = "Restore Mode"
        override val backupMergeBtn = "Merge with existing data"
        override val backupReplaceBtn = "Replace all current data"
        override val backupInvalidMsg = "Invalid backup file or incorrect password"
        override val wipeAllData = "Delete All Data"
        override val wipeConfirmTitle = "Confirm Data Deletion"
        override val wipeConfirmBody = "All local mood, sleep, journal records and settings will be permanently erased."
        override val confirmDelete = "Delete Everything"
        override val cancel = "Cancel"
        override val privacyPolicyTitle = "Privacy Policy"
        override val privacyPolicyBody = "Sakina runs on your phone only: no account, no servers, no tracking and no ads, and the database is encrypted on the device. One thing to know: a backup is encrypted when you set a password; exported without one it is plain JSON, so keep that file somewhere safe."
        override val aboutAppTitle = "About the App"
        override val backLabel = "Back"
        override val audioTest = "Test sound"
        override val audioBackgroundHint = "Sound keeps playing when the screen is off or the app is in the background."
        override val audioErrorTitle = "Sound problem"
        override val tapPointHint = "Tap any data point to inspect details"
        override val minutesUnit = "min"
        override val micSleepTitle = "Sleep tracking by sound"
        override val micSleepSubtitle = "Leave the phone next to you on the bed and tap start before you sleep. Sakina measures how loud the room is, works out when you fell asleep and woke up, and then writes the night into your sleep log by itself."
        override val micSleepPrivacyNote = "No audio is recorded: only numbers (loudness per minute) are stored on your phone and never leave it."
        override val micSleepStartBtn = "Start tracking my night"
        override val micSleepStopBtn = "Stop and save the night"
        override val micSleepRunningLabel = "Tracking is running"
        override val micSleepLastNight = "Last measured night"
        override val micSleepAwakeningsLabel = "Awakenings"
        override val micSleepBatteryNote = "Best to keep the charger plugged in; tracking all night uses battery."
        override val micSleepStartedNotice = "Tracking started. A permanent notification lets you stop it at any time."
        override val micSleepStoppedNotice = "Tracking stopped and the night was saved to your sleep log."
        override val micSleepPermissionTitle = "Sakina needs the microphone"
        override val micSleepPermissionBody = "To work out when you fell asleep and woke up, Sakina measures how loud the room is. No speech and no sounds are recorded: only numbers stay on your phone and never leave it."
        override val micSleepPermissionAllow = "OK, allow the microphone"
        override val micSleepPermissionDenied = "Without microphone permission we cannot measure loudness. You can allow it from your phone settings."
        override val healthConnectTitle = "Watch sleep (Health Connect)"
        override val healthConnectSubtitle = "If your watch records your sleep, Sakina can read it from Health Connect and add it to your sleep log."
        override val healthConnectAllowBtn = "Let Sakina read my sleep"
        override val healthConnectImportBtn = "Import watch sleep"
        override val healthConnectGrantedNotice = "Permission granted. Tap import watch sleep."
        override val healthConnectPermissionDenied = "Without read permission we cannot bring your watch sleep."
        override val healthConnectImportedTemplate = "Added %d nights to your sleep log."
        override val healthConnectNothingNew = "No new nights in Health Connect. If your watch has not recorded yet, open the watch app and record sleep first."
        override val healthConnectImportFailed = "Something went wrong reading from Health Connect. Please try again."
        override val healthConnectNotInstalled = "Health Connect is not installed on your phone. Install it from Google Play and come back."
        override val healthConnectNeedsUpdate = "Health Connect needs an update from Google Play."
        override val healthConnectUnsupported = "This needs Android 9 or newer."
        override val healthConnectWatchNote = "Your watch app must be allowed to write its sleep into Health Connect. Samsung Health does this from its settings."
        override val safetyPlanTitle = "Safety plan"
        override val safetyPlanSubtitle = "Fill it in while you are calm, so it is ready the moment you need it."
        override val safetyPlanSignsTitle = "How do I know I am getting bad?"
        override val safetyPlanSignsHint = "Like what? Not sleeping, going quiet on people, thoughts going round in circles…"
        override val safetyPlanHelpsTitle = "What helps me?"
        override val safetyPlanHelpsHint = "A walk, a hot shower, calling someone, leaving the room…"
        override val safetyPlanContactsTitle = "Who do I call?"
        override val safetyPlanContactsHint = "A name and a phone number, one or two people close to you"
        override val safetyPlanProTitle = "Who do I reach professionally?"
        override val safetyPlanProHint = "A doctor or a centre, their number, or the emergency number"
        override val safetyPlanSave = "Save the plan"
        override val safetyPlanSaved = "Saved on your phone."
        override val safetyPlanPrivacy = "The plan stays on your phone. Nobody else can see it."
        override val safetyPlanOpen = "Open my safety plan"
        override val safetyPlanCall = "Call"
        override val medsLogTitle = "Medication log"
        override val medsLogSubtitle = "Mark each dose, and see the last week without any judgement."
        override val medsTodayTitle = "Today"
        override val medsTakenBtn = "Took it"
        override val medsSkippedBtn = "Missed it"
        override val medsTakenLabel = "Taken"
        override val medsSkippedLabel = "Missed"
        override val medsNotLogged = "Not logged yet"
        override val medsAdherenceTitle = "Last 7 days"
        override val daySat = "Sat"
        override val daySun = "Sun"
        override val dayMon = "Mon"
        override val dayTue = "Tue"
        override val dayWed = "Wed"
        override val dayThu = "Thu"
        override val dayFri = "Fri"
        override val worryOneBoxBtn = "Dropped it here"
        override val worryFollowUpAsk = "Want to ask yourself one small question?"
        override val worryFollowUpSkip = "No, that is enough"
        override val stateLoading = "One moment, getting your things ready."
        override val stateErrorTitle = "Something went wrong"
        override val stateErrorBody = "Try again, and if it keeps happening close the app and open it once more."
        override val stateRetry = "Try again"
        override val safetyPlanEmptyHint = "Still empty. Fill it in while you are calm, so it is ready when you need it."
        override val medsWeekEmpty = "No doses logged yet. Once you log one, the week shows up here."
        override val moodPromptBefore = "Before you start, how do you feel right now?"
        override val moodPromptAfter = "Done. How do you feel right now?"
        override val moodPromptBetterTemplate = "%d better than before"
        override val moodPromptSame = "About the same"
        override val moodPromptHeavier = "It felt a bit heavier"
        override val impactTitle = "Which exercises work for you"
        override val impactSubtitle = "These numbers come from your own readings, not general advice. Every before and after reading makes the picture clearer."
        override val impactEmpty = "No readings yet. Try any exercise and rate how you feel before and after."
        override val impactSessionsTemplate = "%d times"
        override val articlesTitle = "Short reads"
        override val articlesIntro = "Two minutes on what is actually happening in your body and mind, in plain words."
        override val articleMinutesTemplate = "%d min read"
        override val articleNotTreatment = "This is for understanding only. It is not a diagnosis or a treatment."
        override val articleSeeProfessional = "If it is affecting your days, speak to a doctor or a mental health professional."
        override val storiesTitle = "Bedtime stories"
        override val storiesIntro = "Short calm stories where nothing happens, and everything settles at the end."
        override val storyMinutesTemplate = "%d min"
        override val storyAudioPending = "The voice recording is not here yet. You can read it now; it will appear here once recorded."
        override val storyGoodNight = "Good night."
        override val guideTopicsLabel = "Topics"
        override val guideExercisesLabel = "Exercises in this section"
        override val angerSectionTitle = "Anger management"
        override val stressSectionTitle = "Stress management"
        override val timeoutPlanTitle = "Time-out plan"
        override val timeoutPlanIntro = "Write it while you are calm, so it is ready when you need it."
        override val timeoutSignsTitle = "Your early signs"
        override val timeoutSignsHint = "For example: jaw tightens, voice rises, face gets hot"
        override val timeoutLineTitle = "The sentence you will say"
        override val timeoutLineHint = "For example: I need five minutes and then I will come back"
        override val timeoutPlaceTitle = "Where you go"
        override val timeoutPlaceHint = "For example: the balcony, or a walk around the block"
        override val timeoutMinutesTitle = "How many minutes"
        override val timeoutCalmTitle = "What you do to calm down"
        override val timeoutCalmHint = "For example: slow breathing six times, then a walk"
        override val timeoutReturnTitle = "The first thing you say when you return"
        override val timeoutReturnHint = "For example: thank you for waiting; I want to hear how you saw it"
        override val timeoutPlanSave = "Save the time-out plan"
        override val timeoutPlanSaved = "Plan saved ✓"
        override val angerLogTitle = "Anger log"
        override val angerLogIntro = "One situation at a time. After two weeks a pattern shows: same time, same person, same kind of words."
        override val angerLogSituation = "The situation"
        override val angerLogIntensity = "Intensity out of 10"
        override val angerLogThoughts = "The thoughts that went through your head"
        override val angerLogBody = "What your body did"
        override val angerLogAction = "What you did"
        override val angerLogBetter = "What would have helped"
        override val angerLogAdd = "Add to the log"
        override val angerLogClear = "Clear the log"
        override val angerLogEmpty = "No situations logged yet. The first one you write is the first step."
        override val angerLogEntriesLabel = "Logged situations"
        override val dbUnsafeTitle = "We cannot secure your data"
        override val dbUnsafeBody = "Your old database is still on your phone exactly as it was, but converting it to an encrypted one did not finish. Sakina will not run on an unencrypted store and will not write anything new, so nothing gets mixed up. Close the app and open it again, and if it keeps happening do not go further before you take a copy of your data."
        override val dbUnsafeRetry = "Try again"
    }

    fun strings(lang: AppLanguage): SakinaStrings = when (lang) {
        AppLanguage.AR -> ArSakinaStrings
        AppLanguage.EN -> EnSakinaStrings
    }
}
