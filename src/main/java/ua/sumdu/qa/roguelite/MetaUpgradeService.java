package ua.sumdu.qa.roguelite;

import java.util.Map;

public class MetaUpgradeService {

    public record Profile(int coins, Map<String, Integer> upgradeLevels) {}

    public record PurchaseResult(boolean success, String message, Profile updatedProfile) {}

    /**
     * Правила покупки апгрейда:
     * 1) Якщо апгрейд не існує в priceTable -> помилка.
     * 2) Якщо рівень вже >= maxLevel -> помилка.
     * 3) Вартість = basePrice * (level+1). (тобто чим вищий рівень, тим дорожче)
     * 4) Якщо coins < cost -> помилка.
     * 5) Інакше: coins зменшуємо на cost, рівень апгрейда +1.
     */
    public static PurchaseResult buy(Profile profile,
                                     String upgradeId,
                                     Map<String, Integer> basePriceTable,
                                     int maxLevel) {
        if (profile == null) throw new IllegalArgumentException("profile is null");
        if (upgradeId == null || upgradeId.isBlank()) throw new IllegalArgumentException("upgradeId is blank");
        if (basePriceTable == null) throw new IllegalArgumentException("basePriceTable is null");
        if (maxLevel < 1) throw new IllegalArgumentException("maxLevel must be >= 1");

        Integer basePrice = basePriceTable.get(upgradeId);
        if (basePrice == null || basePrice <= 0) {
            return new PurchaseResult(false, "Unknown upgrade", profile);
        }

        int currentLevel = profile.upgradeLevels().getOrDefault(upgradeId, 0);
        if (currentLevel >= maxLevel) {
            return new PurchaseResult(false, "Max level reached", profile);
        }

        int cost = basePrice * (currentLevel + 1);
        if (profile.coins() < cost) {
            return new PurchaseResult(false, "Not enough coins", profile);
        }

        // створимо оновлену мапу рівнів
        var newLevels = new java.util.HashMap<>(profile.upgradeLevels());
        newLevels.put(upgradeId, currentLevel + 1);

        var updated = new Profile(profile.coins() - cost, newLevels);
        return new PurchaseResult(true, "Purchased", updated);
    }
}
