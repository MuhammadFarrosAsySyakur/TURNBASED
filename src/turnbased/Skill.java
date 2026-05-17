package turnbased;
public abstract class Skill {
 
    // ── Enum tipe skill ───────────────────────────
    public enum SkillType { PHYSICAL, MAGIC, BUFF, DEBUFF, PASSIVE }
 
    // ── Field ─────────────────────────────────────
    protected final String    name;
    protected final String    description;
    protected final int       manaCost;
    protected final int       maxCooldown;     // CD setelah dipakai
    protected       int       currentCooldown; // 0 = siap pakai
    protected final SkillType skillType;
    protected final int       requiredLevel;   // Level minimum unlock
 
    // ── Constructor ───────────────────────────────
    public Skill(String name, String description, int manaCost,
                 int maxCooldown, SkillType skillType, int requiredLevel) {
        this.name            = name;
        this.description     = description;
        this.manaCost        = manaCost;
        this.maxCooldown     = maxCooldown;
        this.currentCooldown = 0;
        this.skillType       = skillType;
        this.requiredLevel   = requiredLevel;
    }
 
    // ── Abstract — wajib diimplementasi subclass ──
    /** Eksekusi skill. Return pesan naratif hasil. */
    public abstract String execute(Entity user, Entity target);
 
    /** Ikon skill untuk UI */
    public abstract String getIcon();
 
    // ── Cooldown management ───────────────────────
    public boolean isReady()      { return currentCooldown == 0; }
    public void    triggerCooldown() { currentCooldown = maxCooldown; }
    public void    reduceCooldown()  { if (currentCooldown > 0) currentCooldown--; }
    public void    resetCooldown()   { currentCooldown = 0; }
 
    /** Cek & gunakan mana. Return false jika gagal. */
    protected boolean consumeMana(Entity user) {
        return user.getStats().useMana(manaCost);
    }
 
    // ── Getters ───────────────────────────────────
    public String    getName()           { return name; }
    public String    getDescription()    { return description; }
    public int       getManaCost()       { return manaCost; }
    public int       getMaxCooldown()    { return maxCooldown; }
    public int       getCurrentCooldown(){ return currentCooldown; }
    public SkillType getSkillType()      { return skillType; }
    public int       getRequiredLevel()  { return requiredLevel; }
 
    @Override
    public String toString() {
        String cdInfo = currentCooldown > 0 ? "[CD:" + currentCooldown + "]" : "[Siap]";
        return String.format("%-20s | MP:%-3d | %s | %s", name, manaCost, cdInfo, description);
    }
}