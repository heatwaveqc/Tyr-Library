package io.github.heatwaveqc.tyr.library.attribute;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/** Reconcile caller-owned modifier IDs only; never write base values or health. Server-thread use. */
public final class OwnedAttributeModifiers {
    private OwnedAttributeModifiers() {}
    public static boolean changed(double oldAmount,Object oldOperation,double amount,Object operation) {
        return oldAmount!=amount||!Objects.equals(oldOperation,operation);
    }
    /** Entries to remove from their previous location, not from the desired location. */
    public static <K,V> Map<K,V> stale(Map<K,V> previous,Map<K,V> desired) {
        var stale=new LinkedHashMap<K,V>();
        previous.forEach((key,value)->{if(!Objects.equals(desired.get(key),value))stale.put(key,value);});
        return stale;
    }
    /** Caller supplies a reserved ID; zero means do not add a new modifier. */
    public static void reconcileTransient(AttributeInstance instance,ResourceLocation id,double amount,AttributeModifier.Operation operation) {
        AttributeModifier old=instance.getModifier(id);
        if(old!=null&&changed(old.amount(),old.operation(),amount,operation)){
            instance.removeModifier(id);
            old=null;
        }
        if(old==null&&amount!=0)instance.addTransientModifier(new AttributeModifier(id,amount,operation));
    }
    /** Reconcile a persistent reserved family, including saved entries not present in a session cache. */
    public static boolean reconcilePermanent(AttributeInstance instance,Map<ResourceLocation,AttributeModifier> desired,Predicate<ResourceLocation> owns) {
        Objects.requireNonNull(owns);
        for(var entry:desired.entrySet()){
            if(!entry.getKey().equals(entry.getValue().id())||!owns.test(entry.getKey()))
                throw new IllegalArgumentException("Desired modifier is outside owned family");
        }
        boolean modified=false;
        for(var old:List.copyOf(instance.getModifiers())){
            var id=old.id();
            if(owns.test(id)&&!desired.containsKey(id)){
                instance.removeModifier(id);
                modified=true;
            }
        }
        for(var modifier:desired.values()){
            var old=instance.getModifier(modifier.id());
            if(old==null||changed(old.amount(),old.operation(),modifier.amount(),modifier.operation())){
                instance.addOrReplacePermanentModifier(modifier);
                modified=true;
            }
        }
        return modified;
    }
}
