package com.itmecasey.barelyphysics.forge.mixin;

import com.itmecasey.barelyphysics.forge.client.PhysicsClient;
import com.itmecasey.barelyphysics.forge.client.PhysicsState;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemEntityRenderState.class)
public abstract class ItemEntityRenderStateMixin implements PhysicsState {
    @Unique
    private PhysicsClient.Pose barelyphysics$pose;

    @Override
    public void barelyphysics$extract(PhysicsClient.Pose pose) {
        barelyphysics$pose = pose;
    }

    @Override
    public PhysicsClient.Pose barelyphysics$pose() {
        return barelyphysics$pose;
    }
}
