package com.example.attrcompat.mixin;

import com.example.attrcompat.AttributeFallback;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Vanilla's private getAttributeInstance() throws IllegalArgumentException
 * ("Can't find attribute ...") when an entity type doesn't have the attribute.
 * This is what getValue()/getBaseValue()/getModifierValue() go through.
 * Here we hand back a throw-away instance holding the attribute's default value instead.
 */
@Mixin(AttributeSupplier.class)
public abstract class AttributeSupplierMixin {

    @Inject(method = "getAttributeInstance", at = @At("HEAD"), cancellable = true)
    private void attrcompat$fallback(Attribute attribute, CallbackInfoReturnable<AttributeInstance> cir) {
        if (!((AttributeSupplier) (Object) this).hasAttribute(attribute)) {
            AttributeInstance fallback = AttributeFallback.create(attribute);
            if (fallback != null) {
                cir.setReturnValue(fallback);
            }
        }
    }
}
