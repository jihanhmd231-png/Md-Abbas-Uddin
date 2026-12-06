package com.example.data.model

enum class ProductId(
    val key: String,
    val banglaName: String,
    val shortName: String,
    val quickDeltas: List<Int>,
    val defaultPackHint: String
) {
    AB_10(
        key = "ab10",
        banglaName = "এবি ১০",
        shortName = "এবি ১০",
        quickDeltas = listOf(-50, -10, 10, 50, 100, 250),
        defaultPackHint = "২৫০ স্টিক = ২১৫৳"
    ),
    AB_12(
        key = "ab12",
        banglaName = "এবি ১২",
        shortName = "এবি ১২",
        quickDeltas = listOf(-50, -10, 10, 50, 150, 300),
        defaultPackHint = "৩০০ স্টিক = ২৫০৳"
    ),
    AB_25(
        key = "ab25",
        banglaName = "এবি ২৫",
        shortName = "এবি ২৫",
        quickDeltas = listOf(-50, -25, 25, 100, 250, 500),
        defaultPackHint = "৫০০ = ৪৪০৳ | ২৫০ = ২২০৳"
    ),
    AKIJ_KING(
        key = "akij_king",
        banglaName = "আকিজ কিং",
        shortName = "আকিজ কিং",
        quickDeltas = listOf(-20, -10, 10, 20, 40, 100),
        defaultPackHint = "২০ স্টিক = ২৫৳"
    ),
    POLLI_25(
        key = "polli25",
        banglaName = "পল্লী ২৫",
        shortName = "পল্লী ২৫",
        quickDeltas = listOf(-50, -25, 25, 125, 250, 500),
        defaultPackHint = "৫০০ স্টিক = ২৬০৳"
    ),
    PRIME_10(
        key = "prime10",
        banglaName = "প্রাইম ১০",
        shortName = "প্রাইম ১০",
        quickDeltas = listOf(-50, -10, 10, 50, 110, 210),
        defaultPackHint = "২১০=১০০০৳ | ১১০=৫২৫৳ | ৫০=২৪০৳ | ১০=৫০৳"
    ),
    PRIME_20(
        key = "prime20",
        banglaName = "প্রাইম ২০",
        shortName = "প্রাইম ২০",
        quickDeltas = listOf(-50, -10, 10, 50, 110, 210),
        defaultPackHint = "২১০=১০০০৳ | ১১০=৫২৫৳ | ৫০=২৪০৳ | ১০=৫০৳"
    ),
    RAIN_10(
        key = "rain10",
        banglaName = "রেইন ১০",
        shortName = "রেইন ১০",
        quickDeltas = listOf(-10, -5, 10, 20, 50, 100),
        defaultPackHint = "১০ স্টিক = ৫১৳ | ১ খালি প্যাকেট = ২ স্টিক ফ্রি"
    ),
    ULLASH(
        key = "ullash",
        banglaName = "উল্লাস",
        shortName = "উল্লাস",
        quickDeltas = listOf(-50, -10, 10, 50, 150, 300),
        defaultPackHint = "৩০০ স্টিক = ২০০৳ | ৫ খালি প্যাকেট = ১২ স্টিক ফ্রি বা টাকা বাদ"
    );

    companion object {
        fun fromKey(key: String): ProductId = entries.firstOrNull { it.key == key } ?: AB_10
    }
}

enum class PaymentStatus(val key: String, val banglaLabel: String) {
    CASH("CASH", "নগদ"),
    DUE("DUE", "বাকি"),
    BILL_PAID("BILL_PAID", "বিল পে");

    companion object {
        fun fromKey(key: String): PaymentStatus = entries.firstOrNull { it.key == key } ?: CASH
    }
}

enum class UllashOfferMode(val key: String, val banglaLabel: String) {
    FREE_STICKS("FREE_STICKS", "ফ্রি স্টিক (১২ স্টিক/৫ প্যাকেট)"),
    CASH_DEDUCTION("CASH_DEDUCTION", "খালি প্যাকেটের টাকা বাদ");

    companion object {
        fun fromKey(key: String): UllashOfferMode =
            entries.firstOrNull { it.key == key } ?: FREE_STICKS
    }
}

enum class TeamRole(val key: String, val banglaTitle: String) {
    SR("SR", "SR (সেলস রিপ্রেজেন্টেটিভ)"),
    VP("VP", "VP (ভিজিটিং পার্সন / অফিসার)");

    companion object {
        fun fromKey(key: String): TeamRole = entries.firstOrNull { it.key == key } ?: SR
    }
}

data class ProductPricingConfig(
    val ab10PackSize: Int = 250,
    val ab10Rate: Double = 215.0,
    val ab12PackSize: Int = 300,
    val ab12Rate: Double = 250.0,
    val ab25Rate500: Double = 440.0,
    val ab25Rate250: Double = 220.0,
    val akijKingPackSize: Int = 20,
    val akijKingRate: Double = 25.0,
    val polli25PackSize: Int = 500,
    val polli25Rate: Double = 260.0,
    val prime10Rate210: Double = 1000.0,
    val prime10Rate110: Double = 525.0,
    val prime10Rate50: Double = 240.0,
    val prime10Rate10: Double = 50.0,
    val prime20Rate210: Double = 1000.0,
    val prime20Rate110: Double = 525.0,
    val prime20Rate50: Double = 240.0,
    val prime20Rate10: Double = 50.0,
    val rain10PackSize: Int = 10,
    val rain10Rate: Double = 51.0,
    val rain10FreePerEmptyPacket: Int = 2,
    val ullashPackSize: Int = 300,
    val ullashRate: Double = 200.0,
    val ullashFreeSticksPer5Packets: Int = 12,
    val ullashDefaultPacketPrintedValue: Double = 10.0
)

data class SaleQuantities(
    val ab10: Int = 0,
    val ab12: Int = 0,
    val ab25: Int = 0,
    val akijKing: Int = 0,
    val polli25: Int = 0,
    val prime10: Int = 0,
    val prime20: Int = 0,
    val rain10: Int = 0,
    val ullash: Int = 0
) {
    fun get(product: ProductId): Int = when (product) {
        ProductId.AB_10 -> ab10
        ProductId.AB_12 -> ab12
        ProductId.AB_25 -> ab25
        ProductId.AKIJ_KING -> akijKing
        ProductId.POLLI_25 -> polli25
        ProductId.PRIME_10 -> prime10
        ProductId.PRIME_20 -> prime20
        ProductId.RAIN_10 -> rain10
        ProductId.ULLASH -> ullash
    }

    fun withProduct(product: ProductId, qty: Int): SaleQuantities {
        val safeQty = qty.coerceAtLeast(0)
        return when (product) {
            ProductId.AB_10 -> copy(ab10 = safeQty)
            ProductId.AB_12 -> copy(ab12 = safeQty)
            ProductId.AB_25 -> copy(ab25 = safeQty)
            ProductId.AKIJ_KING -> copy(akijKing = safeQty)
            ProductId.POLLI_25 -> copy(polli25 = safeQty)
            ProductId.PRIME_10 -> copy(prime10 = safeQty)
            ProductId.PRIME_20 -> copy(prime20 = safeQty)
            ProductId.RAIN_10 -> copy(rain10 = safeQty)
            ProductId.ULLASH -> copy(ullash = safeQty)
        }
    }

    fun totalSticks(): Int =
        ab10 + ab12 + ab25 + akijKing + polli25 + prime10 + prime20 + rain10 + ullash
}

data class SaleCalculationResult(
    val grossAmount: Double,
    val ullashCashDeduction: Double,
    val netPayable: Double,
    val rainFreeSticks: Int,
    val ullashFreeSticks: Int,
    val ullashSuggestionText: String?
)
