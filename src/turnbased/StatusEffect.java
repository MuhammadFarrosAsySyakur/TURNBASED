package turnbased;

public class StatusEffect {

    // ── Enum tipe efek ────────────────────────────
    public enum Type {
        // Negatif (Debuff)
        POISON("☠ Racun", true, "Menguras HP tiap giliran"),
        BURN("🔥 Bakar", true, "Damage api tiap giliran + kurangi DEF"),
        FREEZE("❄ Beku", true, "Lewati giliran"),
        STUN("⚡ Stun", true, "Tidak bisa bertindak"),
        BLEED("🩸 Luka", true, "Kehilangan HP tiap giliran"),
        WEAKEN("↓ Lemah", true, "ATK berkurang"),
        SLOW("🐢 Lambat", true, "SPD berkurang"),
        // Positif (Buff)
        SHIELD("🛡 Perisai", false, "Mengurangi damage masuk"),
        RAGE("⚔ Amuk", false, "ATK meningkat"),
        REGEN("💚 Pulih", false, "Memulihkan HP tiap giliran"),
        HASTE("💨 Cepat", false, "SPD meningkat"),
        BARRIER("🔮 Barier", false, "Menyerap damage satu kali");

        final String displayName;
        final boolean isNegative;
        final String description;

        Type(String displayName, boolean isNegative, String description) {
            this.displayName = displayName;
            this.isNegative = isNegative;
            this.description = description;
        }
    }

    // ── Field ─────────────────────────────────────
    private final Type type;
    private int duration;  // sisa giliran efek aktif
    private final int value;     // damage/heal/bonus per tick

    // ── Constructor ───────────────────────────────
    public StatusEffect(Type type, int duration, int value) {
        this.type = type;
        this.duration = duration;
        this.value = value;
    }

    // ── Menerapkan efek ke Stats target ───────────
    /**
     * Dipanggil tiap awal giliran entity yang terkena.
     *
     * @return pesan naratif efek yang terjadi
     */
    public String applyEffect(Stats targetStats, String targetName) {
        if (duration <= 0) {
            return "";
        }
        duration--;

        switch (type) {
            case POISON:
                int poisonDmg = targetStats.receivePureDamage(value);
                return String.format("  %s terkena %s → -%d HP!", targetName, type.displayName, poisonDmg);

            case BURN:
                int burnDmg = targetStats.receivePureDamage(value);
                targetStats.addDefenseBonus(-2);
                return String.format("  %s terbakar %s → -%d HP, DEF-2!", targetName, type.displayName, burnDmg);

            case BLEED:
                int bleedDmg = targetStats.receivePureDamage(value);
                return String.format("  %s berdarah %s → -%d HP!", targetName, type.displayName, bleedDmg);

            case FREEZE:
            case STUN:
                return String.format("  %s terkena %s → giliran dilewati!", targetName, type.displayName);

            case WEAKEN:
                targetStats.addAttackBonus(-value);
                return String.format("  %s %s → ATK -%d!", targetName, type.displayName, value);

            case SLOW:
                targetStats.addSpeedBonus(-value);
                return String.format("  %s %s → SPD -%d!", targetName, type.displayName, value);

            case REGEN:
                int healed = targetStats.heal(value);
                return String.format("  %s %s → +%d HP!", targetName, type.displayName, healed);

            case SHIELD:
                targetStats.addDefenseBonus(value);
                return String.format("  %s %s → DEF +%d!", targetName, type.displayName, value);

            case RAGE:
                targetStats.addAttackBonus(value);
                return String.format("  %s %s → ATK +%d!", targetName, type.displayName, value);

            case HASTE:
                targetStats.addSpeedBonus(value);
                return String.format("  %s %s → SPD +%d!", targetName, type.displayName, value);

            case BARRIER:
                return String.format("  %s %s aktif!", targetName, type.displayName);

            default:
                return "";
        }
    }

    /**
     * Cek apakah entity bisa bertindak (FREEZE/STUN mencegah aksi)
     */
    public boolean preventsAction() {
        return (type == Type.FREEZE || type == Type.STUN) && duration > 0;
    }

    // ── Status ────────────────────────────────────
    public boolean isExpired() {
        return duration <= 0;
    }

    public Type getType() {
        return type;
    }

    public int getDuration() {
        return duration;
    }

    public int getValue() {
        return value;
    }

    public String getDisplayName() {
        return type.displayName;
    }

    public boolean isNegative() {
        return type.isNegative;
    }

    @Override
    public String toString() {
        return String.format("%s (%d giliran)", type.displayName, duration);
    }
}
