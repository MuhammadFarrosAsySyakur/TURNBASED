package turnbased;

class Loot {

    private Loot() {
    }

    /**
     * METODE: generateLoot Hasilkan loot acak dari tabel loot musuh. Peluang
     * drop berbeda-beda per item.
     */
    public static java.util.List<Item> generateLoot(Enemy enemy) {
        java.util.List<Item> result = new java.util.ArrayList<>();
        java.util.List<Item> table = enemy.getLootTable();

        for (Item item : table) {
            double dropChance = getDropChance(enemy.getEnemyType());
            if (Math.random() * 100 < dropChance) {
                result.add(item);
            }
        }
        return result;
    }

    private static double getDropChance(Enemy.EnemyType type) {
        return switch (type) {
            case NORMAL ->
                30.0;
            case ELITE ->
                60.0;
            case MINI_BOSS ->
                80.0;
            case BOSS ->
                100.0;
        };
    }
}
