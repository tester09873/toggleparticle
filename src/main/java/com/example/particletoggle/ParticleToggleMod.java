package com.example.particletoggle;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class ParticleToggleMod implements ClientModInitializer {
    public static final String MOD_ID = "particletoggle";

    private static boolean particlesOff = false;
    private KeyMapping toggleKey;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(MOD_ID, "main"));

        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.particletoggle.toggle",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_K, // default key, change it in Options > Controls > Key Binds
            category));

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(Minecraft mc) {
        while (toggleKey.consumeClick()) {
            particlesOff = !particlesOff;
            if (mc.player != null) {
                mc.player.displayClientMessage(
                    Component.literal("Particles: " + (particlesOff ? "OFF" : "ON")), true);
            }
        }

        // While off, wipe every particle at the end of each tick, before it can be drawn.
        if (particlesOff && mc.level != null) {
            mc.particleEngine.clearParticles();
        }
    }
}
