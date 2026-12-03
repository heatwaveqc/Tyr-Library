package io.github.heatwaveqc.tyr.library.state;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Copy-on-write helpers for caller-owned immutable state snapshots. */
public final class ImmutableState {
    private ImmutableState(){}
    public static <K,V> Map<K,List<V>> copyLists(Map<K,List<V>> source){
        var copy=new HashMap<K,List<V>>();
        source.forEach((key,value)->copy.put(key,List.copyOf(value)));
        return Map.copyOf(copy);
    }
    public static <K,V> Map<K,V> with(Map<K,V> source,K key,V value){
        var copy=new HashMap<>(source);copy.put(key,value);return Map.copyOf(copy);
    }
}
