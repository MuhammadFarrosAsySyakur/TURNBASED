package turnbased;

public class Progression {

    private Progression() {
    } // Prevent instantiation

    /**
     * METODE: awardBattleRewards Berikan EXP dan gold setelah menang battle.
     * Bonus berdasarkan tipe musuh.
     */
    public static void awardBattleRewards(Player player, Enemy enemy) {
        int baseExp = enemy.getExpReward();
        int baseGold = enemy.getGoldReward();

        // Bonus berdasarkan tipe musuh
        double multiplier = switch (enemy.getEnemyType()) {
            case ELITE ->
                1.5;
            case MINI_BOSS ->
                2.0;
            case BOSS ->
                3.0;
            default ->
                1.0;
        };

        // Bonus exp jika musuh level lebih tinggi (tidak ada level pada enemy, skip)
        int finalExp = (int) (baseExp * multiplier);
        int finalGold = (int) (baseGold * multiplier);

        System.out.printf("%n  ─── REWARD ──────────────────────%n");
        System.out.printf("  ⭐ EXP   : +%d%n", finalExp);
        System.out.printf("  💰 Gold  : +%d%n", finalGold);

        player.gainExp(finalExp);
        player.getInventory().addGold(finalGold);
    }

    /**
     * METODE: awardLoot Distribusikan loot dari enemy ke inventory player.
     */
    public static void awardLoot(Player player, java.util.List<Item> loot) {
        if (loot.isEmpty()) {
            return;
        }
        System.out.println("  ─── LOOT ────────────────────────");
        for (Item item : loot) {
            if (player.getInventory().addItem(item)) {
                System.out.printf("  📦 Dapat: %s%n", item.getName());
            } else {
                System.out.println("  ❌ Inventory penuh, item hilang!");
            }
        }
    }
}
