package com.example.attrcompat;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public final class AttributeFallback {

    private static final Set<ResourceLocation> WARNED = ConcurrentHashMap.newKeySet();

    private AttributeFallback() {}

    /** @return a detached instance with the attribute's default value, or null to keep vanilla behaviour. */
    public static AttributeInstance create(Attribute attribute) {
        ResourceLocation id = ForgeRegistries.ATTRIBUTES.getKey(attribute);
        if (id == null || !AttrCompatConfig.shouldFallback(id)) {
            return null;
        }
        if (AttrCompatConfig.logFallbacks() && WARNED.add(id)) {
            warn(id);
        }
        return new AttributeInstance(attribute, inst -> { });
    }

    private static void warn(ResourceLocation id) {
        // Show the first few non-vanilla callers: usually the mod that asked for the attribute.
        String callers = StackWalker.getInstance().walk(frames -> frames
                .map(StackWalker.StackFrame::getClassName)
                .filter(n -> !n.startsWith("net.minecraft.")
                        && !n.startsWith("com.example.attrcompat.")
                        && !n.startsWith("java.")
                        && !n.startsWith("jdk.")
                        && !n.startsWith("net.minecraftforge.eventbus.")
                        && !n.startsWith("org.spongepowered."))
                .distinct()
                .limit(4)
                .collect(Collectors.joining(" <- ")));
        AttrCompat.LOGGER.warn("Entity lacked attribute '{}'; returned its default value instead of crashing. "
                + "Mod code involved: {}. Consider reporting this to those mods' authors, "
                + "or add the attribute/namespace to the 'registration' section of attrcompat-common.toml.",
                id, callers.isEmpty() ? "(unknown)" : callers);
    }
}
