package io.github.heatwaveqc.tyr.library.compat;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

/** Caller-thread-confined, exact scope identity and tick cache. Explicit lifecycle cleanup. */
public final class TickObservationCache<K,V> {
    private record Entry<V>(Object scope,long tick,V value){}
    private final Map<K,Entry<V>> entries=new HashMap<>();
    public V observe(K key,Object scope,long tick,Supplier<? extends V> reader){
        Objects.requireNonNull(key);Objects.requireNonNull(scope);Objects.requireNonNull(reader);
        var old=entries.get(key);
        if(old!=null&&old.scope()==scope&&old.tick()==tick)return old.value();
        V fresh=Objects.requireNonNull(reader.get());
        entries.put(key,new Entry<>(scope,tick,fresh));return fresh;
    }
    public void forget(K key){entries.remove(key);}
    public void clear(){entries.clear();}
}
