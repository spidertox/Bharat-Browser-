package com.bharat.browser.data.local

import com.bharat.browser.R

data class GovLink(
    val name: String,
    val nameHindi: String,
    val url: String,
    val category: String,
    val description: String,
    val icon: String,
    val logoResId: Int? = null,
)

object GovernmentLinksData {
    val categories = listOf("Identity", "Travel", "Finance", "Education", "Welfare", "Utilities")
    val links = listOf(
        GovLink("Aadhaar (UIDAI)", "आधार", "https://uidai.gov.in", "Identity", "Aadhaar enrollment and services", "🪪", R.drawable.uidai_gov_in),
        GovLink("DigiLocker", "डिजीलॉकर", "https://digilocker.gov.in", "Identity", "Digital document wallet", "📁", R.drawable.digilocker_gov_in),
        GovLink("PAN Card", "पैन कार्ड", "https://www.incometax.gov.in", "Identity", "PAN card services", "💳"),
        GovLink("Voter ID", "वोटर आईडी", "https://voters.eci.gov.in", "Identity", "Voter registration", "🗳️", R.drawable.voters_eci_gov_in),
        GovLink("Passport Seva", "पासपोर्ट सेवा", "https://www.passportindia.gov.in", "Travel", "Passport application", "📕", R.drawable.passportindia_gov_in),
        GovLink("IRCTC", "आईआरसीटीसी", "https://www.irctc.co.in", "Travel", "Railway ticket booking", "🚂"),
        GovLink("FASTag", "फास्टैग", "https://fastag.ihmcl.com", "Travel", "Highway toll payment", "🛣️"),
        GovLink("Income Tax", "आयकर", "https://www.incometax.gov.in", "Finance", "Tax filing and services", "💰"),
        GovLink("EPFO", "ईपीएफओ", "https://www.epfindia.gov.in", "Finance", "Provident fund services", "🏦", R.drawable.epfindia_gov_in),
        GovLink("PM Kisan", "पीएम किसान", "https://pmkisan.gov.in", "Welfare", "Farmer income support", "🌾"),
        GovLink("Ayushman Bharat", "आयुष्मान भारत", "https://pmjay.gov.in", "Welfare", "Health insurance scheme", "🏥"),
        GovLink("Scholarships", "छात्रवृत्ति", "https://scholarships.gov.in", "Education", "National scholarship portal", "🎓"),
        GovLink("UPSC", "यूपीएससी", "https://www.upsc.gov.in", "Education", "Civil services exams", "📝", R.drawable.upsc_gov_in),
        GovLink("SSC", "एसएससी", "https://ssc.nic.in", "Education", "Staff selection commission", "📋"),
        GovLink("NTA", "एनटीए", "https://nta.ac.in", "Education", "National testing agency", "🎯"),
        GovLink("Ration Card", "राशन कार्ड", "https://nfsa.gov.in", "Welfare", "Food security", "🍚"),
        GovLink("UMANG", "उमंग", "https://web.umang.gov.in", "Utilities", "Unified govt services", "📱"),
        GovLink("Cowin", "कोविन", "https://www.cowin.gov.in", "Welfare", "Vaccination portal", "💉"),
        GovLink("e-Shram", "ई-श्रम", "https://eshram.gov.in", "Welfare", "Unorganized workers", "👷", R.drawable.eshram_gov_in),
        GovLink("Skill India", "स्किल इंडिया", "https://www.skillindia.gov.in", "Education", "Skill development", "🛠️", R.drawable.skillindia_gov_in),
        GovLink("PMAY", "पीएमएवाई", "https://pmaymis.gov.in", "Welfare", "Housing for all", "🏠", R.drawable.pmaymis_gov_in),
        GovLink("Jan Dhan", "जन धन", "https://pmjdy.gov.in", "Finance", "Financial inclusion", "🏧"),
        GovLink("Electricity Bill", "बिजली बिल", "https://www.npci.org.in/what-we-do/bharat-billpay", "Utilities", "Bill payments", "⚡", R.drawable.npci_org_in),
        GovLink("Gas Booking", "गैस बुकिंग", "https://www.mylpg.in", "Utilities", "LPG cylinder booking", "🔥", R.drawable.mylpg_in)
    )
}
