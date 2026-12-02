package io.github.heatwaveqc.tyr.library.attribute;

import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.server.Bootstrap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OwnedAttributeModifiersTest {
    private static final AttributeModifier.Operation ADD=AttributeModifier.Operation.ADD_VALUE;
    // Initialize vanilla registry state for native unit fixtures; no game/server launch.
    @BeforeAll static void bootstrapNativeFixtures(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("fixture",path);}
    private static AttributeInstance instance(){
        return new AttributeInstance(Holder.direct(new RangedAttribute("fixture.attribute",10,0,100)),ignored->{});
    }
    private static AttributeModifier mod(ResourceLocation id,double amount){return new AttributeModifier(id,amount,ADD);}
    @Test void transientReplacementZeroAndForeignIsolation(){
        var a=instance();var own=id("owned/one");var other=id("foreign");
        a.addTransientModifier(mod(other,3));
        OwnedAttributeModifiers.reconcileTransient(a,own,2,ADD);
        assertEquals(2,a.getModifier(own).amount());
        OwnedAttributeModifiers.reconcileTransient(a,own,4,ADD);
        assertEquals(4,a.getModifier(own).amount());
        OwnedAttributeModifiers.reconcileTransient(a,own,4,AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        assertEquals(AttributeModifier.Operation.ADD_MULTIPLIED_BASE,a.getModifier(own).operation());
        OwnedAttributeModifiers.reconcileTransient(a,own,0,ADD);
        assertNull(a.getModifier(own));assertEquals(3,a.getModifier(other).amount());assertEquals(10,a.getBaseValue());
    }
    @Test void permanentFamilyRecoversSavedEntriesAndRejectsForeignDesiredBeforeWriting(){
        var a=instance();var lost=id("owned/lost");var keep=id("owned/keep");var other=id("foreign");
        a.addOrReplacePermanentModifier(mod(lost,2));a.addOrReplacePermanentModifier(mod(other,5));
        var desired=Map.of(keep,mod(keep,3));
        java.util.function.Predicate<ResourceLocation> owns=i->i.getPath().startsWith("owned/");
        assertThrows(IllegalArgumentException.class,()->OwnedAttributeModifiers.reconcilePermanent(a,Map.of(other,mod(other,9)),owns));
        assertNotNull(a.getModifier(lost));assertEquals(5,a.getModifier(other).amount());
        assertTrue(OwnedAttributeModifiers.reconcilePermanent(a,desired,owns));
        assertNull(a.getModifier(lost));assertEquals(3,a.getModifier(keep).amount());assertEquals(5,a.getModifier(other).amount());
        assertFalse(OwnedAttributeModifiers.reconcilePermanent(a,desired,owns));
        assertTrue(OwnedAttributeModifiers.reconcilePermanent(a,Map.of(),owns));
        assertNull(a.getModifier(keep));assertNotNull(a.getModifier(other));assertEquals(10,a.getBaseValue());
    }
    @Test void movedOccurrenceAndSignedZero(){
        assertEquals(Map.of("moved","old","lost","armor"),OwnedAttributeModifiers.stale(Map.of("moved","old","lost","armor","keep","speed"),Map.of("moved","new","keep","speed")));
        assertFalse(OwnedAttributeModifiers.changed(0.0,ADD,-0.0,ADD));
    }
}
