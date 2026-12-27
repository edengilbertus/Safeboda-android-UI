package dev.edengilbertus.bodademo

import org.junit.Assert.*
import org.junit.Test

class DemoTest {
    @Test fun demoTopUpRejectsInvalidAmounts() {
        val d = Demo()
        d.topUp(-500)
        d.topUp(Int.MAX_VALUE)
        d.topUp(10000)
        assertEquals(35000, d.balance)
        assertEquals(1, d.entries.size)
    }

    @Test fun confirmedTripKeepsItsQuote() {
        val d = Demo()
        d.start()
        d.cash = true
        d.stop = 2
        d.service = "Car"
        repeat(5) { d.advance() }
        assertEquals(Entry("Boda to Wandegeya", -3500), d.entries.single())
    }

    @Test fun backCancelsTripAndInvalidPurchasesLeaveNoEntry() {
        val d = Demo()
        d.start()
        d.back()
        repeat(5) { d.advance() }
        d.buy("Power", 25001)
        d.buy("Power", -1)
        assertTrue(d.entries.isEmpty())
        assertEquals(Page.Route, d.page)
    }

    @Test fun walletChargeHappensOnlyOnce() {
        val d = Demo()
        d.start()
        repeat(4) { d.advance() }
        assertEquals(25000, d.balance)
        d.advance()
        d.advance()
        assertEquals(25000 - d.fare, d.balance)
        assertEquals(1, d.entries.size)
    }

    @Test fun cancellingIsFree() {
        val d = Demo()
        d.start()
        d.advance()
        d.home()
        d.advance()
        assertTrue(d.entries.isEmpty())
        assertEquals(25000, d.balance)
    }

    @Test fun insufficientBalanceStillAllowsCash() {
        val d = Demo()
        d.buy("Power", 25000)
        d.start()
        assertFalse(d.tracking)
        d.cash = true
        d.start()
        repeat(5) { d.advance() }
        assertEquals(0, d.balance)
        assertEquals(2, d.entries.size)
        d.reset()
        assertEquals(25000, d.balance)
        assertTrue(d.entries.isEmpty())
        assertFalse(d.cash)
    }
}
