package io.github.heatwaveqc.tyr.library.time;

import java.util.HashMap;
import java.util.Map;

/**
 * Transient owner-keyed expiry history. Unlike TimestampCooldowns, this stores
 * deadlines, not accepted-action times. Caller owns expiry interpretation,
 * time rollback, persistence, RNG and lifecycle. Host serializes access.
 */
public final class DeadlineCooldowns<O,K> {
    private final Map<O,Map<K,Long>> owners = new HashMap<>();
    private final int pruneAbove;

    /** Only prune expired rows when the owner has more than this many entries. */
    public DeadlineCooldowns(int pruneAbove) {
        if (pruneAbove < 0) throw new IllegalArgumentException("Negative pruning threshold");
        this.pruneAbove = pruneAbove;
    }

    /**
     * Existing host-thread owner map contract. Expire deadlines <= now only
     * above the configured threshold. The returned mutable map is borrowed:
     * use synchronously, do not retain across forget/clear or share threads.
     * Threshold controls pruning effort; it is not a hard size limit.
     */
    public Map<K,Long> observe(O owner, long now) {
        var rows = owners.computeIfAbsent(owner, ignored -> new HashMap<>());
        if (rows.size() > pruneAbove) rows.entrySet().removeIf(row -> row.getValue() <= now);
        return rows;
    }

    public void forget(O owner) { owners.remove(owner); }
    public void clear() { owners.clear(); }
}
