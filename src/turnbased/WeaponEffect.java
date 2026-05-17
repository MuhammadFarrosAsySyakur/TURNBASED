package turnbased;

public enum WeaponEffect {
    NONE("Tidak ada", 0, 0),
    POISON_ON_HIT("Racun saat serang", 25, 3), // 25% chance, 3 turn
    BURN_ON_HIT("Bakar saat serang", 20, 3),
    STUN_ON_HIT("Stun saat serang", 15, 1),
    LIFESTEAL("Serap Jiwa", 30, 0), // 30% damage diserap jadi HP
    BLEED_ON_HIT("Luka saat serang", 35, 2),
    FREEZE_ON_HIT("Beku saat serang", 10, 2);

    final String displayName;
    final int triggerRate;  // % peluang efek aktif
    final int duration;     // giliran efek (0 = instant)

    WeaponEffect(String displayName, int triggerRate, int duration) {
        this.displayName = displayName;
        this.triggerRate = triggerRate;
        this.duration = duration;
    }

    /**
     * Cek apakah efek terpicu berdasarkan triggerRate
     */
    public boolean isTriggered() {
        return triggerRate > 0 && Math.random() * 100 < triggerRate;
    }
}
