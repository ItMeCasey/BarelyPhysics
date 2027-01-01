package com.itmecasey.barelyphysics.forge.client;

/** What the physics drawing needs beyond vanilla's item render state. Added to that class by a mixin. */
public interface PhysicsState {
    /** Stores this frame's values; null leaves the item to vanilla. */
    void barelyphysics$extract(PhysicsClient.Pose pose);

    PhysicsClient.Pose barelyphysics$pose();
}
