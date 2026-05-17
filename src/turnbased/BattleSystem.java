package turnbased;

class BattleSystem {

    // ── Enum hasil battle ─────────────────────────
    public enum BattleResult {
        VICTORY, DEFEAT, ESCAPED
    }

    // ── Field ─────────────────────────────────────
    private final Player player;
    private final Enemy enemy;
    private final TurnQueue turnQueue;
    private final Terrain terrain;
    private final java.util.Scanner scanner;
    private int turnCount;

    // ── Constructor ───────────────────────────────
    public BattleSystem(Player player, Enemy enemy, Terrain terrain, java.util.Scanner scanner) {
        this.player = player;
        this.enemy = enemy;
        this.terrain = terrain;
        this.scanner = scanner;
        this.turnQueue = new TurnQueue();
        this.turnCount = 0;
    }

    // ══════════════════════════════════════════════
    //  METODE UTAMA: startBattle
    //  Entry point pertarungan. Return BattleResult.
    // ══════════════════════════════════════════════
    public BattleResult startBattle() {
        printBattleIntro();

        // Terapkan buff terrain
        terrain.applyBuff(player);

        // Bangun turn queue
        turnQueue.buildQueue(player, enemy);

        BattleResult result = null;

        // ── Main battle loop ──────────────────────
        while (result == null) {
            turnCount++;
            printSeparator();
            System.out.printf("  ═══ Giliran %d ═══%n", turnCount);

            Entity current = turnQueue.nextTurn();
            if (current == null) {
                break;
            }

            // Proses status efek awal giliran
            java.util.List<String> effectMsgs = current.processStatusEffects();
            for (String msg : effectMsgs) {
                System.out.println(msg);
            }

            // Cek kematian akibat status efek
            result = checkBattleEnd();
            if (result != null) {
                break;
            }

            // Cek skip giliran (Freeze/Stun)
            if (current.shouldSkipTurn()) {
                System.out.printf("  ⚡ %s melewati giliran!%n", current.getName());
                current.setSkipTurn(false);
                continue;
            }

            // ── Giliran entity ────────────────────
            if (current instanceof Player) {
                result = playerTurn((Player) current);
            } else {
                result = enemyTurn((Enemy) current);
            }

            // Cek phase boss
            if (enemy instanceof Boss) {
                String phaseMsg = ((Boss) enemy).checkPhaseTransition();
                if (phaseMsg != null) {
                    System.out.println(phaseMsg);
                }
            }

            // Tick cooldown skill
            current.tickSkillCooldowns();
            current.resetDefend();

            // Cek akhir battle
            if (result == null) {
                result = checkBattleEnd();
            }

            // Tampilkan status HP setelah aksi
            printBattleStatus();
        }

        // ── Selesai battle ────────────────────────
        terrain.removeBuff(player);
        player.clearAllEffects();
        enemy.clearAllEffects();

        printBattleResult(result);
        return result;
    }

    // ══════════════════════════════════════════════
    //  PLAYER TURN: tampilkan menu & proses pilihan
    // ══════════════════════════════════════════════
    private BattleResult playerTurn(Player player) {
        printPlayerTurnHeader();

        int choice = getBattleMenuChoice();

        switch (choice) {
            case 1:
                return processPlayerAttack();
            case 2:
                return processPlayerSkill();
            case 3:
                processPlayerDefend();
                return null;
            case 4:
                return processPlayerItem();
            case 5:
                return tryEscape();
            default:
                System.out.println("  ❌ Pilihan tidak valid, serang biasa...");
                return processPlayerAttack();
        }
    }

    /**
     * Tampilkan menu battle dan ambil input
     */
    private int getBattleMenuChoice() {
        System.out.println("\n  ┌─────── AKSI KAMU ───────────────┐");
        System.out.println("  │ [1] ⚔  Serang                  │");
        System.out.println("  │ [2] 🔮 Skill                   │");
        System.out.println("  │ [3] 🛡 Bertahan                │");
        System.out.println("  │ [4] 🎒 Item                    │");
        System.out.println("  │ [5] 🏃 Kabur                   │");
        System.out.println("  └────────────────────────────────┘");
        System.out.print("  Pilih: ");

        try {
            String input = scanner.nextLine().trim();
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    // ── Serangan biasa ────────────────────────────
    private BattleResult processPlayerAttack() {
        Weapon w = player.getEquipment().getWeapon();
        int rawDmg;
        String weaponMsg = "";

        if (w != null) {
            rawDmg = w.calculateDamage(player.getStats());
            weaponMsg = w.applyWeaponEffect(enemy);
        } else {
            rawDmg = player.getStats().getTotalAttack();
        }

        // Passive: Last Stand — ATK +50% saat HP <25%
        if (player.getStats().getHpPercent() < 25) {
            rawDmg = (int) (rawDmg * 1.5);
            System.out.println("  🔱 Last Stand aktif! ATK +50%!");
        }

        int actualDmg = enemy.getStats().receiveDamage(rawDmg);
        System.out.printf("  ⚔ %s menyerang %s → -%d HP!%n",
                player.getName(), enemy.getName(), actualDmg);
        if (!weaponMsg.isEmpty()) {
            System.out.println(weaponMsg);
        }

        // Passive: Life Drain
        checkLifeDrainPassive(player, actualDmg);
        return null;
    }

    // ── Gunakan Skill ─────────────────────────────
    private BattleResult processPlayerSkill() {
        if (player.getSkills().isEmpty()) {
            System.out.println("  ❌ Tidak ada skill!");
            return processPlayerAttack();
        }

        player.displaySkills();
        System.out.print("  Pilih skill (0=batal): ");

        int idx;
        try {
            idx = Integer.parseInt(scanner.nextLine().trim()) - 1;
        } catch (NumberFormatException e) {
            idx = -1;
        }

        if (idx < 0 || idx >= player.getSkills().size()) {
            System.out.println("  Batal, serang biasa...");
            return processPlayerAttack();
        }

        Skill skill = player.getSkill(idx);
        if (skill instanceof PassiveSkill) {
            System.out.println("  ❌ Skill pasif tidak bisa digunakan manual!");
            return processPlayerSkill();
        }

        String result = skill.execute(player, enemy);
        System.out.println(result);
        return null;
    }

    // ── Bertahan ──────────────────────────────────
    private void processPlayerDefend() {
        System.out.println(player.defend());
    }

    // ── Gunakan Item ──────────────────────────────
    private BattleResult processPlayerItem() {
        java.util.List<Item> consumables = player.getInventory().getConsumables();

        if (consumables.isEmpty()) {
            System.out.println("  ❌ Tidak ada item yang bisa digunakan!");
            return null;
        }

        System.out.println("\n  ─── Item Tersedia ───");
        for (int i = 0; i < consumables.size(); i++) {
            System.out.printf("  [%d] %s%n", i + 1, consumables.get(i));
        }
        System.out.print("  Pilih item (0=batal): ");

        int idx;
        try {
            idx = Integer.parseInt(scanner.nextLine().trim()) - 1;
        } catch (NumberFormatException e) {
            idx = -1;
        }

        if (idx < 0 || idx >= consumables.size()) {
            System.out.println("  Batal...");
            return null;
        }

        // Cari index di inventory asli
        Item chosen = consumables.get(idx);
        java.util.List<Item> allItems = player.getInventory().getItems();
        for (int i = 0; i < allItems.size(); i++) {
            if (allItems.get(i) == chosen) {
                System.out.println(player.getInventory().useItem(i, player));
                break;
            }
        }
        return null;
    }

    // ── Kabur ─────────────────────────────────────
    private BattleResult tryEscape() {
        int playerSpd = player.getStats().getTotalSpeed();
        int enemySpd = enemy.getStats().getTotalSpeed();
        double chance = 50.0 + (playerSpd - enemySpd) * 5.0;
        chance = Math.max(10, Math.min(90, chance));

        if (Math.random() * 100 < chance) {
            System.out.printf("  🏃 %s berhasil kabur!%n", player.getName());
            return BattleResult.ESCAPED;
        } else {
            System.out.printf("  ❌ %s gagal kabur!%n", player.getName());
            return null;
        }
    }

    // ══════════════════════════════════════════════
    //  ENEMY TURN: AI memilih aksi
    // ══════════════════════════════════════════════
    private BattleResult enemyTurn(Enemy enemy) {
        System.out.printf("%n  ─── Giliran %s ───%n", enemy.getName());
        String action = enemy.selectAction(player);

        if (action.equals("ATTACK")) {
            // Serangan biasa musuh
            int rawDmg = enemy.getStats().getTotalAttack();
            int actualDmg = player.getStats().receiveDamage(rawDmg);

            // Passive: Quick Reflexes — 40% hindari
            if (checkDodgePassive(player)) {
                System.out.printf("  💨 %s menghindar! Serangan meleset!%n", player.getName());
                return null;
            }

            System.out.printf("  👿 %s menyerang %s → -%d HP!%n",
                    enemy.getName(), player.getName(), actualDmg);

            // Passive: Counter Attack
            if (checkCounterPassive(player)) {
                int ctrDmg = player.getStats().getTotalAttack() / 2;
                int actualCtr = enemy.getStats().receiveDamage(ctrDmg);
                System.out.printf("  ⚡ COUNTER ATTACK! %s membalas → -%d HP!%n",
                        player.getName(), actualCtr);
            }

        } else if (action.startsWith("SKILL_")) {
            int skillIdx = Integer.parseInt(action.split("_")[1]);
            Skill skill = enemy.getSkill(skillIdx);
            if (skill != null) {
                String result = skill.execute(enemy, player);
                System.out.println(result);
            } else {
                // Fallback ke serangan biasa
                int dmg = player.getStats().receiveDamage(enemy.getStats().getTotalAttack());
                System.out.printf("  👿 %s menyerang → -%d HP!%n", enemy.getName(), dmg);
            }

        } else if (action.equals("DEFEND")) {
            System.out.println(enemy.defend());
        }

        return null;
    }

    // ── Passive checks ────────────────────────────
    private void checkLifeDrainPassive(Player player, int damage) {
        for (Skill s : player.getSkills()) {
            if (s instanceof PassiveSkill) {
                PassiveSkill ps = (PassiveSkill) s;
                if (ps.getTrigger() == PassiveSkill.PassiveTrigger.ON_ATTACK && ps.isTriggered()) {
                    int heal = (int) (damage * ps.getBonusValue() / 100.0);
                    int actual = player.getStats().heal(heal);
                    System.out.printf("  🔱 Life Drain! +%d HP!%n", actual);
                }
            }
        }
    }

    private boolean checkDodgePassive(Player player) {
        for (Skill s : player.getSkills()) {
            if (s instanceof PassiveSkill) {
                PassiveSkill ps = (PassiveSkill) s;
                if (ps.getTrigger() == PassiveSkill.PassiveTrigger.ON_HIT_RECEIVED
                        && ps.getName().equals("Quick Reflexes") && ps.isTriggered()) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean checkCounterPassive(Player player) {
        for (Skill s : player.getSkills()) {
            if (s instanceof PassiveSkill) {
                PassiveSkill ps = (PassiveSkill) s;
                if (ps.getTrigger() == PassiveSkill.PassiveTrigger.ON_HIT_RECEIVED
                        && ps.getName().equals("Counter Attack") && ps.isTriggered()) {
                    return true;
                }
            }
        }
        return false;
    }

    // ── Cek kondisi akhir battle ──────────────────
    private BattleResult checkBattleEnd() {
        if (!enemy.isAlive()) {
            return BattleResult.VICTORY;
        }
        if (!player.isAlive()) {
            return BattleResult.DEFEAT;
        }
        return null;
    }

    // ══════════════════════════════════════════════
    //  DISPLAY METHODS
    // ══════════════════════════════════════════════
    private void printBattleIntro() {
        System.out.println("\n  ╔══════════════════════════════════════╗");
        System.out.printf("  ║      ⚔  PERTARUNGAN DIMULAI!  ⚔      ║%n");
        System.out.println("  ╚══════════════════════════════════════╝");
        System.out.printf("  %s  VS  %s%n%n", player.getName(), enemy.getName());
        System.out.println("  " + enemy.getDescription());
        turnQueue.displayTurnOrder();
    }

    private void printBattleStatus() {
        System.out.println();
        System.out.printf("  %s | HP: %d/%d%n",
                player.getName(), player.getStats().getCurrentHp(), player.getStats().getMaxHp());
        System.out.printf("  %s   HP %s %d/%d%n",
                enemy.getName(), enemy.getStats().getHpBar(),
                enemy.getStats().getCurrentHp(), enemy.getStats().getMaxHp());
        player.displayStatusEffects();
        enemy.displayStatusEffects();
    }

    private void printPlayerTurnHeader() {
        System.out.println("\n  ── STATUS ──");
        System.out.printf("  %s  HP:%d/%d  MP:%d/%d%n",
                player.getName(),
                player.getStats().getCurrentHp(), player.getStats().getMaxHp(),
                player.getStats().getCurrentMana(), player.getStats().getMaxMana());
        System.out.printf("  %s  HP:%s %d/%d%n",
                enemy.getName(), enemy.getStats().getHpBar(),
                enemy.getStats().getCurrentHp(), enemy.getStats().getMaxHp());
    }

    private void printBattleResult(BattleResult result) {
        printSeparator();
        switch (result) {
            case VICTORY:
                System.out.println("  ╔══════════════════════════════════╗");
                System.out.println("  ║   🏆  KEMENANGAN!                ║");
                System.out.printf("  ║   %s mengalahkan %s!%n", player.getName(), enemy.getName());
                System.out.println("  ╚══════════════════════════════════╝");
                break;
            case DEFEAT:
                System.out.println("  ╔══════════════════════════════════╗");
                System.out.println("  ║   💀  KEKALAHAN!                 ║");
                System.out.println("  ╚══════════════════════════════════╝");
                break;
            case ESCAPED:
                System.out.println("  ╔══════════════════════════════════╗");
                System.out.println("  ║   🏃  BERHASIL KABUR!            ║");
                System.out.println("  ╚══════════════════════════════════╝");
                break;
        }
    }

    private void printSeparator() {
        System.out.println("  ─────────────────────────────────────");
    }

    // ── Getter untuk reward setelah battle ───────
    public Enemy getEnemy() {
        return enemy;
    }

    public int getTurns() {
        return turnCount;
    }
}
