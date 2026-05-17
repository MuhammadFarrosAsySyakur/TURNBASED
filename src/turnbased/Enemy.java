package turnbased;

public class Enemy extends Entity {

    // ── Enum tipe musuh ───────────────────────────
    public enum EnemyType {
        NORMAL, ELITE, MINI_BOSS, BOSS
    }

    // ── Field ─────────────────────────────────────
    protected final EnemyType type;
    protected final int expReward;
    protected final int goldReward;
    protected final java.util.List<Item> lootTable;
    protected final String description;
    protected final EnemyAI ai;

    // ── Constructor ───────────────────────────────
    public Enemy(String name, String description, Stats stats,
            EnemyType type, int expReward, int goldReward) {
        super(name, stats);
        this.description = description;
        this.type = type;
        this.expReward = expReward;
        this.goldReward = goldReward;
        this.lootTable = new java.util.ArrayList<>();
        this.ai = new EnemyAI();
    }

    // ── Implementasi abstract Entity ─────────────
    @Override
    public String getEntityType() {
        return type.name();
    }

    @Override
    public String getDisplayInfo() {
        return String.format(
                "  %s [%s]%n  HP %s %d/%d%n  ATK:%d | DEF:%d | SPD:%d",
                name, type,
                stats.getHpBar(), stats.getCurrentHp(), stats.getMaxHp(),
                stats.getTotalAttack(), stats.getTotalDefense(), stats.getTotalSpeed()
        );
    }

    // ── AI action selection ───────────────────────
    /**
     * METODE: selectAction Delegasi ke EnemyAI untuk memilih aksi. Return
     * string aksi: "ATTACK", "SKILL_0", "DEFEND", dll.
     */
    public String selectAction(Player target) {
        return ai.selectAction(this, target);
    }

    // ── Loot table ────────────────────────────────
    public void addLoot(Item item) {
        lootTable.add(item);
    }

    public java.util.List<Item> getLootTable() {
        return lootTable;
    }

    // ── Getters ───────────────────────────────────
    public EnemyType getEnemyType() {
        return type;
    }

    public int getExpReward() {
        return expReward;
    }

    public int getGoldReward() {
        return goldReward;
    }

    public String getDescription() {
        return description;
    }

    // ════════════════════════════════════════════════
    // ENEMY FACTORY — membuat enemy siap pakai
    // ════════════════════════════════════════════════
    // ── FOREST enemies ────────────────────────────
    public static Enemy goblin() {
        Enemy e = new Enemy("Goblin", "Goblin kecil liar", new Stats(60, 20, 12, 5, 15),
                EnemyType.NORMAL, 30, 10);
        e.addSkill(PhysicalSkill.powerStrike());
        e.addLoot(ConsumableItem.smallHpPotion());
        return e;
    }

    public static Enemy wolf() {
        Enemy e = new Enemy("Serigala", "Serigala hutan lapar", new Stats(80, 10, 16, 6, 20),
                EnemyType.NORMAL, 40, 8);
        e.addSkill(PhysicalSkill.whirlwind());
        return e;
    }

    public static Enemy forestTroll() {
        Enemy e = new Enemy("Forest Troll", "Troll besar penghuni hutan",
                new Stats(150, 30, 22, 14, 8), EnemyType.ELITE, 80, 25);
        e.addSkill(PhysicalSkill.crushingBlow());
        e.addSkill(BuffSkill.battleCry());
        e.addLoot(ConsumableItem.megaHpPotion());
        e.addLoot(Sword.steelSword());
        return e;
    }

    // ── CAVE enemies ──────────────────────────────
    public static Enemy batSwarm() {
        Enemy e = new Enemy("Kelelawar", "Kawanan kelelawar gua", new Stats(50, 15, 10, 4, 25),
                EnemyType.NORMAL, 25, 5);
        return e;
    }

    public static Enemy skeleton() {
        Enemy e = new Enemy("Skeleton", "Tengkorak hidup", new Stats(90, 40, 18, 8, 10),
                EnemyType.NORMAL, 45, 15);
        e.addSkill(PhysicalSkill.shieldBash());
        e.addLoot(ConsumableItem.manaPotion());
        return e;
    }

    public static Enemy darkMage() {
        Enemy e = new Enemy("Dark Mage", "Penyihir hitam penghuni gua",
                new Stats(100, 120, 28, 6, 12), EnemyType.ELITE, 100, 40);
        e.addSkill(MagicSkill.fireball());
        e.addSkill(MagicSkill.poisonCloud());
        e.addSkill(BuffSkill.curse());
        e.addLoot(Staff.iceWand());
        e.addLoot(ConsumableItem.ether());
        return e;
    }

    // ── MOUNTAIN enemies ──────────────────────────
    public static Enemy rockGolem() {
        Enemy e = new Enemy("Rock Golem", "Golem batu raksasa", new Stats(200, 20, 30, 25, 5),
                EnemyType.ELITE, 120, 50);
        e.addSkill(PhysicalSkill.crushingBlow());
        e.addSkill(BuffSkill.ironSkin());
        e.addLoot(ConsumableItem.megaHpPotion());
        return e;
    }

    public static Enemy mountainWyvern() {
        Enemy e = new Enemy("Wyvern", "Wyvern pegunungan bersayap",
                new Stats(180, 60, 35, 18, 18), EnemyType.ELITE, 150, 70);
        e.addSkill(MagicSkill.fireball());
        e.addSkill(PhysicalSkill.whirlwind());
        e.addLoot(Bow.longBow());
        e.addLoot(ConsumableItem.elixir());
        return e;
    }
}
