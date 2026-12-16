package xyz.chemthunder.conveyance.core.networking;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import org.chemthunder.arboreal.api.core.task.NetworkingTask;
import xyz.chemthunder.conveyance.core.networking.clientbound.SyncLevelHandlerPayload;

/**
 * @author Chemthunder
 */
public class CNetworking extends NetworkingTask {
    public void registerTypes() {
        PayloadTypeRegistry.clientboundPlay().register(SyncLevelHandlerPayload.TYPE, SyncLevelHandlerPayload.CODEC);
    }

    public void serverbound() {

    }

    @Environment(EnvType.CLIENT)
    public void clientbound() {
        ClientPlayNetworking.registerGlobalReceiver(SyncLevelHandlerPayload.TYPE, new SyncLevelHandlerPayload.Receiver());
    }
}
