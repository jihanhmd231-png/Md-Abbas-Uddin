package com.example.data.model

import kotlin.math.roundToInt

object PricingEngine {

    fun calculateProductPrice(
        product: ProductId,
        sticks: Int,
        config: ProductPricingConfig
    ): Double {
        if (sticks <= 0) return 0.0
        return when (product) {
            ProductId.AB_10 -> proportionalPrice(sticks, config.ab10PackSize, config.ab10Rate)
            ProductId.AB_12 -> proportionalPrice(sticks, config.ab12PackSize, config.ab12Rate)
            ProductId.AB_25 -> {
                val n500 = sticks / 500
                val remAfter500 = sticks % 500
                val n250 = remAfter500 / 250
                val rem = remAfter500 % 250
                val remPrice = (rem / 250.0) * config.ab25Rate250
                round2(n500 * config.ab25Rate500 + n250 * config.ab25Rate250 + remPrice)
            }
            ProductId.AKIJ_KING -> proportionalPrice(sticks, config.akijKingPackSize, config.akijKingRate)
            ProductId.POLLI_25 -> proportionalPrice(sticks, config.polli25PackSize, config.polli25Rate)
            ProductId.PRIME_10 -> calculatePrimeTierPrice(
                sticks = sticks,
                rate210 = config.prime10Rate210,
                rate110 = config.prime10Rate110,
                rate50 = config.prime10Rate50,
                rate10 = config.prime10Rate10
            )
            ProductId.PRIME_20 -> calculatePrimeTierPrice(
                sticks = sticks,
                rate210 = config.prime20Rate210,
                rate110 = config.prime20Rate110,
                rate50 = config.prime20Rate50,
                rate10 = config.prime20Rate10
            )
            ProductId.RAIN_10 -> proportionalPrice(sticks, config.rain10PackSize, config.rain10Rate)
            ProductId.ULLASH -> proportionalPrice(sticks, config.ullashPackSize, config.ullashRate)
        }
    }

    private fun proportionalPrice(sticks: Int, packSize: Int, packRate: Double): Double {
        if (packSize <= 0) return 0.0
        return round2((sticks.toDouble() / packSize.toDouble()) * packRate)
    }

    private fun calculatePrimeTierPrice(
        sticks: Int,
        rate210: Double,
        rate110: Double,
        rate50: Double,
        rate10: Double
    ): Double {
        if (sticks <= 0) return 0.0
        val n210 = sticks / 210
        val r1 = sticks % 210
        val n110 = r1 / 110
        val r2 = r1 % 110
        val n50 = r2 / 50
        val r3 = r2 % 50
        val remPrice = (r3 / 10.0) * rate10
        return round2(n210 * rate210 + n110 * rate110 + n50 * rate50 + remPrice)
    }

    fun calculateSaleTotal(
        quantities: SaleQuantities,
        rainEmptyPackets: Int,
        ullashEmptyPackets: Int,
        ullashOfferMode: UllashOfferMode,
        ullashPacketPrintedValue: Double,
        config: ProductPricingConfig
    ): SaleCalculationResult {
        var gross = 0.0
        for (product in ProductId.entries) {
            gross += calculateProductPrice(product, quantities.get(product), config)
        }
        gross = round2(gross)

        val safeRainEmpty = rainEmptyPackets.coerceAtLeast(0)
        val rainFreeSticks = safeRainEmpty * config.rain10FreePerEmptyPacket

        val safeUllashEmpty = ullashEmptyPackets.coerceAtLeast(0)
        val ullashFreeSticks: Int
        val ullashCashDeduction: Double
        val suggestion: String?

        if (ullashOfferMode == UllashOfferMode.FREE_STICKS) {
            val setsOf5 = safeUllashEmpty / 5
            val extraPackets = safeUllashEmpty % 5
            ullashFreeSticks = setsOf5 * config.ullashFreeSticksPer5Packets
            ullashCashDeduction = 0.0
            suggestion = if (safeUllashEmpty > 0) {
                if (extraPackets == 0) {
                    "$safeUllashEmpty টি খালি প্যাকেটে মোট $ullashFreeSticks টি ফ্রি উল্লাস স্টিক (${setsOf5} প্যাকেট)"
                } else {
                    val needed = 5 - extraPackets
                    "মোট $ullashFreeSticks টি ফ্রি স্টিক পাবেন। আরও $needed টি খালি প্যাকেট দিলে আরও ${config.ullashFreeSticksPer5Packets} টি ফ্রি স্টিক পাবেন।"
                }
            } else null
        } else {
            ullashFreeSticks = 0
            ullashCashDeduction = round2(safeUllashEmpty * ullashPacketPrintedValue.coerceAtLeast(0.0))
            suggestion = if (safeUllashEmpty > 0) {
                "$safeUllashEmpty টি খালি প্যাকেটের জন্য ${formatTaka(ullashCashDeduction)} টাকা বিল থেকে বাদ দেওয়া হয়েছে।"
            } else null
        }

        val netPayable = round2((gross - ullashCashDeduction).coerceAtLeast(0.0))

        return SaleCalculationResult(
            grossAmount = gross,
            ullashCashDeduction = ullashCashDeduction,
            netPayable = netPayable,
            rainFreeSticks = rainFreeSticks,
            ullashFreeSticks = ullashFreeSticks,
            ullashSuggestionText = suggestion
        )
    }

    fun round2(value: Double): Double = (value * 100.0).roundToInt() / 100.0

    fun formatAmount(value: Double): String {
        val rounded = round2(value)
        return if (rounded % 1.0 == 0.0) {
            rounded.toLong().toString()
        } else {
            String.format(java.util.Locale.US, "%.2f", rounded).trimEnd('0').trimEnd('.')
        }
    }

    fun formatTaka(value: Double): String = "৳${formatAmount(value)}"
}
