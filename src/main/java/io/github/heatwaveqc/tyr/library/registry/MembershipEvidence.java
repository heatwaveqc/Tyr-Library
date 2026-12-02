package io.github.heatwaveqc.tyr.library.registry;

import java.util.Objects;
import java.util.function.BooleanSupplier;

/**
 * Evidence about a registry selector, not a permission or reward decision.
 * Missing definitions are distinguishable from resolved definitions that do not match.
 */
public enum MembershipEvidence {
    MATCH, NO_MATCH, UNAVAILABLE;

    /** Evaluate the native matcher only when its selector is resolved. */
    public static MembershipEvidence evaluate(boolean resolved, BooleanSupplier matches) {
        Objects.requireNonNull(matches, "matches");
        if (!resolved) return UNAVAILABLE;
        return matches.getAsBoolean() ? MATCH : NO_MATCH;
    }
}
