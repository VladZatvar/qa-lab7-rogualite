package ua.sumdu.qa.roguelite;

public class XpSystem {

    public record LevelState(int level, int xp, int nextThreshold) {}

    /**
     * Правило:
     * - XP додається до поточного.
     * - Якщо XP >= threshold -> level++ і XP зменшуємо на threshold.
     * - Поріг (threshold) після кожного level-up росте на 20% (округлення вниз) + мінімум +1.
     */
    public static LevelState addXp(int level, int currentXp, int gainedXp, int threshold) {
        if (level < 1) throw new IllegalArgumentException("level must be >= 1");
        if (currentXp < 0) throw new IllegalArgumentException("currentXp must be >= 0");
        if (gainedXp < 0) throw new IllegalArgumentException("gainedXp must be >= 0");
        if (threshold <= 0) throw new IllegalArgumentException("threshold must be > 0");

        int xp = currentXp + gainedXp;
        int next = threshold;
        int lvl = level;

        while (xp >= next) {
            xp -= next;
            lvl++;

            int grown = (int) (next * 1.2);
            next = Math.max(next + 1, grown); // щоб точно ріс
        }

        return new LevelState(lvl, xp, next);
    }
}
