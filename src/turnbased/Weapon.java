package turnbased;

public abstract class Weapon extends Item {

    public enum WeaponType {
        SWORD, STAFF, BOW, DAGGER, HAMMER
    }

    protected final int attackBonus;
    protected final int defenseBonus;
    protected final WeaponEffect effect;
    protected final WeaponType weaponType;
    protected final int requiredLevel;

    public Weapon(String name, String description, int sellValue,
            int attackBonus, int defenseBonus,
            WeaponEffect effect, WeaponType weaponType, int requiredLevel) {
        super(name, description, sellValue, ItemType.WEAPON);
        this.attackBonus = attackBonus;
        this.defenseBonus = defenseBonus;
        this.effect = effect;
        this.weaponType = weaponType;
        this.requiredLevel = requiredLevel;
    }

    /**
     * Hitung damage berdasarkan stats penyerang
     */
    public abstract int calculateDamage(Stats attackerStats);

    /**
     * Nama tipe senjata untuk tampilan
     */
    public abstract String getWeaponTypeName();

    /**
     * Terapkan WeaponEffect ke target (jika terpicu)
     */
    public String applyWeaponEffect(Entity target) {
        if (effect == WeaponEffect.NONE || !effect.isTriggered()) {
            return "";
        }

        switch (effect) {
            case POISON_ON_HIT:
                target.applyStatusEffect(new StatusEffect(StatusEffect.Type.POISON, effect.duration, 8));
                return "  ☠ Senjata meracuni " + target.getName() + "!";
            case BURN_ON_HIT:
                target.applyStatusEffect(new StatusEffect(StatusEffect.Type.BURN, effect.duration, 10));
                return "  🔥 Senjata membakar " + target.getName() + "!";
            case STUN_ON_HIT:
                target.applyStatusEffect(new StatusEffect(StatusEffect.Type.STUN, effect.duration, 0));
                return "  ⚡ Senjata memingsankan " + target.getName() + "!";
            case BLEED_ON_HIT:
                target.applyStatusEffect(new StatusEffect(StatusEffect.Type.BLEED, effect.duration, 6));
                return "  🩸 Senjata melukai " + target.getName() + "!";
            case FREEZE_ON_HIT:
                target.applyStatusEffect(new StatusEffect(StatusEffect.Type.FREEZE, effect.duration, 0));
                return "  ❄ Senjata membekukan " + target.getName() + "!";
            default:
                return "";
        }
    }

    @Override
    public boolean isConsumable() {
        return false;
    }

    @Override
    public String use(Entity t) {
        return "Gunakan di slot senjata.";
    }

    public int getAttackBonus() {
        return attackBonus;
    }

    public int getDefenseBonus() {
        return defenseBonus;
    }

    public WeaponEffect getEffect() {
        return effect;
    }

    public WeaponType getWeaponType() {
        return weaponType;
    }

    public int getRequiredLevel() {
        return requiredLevel;
    }

    @Override
    public String toString() {
        return String.format("%-18s | ATK+%2d DEF+%d | Efek: %-22s | Lv.%d",
                name, attackBonus, defenseBonus, effect.displayName, requiredLevel);
    }
}
