package io.github.heatwaveqc.tyr.library.condition;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static io.github.heatwaveqc.tyr.library.condition.Condition.Result.*;

class ConditionContractsTest {
    @Test void allTruthTablePairsAndUnavailableNegation(){
        for(var a:Condition.Result.values())for(var b:Condition.Result.values()){
            Condition<Object> x=c->a,y=c->b;
            var and=a==FAIL||b==FAIL?FAIL:a==UNAVAILABLE||b==UNAVAILABLE?UNAVAILABLE:PASS;
            var or=a==PASS||b==PASS?PASS:a==UNAVAILABLE||b==UNAVAILABLE?UNAVAILABLE:FAIL;
            assertEquals(and,Condition.and(List.of(x,y)).evaluate(null));
            assertEquals(or,Condition.or(List.of(x,y)).evaluate(null));
            assertEquals(a==PASS?FAIL:a==FAIL?PASS:UNAVAILABLE,Condition.not(x).evaluate(null));
            assertEquals(a==PASS,x.test(null));
        }
        assertThrows(IllegalArgumentException.class,()->Condition.and(List.of()));
        assertThrows(IllegalArgumentException.class,()->Condition.or(List.of()));
    }
    @Test void shortCircuitAndCopy(){
        var called=new AtomicInteger();
        Condition<Object> never=c->{called.incrementAndGet();return PASS;};
        var children=new java.util.ArrayList<Condition<Object>>(List.of(c->FAIL,never));
        var all=Condition.and(children);children.clear();
        assertEquals(FAIL,all.evaluate(null));
        assertEquals(PASS,Condition.or(List.<Condition<Object>>of(c->PASS,never)).evaluate(null));
        assertEquals(0,called.get());
    }
    @Test void comparisonPreservesExactLongAndIeeeSemantics(){
        for(var op:Comparison.values())assertSame(op,Comparison.fromKey(op.getKey()));
        assertTrue(Comparison.GREATER.test(Long.MAX_VALUE,Long.MAX_VALUE-1));
        assertFalse(Comparison.EQUAL.test(Long.MAX_VALUE,Long.MAX_VALUE-1));
        assertFalse(Comparison.EQUAL.test(Double.NaN,Double.NaN));
        assertTrue(Comparison.EQUAL.test(-0.0,0.0));
        assertThrows(IllegalArgumentException.class,()->Comparison.fromKey("!="));
    }
    @Test void inclusiveWindowsAndInvalidThresholds(){
        var w=new ConditionBounds.CyclicWindow(8,2,10);
        for(long x:new long[]{8,9,0,1,2,12,-1})assertTrue(w.contains(x));
        assertFalse(w.contains(3));assertFalse(w.contains(7));
        assertTrue(new ConditionBounds.CyclicWindow(2,2,10).contains(12));
        assertThrows(IllegalArgumentException.class,()->new ConditionBounds.CyclicWindow(0,10,10));
        assertThrows(IllegalArgumentException.class,()->ConditionBounds.threshold(Double.NaN,0,1));
    }
    @Test void registeredPredicatesRemainLateBoundAndFailClosed(){
        var r=new ConditionRegistry<String>(id->id.startsWith("fixture:"));
        var gate=r.lookup("fixture:a");
        assertEquals(UNAVAILABLE,gate.evaluate("a"));
        r.register("fixture:a",s->s.equals("a")?PASS:FAIL);
        assertEquals(PASS,gate.evaluate("a"));assertEquals(FAIL,gate.evaluate("b"));
        assertThrows(IllegalArgumentException.class,()->r.register("fixture:a",s->PASS));
        assertThrows(IllegalArgumentException.class,()->r.register("bad",s->PASS));
        r.register("fixture:runtime",s->{throw new IllegalStateException();});
        r.register("fixture:linkage",s->{throw new NoClassDefFoundError();});
        r.register("fixture:null",s->null);
        for(String id:List.of("fixture:runtime","fixture:linkage","fixture:null"))
            assertEquals(UNAVAILABLE,Condition.not(r.lookup(id)).evaluate("a"));
        assertEquals(UNAVAILABLE,new ConditionRegistry<String>(id->true).lookup("fixture:a").evaluate("a"));
    }
}
