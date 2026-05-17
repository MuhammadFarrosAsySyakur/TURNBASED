package turnbased;

public class Staff extends Weapon {

    private final int magicBonus; // bonus khusus damage magis

    public Staff(String name, int atkBonus, int magicBonus, WeaponEffect effect, int reqLv) {
        super(name,
                "Tongkat - memperkuat skill magis",
                atkBonus * 8,
                atkBonus, 0, effect,
                Weapon.WeaponType.STAFF, reqLv);
        this.magicBonus = magicBonus;
    }

    /**
     * METODE: calculateDamage Damage tongkat menggabungkan ATK + magicBonus
     * Tipe: Mixed damage (Physical + Magic)
     */
    @Override
    public int calculateDamage(Stats attackerStats) {
        double base = (attackerStats.getTotalAttack() + attackBonus) * 0.6
                + magicBonus * 1.4;
        return (int) Math.max(1, base * (0.9 + Math.random() * 0.2));
    }

    @Override
    public String getWeaponTypeName() {
        return "🪄 Tongkat";
    }

    public int getMagicBonus() {
        return magicBonus;
    }

    // ── Factory ───────────────────────────────────
    public static Staff woodStaff() {
        return new Staff("Wood Staff", 4, 12, WeaponEffect.NONE, 1);
    }

    public static Staff iceWand() {
        return new Staff("Ice Wand", 6, 20, WeaponEffect.FREEZE_ON_HIT, 5);
    }

    public static Staff thunderStaff() {
        return new Staff("Thunder Staff", 8, 28, WeaponEffect.STUN_ON_HIT, 10);
    }

    public static Staff voidScepter() {
        return new Staff("Void Scepter", 12, 40, WeaponEffect.POISON_ON_HIT, 20);
    }
}
