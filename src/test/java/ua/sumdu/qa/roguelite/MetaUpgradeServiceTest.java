package ua.sumdu.qa.roguelite;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MetaUpgradeServiceTest {

    private static final Map<String, Integer> PRICES = Map.of(
            "hp", 10,
            "damage", 20
    );

    @Test
    void purchase_success_decreasesCoins_andIncreasesLevel() {
        var profile = new MetaUpgradeService.Profile(100, Map.of("hp", 0));

        var result = MetaUpgradeService.buy(profile, "hp", PRICES, 5);

        assertTrue(result.success());
        assertEquals("Purchased", result.message());

        var updated = result.updatedProfile();
        assertEquals(90, updated.coins());                // 100 - (10*(0+1))
        assertEquals(1, updated.upgradeLevels().get("hp"));
    }

    @Test
    void purchase_fails_whenNotEnoughCoins() {
        var profile = new MetaUpgradeService.Profile(5, Map.of("hp", 0));

        var result = MetaUpgradeService.buy(profile, "hp", PRICES, 5);

        assertFalse(result.success());
        assertEquals("Not enough coins", result.message());
        assertEquals(5, result.updatedProfile().coins()); // не змінилось
    }

    @Test
    void purchase_fails_whenMaxLevelReached() {
        var profile = new MetaUpgradeService.Profile(999, Map.of("hp", 5));

        var result = MetaUpgradeService.buy(profile, "hp", PRICES, 5);

        assertFalse(result.success());
        assertEquals("Max level reached", result.message());
    }

    @Test
    void purchase_fails_whenUnknownUpgrade() {
        var profile = new MetaUpgradeService.Profile(100, Map.of());

        var result = MetaUpgradeService.buy(profile, "speed", PRICES, 5);

        assertFalse(result.success());
        assertEquals("Unknown upgrade", result.message());
    }

    @Test
    void price_grows_with_level() {
        // level 0: cost = 10*(0+1)=10
        // level 1: cost = 10*(1+1)=20
        var p0 = new MetaUpgradeService.Profile(100, Map.of("hp", 0));
        var r1 = MetaUpgradeService.buy(p0, "hp", PRICES, 5);
        assertTrue(r1.success());
        assertEquals(90, r1.updatedProfile().coins());

        var p1 = r1.updatedProfile();
        var r2 = MetaUpgradeService.buy(p1, "hp", PRICES, 5);
        assertTrue(r2.success());
        assertEquals(70, r2.updatedProfile().coins()); // 90 - 20
        assertEquals(2, r2.updatedProfile().upgradeLevels().get("hp"));
    }

    @Test
    void throws_whenProfileIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> MetaUpgradeService.buy(null, "hp", PRICES, 5));
    }

    @Test
    void throws_whenUpgradeIdBlank() {
        var profile = new MetaUpgradeService.Profile(100, Map.of());
        assertThrows(IllegalArgumentException.class,
                () -> MetaUpgradeService.buy(profile, "   ", PRICES, 5));
    }

}
