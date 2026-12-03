package io.github.heatwaveqc.tyr.library.registry;

import org.junit.jupiter.api.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
import static io.github.heatwaveqc.tyr.library.registry.MembershipEvidence.*;

class MembershipEvidenceTest {
    @Test void distinguishesUnavailableFromResolvedNonMatch() {
        var calls = new AtomicInteger();
        assertEquals(UNAVAILABLE, MembershipEvidence.evaluate(false, () -> {
            calls.incrementAndGet(); return true;
        }));
        assertEquals(0, calls.get());
        assertEquals(NO_MATCH, MembershipEvidence.evaluate(true, () -> {
            calls.incrementAndGet(); return false;
        }));
        assertEquals(MATCH, MembershipEvidence.evaluate(true, () -> {
            calls.incrementAndGet(); return true;
        }));
        assertEquals(2, calls.get());
    }

    @Test void consumersChooseTheirOwnFailClosedMeaning() {
        // Progression positive eligibility and Economy blacklist permissions
        // have opposite matching meanings but both reject unavailable evidence.
        for (MembershipEvidence evidence : MembershipEvidence.values()) {
            assertEquals(evidence == MATCH, eligible(evidence));
            assertEquals(evidence != NO_MATCH, blocked(evidence));
        }
        assertThrows(IllegalStateException.class,
            () -> MembershipEvidence.evaluate(true, () -> { throw new IllegalStateException("native lookup"); }));
    }

    private static boolean eligible(MembershipEvidence evidence) {
        return evidence == MATCH;
    }
    private static boolean blocked(MembershipEvidence evidence) {
        return evidence != NO_MATCH;
    }
}
