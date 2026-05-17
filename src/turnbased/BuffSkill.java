package turnbased;

class BuffSkill extends Skill {

    private final boolean isBuff;           // true=buff self, false=debuff enemy
    private final StatusEffect.Type effectType;
    private final int effectDuration;
    private final int effectValue;

    public BuffSkill(String name, String description, int manaCost,
            int maxCooldown, int requiredLevel,
            boolean isBuff, StatusEffect.Type effectType,
            int effectDuration, int effectValue) {
        super(name, description, manaCost, maxCooldown,
                isBuff ? SkillType.BUFF : SkillType.DEBUFF, requiredLevel);
        this.isBuff = isBuff;
        this.effectType = effectType;
        this.effectDuration = effectDuration;
        this.effectValue = effectValue;
    }

    @Override
    public String execute(Entity user, Entity target) {
        if (!isReady()) {
            return "❌ " + name + " masih cooldown!";
        }
        if (!consumeMana(user)) {
            return "❌ Mana tidak cukup!";
        }
        triggerCooldown();

        Entity recipient = isBuff ? user : target;
        StatusEffect se = new StatusEffect(effectType, effectDuration, effectValue);
        recipient.applyStatusEffect(se);

        String tag = isBuff ? "🔺 BUFF" : "🔻 DEBUFF";
        return String.format("  %s %s menggunakan [%s]!\n  → %s mendapat %s (%d giliran)!",
                tag, user.getName(), name, recipient.getName(), se.getDisplayName(), effectDuration);
    }

    @Override
    public String getIcon() {
        return isBuff ? "🔺" : "🔻";
    }

    // ── Koleksi skill buff/debuff ─────────────────
    public static BuffSkill battleCry() {
        return new BuffSkill("Battle Cry", "ATK sendiri naik 3 giliran", 12, 3, 2,
                true, StatusEffect.Type.RAGE, 3, 15);
    }

    public static BuffSkill ironSkin() {
        return new BuffSkill("Iron Skin", "DEF sendiri naik 4 giliran", 15, 4, 4,
                true, StatusEffect.Type.SHIELD, 4, 12);
    }

    public static BuffSkill regeneration() {
        return new BuffSkill("Regeneration", "Pulihkan HP tiap giliran", 18, 4, 6,
                true, StatusEffect.Type.REGEN, 4, 20);
    }

    public static BuffSkill curse() {
        return new BuffSkill("Curse", "ATK musuh berkurang", 10, 2, 3,
                false, StatusEffect.Type.WEAKEN, 3, 10);
    }

    public static BuffSkill slowHex() {
        return new BuffSkill("Slow Hex", "SPD musuh berkurang", 12, 3, 5,
                false, StatusEffect.Type.SLOW, 3, 8);
    }
}
