package turnbased;

class PassiveSkill extends Skill {

    public enum PassiveTrigger {
        ON_HIT_RECEIVED, // Saat menerima damage
        ON_ATTACK, // Saat menyerang
        ON_KILL, // Saat membunuh musuh
        ALWAYS_ACTIVE     // Selalu aktif (bonus tetap)
    }

    private final PassiveTrigger trigger;
    private final double effectChance;  // % peluang aktif
    private final int bonusValue;    // nilai bonus

    public PassiveSkill(String name, String description, int requiredLevel,
            PassiveTrigger trigger, double effectChance, int bonusValue) {
        super(name, description, 0, 0, SkillType.PASSIVE, requiredLevel);
        this.trigger = trigger;
        this.effectChance = effectChance;
        this.bonusValue = bonusValue;
    }

    @Override
    public String execute(Entity user, Entity target) {
        // Passive tidak dieksekusi manual
        return "[PASSIVE] " + name + " aktif otomatis.";
    }

    /**
     * Cek apakah passive terpicu
     */
    public boolean isTriggered() {
        return Math.random() * 100 < effectChance;
    }

    @Override
    public String getIcon() {
        return "🔱";
    }

    public PassiveTrigger getTrigger() {
        return trigger;
    }

    public int getBonusValue() {
        return bonusValue;
    }

    // ── Koleksi passive ───────────────────────────
    public static PassiveSkill counterAttack() {
        return new PassiveSkill("Counter Attack", "35% balas serang saat diserang",
                4, PassiveTrigger.ON_HIT_RECEIVED, 35, 0);
    }

    public static PassiveSkill lifeDrain() {
        return new PassiveSkill("Life Drain", "Serap 20% damage sebagai HP",
                7, PassiveTrigger.ON_ATTACK, 100, 20);
    }

    public static PassiveSkill lastStand() {
        return new PassiveSkill("Last Stand", "ATK +50% saat HP <25%",
                10, PassiveTrigger.ALWAYS_ACTIVE, 100, 50);
    }

    public static PassiveSkill quickReflexes() {
        return new PassiveSkill("Quick Reflexes", "40% hindari serangan",
                6, PassiveTrigger.ON_HIT_RECEIVED, 40, 0);
    }
}
