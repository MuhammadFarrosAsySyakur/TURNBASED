package turnbased;

class PhysicalSkill extends Skill {

    private final double damageMultiplier;
    private final StatusEffect.Type applyEffect;     // null = tidak ada efek
    private final int effectDuration;
    private final int effectValue;
    private final boolean hitsAllEnemies;    // AoE flag

    public PhysicalSkill(String name, String description, int manaCost,
            int maxCooldown, int requiredLevel,
            double damageMultiplier,
            StatusEffect.Type applyEffect, int effectDuration, int effectValue,
            boolean hitsAllEnemies) {
        super(name, description, manaCost, maxCooldown, SkillType.PHYSICAL, requiredLevel);
        this.damageMultiplier = damageMultiplier;
        this.applyEffect = applyEffect;
        this.effectDuration = effectDuration;
        this.effectValue = effectValue;
        this.hitsAllEnemies = hitsAllEnemies;
    }

    @Override
    public String execute(Entity user, Entity target) {
        if (!isReady()) {
            return "❌ " + name + " masih cooldown (" + currentCooldown + " giliran)!";
        }
        if (!consumeMana(user)) {
            return "❌ Mana tidak cukup untuk " + name + "! (Butuh " + manaCost + " MP)";
        }

        int rawDamage = (int) (user.getStats().getTotalAttack() * damageMultiplier);
        int actualDmg = target.getStats().receiveDamage(rawDamage);
        triggerCooldown();

        StringBuilder result = new StringBuilder();
        result.append(String.format("  ⚔ %s menggunakan [%s]!\n", user.getName(), name));
        result.append(String.format("  → %s menerima %d damage fisik!", target.getName(), actualDmg));

        // Terapkan status efek tambahan (jika ada)
        if (applyEffect != null && Math.random() < 0.6) {
            StatusEffect se = new StatusEffect(applyEffect, effectDuration, effectValue);
            target.applyStatusEffect(se);
            result.append("\n  + " + se.getDisplayName() + " diterapkan!");
        }
        return result.toString();
    }

    @Override
    public String getIcon() {
        return "⚔";
    }

    // ── Koleksi skill fisik siap pakai ─────────────
    public static PhysicalSkill powerStrike() {
        return new PhysicalSkill("Power Strike", "Serangan keras 1.5x", 8, 1, 1,
                1.5, null, 0, 0, false);
    }

    public static PhysicalSkill whirlwind() {
        return new PhysicalSkill("Whirlwind", "Serangan berputar 1.2x + Luka", 12, 2, 3,
                1.2, StatusEffect.Type.BLEED, 3, 8, false);
    }

    public static PhysicalSkill shieldBash() {
        return new PhysicalSkill("Shield Bash", "Serang + Stun 1 giliran", 15, 3, 5,
                1.1, StatusEffect.Type.STUN, 1, 0, false);
    }

    public static PhysicalSkill crushingBlow() {
        return new PhysicalSkill("Crushing Blow", "Pukulan hancur 2.0x", 20, 3, 8,
                2.0, StatusEffect.Type.WEAKEN, 2, 5, false);
    }

    public static PhysicalSkill multiArrow() {
        return new PhysicalSkill("Multi Arrow", "Tembak 3 panah 0.8x tiap", 18, 2, 4,
                0.8 * 3, null, 0, 0, false);
    }

    public static PhysicalSkill assassinate() {
        return new PhysicalSkill("Assassinate", "Serangan mematikan 3.0x", 30, 5, 12,
                3.0, StatusEffect.Type.BLEED, 4, 12, false);
    }
}
