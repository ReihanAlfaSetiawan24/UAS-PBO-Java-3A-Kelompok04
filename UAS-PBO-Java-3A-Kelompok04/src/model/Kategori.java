package model;

/**
 * Jenis kategori tiket. Nilainya sama dengan ENUM kolom zona.kategori.
 */
public enum Kategori {
    VIP("VIP"),
    FESTIVAL("Festival"),
    EARLY_BIRD("Early Bird");

    private final String label;

    Kategori(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
