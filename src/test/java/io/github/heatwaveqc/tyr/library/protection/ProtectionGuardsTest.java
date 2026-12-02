package io.github.heatwaveqc.tyr.library.protection;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ProtectionGuardsTest {
    @Test void orderedVetoAndIndependentConsumers() {
        var entity = new ProtectionGuards<String,String>();
        var item = new ProtectionGuards<String,Integer>();
        var calls = new ArrayList<String>();
        assertTrue(entity.allowed("owner","target"));
        entity.register((p,t) -> { calls.add("first"); return true; });
        entity.register((p,t) -> { calls.add("veto"); return false; });
        entity.register((p,t) -> { calls.add("never"); return true; });
        item.register((p,t) -> t > 0);
        assertFalse(entity.allowed("owner","target"));
        assertEquals(List.of("first","veto"), calls);
        assertTrue(item.allowed("owner",1));
        assertFalse(item.allowed("owner",0));
    }

    @Test void errorsDenyButDoNotSwallowFatalErrors() {
        var runtime = new ProtectionGuards<String,String>();
        runtime.register((p,t) -> { throw new IllegalStateException("provider unavailable"); });
        assertFalse(runtime.allowed("owner","target"));
        var linkage = new ProtectionGuards<String,String>();
        linkage.register((p,t) -> { throw new NoClassDefFoundError("provider unavailable"); });
        assertFalse(linkage.allowed("owner","target"));
        var fatal = new ProtectionGuards<String,String>();
        fatal.register((p,t) -> { throw new AssertionError("broken invariant"); });
        assertThrows(AssertionError.class, () -> fatal.allowed("owner","target"));
        assertThrows(NullPointerException.class, () -> runtime.register(null));
    }
}
