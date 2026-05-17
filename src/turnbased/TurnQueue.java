package turnbased;

public class TurnQueue {

    private final java.util.List<Entity> queue;
    private int currentIndex;

    public TurnQueue() {
        this.queue = new java.util.ArrayList<>();
        this.currentIndex = 0;
    }

    /**
     * METODE: buildQueue Buat antrian giliran berdasarkan SPD. Menggunakan
     * Collections.sort dengan Comparator.
     */
    public void buildQueue(Player player, Enemy enemy) {
        queue.clear();
        queue.add(player);
        queue.add(enemy);
        sortBySpeed();
        currentIndex = 0;
    }

    /**
     * Sort entity berdasarkan SPD descending (SPD terbesar duluan)
     */
    public void sortBySpeed() {
        queue.sort((a, b)
                -> b.getStats().getTotalSpeed() - a.getStats().getTotalSpeed()
        );
    }

    /**
     * METODE: nextTurn Dapatkan entity yang giliran berikutnya. Circular:
     * setelah semua entity giliran, mulai lagi.
     */
    public Entity nextTurn() {
        if (queue.isEmpty()) {
            return null;
        }
        Entity current = queue.get(currentIndex % queue.size());
        currentIndex++;
        return current;
    }

    public void reset() {
        currentIndex = 0;
    }

    public java.util.List<Entity> getQueue() {
        return queue;
    }

    public void displayTurnOrder() {
        System.out.print("  Urutan giliran: ");
        for (Entity e : queue) {
            System.out.print(e.getName() + "(SPD:" + e.getStats().getTotalSpeed() + ") → ");
        }
        System.out.println("...");
    }
}
