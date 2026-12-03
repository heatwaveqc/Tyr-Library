package io.github.heatwaveqc.tyr.library.time;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Last-accepted timestamps, not expiry deadlines. Host serializes access on its
 * logical thread and owns key identity, duration validation and lifecycle cleanup.
 * A backwards clock permits a fresh claim; equality at the interval permits it.
 * Reset compares the expected prior timestamp (including absence) before removal.
 * Values and units are host-defined; this is not persistent storage. */
public final class TimestampCooldowns<O,K> {
    private final Map<O,Map<K,Long>> players=new HashMap<>();
    public boolean claim(O player,K key,long now,int ticks){
        var recent=players.computeIfAbsent(player,ignored->new HashMap<>());
        long last=recent.getOrDefault(key,Long.MIN_VALUE);
        if(last!=Long.MIN_VALUE&&now>=last&&now-last<ticks)return false;
        recent.put(key,now);
        return true;
    }
    public Set<K> keys(O player){return Set.copyOf(players.getOrDefault(player,Map.of()).keySet());}
    public Long last(O player,K key){return players.getOrDefault(player,Map.of()).get(key);}
    public void reset(O player,K key,Long expected){
        if(!Objects.equals(last(player,key),expected))throw new IllegalStateException("Cooldown changed");
        var rows=players.get(player);
        if(rows!=null){rows.remove(key);if(rows.isEmpty())players.remove(player);}
    }
    public void forget(O player){players.remove(player);}
    public void clear(){players.clear();}
}
