/* Registry membership pattern adapted from HaooooZhang/Epiphany, revision
 * 1cbffb31ef4474fec73d66f1a888b4db27c4a71d, BiomeCondition.java, via TMM PlayerConditions.
 * MIT: third_party_licenses/Epiphany.txt; TMM contributors 2026 modifications.
 */
package io.github.heatwaveqc.tyr.library.registry;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import java.util.Objects;
import java.util.function.BooleanSupplier;

/**
 * Live registry evidence; does not cache across datapack reloads, register entries,
 * force chunks, resolve optional provider classes, or choose a gameplay policy.
 * A present empty tag is resolved. The caller supplies the live registry and native
 * matching operation (holder, entity type, item stack, block state, etc.).
 * Query on the owning logical thread; matcher exceptions propagate to the host.
 */
public final class RegistryMembership {
    private RegistryMembership() {}

    public static <T> boolean tagResolved(Registry<T> registry, TagKey<T> tag) {
        return Objects.requireNonNull(registry).getTag(Objects.requireNonNull(tag)).isPresent();
    }

    public static <T> boolean idResolved(Registry<T> registry, ResourceLocation id) {
        return Objects.requireNonNull(registry).containsKey(Objects.requireNonNull(id));
    }

    public static <T> MembershipEvidence tag(Registry<T> registry, TagKey<T> tag,
                                              BooleanSupplier matches) {
        return MembershipEvidence.evaluate(tagResolved(registry, tag), matches);
    }

    public static <T> MembershipEvidence key(Registry<T> registry, ResourceKey<T> key,
                                              BooleanSupplier matches) {
        return MembershipEvidence.evaluate(
            Objects.requireNonNull(registry).getHolder(Objects.requireNonNull(key)).isPresent(), matches);
    }
}
