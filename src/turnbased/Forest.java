package turnbased;

class Forest extends Terrain {

    private int speedBuff = 8;

    public Forest() {
        super("Hutan Lebat", "Hutan tua penuh bahaya dan harta tersembunyi", "🌲");
    }

    @Override
    protected void initEnemyPool() {
        enemyPool.add(Enemy.goblin());
        enemyPool.add(Enemy.wolf());
        enemyPool.add(Enemy.forestTroll());
    }

    /**
     * Buff Hutan: SPD +8 (gesit di antara pepohonan)
     */
    @Override
    public void applyBuff(Player player) {
        player.getStats().addSpeedBonus(speedBuff);
        System.out.printf("  🌲 Terrain Hutan: SPD +%d!%n", speedBuff);
    }

    @Override
    public void removeBuff(Player player) {
        player.getStats().addSpeedBonus(-speedBuff);
    }

    @Override
    public String getBuffDescription() {
        return "SPD +" + speedBuff + " (lincah di hutan)";
    }

    @Override
    protected Enemy getBoss() {
        return Boss.forestGuardian();
    }
}
