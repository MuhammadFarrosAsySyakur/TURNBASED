package turnbased;

import java.util.Random;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        // Menggunakan try-with-resources agar Scanner aman dari memory leak
        try (Scanner scanner = new Scanner(System.in)) {
            Random random = new Random();
            
            System.out.println("=========================================");
            System.out.println("      SELAMAT DATANG DI RPG TURN-BASED   ");
            System.out.println("=========================================");
            
            // 1. MENU PILIH ROLE KARAKTER
            System.out.println("PILIH ROLE KARAKTER KAMU:");
            System.out.println("[1] Warrior (⚔️ HP Tebal, Defense Tinggi)");
            System.out.println("[2] Mage    (🪄 Magic Damage Besar, MP Banyak)");
            System.out.println("[3] Ranger  (🏹 Kecepatan/SPD Tinggi)");
            System.out.print("Masukkan pilihan (1-3): ");
            int pilihanRole = scanner.nextInt();
            
            Player player;
            
            // Inisialisasi Karakter dan Senjata sesuai pilihan
            if (pilihanRole == 1) {
                player = new Warrior("Farros");
                player.getEquipment().equipWeapon(Sword.ironSword());
                System.out.println("\n-> Kamu memilih Warrior! Iron Sword otomatis dipasang.");
            } else if (pilihanRole == 2) {
                player = new Mage("Farros");
                player.getEquipment().equipWeapon(Staff.woodStaff());
                System.out.println("\n-> Kamu memilih Mage! Wood Staff otomatis dipasang.");
            } else {
                player = new Ranger("Farros");
                player.getEquipment().equipWeapon(Bow.shortBow());
                System.out.println("\n-> Kamu memilih Ranger! Short Bow otomatis dipasang.");
            }
            
            System.out.println("-----------------------------------------");
            System.out.println("Mencari musuh di area sekitar...");
            System.out.println("-----------------------------------------");
            
            // 2. SISTEM RANDOM ENCOUNTER (VARIASI MUSUH)
            Enemy monster;
            int jenisMusuh = random.nextInt(3); // Menghasilkan angka acak 0, 1, atau 2
            
            if (jenisMusuh == 0) {
                // Musuh Lemah / Normal
                Stats slimeStats = new Stats(80, 0, 15, 4, 8); 
                monster = new Enemy("Slime Hijau", "Monster jeli kenyal yang suka melompat.", slimeStats, Enemy.EnemyType.NORMAL, 20, 15);
            } else if (jenisMusuh == 1) {
                // Musuh Sedang / Elite (ATK lebih tinggi agar damage ke Warrior berasa)
                Stats goblinStats = new Stats(120, 20, 28, 8, 14); 
                monster = new Enemy("Goblin Pencuri", "Makhluk licik yang mengincar kantong emasmu.", goblinStats, Enemy.EnemyType.ELITE, 50, 40);
            } else {
                // Musuh Kuat / Mini Boss
                Stats orcStats = new Stats(200, 10, 35, 12, 10); 
                monster = new Enemy("Orc Berserker", "Raksasa hijau pemegang kapak besar yang haus darah.", orcStats, Enemy.EnemyType.MINI_BOSS, 100, 80);
            }
            
            // 3. PILIH MEDAN TEMPUR (TERRAIN) SECARA ACAK
            Terrain terrain;
            int jenisTerrain = random.nextInt(3);
            if (jenisTerrain == 0) {
                terrain = new Forest();
            } else if (jenisTerrain == 1) {
                terrain = new Cave();
            } else {
                terrain = new Mountain();
            }
            
            // 4. MASUKKAN KE BATTLE SYSTEM DAN MULAI PERMAINAN
            BattleSystem battle = new BattleSystem(player, monster, terrain, scanner);
            battle.startBattle();
            
        } // Scanner otomatis ditutup dengan aman di sini
    }
}