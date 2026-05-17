package turnbased;

class Boss extends Enemy {

    private int phase;           // 1 atau 2
    private final String phaseMsg;        // pesan phase 2
    private boolean phase2Triggered;

    public Boss(String name, String description, Stats stats,
            int expReward, int goldReward, String phaseMsg) {
        super(name, description, stats, EnemyType.BOSS, expReward, goldReward);
        this.phase = 1;
        this.phaseMsg = phaseMsg;
        this.phase2Triggered = false;
    }

    /**
     * METODE: checkPhaseTransition Dipanggil BattleSystem tiap akhir giliran
     * musuh. Return pesan phase change, atau null jika belum.
     */
    public String checkPhaseTransition() {
        if (!phase2Triggered && stats.getHpPercent() < 50) {
            phase2Triggered = true;
            phase = 2;
            // Boost stats phase 2
            stats.addAttackBonus(15);
            stats.addDefenseBonus(8);
            stats.addSpeedBonus(5);
            return "\n  ╔══════════ ⚠ PHASE 2! ══════════╗\n"
                    + "  ║  " + name + " " + phaseMsg + "\n"
                    + "  ║  ATK+15 | DEF+8 | SPD+5!\n"
                    + "  ╚════════════════════════════════╝\n";
        }
        return null;
    }

    @Override
    public String selectAction(Player target) {
        // Phase 2: lebih agresif (60% skill rate)
        if (phase == 2 && !skills.isEmpty() && Math.random() < 0.60) {
            for (int i = 0; i < skills.size(); i++) {
                Skill s = skills.get(i);
                if (s.isReady() && stats.getCurrentMana() >= s.getManaCost()) {
                    return "SKILL_" + i;
                }
            }
        }
        return super.selectAction(target);
    }

    public int getPhase() {
        return phase;
    }

    // ── Boss Factory ─────────────────────────────
    public static Boss forestGuardian() {
        Boss b = new Boss("Forest Guardian",
                "Wali hutan kuno yang murka",
                new Stats(400, 80, 45, 20, 14),
                300, 150,
                "mengamuk! Kekuatan bertambah!");
        b.addSkill(PhysicalSkill.crushingBlow());
        b.addSkill(MagicSkill.poisonCloud());
        b.addSkill(BuffSkill.battleCry());
        b.addSkill(PhysicalSkill.whirlwind());
        b.addLoot(ConsumableItem.elixir());
        b.addLoot(Sword.flameSword());
        return b;
    }

    public static Boss caveDragon() {
        Boss b = new Boss("Cave Dragon",
                "Naga merah penghuni gua kuno",
                new Stats(600, 150, 65, 25, 16),
                500, 300,
                "memperlihatkan sayap api sejatinya!");
        b.addSkill(MagicSkill.fireball());
        b.addSkill(MagicSkill.meteorStrike());
        b.addSkill(PhysicalSkill.whirlwind());
        b.addSkill(MagicSkill.thunderbolt());
        b.addLoot(ConsumableItem.elixir());
        b.addLoot(Staff.thunderStaff());
        b.addLoot(Bow.poisonBow());
        return b;
    }

    public static Boss mountainKing() {
        Boss b = new Boss("Mountain King",
                "Raja golem pegunungan abadi",
                new Stats(800, 60, 80, 40, 10),
                700, 500,
                "memanggil kekuatan inti bumi!");
        b.addSkill(PhysicalSkill.crushingBlow());
        b.addSkill(BuffSkill.ironSkin());
        b.addSkill(PhysicalSkill.shieldBash());
        b.addSkill(MagicSkill.thunderbolt());
        b.addLoot(ConsumableItem.elixir());
        b.addLoot(Sword.excalibur());
        return b;
    }
}
