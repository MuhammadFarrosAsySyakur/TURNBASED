package turnbased;

class Mountain extends Terrain {

    private int defenseBuff = 12;

    public Mountain() {
        super("Pegunungan", "Puncak pegunungan berbatu, tempat tinggal makhluk paling kuat", "⛰");
    }

    @Override
    protected void initEnemyPool() {
        enemyPool.add(Enemy.rockGolem());
        enemyPool.add(Enemy.mountainWyvern());
    }

    /**
     * Buff Pegunungan: DEF +12 (perlindungan batu)
     */
    @Override
    public void applyBuff(Player player) {
        player.getStats().addDefenseBonus(defenseBuff);
        System.out.printf("  ⛰ Terrain Pegunungan: DEF +%d (perlindungan batu)!%n", defenseBuff);
    }

    @Override
    public void removeBuff(Player player) {
        player.getStats().addDefenseBonus(-defenseBuff);
    }

    @Override
    public String getBuffDescription() {
        return "DEF +" + defenseBuff + " (perlindungan batu)";
    }

    @Override
    protected Enemy getBoss() {
        return Boss.mountainKing();
    }
}
