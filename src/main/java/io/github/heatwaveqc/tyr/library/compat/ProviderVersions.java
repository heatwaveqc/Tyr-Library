package io.github.heatwaveqc.tyr.library.compat;

import java.util.Objects;
import java.util.function.Function;

/**
 * Product-neutral provider metadata query. A null version means absent/unavailable.
 * The caller owns provider IDs, accepted versions and feature-specific requirements.
 * Exact string comparison is deliberate: this is not semantic-version matching.
 * No caching, target-class lookup, mixin registration or feature enablement.
 */
@FunctionalInterface
public interface ProviderVersions extends Function<String,String> {
    String version(String modId);

    @Override default String apply(String modId) { return version(modId); }

    default boolean present(String modId) {
        return version(Objects.requireNonNull(modId)) != null;
    }

    default boolean exact(String modId, String... acceptedVersions) {
        Objects.requireNonNull(modId);
        Objects.requireNonNull(acceptedVersions);
        if (acceptedVersions.length == 0) throw new IllegalArgumentException("No accepted versions");
        for (String accepted : acceptedVersions) {
            if (accepted == null || accepted.isBlank()) throw new IllegalArgumentException("Invalid accepted version");
        }
        String actual = version(modId);
        if (actual == null) return false;
        for (String accepted : acceptedVersions) if (accepted.equals(actual)) return true;
        return false;
    }

    static ProviderVersions from(Function<String,String> lookup) {
        Objects.requireNonNull(lookup);
        return lookup::apply;
    }
}
