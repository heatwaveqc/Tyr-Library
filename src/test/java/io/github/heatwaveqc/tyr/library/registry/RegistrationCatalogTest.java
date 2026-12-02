package io.github.heatwaveqc.tyr.library.registry;

import io.github.heatwaveqc.tyr.library.config.ConfigurationPublication;
import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.LongUnaryOperator;
import static org.junit.jupiter.api.Assertions.*;

class RegistrationCatalogTest {
    @Test void additiveRegistrationAndImmutableCapture() {
        var registry = new RegistrationCatalog<String,String>();
        registry.register("first", "original");
        var before = registry.snapshot();
        assertThrows(IllegalArgumentException.class, () -> registry.register("first", "replacement"));
        assertThrows(NullPointerException.class, () -> registry.register(null, "bad"));
        assertThrows(NullPointerException.class, () -> registry.register("bad", null));
        registry.register("second", "new");
        assertEquals("original", registry.find("first").orElseThrow());
        assertTrue(registry.find("missing").isEmpty());
        assertEquals(Map.of("first", "original"), before);
        assertThrows(UnsupportedOperationException.class, () -> before.put("third", "bad"));
        assertEquals(Map.of("first", "original", "second", "new"), registry.snapshot());
    }

    @Test void independentCatalogsNeverShareRegistrations() {
        var a = new RegistrationCatalog<String,Integer>();
        var b = new RegistrationCatalog<String,Integer>();
        a.register("one", 1); b.register("one", 2);
        assertEquals(Map.of("one", 1), a.snapshot());
        assertEquals(Map.of("one", 2), b.snapshot());
    }

    // Consumer-shaped fixture: Economy may define providers and named profiles.
    // It is NOT a Library valuation API or a shipping Economy implementation.
    @FunctionalInterface interface Factory { LongUnaryOperator bind(long configured); }
    record Profile(String provider, long setting) {}
    record Fixture(Map<String,LongUnaryOperator> profiles) {
        Fixture { profiles = Map.copyOf(profiles); }
        long quote(String profile, long amount) {
            var handler = profiles.get(profile);
            if (handler == null) throw new IllegalArgumentException("Unknown profile");
            return handler.applyAsLong(amount);
        }
    }

    private static Fixture compile(Map<String,Factory> factories, Map<String,Profile> definitions) {
        var result = new HashMap<String,LongUnaryOperator>();
        definitions.forEach((id, config) -> {
            var factory = factories.get(config.provider());
            if (factory == null) throw new IllegalArgumentException("Unknown provider");
            result.put(id, factory.bind(config.setting()));
        });
        return new Fixture(result);
    }

    @Test void extensionAndTwoSimultaneousProfilesWithoutDispatcherChanges() {
        var registry = new RegistrationCatalog<String,Factory>();
        registry.register("fixture:fixed", value -> {
            if (value < 0) throw new IllegalArgumentException("negative price");
            return amount -> value;
        });
        var active = new ConfigurationPublication<>(new Fixture(Map.of()));
        var old = active.replace(() -> compile(registry.snapshot(), Map.of(
            "retail", new Profile("fixture:fixed", 7),
            "wholesale", new Profile("fixture:fixed", 3))));
        assertEquals(List.of(7L,3L), List.of(old.quote("retail", 4),old.quote("wholesale", 4)));
        var frozen = registry.snapshot();
        // Extension needs only a new implementation, registration, configuration
        // and test. Existing compile/dispatch/validation methods are unchanged.
        registry.register("fixture:scaled", rate -> {
            if (rate < 0) throw new IllegalArgumentException("negative rate");
            return amount -> Math.multiplyExact(rate, amount);
        });
        var extended = Map.of("retail", new Profile("fixture:fixed", 7),
                              "industrial", new Profile("fixture:scaled", 3));
        assertThrows(IllegalArgumentException.class, () -> active.replace(() -> compile(frozen, extended)));
        assertSame(old, active.current());
        var next = active.replace(() -> compile(registry.snapshot(), extended));
        assertEquals(7, next.quote("retail", 4));
        assertEquals(12, next.quote("industrial", 4));
        assertThrows(IllegalArgumentException.class, () -> next.quote("wholesale", 4));
        assertEquals(3, old.quote("wholesale", 4));
    }

    @Test void invalidCandidateCannotReplaceAcceptedGeneration() {
        var registry = new RegistrationCatalog<String,Factory>();
        registry.register("fixture:fixed", value -> {
            if (value < 0) throw new IllegalArgumentException("negative price");
            return ignored -> value;
        });
        var active = new ConfigurationPublication<>(compile(registry.snapshot(), Map.of("a", new Profile("fixture:fixed", 0))));
        var accepted = active.current();
        assertThrows(IllegalArgumentException.class, () -> active.replace(() -> compile(registry.snapshot(),
            Map.of("a", new Profile("fixture:fixed", 1), "b", new Profile("fixture:fixed", -1)))));
        assertSame(accepted, active.current());
        assertEquals(0, active.current().quote("a", 4));
        assertThrows(IllegalArgumentException.class, () -> active.current().quote("missing", 4));
        active.publish(new Fixture(Map.of()));
        assertThrows(IllegalArgumentException.class, () -> active.current().quote("a", 4));
        assertEquals(0, accepted.quote("a", 4));
    }
}
