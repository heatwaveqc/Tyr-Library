package io.github.heatwaveqc.tyr.library.time;

import org.junit.jupiter.api.Test;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class CooldownContractsTest {
    @Test void timestampClaimsAndExpectedResetPreserveLegacySemantics() {
        var history = new TimestampCooldowns<String,Integer>();
        assertTrue(history.claim("one",1,100,10));
        assertFalse(history.claim("one",1,109,10));
        assertTrue(history.claim("one",1,110,10));
        assertTrue(history.claim("two",1,110,10));
        assertTrue(history.claim("one",2,110,10));
        assertTrue(history.claim("one",1,90,10)); // rollback permits fresh claim
        assertEquals(90L,history.last("one",1));
        assertEquals(Set.of(1,2),history.keys("one"));
        assertThrows(IllegalStateException.class,()->history.reset("one",1,110L));
        history.reset("one",1,90L);
        assertNull(history.last("one",1));
        assertEquals(Set.of(2),history.keys("one"));
        history.forget("one");
        assertTrue(history.keys("one").isEmpty());
        assertEquals(110L,history.last("two",1));
        history.clear();
        assertNull(history.last("two",1));
    }

    @Test void deadlinesArePrunedOnlyAboveThresholdAndOnlyForOwner() {
        var history = new DeadlineCooldowns<String,Integer>(2);
        var rows = history.observe("one",0);
        rows.put(1,5L); rows.put(2,6L);
        assertEquals(2,history.observe("one",5).size());
        rows.put(3,7L);
        history.observe("two",0).put(1,4L);
        assertSame(rows,history.observe("one",6));
        assertEquals(java.util.Map.of(3,7L),rows);
        assertEquals(4L,history.observe("two",6).get(1));
        history.forget("one");
        assertTrue(history.observe("one",0).isEmpty());
        history.clear();
        assertTrue(history.observe("two",0).isEmpty());
        assertThrows(IllegalArgumentException.class,()->new DeadlineCooldowns<>(-1));
    }
}
