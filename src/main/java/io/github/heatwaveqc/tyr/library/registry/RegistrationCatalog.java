package io.github.heatwaveqc.tyr.library.registry;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * A product-owned catalog of trusted implementations, not of live configuration.
 * Registration is additive; no replacement or removal. Capture a frozen
 * registration set before decoding a candidate. Registrations after capture
 * are available only to later candidates. Keys and values must have stable
 * equality; implementations must obey their owning product's lifecycle.
 * The host owns ID syntax, reserved IDs, eligibility, decoding and dispatch.
 */
public final class RegistrationCatalog<K,V> {
    private final Map<K,V> entries = new LinkedHashMap<>();

    public synchronized void register(K key, V implementation) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(implementation, "implementation");
        if (entries.putIfAbsent(key, implementation) != null)
            throw new IllegalArgumentException("Duplicate registration: " + key);
    }

    /** Lookup for registration-time diagnostics, not runtime dispatch. */
    public synchronized Optional<V> find(K key) {
        return Optional.ofNullable(entries.get(Objects.requireNonNull(key, "key")));
    }

    /** Atomically freeze membership. Map iteration order is not a contract. */
    public synchronized Map<K,V> snapshot() {
        return Map.copyOf(entries);
    }
}
