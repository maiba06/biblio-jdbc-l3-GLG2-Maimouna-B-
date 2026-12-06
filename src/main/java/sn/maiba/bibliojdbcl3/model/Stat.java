package sn.maiba.bibliojdbcl3.model;

public class Stat {
    private final String label;
    private final long total;

    public Stat(String label, long total) {
        this.label = label;
        this.total = total;
    }

    public String getLabel() {
        return label;
    }

    public long getTotal() {
        return total;
    }
}