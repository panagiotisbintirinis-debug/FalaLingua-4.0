package com.falalingua.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumAndSemanticTest {

    @Test
    fun `portuguese curriculum has 12 sequential erasmus units with dialogues`() {
        val units = ErasmusCurriculumData.unitsFor(TargetLanguage.PORTUGUESE_PT)
        assertEquals(12, units.size)
        units.forEachIndexed { idx, unit ->
            assertEquals(idx + 1, unit.unitNumber)
            assertTrue(unit.title.isNotBlank())
            assertTrue(unit.phoneticFocusTitle.isNotBlank())
            assertTrue(unit.bridgeRuleTip.isNotBlank())
            assertTrue(unit.dialogueScenario.turns.isNotEmpty())
        }
    }

    @Test
    fun `unit lookup returns expected unit metadata`() {
        val u3 = ErasmusCurriculumData.unitByNumber(TargetLanguage.PORTUGUESE_PT, 3)
        assertNotNull(u3)
        assertTrue(u3!!.title.contains("Πανεπιστήμιο"))
    }
}
