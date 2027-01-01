// Adapted from ItemPhysic Lite by CreativeMD (LGPL-3.0); modified for Barely Physics in December 2026.
package com.itmecasey.barelyphysics.forge.mixin;

import com.itmecasey.barelyphysics.forge.client.ItemEntityExtender;
import com.itmecasey.barelyphysics.forge.client.PhysicsConfig;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin implements ItemEntityExtender {
    @Unique
    private boolean barelyphysics$vanilla;

    @Override
    public boolean barelyphysics$vanillaRendered() {
        return barelyphysics$vanilla;
    }

    @Inject(method = "onSyncedDataUpdated(Lnet/minecraft/network/syncher/EntityDataAccessor;)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;setEntityRepresentation(Lnet/minecraft/world/entity/Entity;)V"), require = 1)
    private void barelyphysics$checkItem(EntityDataAccessor<?> accessor, CallbackInfo ci) {
        ItemEntity self = (ItemEntity) (Object) this;
        if (((Entity) self).level().isClientSide) {
            barelyphysics$vanilla = PhysicsConfig.vanillaRendered(self.getItem());
        }
    }
}
