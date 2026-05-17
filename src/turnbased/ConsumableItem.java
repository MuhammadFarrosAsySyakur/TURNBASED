package turnbased;

class ConsumableItem extends Item {

    // ── Enum sub-tipe consumable ──────────────────
    public enum ConsumableType {
        HEALTH_POTION("Potion HP", "Memulihkan HP"),
        MANA_POTION("Potion Mana", "Memulihkan Mana"),
        ANTIDOTE("Antidot", "Menghilangkan Racun & Bakar"),
        ELIXIR("Eliksir", "Memulihkan HP & Mana penuh"),
        MEGA_POTION("Mega Potion", "Memulihkan HP besar"),
        ETHER("Ether", "Memulihkan Mana besar"),
        REVIVE("Revive Stone", "Bangkit dengan 50% HP");

        final String displayName;
        final String effect;

        ConsumableType(String displayName, String effect) {
            this.displayName = displayName;
            this.effect = effect;
        }
    }

    // ── Field ─────────────────────────────────────
    private final ConsumableType consumableType;
    private final int value;         // jumlah HP/Mana yang dipulihkan

    // ── Constructor ───────────────────────────────
    public ConsumableItem(ConsumableType type, int value) {
        super(type.displayName, type.effect, value / 2, ItemType.CONSUMABLE);
        this.consumableType = type;
        this.value = value;
    }

    // ── Implementasi use() ────────────────────────
    @Override
    public String use(Entity target) {
        Stats s = target.getStats();
        switch (consumableType) {
            case HEALTH_POTION:
            case MEGA_POTION: {
                int healed = s.heal(value);
                return String.format("✅ %s memulihkan %d HP untuk %s!", name, healed, target.getName());
            }
            case MANA_POTION:
            case ETHER: {
                s.restoreMana(value);
                return String.format("✅ %s memulihkan %d Mana untuk %s!", name, value, target.getName());
            }
            case ANTIDOTE: {
                // Hapus Poison dan Burn
                target.removeStatusEffect(StatusEffect.Type.POISON);
                target.removeStatusEffect(StatusEffect.Type.BURN);
                return String.format("✅ %s menghilangkan racun dari %s!", name, target.getName());
            }
            case ELIXIR: {
                s.heal(s.getMaxHp());
                s.restoreMana(s.getMaxMana());
                return String.format("✅ %s memulihkan HP & Mana penuh %s!", name, target.getName());
            }
            case REVIVE: {
                if (!s.isDead()) {
                    return "❌ " + target.getName() + " masih hidup!";
                }
                s.heal(s.getMaxHp() / 2);
                return String.format("✅ %s membangkitkan %s dengan 50%% HP!", name, target.getName());
            }
            default:
                return "❌ Tidak dapat digunakan.";
        }
    }

    @Override
    public boolean isConsumable() {
        return true;
    }

    public ConsumableType getConsumableType() {
        return consumableType;
    }

    public int getValue() {
        return value;
    }

    // ── Factory methods mudah ─────────────────────
    public static ConsumableItem smallHpPotion() {
        return new ConsumableItem(ConsumableType.HEALTH_POTION, 50);
    }

    public static ConsumableItem megaHpPotion() {
        return new ConsumableItem(ConsumableType.MEGA_POTION, 150);
    }

    public static ConsumableItem manaPotion() {
        return new ConsumableItem(ConsumableType.MANA_POTION, 40);
    }

    public static ConsumableItem ether() {
        return new ConsumableItem(ConsumableType.ETHER, 100);
    }

    public static ConsumableItem antidote() {
        return new ConsumableItem(ConsumableType.ANTIDOTE, 10);
    }

    public static ConsumableItem elixir() {
        return new ConsumableItem(ConsumableType.ELIXIR, 999);
    }

    @Override
    public String toString() {
        return String.format("%-18s | %s", name, description);
    }
}
