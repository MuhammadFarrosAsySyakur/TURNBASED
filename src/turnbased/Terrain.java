package turnbased;

public abstract class Terrain {

    // ── Field ─────────────────────────────────────
    protected final String name;
    protected final String description;
    protected final String icon;
    protected final java.util.List<Enemy> enemyPool;

    public Terrain(String name, String description, String icon) {
        this.name = name;
        this.description = description;
        this.icon = icon;
        this.enemyPool = new java.util.ArrayList<>();
        initEnemyPool();
    }

    // ── Abstract ──────────────────────────────────
    /**
     * Isi pool musuh yang bisa muncul di terrain ini
     */
    protected abstract void initEnemyPool();

    /**
     * Terapkan buff terrain ke player sebelum battle
     */
    public abstract void applyBuff(Player player);

    /**
     * Hapus buff terrain setelah battle
     */
    public abstract void removeBuff(Player player);

    /**
     * Deskripsi singkat buff terrain
     */
    public abstract String getBuffDescription();

    // ── Random enemy selection ────────────────────
    /**
     * METODE: getRandomEnemy Pilih musuh acak dari pool. Peluang Boss = 10%
     * untuk elite-area.
     */
    public Enemy getRandomEnemy(boolean isBossEncounter) {
        if (isBossEncounter) {
            return getBoss();
        }

        if (enemyPool.isEmpty()) {
            return Enemy.goblin();
        }
        int idx = (int) (Math.random() * enemyPool.size());
        return cloneEnemy(enemyPool.get(idx));
    }

    /**
     * Subclass override untuk boss area
     */
    protected Enemy getBoss() {
        return Boss.forestGuardian();
    }

    /**
     * METODE: cloneEnemy Buat salinan fresh enemy dari template (agar HP tidak
     * terpakai dari pertarungan sebelumnya). Pattern: Prototype-like recreation
     */
    protected Enemy cloneEnemy(Enemy template) {
        // Recreate dengan stats baru (HP full)
        Stats fresh = new Stats(
                template.getStats().getMaxHp(),
                template.getStats().getMaxMana(),
                template.getStats().getAttack(),
                template.getStats().getDefense(),
                template.getStats().getSpeed()
        );
        Enemy clone = new Enemy(
                template.getName(),
                template.getDescription(),
                fresh,
                template.getEnemyType(),
                template.getExpReward(),
                template.getGoldReward()
        );
        for (Item loot : template.getLootTable()) {
            clone.addLoot(loot);
        }
        return clone;
    }

    // ── Display ───────────────────────────────────
    public void displayTerrainInfo() {
        System.out.printf("  %s %s — %s%n", icon, name, description);
        System.out.printf("  Buff: %s%n", getBuffDescription());
    }

    // ── Getters ───────────────────────────────────
    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getIcon() {
        return icon;
    }
}
