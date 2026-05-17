package turnbased;

public class Stats {

    // ── Atribut ──────────────────────────────────
    private int maxHp;
    private int currentHp;
    private int maxMana;
    private int currentMana;
    private int attack;
    private int defense;
    private int speed;

    // ── Bonus sementara (dari Buff/Debuff/Terrain) ─
    private int attackBonus;
    private int defenseBonus;
    private int speedBonus;

    // ── Constructor utama ─────────────────────────
    public Stats(int maxHp, int maxMana, int attack, int defense, int speed) {
        this.maxHp = maxHp;
        this.currentHp = maxHp;
        this.maxMana = maxMana;
        this.currentMana = maxMana;
        this.attack = attack;
        this.defense = defense;
        this.speed = speed;
        this.attackBonus = 0;
        this.defenseBonus = 0;
        this.speedBonus = 0;
    }

    /**
     * Copy Constructor — dipakai Entity untuk meng-clone Stats
     */
    public Stats(Stats other) {
        this.maxHp = other.maxHp;
        this.currentHp = other.currentHp;
        this.maxMana = other.maxMana;
        this.currentMana = other.currentMana;
        this.attack = other.attack;
        this.defense = other.defense;
        this.speed = other.speed;
        this.attackBonus = other.attackBonus;
        this.defenseBonus = other.defenseBonus;
        this.speedBonus = other.speedBonus;
    }

    // ── Metode Damage & Heal ───────────────────────
    /**
     * Kurangi HP. Defense + bonus mengurangi damage masuk. Minimum damage = 1
     * agar selalu ada efek.
     *
     * @return damage aktual yang diterapkan
     */
    public int receiveDamage(int rawDamage) {
        int totalDefense = defense + defenseBonus;
        int actualDamage = Math.max(1, rawDamage - totalDefense);
        currentHp = Math.max(0, currentHp - actualDamage);
        return actualDamage;
    }

    /**
     * Kurangi HP langsung tanpa dikurangi defense (damage murni)
     */
    public int receivePureDamage(int damage) {
        int actual = Math.max(1, damage);
        currentHp = Math.max(0, currentHp - actual);
        return actual;
    }

    /**
     * Pulihkan HP, tidak melebihi maxHp
     */
    public int heal(int amount) {
        int before = currentHp;
        currentHp = Math.min(maxHp, currentHp + amount);
        return currentHp - before;
    }

    /**
     * Gunakan Mana, return false jika tidak cukup
     */
    public boolean useMana(int cost) {
        if (currentMana < cost) {
            return false;
        }
        currentMana -= cost;
        return true;
    }

    /**
     * Pulihkan Mana
     */
    public void restoreMana(int amount) {
        currentMana = Math.min(maxMana, currentMana + amount);
    }

    // ── Getter Computed ───────────────────────────
    public int getTotalAttack() {
        return attack + attackBonus;
    }

    public int getTotalDefense() {
        return defense + defenseBonus;
    }

    public int getTotalSpeed() {
        return speed + speedBonus;
    }

    public boolean isDead() {
        return currentHp <= 0;
    }

    public double getHpPercent() {
        return (double) currentHp / maxHp * 100.0;
    }

    // ── HP Bar visual (20 char) ───────────────────
    public String getHpBar() {
        int filled = (int) (getHpPercent() / 5);
        StringBuilder bar = new StringBuilder("[");
        for (int i = 0; i < 20; i++) {
            bar.append(i < filled ? "█" : "░");
        }
        bar.append("]");
        return bar.toString();
    }

    public String getManaBar() {
        int filled = maxMana > 0 ? (int) ((double) currentMana / maxMana * 20) : 0;
        StringBuilder bar = new StringBuilder("[");
        for (int i = 0; i < 20; i++) {
            bar.append(i < filled ? "▓" : "░");
        }
        bar.append("]");
        return bar.toString();
    }

    // ── Getters & Setters ─────────────────────────
    public int getMaxHp() {
        return maxHp;
    }

    public int getCurrentHp() {
        return currentHp;
    }

    public int getMaxMana() {
        return maxMana;
    }

    public int getCurrentMana() {
        return currentMana;
    }

    public int getAttack() {
        return attack;
    }

    public int getDefense() {
        return defense;
    }

    public int getSpeed() {
        return speed;
    }

    public void setMaxHp(int v) {
        this.maxHp = v;
    }

    public void setCurrentHp(int v) {
        this.currentHp = Math.min(v, maxHp);
    }

    public void setMaxMana(int v) {
        this.maxMana = v;
    }

    public void setAttack(int v) {
        this.attack = v;
    }

    public void setDefense(int v) {
        this.defense = v;
    }

    public void setSpeed(int v) {
        this.speed = v;
    }

    public void addAttackBonus(int v) {
        this.attackBonus += v;
    }

    public void addDefenseBonus(int v) {
        this.defenseBonus += v;
    }

    public void addSpeedBonus(int v) {
        this.speedBonus += v;
    }

    public void resetBonuses() {
        attackBonus = defenseBonus = speedBonus = 0;
    }

    @Override
    public String toString() {
        return String.format(
                "HP:%d/%d | MP:%d/%d | ATK:%d | DEF:%d | SPD:%d",
                currentHp, maxHp, currentMana, maxMana,
                getTotalAttack(), getTotalDefense(), getTotalSpeed()
        );
    }
}
