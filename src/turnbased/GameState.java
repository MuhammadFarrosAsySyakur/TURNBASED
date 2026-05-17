package turnbased;

class GameState implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    // ── Singleton instance ─────────────────────────
    private static GameState instance;

    // ── Game data ──────────────────────────────────
    private Player currentPlayer;
    private int currentFloor;
    private int totalBattles;
    private int totalVictories;
    private String currentTerrainName; // untuk save (terrain tidak serializable langsung)
    private boolean gameOver;

    // ── Private constructor (Singleton) ───────────
    private GameState() {
        reset();
    }

    /**
     * Singleton: ambil instance. Buat baru jika belum ada.
     */
    public static GameState getInstance() {
        if (instance == null) {
            instance = new GameState();
        }
        return instance;
    }

    /**
     * Reset untuk new game
     */
    public void reset() {
        currentPlayer = null;
        currentFloor = 1;
        totalBattles = 0;
        totalVictories = 0;
        currentTerrainName = "Forest";
        gameOver = false;
    }

    /**
     * Override instance (untuk load game)
     */
    public static void setInstance(GameState loaded) {
        instance = loaded;
    }

    // ── Statistik battle ──────────────────────────
    public void recordBattle(boolean victory) {
        totalBattles++;
        if (victory) {
            totalVictories++;
        }
    }

    public void nextFloor() {
        currentFloor++;
    }

    // ── Display ───────────────────────────────────
    public void displayStats() {
        System.out.println("\n  ── STATISTIK GAME ──");
        System.out.printf("  Floor        : %d%n", currentFloor);
        System.out.printf("  Total Battle : %d%n", totalBattles);
        System.out.printf("  Kemenangan   : %d%n", totalVictories);
        System.out.printf("  Win Rate     : %.1f%%%n",
                totalBattles > 0 ? (double) totalVictories / totalBattles * 100 : 0);
    }

    // ── Getters & Setters ─────────────────────────
    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public void setCurrentPlayer(Player p) {
        currentPlayer = p;
    }

    public int getCurrentFloor() {
        return currentFloor;
    }

    public int getTotalBattles() {
        return totalBattles;
    }

    public int getTotalVictories() {
        return totalVictories;
    }

    public String getCurrentTerrainName() {
        return currentTerrainName;
    }

    public void setCurrentTerrainName(String s) {
        currentTerrainName = s;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public void setGameOver(boolean v) {
        gameOver = v;
    }
}

/**
 * Settings.java ───────────────────────────────────────────────── PAKET :
 * (default package) POLA : Singleton Pattern DESKRIPSI: Pengaturan global game.
 * Difficulty memengaruhi stats musuh.
 * ─────────────────────────────────────────────────
 */
class Settings {

    // ── Singleton ──────────────────────────────────
    private static Settings instance;

    // ── Enum difficulty ───────────────────────────
    public enum Difficulty {
        EASY("Mudah", 0.75, "Musuh lebih lemah"),
        NORMAL("Normal", 1.00, "Pengalaman standar"),
        HARD("Sulit", 1.35, "Musuh lebih kuat & agresif");

        final String displayName;
        final double enemyMultiplier;
        final String description;

        Difficulty(String displayName, double mult, String desc) {
            this.displayName = displayName;
            this.enemyMultiplier = mult;
            this.description = desc;
        }
    }

    // ── Settings data ─────────────────────────────
    private Difficulty difficulty;
    private boolean autoSave;
    private boolean showDamageNumbers;
    private boolean showTurnOrder;

    private Settings() {
        difficulty = Difficulty.NORMAL;
        autoSave = true;
        showDamageNumbers = true;
        showTurnOrder = true;
    }

    public static Settings getInstance() {
        if (instance == null) {
            instance = new Settings();
        }
        return instance;
    }

    // ── Apply difficulty multiplier ke enemy ──────
    public void applyDifficultyToEnemy(Enemy enemy) {
        double m = difficulty.enemyMultiplier;
        enemy.getStats().setAttack((int) (enemy.getStats().getAttack() * m));
        enemy.getStats().setDefense((int) (enemy.getStats().getDefense() * m));
        enemy.getStats().setMaxHp((int) (enemy.getStats().getMaxHp() * m));
    }

    // ── Display menu settings ─────────────────────
    public void displaySettings() {
        System.out.println("\n  ══════ PENGATURAN ══════");
        System.out.printf("  [1] Difficulty   : %s%n", difficulty.displayName);
        System.out.printf("  [2] Auto Save    : %s%n", autoSave ? "ON" : "OFF");
        System.out.printf("  [3] Show Damage  : %s%n", showDamageNumbers ? "ON" : "OFF");
        System.out.printf("  [4] Turn Order   : %s%n", showTurnOrder ? "ON" : "OFF");
        System.out.println("  [5] Kembali");
    }

    public void handleSettingsMenu(java.util.Scanner scanner) {
        displaySettings();
        System.out.print("  Pilih: ");
        String input = scanner.nextLine().trim();
        switch (input) {
            case "1":
                cycleDifficulty();
                System.out.printf("  Difficulty diubah ke: %s%n", difficulty.displayName);
                break;
            case "2":
                autoSave = !autoSave;
                break;
            case "3":
                showDamageNumbers = !showDamageNumbers;
                break;
            case "4":
                showTurnOrder = !showTurnOrder;
                break;
            case "5":
                return;
        }
    }

    private void cycleDifficulty() {
        Difficulty[] vals = Difficulty.values();
        int next = (difficulty.ordinal() + 1) % vals.length;
        difficulty = vals[next];
    }

    // ── Getters ───────────────────────────────────
    public Difficulty getDifficulty() {
        return difficulty;
    }

    public boolean isAutoSave() {
        return autoSave;
    }

    public boolean isShowDamageNumbers() {
        return showDamageNumbers;
    }

    public boolean isShowTurnOrder() {
        return showTurnOrder;
    }
}
