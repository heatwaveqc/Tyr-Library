package io.github.heatwaveqc.tyr.library.compat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ObservationContractsTest {
    public static class Fixture {
        private int value=4;
        public int read(int n){return value+n;}
        public int fail(){throw new IllegalStateException();}
    }
    @Test void reflectionAndMissingEvidence(){
        var f=new Fixture();
        assertEquals(4,OptionalReflection.field(f,"value"));
        assertEquals(7,OptionalReflection.call(f,"read",3));
        assertNull(OptionalReflection.call(f,"read","3"));
        assertNull(OptionalReflection.call(f,"fail"));
        assertNull(OptionalReflection.staticCall("missing.Fixture","read"));
        assertTrue(Double.isNaN(OptionalReflection.number(null)));
    }
    @Test void cacheUsesIdentityTickAndOwner(){
        var cache=new TickObservationCache<String,Integer>();var count=new java.util.concurrent.atomic.AtomicInteger();
        Object a=new String("server"),b=new String("server");
        assertEquals(1,cache.observe("p",a,5,count::incrementAndGet));
        assertEquals(1,cache.observe("p",a,5,count::incrementAndGet));
        assertEquals(2,cache.observe("p",b,5,count::incrementAndGet));
        assertEquals(3,cache.observe("p",b,4,count::incrementAndGet));
        assertEquals(4,cache.observe("q",b,4,count::incrementAndGet));
        cache.forget("p");assertEquals(5,cache.observe("p",b,4,count::incrementAndGet));
        cache.clear();assertEquals(6,cache.observe("q",b,4,count::incrementAndGet));
    }
}
