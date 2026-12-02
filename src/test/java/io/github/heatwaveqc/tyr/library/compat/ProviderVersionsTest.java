package io.github.heatwaveqc.tyr.library.compat;

import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class ProviderVersionsTest {
    @Test void absentAndExactReviewedVersions() {
        var versions = ProviderVersions.from(Map.of("alpha","1.8.5","beta","4.0.1+mc1.21.1")::get);
        assertTrue(versions.present("alpha"));
        assertFalse(versions.present("missing"));
        assertFalse(versions.exact("missing","1.8.5"));
        assertTrue(versions.exact("alpha","1.8.5"));
        assertFalse(versions.exact("alpha","1.8.50"));
        assertTrue(versions.exact("beta","4.0.1","4.0.1+mc1.21.1"));
        assertFalse(versions.exact("beta","4.0.1"));
    }

    @Test void independentConsumersAndAdditiveRequirements() {
        Map<String,String> mods = new HashMap<>(Map.of("alpha","1","beta","2"));
        var versions = ProviderVersions.from(mods::get);
        java.util.function.Predicate<ProviderVersions> first = v -> v.exact("alpha","1") && v.present("beta");
        java.util.function.Predicate<ProviderVersions> second = v -> v.exact("beta","2");
        java.util.function.Predicate<ProviderVersions> added = v -> first.test(v) && v.exact("gamma","3");
        assertTrue(first.test(versions));
        assertTrue(second.test(versions));
        assertFalse(added.test(versions));
        mods.put("gamma","3");
        assertTrue(added.test(versions));
        mods.put("alpha","2");
        assertFalse(first.test(versions));
        assertTrue(second.test(versions));
        assertFalse(added.test(versions));
    }

    @Test void malformedContractRejectedEvenWhenProviderMissing() {
        var versions = ProviderVersions.from(id -> null);
        assertThrows(IllegalArgumentException.class, () -> versions.exact("alpha"));
        assertThrows(IllegalArgumentException.class, () -> versions.exact("alpha",""));
        assertThrows(IllegalArgumentException.class, () -> versions.exact("alpha","1",null));
        assertThrows(NullPointerException.class, () -> ProviderVersions.from(null));
    }
}
