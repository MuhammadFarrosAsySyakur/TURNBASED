package turnbased;

class EnemyAI {

    /**
     * METODE UTAMA: selectAction Mengembalikan string aksi yang akan dilakukan.
     * Format return: "ATTACK" — serangan biasa "SKILL_n" — gunakan skill index
     * n "DEFEND" — bertahan
     */
    public String selectAction(Enemy enemy, Player target) {
        double hpPercent = enemy.getStats().getHpPercent();
        boolean hasSkills = !enemy.getSkills().isEmpty();

        // === Prioritas 1: Gunakan skill saat HP kritis (<30%)
        if (hpPercent < 30 && hasSkills) {
            String skillAction = findDefensiveSkill(enemy);
            if (skillAction != null) {
                return skillAction;
            }
        }

        // === Prioritas 2: Gunakan skill ofensif (40% peluang)
        if (hasSkills && Math.random() < 0.40) {
            String skillAction = findOffensiveSkill(enemy);
            if (skillAction != null) {
                return skillAction;
            }
        }

        // === Prioritas 3: Bertahan jika HP sangat rendah
        if (hpPercent < 20 && Math.random() < 0.3) {
            return "DEFEND";
        }

        // === Default: serangan biasa
        return "ATTACK";
    }

    /**
     * Cari skill defensif (buff/heal) yang siap pakai.
     */
    private String findDefensiveSkill(Enemy enemy) {
        java.util.List<Skill> skills = enemy.getSkills();
        for (int i = 0; i < skills.size(); i++) {
            Skill s = skills.get(i);
            if (s.isReady() && s.getSkillType() == Skill.SkillType.BUFF) {
                if (enemy.getStats().getCurrentMana() >= s.getManaCost()) {
                    return "SKILL_" + i;
                }
            }
        }
        return null;
    }

    /**
     * Cari skill ofensif (physical/magic/debuff) yang siap pakai.
     */
    private String findOffensiveSkill(Enemy enemy) {
        java.util.List<Skill> skills = enemy.getSkills();
        // Acak urutan agar tidak selalu skill pertama
        java.util.List<Integer> indices = new java.util.ArrayList<>();
        for (int i = 0; i < skills.size(); i++) {
            indices.add(i);
        }
        java.util.Collections.shuffle(indices);

        for (int idx : indices) {
            Skill s = skills.get(idx);
            if (s.isReady()
                    && s.getSkillType() != Skill.SkillType.PASSIVE
                    && enemy.getStats().getCurrentMana() >= s.getManaCost()) {
                return "SKILL_" + idx;
            }
        }
        return null;
    }
}
