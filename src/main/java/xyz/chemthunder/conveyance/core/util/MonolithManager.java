package xyz.chemthunder.conveyance.core.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.chemthunder.arboreal.api.util.LevelUtil;
import xyz.chemthunder.conveyance.core.Conveyance;
import xyz.chemthunder.conveyance.core.index.CAttachmentTypes;

import java.util.ArrayList;
import java.util.List;

import static xyz.chemthunder.conveyance.core.Conveyance.LOGGER;

/**
 * @author Chemthunder
 */
public class MonolithManager {
    public static final Codec<MonolithManager> CODEC = MapCodec.unitCodec(new MonolithManager());

    public List<BlockPos> monoliths;
    public List<Delivery> deliveries;

    public MonolithManager() {
        this.monoliths = new ArrayList<>();
        this.deliveries = new ArrayList<>();
    }

    public void tick(Level level) {
        if (!this.deliveries.isEmpty()) {
//            List<Delivery> queue = new ArrayList<>();
//
//            for (Delivery delivery : this.deliveries) {
//                if (delivery.progress <= 0) {
//                    queue.add(delivery);
//                }
//            }
//
//            LOGGER.info("Removed: {}", queue);
//
//            this.deliveries.removeAll(queue);

            List<Delivery> queue = new ArrayList<>();

            for (Delivery delivery : this.deliveries) {
                if (delivery.progress > 0) {
                    delivery.progress--;
                    if (delivery.progress <= 0) {
                        delivery.deploy(level);

                        queue.add(delivery);
                    }
                }
            }

            this.deliveries.removeAll(queue);
        }
    }

    public void stageDelivery(BlockPos startPos, BlockPos endPos, ItemStack cargo) {
        List<Delivery> stage = new ArrayList<>(deliveries);
        stage.add(new Delivery(startPos, endPos, cargo));
        this.deliveries = stage;

        LOGGER.info("Staged delivery from {} to {}, carrying {}",
                startPos.toShortString(),
                endPos.toShortString(),
                cargo.getItemName().getString()
        );
    }

    public static MonolithManager get(Level level) {
        return level.getAttachedOrCreate(CAttachmentTypes.MANAGER_HOLDER); // always assume one exists
    }

    public static class Delivery {
        public static final Codec<Delivery> CODEC;

        public final BlockPos start;
        public final BlockPos end;

        public final ItemStack cargo;

        public int progress;

        public Delivery(BlockPos start, BlockPos end, ItemStack cargo) {
            this.start = start;
            this.end = end;

            this.cargo = cargo;

            this.progress = CUtil.calculateDistanceInTicks(start, end);
        }

        public void tick(Level level, MonolithManager manager) {
            if (this.progress > 0) {
                this.progress--;
                if (this.progress == 0) {
                    this.deploy(level);
                }
            }
        }

        public void deploy(Level level) {
            LOGGER.info("Ended delivery at {} from {} to {}, carrying {}",
                    level.getGameTime(),
                    start.toShortString(),
                    end.toShortString(),
                    cargo.getItemName().getString()
            );

            ItemEntity itemEntity = new ItemEntity(EntityTypes.ITEM, level);

            itemEntity.setItem(cargo);

            itemEntity.setPos(LevelUtil.blockPosToVec(end));

            level.addFreshEntity(itemEntity);

            for (Player player : level.players()) {
                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.connection.send(new ClientboundAddEntityPacket(itemEntity, 0, end));
                }
            }
        }

        static {
            CODEC = RecordCodecBuilder.create(codec -> codec.group(
                    BlockPos.CODEC.fieldOf("start").forGetter((delivery -> delivery.start)),
                    BlockPos.CODEC.fieldOf("end").forGetter((delivery -> delivery.end)),

                    ItemStack.CODEC.fieldOf("cargo").forGetter(delivery -> delivery.cargo)
            ).apply(codec, Delivery::new));
        }
    }
}


