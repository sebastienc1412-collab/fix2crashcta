package com.example.attrcompat;

import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

@Mod(AttrCompat.MOD_ID)
public class AttrCompat {
    public static final String MOD_ID = "attrcompat";
    public static final Logger LOGGER = LogUtils.getLogger();

    public AttrCompat() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, AttrCompatConfig.SPEC);
        // LOWEST: run after every other mod has had its say on entity attributes.
        FMLJavaModLoadingContext.get().getModEventBus()
                .addListener(EventPriority.LOWEST, AttrCompat::onAttributeModification);
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> AttrCompatCommand.register(e.getDispatcher()));
    }

    private static void onAttributeModification(EntityAttributeModificationEvent event) {
        Set<String> namespaces = AttrCompatConfig.registerNamespaces();
        Set<String> ids = AttrCompatConfig.registerAttributes();

        Set<Attribute> wanted = new LinkedHashSet<>();
        for (Map.Entry<net.minecraft.resources.ResourceKey<Attribute>, Attribute> e : ForgeRegistries.ATTRIBUTES.getEntries()) {
            var loc = e.getKey().location();
            if (namespaces.contains(loc.getNamespace()) || ids.contains(loc.toString())) {
                wanted.add(e.getValue());
            }
        }
        if (wanted.isEmpty()) {
            return;
        }

        int added = 0;
        for (EntityType<? extends LivingEntity> type : event.getTypes()) {
            for (Attribute attribute : wanted) {
                if (!event.has(type, attribute)) {
                    event.add(type, attribute); // default value of the attribute
                    added++;
                }
            }
        }
        LOGGER.info("Added {} missing attribute entries across {} living entity types ({} attributes).",
                added, event.getTypes().size(), wanted.size());
    }
}
