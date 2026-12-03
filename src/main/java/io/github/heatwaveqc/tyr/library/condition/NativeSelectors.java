package io.github.heatwaveqc.tyr.library.condition;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Native exact ID/tag/wildcard matching only; missing registry evidence is a separate contract. */
public final class NativeSelectors {
    private NativeSelectors(){}
    private static ResourceLocation location(String value) {
        return ResourceLocation.parse(value.startsWith("#") ? value.substring(1) : value);
    }
    public static boolean damageSource(String selector, DamageSource source) {
        if (selector.isEmpty() || selector.equals("*")) return true;
        String key = selector.startsWith("#") ? selector.substring(1) : selector;
        ResourceLocation id = ResourceLocation.parse(key);
        return selector.startsWith("#") ?
            source.is(TagKey.create(Registries.DAMAGE_TYPE,id)) :
            source.is(net.minecraft.resources.ResourceKey.create(Registries.DAMAGE_TYPE,id));
    }

    public static boolean block(String selector, BlockState state) {
        if (selector.isEmpty() || selector.equals("*")) return true;
        return selector.startsWith("#") ?
            state.is(TagKey.create(Registries.BLOCK,location(selector))) :
            BuiltInRegistries.BLOCK.getKey(state.getBlock()).equals(location(selector));
    }
    public static boolean entity(String selector, LivingEntity target) {
        if (selector.isEmpty() || selector.equals("*")) return true;
        return selector.startsWith("#") ?
            target.getType().is(TagKey.create(Registries.ENTITY_TYPE,location(selector))) :
            BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()).equals(location(selector));
    }
    public static boolean item(String selector, ItemStack stack) {
        if (selector.isEmpty() || selector.equals("*")) return true;
        return selector.startsWith("#") ?
            stack.is(TagKey.create(Registries.ITEM,location(selector))) :
            BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(location(selector));
    }
}
