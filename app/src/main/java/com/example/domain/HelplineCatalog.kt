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
        CountryHelpline(
            code = "EG",
            countryName = "مصر / Egypt 🇪🇬",
            lines = listOf(
                HelplineNumber("الإسعاف الطارئ / Ambulance", "123"),
                HelplineNumber("الخط الساخن للصحة النفسية / Mental Health Hotline", "08008880700"),
                HelplineNumber("خط الاستشارات النفسية", "16328")
            )
        ),
        CountryHelpline(
            code = "SA",
            countryName = "السعودية / Saudi Arabia 🇸🇦",
            lines = listOf(
                HelplineNumber("مركز الاستشارات (صحة) / Health Support", "937"),
                HelplineNumber("الطوارئ الموحد / Emergency", "911")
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
