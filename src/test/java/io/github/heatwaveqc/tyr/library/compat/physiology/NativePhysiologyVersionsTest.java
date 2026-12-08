package io.github.heatwaveqc.tyr.library.compat.physiology;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NativePhysiologyVersionsTest {
    @Test void verifiedCurrentRosterAndHistoricalVersionsRemainReadable() {
        assertTrue(NativePhysiologyObservations.supportsVersion("dragonsurvival", "2.0.76"));
        assertTrue(NativePhysiologyObservations.supportsVersion("dragonsurvival", "2.0.74"));
        assertTrue(NativePhysiologyObservations.supportsVersion("witchery", "0.5.42+mc1.21.1"));
        assertTrue(NativePhysiologyObservations.supportsVersion("witchery", "0.5.39+mc1.21.1"));
        assertTrue(NativePhysiologyObservations.supportsVersion("witchery", "0.5.39"));
        assertTrue(NativePhysiologyObservations.supportsVersion("witchery_forbidden_magic", "0.5.42+mc1.21.1"));
        assertTrue(NativePhysiologyObservations.supportsVersion("witchery_forbidden_magic", "0.5.37+mc1.21.1"));
        assertTrue(NativePhysiologyObservations.supportsVersion("witchery_forbidden_magic", "0.5.37"));
        assertTrue(NativePhysiologyObservations.supportsVersion("goety", "3.2.3"));
    }

    @Test void unreviewedVersionsDoNotAccidentallyMatchPrefixes() {
        assertFalse(NativePhysiologyObservations.supportsVersion("dragonsurvival", "2.0.740"));
        assertFalse(NativePhysiologyObservations.supportsVersion("dragonsurvival", "2.0.77"));
        assertFalse(NativePhysiologyObservations.supportsVersion("witchery", "0.5.390"));
        assertFalse(NativePhysiologyObservations.supportsVersion("witchery", "0.5.42+mc1.21.2"));
        assertFalse(NativePhysiologyObservations.supportsVersion("witchery_forbidden_magic", "0.5.370"));
        assertFalse(NativePhysiologyObservations.supportsVersion("goety", "3.2.30"));
        assertFalse(NativePhysiologyObservations.supportsVersion("goety", null));
        assertFalse(NativePhysiologyObservations.supportsVersion("unknown", "0.5.42"));
    }
}
