package dev.edengilbertus.bodademo

import org.junit.Assert.*
import org.junit.Test

class DemoTest {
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
