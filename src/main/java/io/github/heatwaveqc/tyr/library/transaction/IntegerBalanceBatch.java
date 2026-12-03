package io.github.heatwaveqc.tyr.library.transaction;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Ordered, immutable all-or-nothing balance projection; not an external side-effect transaction. */
public final class IntegerBalanceBatch {
    private IntegerBalanceBatch(){}
    public enum Operation { ADD, SET, SPEND }
    public record Change<K>(K id,int initial,int capacity,Operation operation,long amount){
        public Change{
            Objects.requireNonNull(id);Objects.requireNonNull(operation);
            if(capacity<1||initial<0||initial>capacity||(operation!=Operation.ADD&&amount<0))
                throw new IllegalArgumentException("Invalid balance change");
        }
    }
    public static int clamp(long amount,int capacity){
        if(capacity<1)throw new IllegalArgumentException("Invalid capacity");
        return (int)Math.max(0,Math.min(capacity,amount));
    }
    public static <K> Optional<Map<K,Integer>> apply(Map<K,Integer> values,List<Change<K>> changes,int maxEntries){
        if(maxEntries<0)throw new IllegalArgumentException("Invalid entry limit");
        var next=new HashMap<>(values);
        for(var change:changes){
            int before=clamp(next.getOrDefault(change.id(),change.initial()),change.capacity());
            if(change.operation()==Operation.SPEND&&change.amount()>before)return Optional.empty();
            long after=switch(change.operation()){
                case ADD -> change.amount()>Long.MAX_VALUE-before?Long.MAX_VALUE:before+change.amount();
                case SET -> change.amount();
                case SPEND -> before-change.amount();
            };
            next.put(change.id(),clamp(after,change.capacity()));
        }
        return next.size()>maxEntries?Optional.empty():Optional.of(Map.copyOf(next));
    }
}
