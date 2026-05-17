package turnbased;

public class Bow extends Weapon {

    private final int critRate; // % peluang critical hit

    public Bow(String name, int atkBonus, int critRate, WeaponEffect effect, int reqLv) {
        super(name,
                "Busur - serangan jarak jauh, peluang kritis tinggi",
                atkBonus * 9,
                atkBonus, 0, effect,
                Weapon.WeaponType.BOW, reqLv);
        this.critRate = critRate;
    }

    /**
     * METODE: calculateDamage Busur memiliki peluang critical (2x damage).
     * Tipe: Physical — Ranged damage
     */
    @Override
    public int calculateDamage(Stats attackerStats) {
        double base = attackerStats.getTotalAttack() + attackBonus;
        boolean isCrit = Math.random() * 100 < critRate;
        double multiplier = isCrit ? 2.0 : 1.0;
        if (isCrit) {
            System.out.println("  ✨ CRITICAL HIT!");
        }
        return (int) Math.max(1, base * multiplier * (0.85 + Math.random() * 0.3));
    }

    @Override
    public String getWeaponTypeName() {
        return "🏹 Busur";
    }

    public int getCritRate() {
        return critRate;
    }

    // ── Factory ───────────────────────────────────
    public static Bow shortBow() {
        return new Bow("Short Bow", 6, 15, WeaponEffect.NONE, 1);
    }

    public static Bow longBow() {
        return new Bow("Long Bow", 10, 20, WeaponEffect.BLEED_ON_HIT, 5);
    }

    public static Bow poisonBow() {
        return new Bow("Poison Bow", 14, 18, WeaponEffect.POISON_ON_HIT, 10);
    }

    public static Bow elvenBow() {
        return new Bow("Elven Bow", 20, 35, WeaponEffect.STUN_ON_HIT, 18);
    }

    public static Bow dragonBow() {
        return new Bow("Dragon Bow", 30, 40, WeaponEffect.BURN_ON_HIT, 25);
    }
}
