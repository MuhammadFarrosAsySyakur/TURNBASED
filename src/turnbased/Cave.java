package turnbased;

class Cave extends Terrain {

    private int attackBuff = 6;

    public Cave() {
        super("Gua Gelap", "Gua dalam yang gelap, penuh monster dan artefak kuno", "🕳");
    }

    @Override
    protected void initEnemyPool() {
        enemyPool.add(Enemy.batSwarm());
        enemyPool.add(Enemy.skeleton());
        enemyPool.add(Enemy.darkMage());
    }

    /**
     * Buff Gua: ATK +6 (energi gelap menguat di dalam gua)
     */
    @Override
    public void applyBuff(Player player) {
        player.getStats().addAttackBonus(attackBuff);
        System.out.printf("  🕳 Terrain Gua: ATK +%d (energi gelap)!%n", attackBuff);
    }

    @Override
    public void removeBuff(Player player) {
        player.getStats().addAttackBonus(-attackBuff);
    }

    @Override
    public String getBuffDescription() {
        return "ATK +" + attackBuff + " (energi gelap)";
    }

    @Override
    protected Enemy getBoss() {
        return Boss.caveDragon();
    }
}
