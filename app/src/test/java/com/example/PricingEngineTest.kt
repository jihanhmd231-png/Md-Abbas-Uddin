package com.example

import com.example.data.model.BangladeshLocations
import com.example.data.model.PricingEngine
import com.example.data.model.ProductId
import com.example.data.model.ProductPricingConfig
import com.example.data.model.SaleQuantities
import com.example.data.model.UllashOfferMode
import org.junit.Assert.assertEquals
import org.junit.Test

class PricingEngineTest {

    private val config = ProductPricingConfig()

    @Test
    fun `test standard proportional product rates`() {
        assertEquals(215.0, PricingEngine.calculateProductPrice(ProductId.AB_10, 250, config), 0.01)
        assertEquals(107.5, PricingEngine.calculateProductPrice(ProductId.AB_10, 125, config), 0.01)
        assertEquals(250.0, PricingEngine.calculateProductPrice(ProductId.AB_12, 300, config), 0.01)
        assertEquals(440.0, PricingEngine.calculateProductPrice(ProductId.AB_25, 500, config), 0.01)
        assertEquals(220.0, PricingEngine.calculateProductPrice(ProductId.AB_25, 250, config), 0.01)
        assertEquals(25.0, PricingEngine.calculateProductPrice(ProductId.AKIJ_KING, 20, config), 0.01)
        assertEquals(260.0, PricingEngine.calculateProductPrice(ProductId.POLLI_25, 500, config), 0.01)
        assertEquals(51.0, PricingEngine.calculateProductPrice(ProductId.RAIN_10, 10, config), 0.01)
        assertEquals(200.0, PricingEngine.calculateProductPrice(ProductId.ULLASH, 300, config), 0.01)
    }

    @Test
    fun `test prime 10 and prime 20 tier pricing`() {
        assertEquals(50.0, PricingEngine.calculateProductPrice(ProductId.PRIME_10, 10, config), 0.01)
        assertEquals(200.0, PricingEngine.calculateProductPrice(ProductId.PRIME_10, 40, config), 0.01)
        assertEquals(240.0, PricingEngine.calculateProductPrice(ProductId.PRIME_10, 50, config), 0.01)
        assertEquals(525.0, PricingEngine.calculateProductPrice(ProductId.PRIME_10, 110, config), 0.01)
        assertEquals(1000.0, PricingEngine.calculateProductPrice(ProductId.PRIME_10, 210, config), 0.01)
        // 260 sticks = 210 (1000) + 50 (240) = 1240
        assertEquals(1240.0, PricingEngine.calculateProductPrice(ProductId.PRIME_20, 260, config), 0.01)
    }

    @Test
    fun `test rain and ullash empty packet offers`() {
        val qty = SaleQuantities(rain10 = 20, ullash = 300)
        // Free sticks mode: 3 Rain empty = 6 free sticks; 5 Ullash empty = 12 free sticks
        val freeResult = PricingEngine.calculateSaleTotal(
            quantities = qty,
            rainEmptyPackets = 3,
            ullashEmptyPackets = 5,
            ullashOfferMode = UllashOfferMode.FREE_STICKS,
            ullashPacketPrintedValue = 10.0,
            config = config
        )
        assertEquals(6, freeResult.rainFreeSticks)
        assertEquals(12, freeResult.ullashFreeSticks)
        assertEquals(302.0, freeResult.netPayable, 0.01) // 102 + 200

        // Cash deduction mode: 4 Ullash empty * 10 = 40 BDT deducted
        val cashResult = PricingEngine.calculateSaleTotal(
            quantities = qty,
            rainEmptyPackets = 1,
            ullashEmptyPackets = 4,
            ullashOfferMode = UllashOfferMode.CASH_DEDUCTION,
            ullashPacketPrintedValue = 10.0,
            config = config
        )
        assertEquals(2, cashResult.rainFreeSticks)
        assertEquals(0, cashResult.ullashFreeSticks)
        assertEquals(40.0, cashResult.ullashCashDeduction, 0.01)
        assertEquals(262.0, cashResult.netPayable, 0.01) // 302 - 40
    }

    @Test
    fun `test bangladesh 8 divisions and 64 districts included`() {
        assertEquals(8, BangladeshLocations.divisions.size)
        val totalDistricts = BangladeshLocations.divisions.sumOf { it.districts.size }
        assertEquals(64, totalDistricts)
    }
}
