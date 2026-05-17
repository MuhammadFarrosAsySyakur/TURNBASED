package turnbased;

class MagicSkill extends Skill {

    private final int baseDamage;
    private final double scalingFactor;   // skala dari ATK penyihir
    private final StatusEffect.Type applyEffect;
    private final int effectDuration;
    private final int effectValue;
    private final boolean isHeal;          // true = skill penyembuhan

    public MagicSkill(String name, String description, int manaCost,
            int maxCooldown, int requiredLevel,
            int baseDamage, double scalingFactor,
            StatusEffect.Type applyEffect, int effectDuration, int effectValue,
            boolean isHeal) {
        super(name, description, manaCost, maxCooldown, SkillType.MAGIC, requiredLevel);
        this.baseDamage = baseDamage;
        this.scalingFactor = scalingFactor;
        this.applyEffect = applyEffect;
        this.effectDuration = effectDuration;
        this.effectValue = effectValue;
        this.isHeal = isHeal;
    }

    @Override
    public String execute(Entity user, Entity target) {
        if (!isReady()) {
            return "❌ " + name + " masih cooldown!";
        }
        if (!consumeMana(user)) {
            return "❌ Mana tidak cukup! (Butuh " + manaCost + " MP)";
        }

        triggerCooldown();
        StringBuilder result = new StringBuilder();
        result.append(String.format("  🔮 %s menggunakan [%s]!\n", user.getName(), name));

        if (isHeal) {
            // Skill penyembuhan
            int healAmt = baseDamage + (int) (user.getStats().getTotalAttack() * scalingFactor);
            int healed = user.getStats().heal(healAmt);
            result.append(String.format("  → %s memulihkan %d HP!", user.getName(), healed));
        } else {
            // Skill damage magis (IGNORE defense)
            int magicDmg = baseDamage + (int) (user.getStats().getTotalAttack() * scalingFactor);
            int actual = target.getStats().receivePureDamage(magicDmg);
            result.append(String.format("  → %s menerima %d magic damage!", target.getName(), actual));
        }

        if (applyEffect != null) {
            StatusEffect se = new StatusEffect(applyEffect, effectDuration, effectValue);
            target.applyStatusEffect(se);
            result.append("\n  + " + se.getDisplayName() + " diterapkan!");
        }
        return result.toString();
    }

    @Override
    public String getIcon() {
        return "🔮";
    }

    // ── Koleksi skill sihir ───────────────────────
    public static MagicSkill fireball() {
        return new MagicSkill("Fireball", "Bola api — magic damage + Bakar", 15, 1, 1,
                25, 0.8, StatusEffect.Type.BURN, 2, 10, false);
    }

    public static MagicSkill iceSpike() {
        return new MagicSkill("Ice Spike", "Paku es — magic damage + Beku", 18, 2, 3,
                35, 0.9, StatusEffect.Type.FREEZE, 1, 0, false);
    }

    public static MagicSkill thunderbolt() {
        return new MagicSkill("Thunderbolt", "Petir — magic damage besar + Stun", 25, 3, 6,
                55, 1.2, StatusEffect.Type.STUN, 1, 0, false);
    }

    public static MagicSkill healingLight() {
        return new MagicSkill("Healing Light", "Sinar pemulihan — pulihkan HP", 20, 2, 2,
                40, 0.5, null, 0, 0, true);
    }

    public static MagicSkill meteorStrike() {
        return new MagicSkill("Meteor Strike", "Meteor — magic damage masif", 40, 5, 15,
                120, 2.0, StatusEffect.Type.BURN, 3, 15, false);
    }

    public static MagicSkill poisonCloud() {
        return new MagicSkill("Poison Cloud", "Awan racun — poison parah", 22, 3, 8,
                20, 0.4, StatusEffect.Type.POISON, 5, 15, false);
    }
}
