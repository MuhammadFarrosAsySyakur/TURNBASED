package turnbased;

public class Sword extends Weapon {

    public Sword(String name, int atkBonus, int defBonus, WeaponEffect effect, int reqLv) {
        super(name,
                "Pedang - damage fisik tinggi, sedikit bonus DEF",
                atkBonus * 10,
                atkBonus, defBonus, effect,
                Weapon.WeaponType.SWORD, reqLv);
    }

    /**
     * METODE: calculateDamage Damage pedang = (ATK total * 1.0) + bonus acak
     * ±10% Tipe: Physical damage
     */
    @Override
    public int calculateDamage(Stats attackerStats) {
        double base = attackerStats.getTotalAttack() + attackBonus;
        double variation = base * 0.1 * (Math.random() * 2 - 1); // ±10%
        return (int) Math.max(1, base + variation);
    }

    @Override
    public String getWeaponTypeName() {
        return "⚔ Pedang";
    }

    // ── Factory: koleksi pedang pre-built ─────────
    public static Sword ironSword() {
        return new Sword("Iron Sword", 8, 2, WeaponEffect.NONE, 1);
    }

    public static Sword steelSword() {
        return new Sword("Steel Sword", 15, 3, WeaponEffect.BLEED_ON_HIT, 5);
    }

    public static Sword flameSword() {
        return new Sword("Flame Sword", 20, 4, WeaponEffect.BURN_ON_HIT, 10);
    }

    public static Sword darkBlade() {
        return new Sword("Dark Blade", 28, 2, WeaponEffect.POISON_ON_HIT, 15);
    }

    public static Sword excalibur() {
        return new Sword("Excalibur", 40, 8, WeaponEffect.STUN_ON_HIT, 25);
    }
}
