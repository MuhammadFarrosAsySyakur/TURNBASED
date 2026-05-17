package turnbased;

public class Equipment {

    // ── Slot Equipment ─────────────────────────────
    private Weapon weapon;
    private Item armor;
    private Item accessory;

    // ── Bonus terkumulasi dari equipment ──────────
    private int totalAttackBonus;
    private int totalDefenseBonus;

    public Equipment() {
        weapon = null;
        armor = null;
        accessory = null;
        totalAttackBonus = 0;
        totalDefenseBonus = 0;
    }

    // ── Equip / Unequip ───────────────────────────
    /**
     * Pasang senjata baru. Return senjata lama (untuk dikembalikan ke
     * inventory).
     */
    public Weapon equipWeapon(Weapon newWeapon) {
        Weapon old = this.weapon;
        if (old != null) {
            totalAttackBonus -= old.getAttackBonus();
            totalDefenseBonus -= old.getDefenseBonus();
        }
        this.weapon = newWeapon;
        totalAttackBonus += newWeapon.getAttackBonus();
        totalDefenseBonus += newWeapon.getDefenseBonus();
        return old;
    }

    /**
     * Lepas senjata, kembalikan ke inventory.
     */
    public Weapon unequipWeapon() {
        if (weapon == null) {
            return null;
        }
        Weapon old = weapon;
        totalAttackBonus -= old.getAttackBonus();
        totalDefenseBonus -= old.getDefenseBonus();
        weapon = null;
        return old;
    }

    // ── Status tampilan ───────────────────────────
    public void displayEquipment() {
        System.out.println("  ╔═══════════ EQUIPMENT ══════════════╗");
        System.out.printf("  ║ ⚔  Senjata  : %-22s ║%n",
                weapon != null ? weapon.getName() : "(kosong)");
        System.out.printf("  ║ 🛡 Armor    : %-22s ║%n",
                armor != null ? armor.getName() : "(kosong)");
        System.out.printf("  ║ 💎 Aksesori : %-22s ║%n",
                accessory != null ? accessory.getName() : "(kosong)");
        System.out.printf("  ║ Total ATK Bonus : %-19d ║%n", totalAttackBonus);
        System.out.printf("  ║ Total DEF Bonus : %-19d ║%n", totalDefenseBonus);
        System.out.println("  ╚═══════════════════════════════════╝");
    }

    // ── Getters ───────────────────────────────────
    public Weapon getWeapon() {
        return weapon;
    }

    public Item getArmor() {
        return armor;
    }

    public Item getAccessory() {
        return accessory;
    }

    public int getTotalAtkBonus() {
        return totalAttackBonus;
    }

    public int getTotalDefBonus() {
        return totalDefenseBonus;
    }

    public boolean hasWeapon() {
        return weapon != null;
    }
}
