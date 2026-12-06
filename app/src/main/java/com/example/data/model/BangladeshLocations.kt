package com.example.data.model

data class DivisionData(
    val nameBangla: String,
    val districts: List<String>
)

object BangladeshLocations {
    val divisions: List<DivisionData> = listOf(
        DivisionData(
            nameBangla = "ঢাকা",
            districts = listOf(
                "ঢাকা", "গাজীপুর", "কিশোরগঞ্জ", "মানিকগঞ্জ", "মুন্সীগঞ্জ", "নারায়ণগঞ্জ",
                "নরসিংদী", "টাঙ্গাইল", "ফরিদপুর", "গোপালগঞ্জ", "মাদারীপুর", "রাজবাড়ী", "শরীয়তপুর"
            )
        ),
        DivisionData(
            nameBangla = "চট্টগ্রাম",
            districts = listOf(
                "চট্টগ্রাম", "কক্সবাজার", "কুমিল্লা", "ব্রাহ্মণবাড়িয়া", "চাঁদপুর", "ফেনী",
                "লক্ষ্মীপুর", "নোয়াখালী", "বান্দরবান", "খাগড়াছড়ি", "রাঙ্গামাটি"
            )
        ),
        DivisionData(
            nameBangla = "রাজশাহী",
            districts = listOf(
                "রাজশাহী", "বগুড়া", "জয়পুরহাট", "নওগাঁ", "নাটোর", "চাঁপাইনবাবগঞ্জ",
                "পাবনা", "সিরাজগঞ্জ"
            )
        ),
        DivisionData(
            nameBangla = "খুলনা",
            districts = listOf(
                "খুলনা", "বাগেরহাট", "চুয়াডাঙ্গা", "যশোর", "ঝিনাইদহ", "কুষ্টিয়া",
                "মাগুরা", "মেহেরপুর", "নড়াইল", "সাতক্ষীরা"
            )
        ),
        DivisionData(
            nameBangla = "বরিশাল",
            districts = listOf(
                "বরিশাল", "বরগুনা", "ভোলা", "ঝালকাঠি", "পটুয়াখালী", "পিরোজপুর"
            )
        ),
        DivisionData(
            nameBangla = "সিলেট",
            districts = listOf(
                "সিলেট", "হবিগঞ্জ", "মৌলভীবাজার", "সুনামগঞ্জ"
            )
        ),
        DivisionData(
            nameBangla = "রংপুর",
            districts = listOf(
                "রংপুর", "দিনাজপুর", "গাইবান্ধা", "কুড়িগ্রাম", "লালমনিরহাট", "নীলফামারী",
                "পঞ্চগড়", "ঠাকুরগাঁও"
            )
        ),
        DivisionData(
            nameBangla = "ময়মনসিংহ",
            districts = listOf(
                "ময়মনসিংহ", "জামালপুর", "নেত্রকোনা", "শেরপুর"
            )
        )
    )

    val allDivisionNames: List<String> = divisions.map { it.nameBangla }

    fun districtsFor(divisionName: String): List<String> =
        divisions.firstOrNull { it.nameBangla == divisionName }?.districts
            ?: divisions.first().districts
}
