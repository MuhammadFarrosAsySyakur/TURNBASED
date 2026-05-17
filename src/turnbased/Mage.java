package turnbased;

class Mage extends Player {

    public Mage(String name) {
        super(name, "Mage", "Penyihir kuat — magic damage masif, HP rendah",
                new Stats(100, 150, 30, 8, 14));

        // Skill awal Mage
        addSkill(MagicSkill.fireball());
        addSkill(MagicSkill.healingLight());
        addSkill(BuffSkill.curse());

        // Senjata awal
        equipWeapon(getStarterWeapon());
    }

    @Override
    public Weapon getStarterWeapon() {
        return Staff.woodStaff();
    }

    @Override
    protected int getHpPerLevel() {
        return 8;
    }

    @Override
    protected int getMpPerLevel() {
        return 20;
    }

    @Override
    protected int getAtkPerLevel() {
        return 6;
    }  // ATK = Magic Power

    @Override
    protected int getDefPerLevel() {
        return 1;
    }

    @Override
    protected int getSpdPerLevel() {
        return 2;
    }

    @Override
    protected Skill checkSkillUnlock() {
        switch (level) {
            case 3:
                return MagicSkill.iceSpike();
            case 5:
                return BuffSkill.slowHex();
            case 7:
                return MagicSkill.thunderbolt();
            case 10:
                return BuffSkill.regeneration();
            case 15:
                return MagicSkill.meteorStrike();
            case 20:
                return MagicSkill.poisonCloud();
            default:
                return null;
        }
    }

    @Override
    public String getEntityType() {
        return "Mage";
    }
}
