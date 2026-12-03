package io.github.heatwaveqc.tyr.library.compat;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.LoadingModList;

/** Loader metadata adapters only; never resolve classes belonging to optional mods. */
public final class NeoForgeProviderVersions {
    private NeoForgeProviderVersions() {}

    /** Use during mixin selection, before runtime mod containers exist. */
    public static ProviderVersions early() { return NeoForgeProviderVersions::earlyVersion; }

    /** Use when composing runtime services; no fallback to early metadata. */
    public static ProviderVersions runtime() { return NeoForgeProviderVersions::runtimeVersion; }

    private static String earlyVersion(String id) {
        var list = LoadingModList.get();
        if (list == null) return null;
        return list.getMods().stream().filter(mod -> mod.getModId().equals(id))
            .map(mod -> mod.getVersion().toString()).findFirst().orElse(null);
    }

    private static String runtimeVersion(String id) {
        var mods = ModList.get();
        return mods == null ? null : mods.getModContainerById(id)
            .map(container -> container.getModInfo().getVersion().toString()).orElse(null);
    }
}
