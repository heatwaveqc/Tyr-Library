package io.github.heatwaveqc.tyr.library.area;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BoundedAreaSchedulerTest {
    @Test void cadenceRotationAndCallerBudgets(){
        var seen=new ArrayList<String>();
        var ops=List.of(op("c",3,4,seen),op("a",3,4,seen),op("b",3,4,seen));
        assertEquals(new BoundedAreaScheduler.Settlement(2,5),BoundedAreaScheduler.periodic(3,3,2,5,ops));
        assertEquals(List.of("b:4","c:1"),seen);
        seen.clear();
        assertEquals(new BoundedAreaScheduler.Settlement(0,0),BoundedAreaScheduler.periodic(4,3,2,5,ops));
        assertTrue(seen.isEmpty());
        assertFalse(BoundedAreaScheduler.due(3,4,3));
        assertTrue(BoundedAreaScheduler.due(6,4,3));
        assertTrue(BoundedAreaScheduler.due(0,Integer.MAX_VALUE,5));
        assertFalse(BoundedAreaScheduler.due(Integer.MAX_VALUE,Integer.MAX_VALUE,5));
    }
    private static BoundedAreaScheduler.Operation op(String id,int interval,int cap,List<String> seen){
        return new BoundedAreaScheduler.Operation(id,interval,cap,n->{seen.add(id+":"+n);return n;});
    }
    @Test void orderedChargesEmptyOperationsAndStopsAtLimits(){
        var seen=new ArrayList<String>();
        var empty=new BoundedAreaScheduler.Operation("z",99,4,n->{seen.add("empty");return 0;});
        var ops=List.of(empty,op("a",99,5,seen),op("b",99,5,seen));
        assertEquals(new BoundedAreaScheduler.Settlement(2,3),BoundedAreaScheduler.ordered(ops,3,3));
        assertEquals(List.of("empty","a:3"),seen);
        assertEquals(new BoundedAreaScheduler.Settlement(0,0),BoundedAreaScheduler.ordered(ops,0,3));
        assertThrows(IllegalArgumentException.class,()->BoundedAreaScheduler.ordered(ops,-1,3));
        for(int bad:new int[]{-1,2})
            assertThrows(IllegalStateException.class,()->BoundedAreaScheduler.ordered(List.of(new BoundedAreaScheduler.Operation("bad",1,1,n->bad)),1,1));
    }
}
