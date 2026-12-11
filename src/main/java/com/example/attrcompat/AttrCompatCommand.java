package com.example.attrcompat;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/**
 * /attrcompat missing [attribute]
 * Lists every living entity type whose default attributes do NOT contain the attribute
 * (default: scgextra:general_damage_mult). Reports the real state, the runtime fallback does not hide it.
 */
public final class AttrCompatCommand {

    private static final ResourceLocation DEFAULT_ATTR = new ResourceLocation("scgextra", "general_damage_mult");

    private AttrCompatCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("attrcompat")
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("missing")
                        .executes(c -> run(c.getSource(), DEFAULT_ATTR))
                        .then(Commands.argument("attribute", ResourceLocationArgument.id())
                                .executes(c -> run(c.getSource(), ResourceLocationArgument.getId(c, "attribute"))))));
    }

    @SuppressWarnings("unchecked")
    private static int run(CommandSourceStack source, ResourceLocation id) {
        Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(id);
        if (attribute == null) {
            source.sendFailure(Component.literal("Unknown attribute: " + id));
            return 0;
        }

        List<String> missing = new ArrayList<>();
        int total = 0;
        for (EntityType<?> type : ForgeRegistries.ENTITY_TYPES.getValues()) {
            if (!DefaultAttributes.hasSupplier(type)) continue; // not a living entity type
            total++;
            AttributeSupplier supplier = DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>) type);
            if (!supplier.hasAttribute(attribute)) {
                missing.add(String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(type)));
            }
        }
        missing.sort(String::compareTo);

        AttrCompat.LOGGER.info("[attrcompat] {}: {} of {} living entity types lack it: {}",
                id, missing.size(), total, missing);

        int count = missing.size();
        int checked = total;
        if (count == 0) {
            source.sendSuccess(() -> Component.literal("All " + checked + " living entity types have " + id), false);
        } else {
            source.sendSuccess(() -> Component.literal(count + " of " + checked + " living entity types LACK " + id
                    + " (full list in latest.log):"), false);
            int shown = Math.min(count, 40);
            for (int i = 0; i < shown; i++) {
                String line = " - " + missing.get(i);
                source.sendSuccess(() -> Component.literal(line), false);
            }
            if (count > shown) {
                int rest = count - shown;
                source.sendSuccess(() -> Component.literal(" ... and " + rest + " more"), false);
            }
        }
        return count;
    }
}
