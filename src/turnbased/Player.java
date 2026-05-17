package turnbased;

public abstract class Player extends Entity {

    // ── Progression fields ────────────────────────
    protected int level;
    protected int exp;
    protected int expToNextLevel;

    // ── Equipment & Inventory ─────────────────────
    protected Equipment equipment;
    protected Inventory inventory;

    // ── Class identifier ──────────────────────────
    protected final String className;
    protected final String classDescription;

    // ── Constructor ───────────────────────────────
    public Player(String name, String className, String classDescription, Stats baseStats) {
        super(name, baseStats);
        this.className = className;
        this.classDescription = classDescription;
        this.level = 1;
        this.exp = 0;
        this.expToNextLevel = 100;
        this.equipment = new Equipment();
        this.inventory = new Inventory(20);
        inventory.addStarterItems();
    }

    // ── Abstract: setiap class punya weapon default ─
    public abstract Weapon getStarterWeapon();

    // ── EXP & Level Up ────────────────────────────
    /**
     * METODE: gainExp Tambah EXP. Return true jika level up. Level up memicu
     * peningkatan stats dan unlock skill.
     */
    public boolean gainExp(int amount) {
        exp += amount;
        System.out.printf("  ⭐ %s mendapat %d EXP! (%d/%d)%n", name, amount, exp, expToNextLevel);
        if (exp >= expToNextLevel) {
            levelUp();
            return true;
        }
        return false;
    }

    /**
     * Naikkan level: stats naik, skill baru dibuka, CD reset.
     */
    protected void levelUp() {
        exp -= expToNextLevel;
        level++;
        expToNextLevel = (int) (expToNextLevel * 1.5);

        // Naikan stats base
        int hpGain = getHpPerLevel();
        int mpGain = getMpPerLevel();
        int atkGain = getAtkPerLevel();
        int defGain = getDefPerLevel();
        int spdGain = getSpdPerLevel();

        stats.setMaxHp(stats.getMaxHp() + hpGain);
        stats.setMaxMana(stats.getMaxMana() + mpGain);
        stats.setAttack(stats.getAttack() + atkGain);
        stats.setDefense(stats.getDefense() + defGain);
        stats.setSpeed(stats.getSpeed() + spdGain);
        stats.heal(stats.getMaxHp());       // pulih penuh saat level up
        stats.restoreMana(stats.getMaxMana());

        System.out.println("\n  ╔══════════ LEVEL UP! ══════════╗");
        System.out.printf("  ║  %s naik ke Level %d!%n", name, level);
        System.out.printf("  ║  HP  +%d  |  MP  +%d%n", hpGain, mpGain);
        System.out.printf("  ║  ATK +%d  |  DEF +%d  |  SPD +%d%n", atkGain, defGain, spdGain);

        // Unlock skill baru
        Skill unlocked = checkSkillUnlock();
        if (unlocked != null) {
            addSkill(unlocked);
            System.out.printf("  ║  🔓 Skill baru: [%s] dibuka!%n", unlocked.getName());
        }
        System.out.println("  ╚══════════════════════════════╝\n");
    }

    // ── Abstract stat growth per level ──────────
    protected abstract int getHpPerLevel();

    protected abstract int getMpPerLevel();

    protected abstract int getAtkPerLevel();

    protected abstract int getDefPerLevel();

    protected abstract int getSpdPerLevel();

    protected abstract Skill checkSkillUnlock(); // null = tidak ada

    // ── Equipment actions ─────────────────────────
    public String equipWeapon(Weapon w) {
        if (w.getRequiredLevel() > level) {
            return "❌ Level kurang! Butuh Lv." + w.getRequiredLevel();
        }
        Weapon old = equipment.equipWeapon(w);
        // Tambahkan bonus ke stats
        stats.addAttackBonus(w.getAttackBonus());
        stats.addDefenseBonus(w.getDefenseBonus());
        String result = "✅ " + name + " memasang " + w.getName();
        if (old != null) {
            inventory.addItem(old);
            result += " (mengganti " + old.getName() + ")";
        }
        return result;
    }

    // ── Display ───────────────────────────────────
    @Override
    public String getDisplayInfo() {
        return String.format(
                "  %s [%s] Lv.%d%n"
                + "  HP  %s %d/%d%n"
                + "  MP  %s %d/%d%n"
                + "  ATK:%d | DEF:%d | SPD:%d%n"
                + "  EXP: %d/%d",
                name, className, level,
                stats.getHpBar(), stats.getCurrentHp(), stats.getMaxHp(),
                stats.getManaBar(), stats.getCurrentMana(), stats.getMaxMana(),
                stats.getTotalAttack(), stats.getTotalDefense(), stats.getTotalSpeed(),
                exp, expToNextLevel
        );
    }

    @Override
    public String getEntityType() {
        return "PLAYER";
    }

    public void displayFullStatus() {
        System.out.println("\n  ╔══════════════════════════════════════╗");
        System.out.printf("  ║  %s (%s) — Level %d%n", name, className, level);
        System.out.println("  ╠══════════════════════════════════════╣");
        System.out.printf("  ║  HP  %s %d/%d%n", stats.getHpBar(), stats.getCurrentHp(), stats.getMaxHp());
        System.out.printf("  ║  MP  %s %d/%d%n", stats.getManaBar(), stats.getCurrentMana(), stats.getMaxMana());
        System.out.printf("  ║  ATK:%-4d DEF:%-4d SPD:%-4d%n",
                stats.getTotalAttack(), stats.getTotalDefense(), stats.getTotalSpeed());
        System.out.printf("  ║  EXP: %d/%d  |  Gold: %d%n", exp, expToNextLevel, inventory.getGold());
        System.out.println("  ╚══════════════════════════════════════╝");
        equipment.displayEquipment();
        displayStatusEffects();
    }

    // ── Getters ───────────────────────────────────
    public int getLevel() {
        return level;
    }

    public int getExp() {
        return exp;
    }

    public int getExpToNext() {
        return expToNextLevel;
    }

    public Equipment getEquipment() {
        return equipment;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public String getClassName() {
        return className;
    }

    public String getClassDesc() {
        return classDescription;
    }
}
 