package lu.andreasbraun.moderatortimer

import org.junit.Assert.assertEquals
import org.junit.Test

class TimerLogicTest {

    @Test
    fun countdownRoundsUp() {
        assertEquals("10:00", TimerLogic.display(600_000))
        assertEquals("10:00", TimerLogic.display(599_001))
        assertEquals("9:59", TimerLogic.display(599_000))
        assertEquals("0:01", TimerLogic.display(1))
    }

    @Test
    fun zeroThenOvertime() {
        assertEquals("0:00", TimerLogic.display(0))
        assertEquals("0:00", TimerLogic.display(-999))
        assertEquals("+0:01", TimerLogic.display(-1_000))
        assertEquals("+1:01", TimerLogic.display(-61_500))
    }

    @Test
    fun hours() {
        assertEquals("1:00:00", TimerLogic.display(3_600_000))
        assertEquals("1:30:05", TimerLogic.clock(5_405))
    }

    @Test
    fun phases() {
        assertEquals(Phase.NORMAL, TimerLogic.phase(120_001, 120, 30))
        assertEquals(Phase.WARNING, TimerLogic.phase(120_000, 120, 30))
        assertEquals(Phase.FINAL, TimerLogic.phase(30_000, 120, 30))
        assertEquals(Phase.FINAL, TimerLogic.phase(1, 120, 30))
        assertEquals(Phase.OVERTIME, TimerLogic.phase(0, 120, 30))
        assertEquals(Phase.OVERTIME, TimerLogic.phase(-5_000, 120, 30))
    }

    @Test
    fun switchedOffThresholds() {
        assertEquals(Phase.NORMAL, TimerLogic.phase(10_000, 0, 0))
        assertEquals(Phase.WARNING, TimerLogic.phase(10_000, 60, 0))
        assertEquals(Phase.FINAL, TimerLogic.phase(10_000, 0, 30))
    }

    @Test
    fun progressIsClamped() {
        assertEquals(0.5f, TimerLogic.progress(30_000, 60_000), 0.0001f)
        assertEquals(1f, TimerLogic.progress(90_000, 60_000), 0.0001f)
        assertEquals(1f, TimerLogic.progress(0, 0), 0.0001f)
    }
}
