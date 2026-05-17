package turnbased;

class Inventory {

    private final java.util.List<Item> items;
    private final int maxCapacity;
    private int gold;

    public Inventory(int maxCapacity) {
        this.items = new java.util.ArrayList<>();
        this.maxCapacity = maxCapacity;
        this.gold = 0;
    }

    // ── CRUD Operations ───────────────────────────
    /**
     * Tambah item ke inventory.
     *
     * @return true jika berhasil, false jika penuh
     */
    public boolean addItem(Item item) {
        if (items.size() >= maxCapacity) {
            System.out.println("  ❌ Inventory penuh! (" + maxCapacity + "/" + maxCapacity + ")");
            return false;
        }
        items.add(item);
        return true;
    }

    /**
     * Hapus item dari inventory.
     */
    public boolean removeItem(Item item) {
        return items.remove(item);
    }

    /**
     * Hapus item berdasarkan index (0-based).
     */
    public Item removeItemAt(int index) {
        if (index < 0 || index >= items.size()) {
            return null;
        }
        return items.remove(index);
    }

    /**
     * Gunakan item pada index tertentu ke target. Item consumable otomatis
     * dihapus setelah dipakai.
     *
     * @return pesan hasil penggunaan
     */
    public String useItem(int index, Entity target) {
        if (index < 0 || index >= items.size()) {
            return "❌ Item tidak ditemukan!";
        }
        Item item = items.get(index);
        String result = item.use(target);
        if (item.isConsumable()) {
            items.remove(index);
            result += "\n  (Item digunakan dan hilang dari inventory)";
        }
        return result;
    }

    /**
     * Cari item berdasarkan nama (case-insensitive).
     */
    public Item findItem(String name) {
        return items.stream()
                .filter(i -> i.getName().equalsIgnoreCase(name))
                .findFirst().orElse(null);
    }

    /**
     * Filter item berdasarkan tipe.
     */
    public java.util.List<Item> getItemsByType(Item.ItemType type) {
        java.util.List<Item> result = new java.util.ArrayList<>();
        for (Item i : items) {
            if (i.getItemType() == type) {
                result.add(i);
            }
        }
        return result;
    }

    /**
     * Hanya consumable items (untuk battle menu).
     */
    public java.util.List<Item> getConsumables() {
        return getItemsByType(Item.ItemType.CONSUMABLE);
    }

    // ── Tampilan ──────────────────────────────────
    public void displayInventory() {
        System.out.println("  ╔════════════ INVENTORY ════════════╗");
        System.out.printf("  ║ Slot: %d/%d | 💰 Gold: %-14d║%n",
                items.size(), maxCapacity, gold);
        System.out.println("  ╠════════════════════════════════════╣");
        if (items.isEmpty()) {
            System.out.println("  ║         (Inventory kosong)         ║");
        } else {
            for (int i = 0; i < items.size(); i++) {
                System.out.printf("  ║ [%2d] %-32s║%n", i + 1, items.get(i).getName());
            }
        }
        System.out.println("  ╚════════════════════════════════════╝");
    }

    public void displayDetailedInventory() {
        System.out.println("\n  ══════════ DAFTAR ITEM ══════════");
        System.out.printf("  Slot: %d/%d  |  💰 Gold: %d%n%n", items.size(), maxCapacity, gold);
        if (items.isEmpty()) {
            System.out.println("  (Tidak ada item)");
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            System.out.printf("  [%2d] %s%n", i + 1, items.get(i));
        }
    }

    // ── Gold management ───────────────────────────
    public void addGold(int amount) {
        gold += amount;
    }

    public boolean spendGold(int cost) {
        if (gold < cost) {
            return false;
        }
        gold -= cost;
        return true;
    }

    // ── Starter kit ───────────────────────────────
    public void addStarterItems() {
        addItem(ConsumableItem.smallHpPotion());
        addItem(ConsumableItem.smallHpPotion());
        addItem(ConsumableItem.manaPotion());
        addItem(ConsumableItem.antidote());
        gold = 100;
    }

    // ── Getters ───────────────────────────────────
    public java.util.List<Item> getItems() {
        return java.util.Collections.unmodifiableList(items);
    }

    public int getSize() {
        return items.size();
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public int getGold() {
        return gold;
    }

    public boolean isFull() {
        return items.size() >= maxCapacity;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public Item getItem(int idx) {
        return (idx >= 0 && idx < items.size()) ? items.get(idx) : null;
    }
}
