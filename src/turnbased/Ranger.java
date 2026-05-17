package turnbased;

class Ranger extends Player {

    public Ranger(String name) {
        super(name, "Ranger", "Pemburu gesit — SPD & kritis tinggi, serangan jarak jauh",
                new Stats(130, 80, 20, 12, 22));

        // Skill awal Ranger
        addSkill(PhysicalSkill.multiArrow());
        addSkill(BuffSkill.battleCry());
        addSkill(PassiveSkill.quickReflexes());

        // Senjata awal
        equipWeapon(getStarterWeapon());
    }

    @Override
    public Weapon getStarterWeapon() {
        return Bow.shortBow();
    }

    @Override
    protected int getHpPerLevel() {
        return 12;
    }

    @Override
    protected int getMpPerLevel() {
        return 10;
    }

    @Override
    protected int getAtkPerLevel() {
        return 5;
    }

    @Override
    protected int getDefPerLevel() {
        return 2;
    }

    @Override
    protected int getSpdPerLevel() {
        return 3;
    }

    @Override
    protected Skill checkSkillUnlock() {
        switch (level) {
            case 3:
                return PhysicalSkill.powerStrike();
            case 5:
                return PassiveSkill.lifeDrain();
            case 8:
                return PhysicalSkill.assassinate();
            case 12:
                return MagicSkill.poisonCloud();
            case 16:
                return PhysicalSkill.whirlwind();
            default:
                return null;
        }
    }

    @Override
    public String getEntityType() {
        return "Ranger";
    }
}
