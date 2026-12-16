package model;

/** Generic container pairing an item with its ranking metric (e.g., Job and applicant count). */
public class RankedItem<K, V> {
    private final K item;
    private final V metric;

    public RankedItem(K item, V metric) {
        this.item = item;
        this.metric = metric;
    }

    public K getItem() {
        return item;
    }

    public V getMetric() {
        return metric;
    }

    @Override
    public String toString() {
        return item + " = " + metric;
    }
}
