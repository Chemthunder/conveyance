package xyz.chemthunder.conveyance.core.event;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostChainConfig;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerLinks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import xyz.chemthunder.conveyance.core.Conveyance;
import xyz.chemthunder.conveyance.core.index.CAttachmentTypes;
import xyz.chemthunder.conveyance.core.util.MonolithManager;

/**
 * @author Chemthunder
 */
public abstract class ManagerLifecycleEvents {
    public static void init() {
        ServerLifecycleEvents.SERVER_STARTING.register(new InitiateLifecycle());
        ServerTickEvents.START_LEVEL_TICK.register(new TickAll());
    }

    public static class InitiateLifecycle implements ServerLifecycleEvents.ServerStarting {
        public void onServerStarting(MinecraftServer server) {
            for (ResourceKey<Level> levelKey : server.levelKeys()) {
                ServerLevel serverLevel = server.getLevel(levelKey);

                if (serverLevel != null) {
                    if (!serverLevel.hasAttached(CAttachmentTypes.MANAGER_HOLDER)) {
                        serverLevel.setAttached(CAttachmentTypes.MANAGER_HOLDER, new MonolithManager());
                        Conveyance.LOGGER.info("Successfully created instance of Conveyance handlers for dimension: {}", levelKey.identifier());
                    }
                }
            }
        }
    }

    public static class TickAll implements ServerTickEvents.StartLevelTick {
        public void onStartTick(ServerLevel level) {
            MonolithManager monolithManager = MonolithManager.get(level);

            try {
                monolithManager.tick(level);
            } catch (Exception e) {
                Conveyance.LOGGER.error(e.getMessage());
                e.printStackTrace();
            } // fuck you java
        }
    }
}


