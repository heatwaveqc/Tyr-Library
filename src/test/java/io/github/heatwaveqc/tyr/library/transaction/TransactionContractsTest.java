package io.github.heatwaveqc.tyr.library.transaction;

import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static io.github.heatwaveqc.tyr.library.transaction.IntegerBalanceBatch.Operation.*;

class TransactionContractsTest {
    @Test void batchIsAtomicAndOrdered(){
        var prior=Map.of("a",5);
        var debit=new IntegerBalanceBatch.Change<>("a",0,10,SPEND,3);
        var fail=new IntegerBalanceBatch.Change<>("a",0,10,SPEND,3);
        assertTrue(IntegerBalanceBatch.apply(prior,List.of(debit,fail),2).isEmpty());
        assertEquals(Map.of("a",5),prior);
        var add=new IntegerBalanceBatch.Change<>("a",0,10,ADD,Long.MAX_VALUE);
        assertEquals(Map.of("a",7),IntegerBalanceBatch.apply(prior,List.of(add,debit),2).orElseThrow());
        assertTrue(IntegerBalanceBatch.apply(prior,List.of(new IntegerBalanceBatch.Change<>("b",0,10,SET,1)),1).isEmpty());
    }
    @Test void recentAndPermanentHistoriesAreDistinct(){
        assertEquals(List.of("b","c"),ReceiptHistory.appendRecent(List.of("a","b"),"c",2));
        assertEquals(List.of("b","c"),new ArrayList<>(ReceiptHistory.appendRecent(new LinkedHashSet<>(List.of("a","b")),"c",2)));
        assertTrue(ReceiptHistory.claimOnce(List.of("a"),"a",2).isEmpty());
        assertTrue(ReceiptHistory.claimOnce(List.of("a"),"b",1).isEmpty());
        assertEquals(List.of("a","b"),ReceiptHistory.claimOnce(List.of("a"),"b",2).orElseThrow());
    }
    @Test void paymentRequiresRealBoundedDebit(){
        assertEquals(5,MeasuredPayment.measured(3,-2,10,8,5));
        assertEquals(0,MeasuredPayment.measured(3,-2,10,8,4));
        assertEquals(0,MeasuredPayment.delta(Double.NaN,1));
        assertEquals(3,MeasuredPayment.proven(10,5,3,4));
        assertTrue(MeasuredPayment.funded(5,5));
        assertFalse(MeasuredPayment.funded(4,5));
    }
}
