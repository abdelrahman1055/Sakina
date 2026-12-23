package com.example.domain

data class HelplineNumber(
    val label: String,
    val number: String
)

data class CountryHelpline(
    val code: String,
    val countryName: String,
    val lines: List<HelplineNumber>
)

object HelplineCatalog {
    val countries: List<CountryHelpline> = listOf(
        // Egypt numbers cross-checked against WHO EMRO's national hotline list
        // (emro.who.int/mhps) and the Ministry of Health announcements.
        CountryHelpline(
            code = "EG",
            countryName = "مصر / Egypt 🇪🇬",
            lines = listOf(
                HelplineNumber("الإسعاف الطارئ / Ambulance", "123"),
                HelplineNumber("الخط الساخن للصحة النفسية (٢٤ ساعة) / Mental Health Hotline (24h)", "08008880700"),
                HelplineNumber("خط أرضي للصحة النفسية (٢٤ ساعة) / Mental Health Landline (24h)", "0220816831"),
                HelplineNumber("استشارات نفسية — وزارة الصحة / Counselling Line", "16328"),
                HelplineNumber("دعم نفسي واجتماعي — الصحة العالمية / MHPSS (Sun-Thu 9-5)", "01062866107")
            )
        ),
        // Saudi routing cross-checked against the National Platform emergency list
        // (my.gov.sa/emergency-contact: 997 is the ambulance line) and SPA's report on the unified
        // 911 centres (spa.gov.sa/en/N2733787: 911 covers Riyadh, Makkah, Madinah and the Eastern
        // region). 937 is the Ministry of Health advice line, so it is listed as advice, never as
        // dispatch.
        CountryHelpline(
            code = "SA",
            countryName = "السعودية / Saudi Arabia 🇸🇦",
            lines = listOf(
                HelplineNumber("الهلال الأحمر (إسعاف) / Red Crescent (ambulance)", "997"),
                HelplineNumber("طوارئ موحدة 911: الرياض، مكة، المدينة، الشرقية / Unified emergency 911: Riyadh, Makkah, Madinah, Eastern", "911"),
                HelplineNumber("استشارات وزارة الصحة (مش إسعاف) / MOH health advice (not dispatch)", "937")
            )
        ),
        CountryHelpline(
            code = "AE",
            countryName = "الإمارات / UAE 🇦🇪",
            lines = listOf(
                HelplineNumber("خط الدعم النفسي (الأمل)", "8004673"),
                HelplineNumber("الإسعاف / Ambulance", "998")
            )
        ),
        CountryHelpline(
            code = "JO",
            countryName = "الأردن / Jordan 🇯🇴",
            lines = listOf(
                HelplineNumber("الطوارئ الموحد / Emergency", "911"),
                HelplineNumber("خط مساندة الأسرة", "110")
            )
        ),
        CountryHelpline(
            code = "TR",
            countryName = "تركيا / Türkiye 🇹🇷",
            lines = listOf(
                HelplineNumber("Acil / Emergency", "112"),
                HelplineNumber("Sosyal Destek (ALO 183)", "183")
            )
        ),
        CountryHelpline(
            code = "FR",
            countryName = "فرنسا / France 🇫🇷",
            lines = listOf(
                HelplineNumber("Prévention du suicide", "3114"),
                HelplineNumber("SAMU / Urgences", "15")
            )
        ),
        CountryHelpline(
            code = "ES",
            countryName = "إسبانيا / España 🇪🇸",
            lines = listOf(
                HelplineNumber("Línea de atención (024)", "024"),
                HelplineNumber("Emergencias", "112")
            )
        ),
        CountryHelpline(
            code = "PK",
            countryName = "باكستان / Pakistan 🇵🇰",
            lines = listOf(
                HelplineNumber("Sehat Tahaffuz Helpline", "1166"),
                HelplineNumber("Rescue / Emergency", "1122")
            )
        ),
        CountryHelpline(
            code = "GB",
            countryName = "المملكة المتحدة / UK 🇬🇧",
            lines = listOf(
                HelplineNumber("NHS Mental Health", "111"),
                HelplineNumber("Emergency", "999")
            )
        ),
        CountryHelpline(
            code = "US",
            countryName = "الولايات المتحدة / USA 🇺🇸",
            lines = listOf(
                HelplineNumber("Suicide & Crisis Lifeline", "988"),
                HelplineNumber("Emergency", "911")
            )
        )
    )

    fun forCountry(code: String): CountryHelpline =
        countries.firstOrNull { it.code == code } ?: countries.first()
}
