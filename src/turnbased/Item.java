package turnbased;

public abstract class Item {

    // ── Enum tipe item ────────────────────────────
    public enum ItemType {
        CONSUMABLE, WEAPON, ARMOR, ACCESSORY, KEY_ITEM
    }

    // ── Field ─────────────────────────────────────
    protected final String name;
    protected final String description;
    protected final int sellValue;
    protected final ItemType itemType;

    // ── Constructor ───────────────────────────────
    public Item(String name, String description, int sellValue, ItemType itemType) {
        this.name = name;
        this.description = description;
        this.sellValue = sellValue;
        this.itemType = itemType;
    }

    // ── Abstract method — Template Method Pattern ──
    /**
     * Gunakan item pada entity target. Return pesan hasil.
     */
    public abstract String use(Entity target);

    /**
     * Apakah item habis setelah digunakan?
     */
    public abstract boolean isConsumable();

    // ── Getters ───────────────────────────────────
    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getSellValue() {
        return sellValue;
    }

    public ItemType getItemType() {
        return itemType;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s - %s", itemType, name, description);
    }
}
