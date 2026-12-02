package io.github.heatwaveqc.tyr.library.condition;

import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/** Late-bound trusted predicate registration; lookup and provider failure are unavailable, not false. */
public final class ConditionRegistry<C> {
    private final ConcurrentHashMap<String,Condition<C>> entries=new ConcurrentHashMap<>();
    private final Predicate<String> validId;
    public ConditionRegistry(Predicate<String> validId){this.validId=Objects.requireNonNull(validId);}
    public void register(String id,Condition<C> predicate){
        if(!validId.test(id)||entries.putIfAbsent(id,Objects.requireNonNull(predicate))!=null)
            throw new IllegalArgumentException("Invalid or duplicate provider flag "+id);
    }
    public Condition<C> lookup(String id){
        Objects.requireNonNull(id);
        return context->{
            var condition=entries.get(id);
            if(condition==null)return Condition.Result.UNAVAILABLE;
            try{return Objects.requireNonNull(condition.evaluate(context));}
            catch(RuntimeException|LinkageError e){return Condition.Result.UNAVAILABLE;}
        };
    }
}
