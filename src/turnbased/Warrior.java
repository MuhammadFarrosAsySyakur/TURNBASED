package turnbased;

class Warrior extends Player {

    private int skillCheckLevel = 3; // level berikutnya cek unlock

    public Warrior(String name) {
        super(name, "Warrior", "Pejuang tangguh — HP & DEF tinggi, ahli senjata berat",
                new Stats(180, 50, 25, 18, 12));

        // Skill awal Warrior
        addSkill(PhysicalSkill.powerStrike());
        addSkill(BuffSkill.battleCry());
        addSkill(PassiveSkill.counterAttack());

        // Senjata awal
        equipWeapon(getStarterWeapon());
    }

    @Override
    public Weapon getStarterWeapon() {
        return Sword.ironSword();
    }

    @Override
    protected int getHpPerLevel() {
        return 20;
    }

    @Override
    protected int getMpPerLevel() {
        return 5;
    }

    @Override
    protected int getAtkPerLevel() {
        return 4;
    }

    @Override
    protected int getDefPerLevel() {
        return 3;
    }

    @Override
    protected int getSpdPerLevel() {
        return 1;
    }

    /**
     * METODE: checkSkillUnlock Warrior membuka skill baru setiap kelipatan
     * level tertentu.
     */
    @Override
    protected Skill checkSkillUnlock() {
        switch (level) {
            case 3:
                return PhysicalSkill.whirlwind();
            case 5:
                return BuffSkill.ironSkin();
            case 8:
                return PhysicalSkill.shieldBash();
            case 12:
                return PhysicalSkill.crushingBlow();
            case 18:
                return PassiveSkill.lastStand();
            default:
                return null;
        }
    }

    @Override
    public String getEntityType() {
        return "Warrior";
    }
}
