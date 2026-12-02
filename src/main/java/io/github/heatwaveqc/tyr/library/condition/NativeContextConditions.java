package io.github.heatwaveqc.tyr.library.condition;

import io.github.heatwaveqc.tyr.library.registry.RegistryMembership;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import java.util.List;
import java.util.Set;
import static io.github.heatwaveqc.tyr.library.condition.Condition.Result.*;

/** Read-only vanilla context predicates; query budgets and cache lifetime preserve the first consumer contract. */
public final class NativeContextConditions {
    private NativeContextConditions(){}
    private static Condition.Result truth(boolean value){return value?PASS:FAIL;}
    public static Condition<ServerPlayer> meter(String type,Comparison comparison,double value){
        double threshold=ConditionBounds.threshold(value,0,type.equals("food_level")?20:1);
        return player->{
            double current=switch(type){
                case "health_fraction"->player.getHealth()/Math.max(1,player.getMaxHealth());
                case "food_level"->player.getFoodData().getFoodLevel();
                default->throw new IllegalArgumentException("Unknown meter "+type);
            };
            return truth(comparison.test(current,threshold));
        };
    }
    public static Condition<ServerPlayer> time(int start,int end){
        var window=new ConditionBounds.CyclicWindow(start,end,24000);
        return p->truth(window.contains(p.level().getDayTime()));
    }
    public static Condition<ServerPlayer> moon(int phase){
        if(phase<0||phase>7)throw new IllegalArgumentException("Invalid moon phase");
        return p->p.level().dimensionType().natural()?truth(p.level().getMoonPhase()==phase):UNAVAILABLE;
    }
    /** Per-predicate short cache; unloaded chunks never scanned or forced. */
    public static Condition<ServerPlayer> nearbyBlock(String target,int radius,int minimum){
        if(!target.matches("#?[a-z0-9_.-]+:[a-z0-9_./-]+")||radius<1||radius>4||minimum<1||minimum>128)
            throw new IllegalArgumentException("Unsafe nearby-block condition");
        boolean tag=target.startsWith("#");
        var id=ResourceLocation.parse(tag?target.substring(1):target);
        record Sample(net.minecraft.world.level.Level level,net.minecraft.core.BlockPos pos,long tick,Condition.Result result){}
        var cache=new java.util.WeakHashMap<ServerPlayer,Sample>();
        return p->{
            if(tag?!RegistryMembership.tagResolved(BuiltInRegistries.BLOCK,TagKey.create(Registries.BLOCK,id)):!RegistryMembership.idResolved(BuiltInRegistries.BLOCK,id))return UNAVAILABLE;
            var level=p.serverLevel();var center=p.blockPosition();long now=level.getGameTime();
            var old=cache.get(p);
            if(old!=null&&old.level()==level&&old.pos().equals(center)&&now>=old.tick()&&now-old.tick()<20)return old.result();
            int count=0;boolean incomplete=false;
            for(var pos:net.minecraft.core.BlockPos.betweenClosed(center.offset(-radius,-radius,-radius),center.offset(radius,radius,radius))){
                if(center.distSqr(pos)>radius*radius||level.isOutsideBuildHeight(pos))continue;
                if(!level.hasChunkAt(pos)){incomplete=true;continue;}
                if(blockMatches(target,level.getBlockState(pos))&&++count>=minimum){cache.put(p,new Sample(level,center,now,PASS));return PASS;}
            }
            var result=incomplete?UNAVAILABLE:FAIL;cache.put(p,new Sample(level,center,now,result));return result;
        };
    }
    /** The native supporting block, not merely any block nearby or beneath a flying player. */
    public static Condition<ServerPlayer> standingOn(String target){
        if(target==null||!target.matches("#?[a-z0-9_.-]+:[a-z0-9_./-]+"))
            throw new IllegalArgumentException("Standing condition needs explicit block ID/tag");
        boolean tag=target.startsWith("#");
        var id=ResourceLocation.parse(tag?target.substring(1):target);
        return p->{
            if(tag?!RegistryMembership.tagResolved(BuiltInRegistries.BLOCK,TagKey.create(Registries.BLOCK,id)):!RegistryMembership.idResolved(BuiltInRegistries.BLOCK,id))return UNAVAILABLE;
            if(!p.onGround())return FAIL;
            var pos=p.getOnPos();var level=p.serverLevel();
            if(!level.hasChunkAt(pos))return UNAVAILABLE;
            return truth(blockMatches(target,level.getBlockState(pos)));
        };
    }
    /** Direct sky exposure with effective daylight, not torch light or unadjusted skylight at night. */
    public static Condition<ServerPlayer> sunlight(Comparison comparison,double value){
        double threshold=ConditionBounds.threshold(value,0,15);
        return p->{
            var level=p.serverLevel();var pos=net.minecraft.core.BlockPos.containing(p.getEyePosition());
            if(!level.dimensionType().hasSkyLight())return FAIL;
            if(!level.hasChunkAt(pos))return UNAVAILABLE;
            if(!level.canSeeSky(pos))return FAIL;
            int light=daylight(level.getBrightness(net.minecraft.world.level.LightLayer.SKY,pos),level.getSkyDarken());
            return truth(comparison.test(light,threshold));
        };
    }
    public static Condition<ServerPlayer> weather(String value){
        if(!Set.of("clear","rain","thunder").contains(value))throw new IllegalArgumentException("Unknown weather");
        return p->{
            boolean rain=p.level().isRainingAt(p.blockPosition());
            return truth(switch(value){case "clear"->!rain;case "rain"->rain;default->rain&&p.level().isThundering();});
        };
    }
    public static Condition<ServerPlayer> state(String name,boolean expected){
        if(name==null||!Set.of("sneaking","sprinting","underwater","in_lava","burning","wet","submerged_lava","swimming","on_ground","sky_visible","empty_hand","empty_hands","unarmored").contains(name))
            throw new IllegalArgumentException("Unknown movement/environment state");
        return p->truth(expected==switch(name){
            case "sneaking"->p.isCrouching();
            case "sprinting"->p.isSprinting();
            case "underwater"->p.isUnderWater();
            case "in_lava"->p.isInLava();
            case "burning"->p.isOnFire();
            case "wet"->p.isInWaterOrRain();
            case "submerged_lava"->p.isEyeInFluid(net.minecraft.tags.FluidTags.LAVA);
            case "swimming"->p.isSwimming();
            case "on_ground"->p.onGround();
            case "sky_visible"->p.level().canSeeSky(p.blockPosition().above());
            case "empty_hand"->p.getMainHandItem().isEmpty();
            case "empty_hands"->p.getMainHandItem().isEmpty()&&p.getOffhandItem().isEmpty();
            default->{boolean empty=true;for(var stack:p.getArmorSlots())if(!stack.isEmpty())empty=false;yield empty;}
        });
    }

    public static Condition<ServerPlayer> equipped(String slot,String target){
        List<EquipmentSlot> slots=switch(slot){
            case "mainhand"->List.of(EquipmentSlot.MAINHAND);
            case "offhand"->List.of(EquipmentSlot.OFFHAND);
            case "head"->List.of(EquipmentSlot.HEAD);
            case "chest"->List.of(EquipmentSlot.CHEST);
            case "legs"->List.of(EquipmentSlot.LEGS);
            case "feet"->List.of(EquipmentSlot.FEET);
            case "armor"->List.of(EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET);
            case "any"->List.of(EquipmentSlot.MAINHAND,EquipmentSlot.OFFHAND,EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET);
            default->throw new IllegalArgumentException("Unknown equipment slot");
        };
        boolean wildcard=target.equals("*"), tag=target.startsWith("#");
        if(!wildcard&&!target.matches("#?[a-z0-9_.-]+:[a-z0-9_./-]+"))throw new IllegalArgumentException("Invalid item selector");
        ResourceLocation id=wildcard?null:ResourceLocation.parse(tag?target.substring(1):target);
        return p->{
            if(!wildcard&&(tag?!RegistryMembership.tagResolved(BuiltInRegistries.ITEM,TagKey.create(Registries.ITEM,id)):!RegistryMembership.idResolved(BuiltInRegistries.ITEM,id)))return UNAVAILABLE;
            return truth(slots.stream().map(p::getItemBySlot).anyMatch(stack->!stack.isEmpty()&&itemMatches(target,stack)));
        };
    }

    private static boolean blockMatches(String selector,net.minecraft.world.level.block.state.BlockState state){
        if(selector.isEmpty()||selector.equals("*"))return true;
        var id=ResourceLocation.parse(selector.startsWith("#")?selector.substring(1):selector);
        return selector.startsWith("#")?state.is(TagKey.create(Registries.BLOCK,id)):
            BuiltInRegistries.BLOCK.getKey(state.getBlock()).equals(id);
    }
    private static boolean itemMatches(String selector,net.minecraft.world.item.ItemStack stack){
        if(selector.isEmpty()||selector.equals("*"))return true;
        var id=ResourceLocation.parse(selector.startsWith("#")?selector.substring(1):selector);
        return selector.startsWith("#")?stack.is(TagKey.create(Registries.ITEM,id)):
            BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(id);
    }
    public static int daylight(int sky,int darken){
        return Math.max(0,Math.min(15,sky)-Math.max(0,darken));
    }
}
