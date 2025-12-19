package ua.sumdu.qa.roguelite;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class XpSystemTest {

    @Test
    void noLevelUp_whenXpLessThanThreshold() {
        var state = XpSystem.addXp(1, 0, 5, 10);
        assertEquals(1, state.level());
        assertEquals(5, state.xp());
        assertEquals(10, state.nextThreshold());
    }

    @Test
    void levelUp_once_whenXpReachesThreshold() {
        var state = XpSystem.addXp(1, 0, 10, 10);
        assertEquals(2, state.level());
        assertEquals(0, state.xp());
        assertTrue(state.nextThreshold() > 10);
    }

    @Test
    void throws_whenNegativeXp() {
        assertThrows(IllegalArgumentException.class,
                () -> XpSystem.addXp(1, 0, -1, 10));
    }
}
