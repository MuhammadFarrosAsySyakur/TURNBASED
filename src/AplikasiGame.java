import java.util.Scanner;
import turnbased.*; // Mengimpor semua file dari package turnbased kamu

public class AplikasiGame {
    public static void main(String[] args) {
        System.out.println("=== MENCOBA RUN DARI DEFAULT PACKAGE ===");
        Scanner scanner = new Scanner(System.in);
        try {
            // Kita panggil BattleSystem menggunakan musuh Goblin langsung
            Enemy enemy = Enemy.goblin();
            System.out.println("Musuh berhasil dimuat: " + enemy.getName());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}