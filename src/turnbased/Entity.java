package turnbased;

public abstract class Entity {

    // ── Core fields ───────────────────────────────
    protected final String name;
    protected final Stats stats;
    protected final java.util.List<Skill> skills;
    protected final java.util.List<StatusEffect> activeEffects;
    protected boolean defending;  // sedang bertahan
    protected boolean skipTurn;   // difreeze/stun

    // ── Constructor ───────────────────────────────
    public Entity(String name, Stats stats) {
        this.name = name;
        this.stats = stats;
        this.skills = new java.util.ArrayList<>();
        this.activeEffects = new java.util.ArrayList<>();
        this.defending = false;
        this.skipTurn = false;
    }

    // ── Abstract — subclass harus implementasi ────
    /**
     * Deskripsi kelas/tipe entity
     */
    public abstract String getEntityType();

    /**
     * Pilih aksi saat giliran (untuk Enemy: AI; Player: input)
     */
    public abstract String getDisplayInfo();

    // ── Status Effect Management ──────────────────
    /**
     * Tambah status efek. Jika efek sejenis sudah ada, perbarui durasi (tidak
     * stack, ambil yang lebih lama).
     */
    public void applyStatusEffect(StatusEffect newEffect) {
        for (StatusEffect existing : activeEffects) {
            if (existing.getType() == newEffect.getType()) {
                // Tidak di-stack — perpanjang durasi jika lebih lama
                return;
            }
        }
        activeEffects.add(newEffect);
    }

    /**
     * Hapus efek berdasarkan tipe (Antidote, dll).
     */
    public void removeStatusEffect(StatusEffect.Type type) {
        activeEffects.removeIf(e -> e.getType() == type);
    }

    /**
     * Proses semua efek aktif awal giliran. Return: semua pesan efek yang
     * terjadi. Efek yang habis durasi dihapus otomatis.
     */
    public java.util.List<String> processStatusEffects() {
        java.util.List<String> messages = new java.util.ArrayList<>();
        java.util.List<StatusEffect> toRemove = new java.util.ArrayList<>();

        for (StatusEffect effect : activeEffects) {
            String msg = effect.applyEffect(stats, name);
            if (!msg.isEmpty()) {
                messages.add(msg);
            }

            // Cek apakah efek ini memblokir aksi
            if (effect.preventsAction()) {
                skipTurn = true;
            }

            if (effect.isExpired()) {
                toRemove.add(effect);
            }
        }
        activeEffects.removeAll(toRemove);
        return messages;
    }

    public boolean hasStatusEffect(StatusEffect.Type type) {
        return activeEffects.stream().anyMatch(e -> e.getType() == type);
    }

    /**
     * Bersihkan semua status efek (end of battle).
     */
    public void clearAllEffects() {
        activeEffects.clear();
        stats.resetBonuses();
        defending = false;
        skipTurn = false;
    }

    // ── Skill Management ──────────────────────────
    public void addSkill(Skill skill) {
        if (!skills.contains(skill)) {
            skills.add(skill);
        }
    }

    public Skill getSkill(int index) {
        return (index >= 0 && index < skills.size()) ? skills.get(index) : null;
    }

    /**
     * Kurangi cooldown semua skill (dipanggil tiap giliran).
     */
    public void tickSkillCooldowns() {
        for (Skill s : skills) {
            s.reduceCooldown();
        }
    }

    // ── Pertahanan ────────────────────────────────
    /**
     * Aktifkan mode Defend: DEF naik 50% satu giliran.
     */
    public String defend() {
        defending = true;
        int defBonus = stats.getTotalDefense() / 2;
        stats.addDefenseBonus(defBonus);
        return String.format("  🛡 %s bersiap bertahan! DEF +%d satu giliran!", name, defBonus);
    }

    public void resetDefend() {
        if (defending) {
            int defBonus = stats.getTotalDefense() / 3;
            stats.addDefenseBonus(-defBonus);
            defending = false;
        }
    }

    // ── Display skills ────────────────────────────
    public void displaySkills() {
        System.out.println("  ═══════════ SKILL ═══════════");
        if (skills.isEmpty()) {
            System.out.println("  (Tidak ada skill)");
            return;
        }
        for (int i = 0; i < skills.size(); i++) {
            Skill s = skills.get(i);
            String cd = s.isReady() ? "✅" : "⏳" + s.getCurrentCooldown();
            System.out.printf("  [%d] %s %-18s | MP:%-3d | %s%n",
                    i + 1, cd, s.getName(), s.getManaCost(), s.getDescription());
        }
    }

    // ── Status display ────────────────────────────
    public void displayStatusEffects() {
        if (activeEffects.isEmpty()) {
            return;
        }
        System.out.print("  Efek: ");
        for (StatusEffect e : activeEffects) {
            System.out.print(e + " | ");
        }
        System.out.println();
    }

    // ── Getters ───────────────────────────────────
    public String getName() {
        return name;
    }

    public Stats getStats() {
        return stats;
    }

    public java.util.List<Skill> getSkills() {
        return skills;
    }

    public java.util.List<StatusEffect> getActiveEffects() {
        return activeEffects;
    }

    public boolean isAlive() {
        return !stats.isDead();
    }

    public boolean isDefending() {
        return defending;
    }

    public boolean shouldSkipTurn() {
        return skipTurn;
    }

    public void setSkipTurn(boolean v) {
        skipTurn = v;
    }
}
