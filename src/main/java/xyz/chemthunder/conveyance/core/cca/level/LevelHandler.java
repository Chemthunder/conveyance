package xyz.chemthunder.conveyance.core.cca.level;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.chemthunder.arboreal.api.util.LevelUtil;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.component.tick.CommonTickingComponent;
import xyz.chemthunder.conveyance.core.Conveyance;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Chemthunder
 */
@SuppressWarnings("unused")
public class LevelHandler implements AutoSyncedComponent, CommonTickingComponent {
    public static final ComponentKey<LevelHandler> KEY = ComponentRegistry.getOrCreate(
            Conveyance.id("level_handler"),
            LevelHandler.class
    );
    private final Level level;

    public List<Delivery> deliveries = new ArrayList<>();
    public List<BlockPos> points = new ArrayList<>();

    public LevelHandler(Level level) {
        this.level = level;
    }

    public void tick() {
        for (Delivery delivery : this.deliveries) {
            delivery.tick(level, this);

            for (Player player : level.players()) {
                player.sendOverlayMessage(Component.literal(delivery.progress + ""));
            }
        }
    }

    public void sync() {
        KEY.sync(level);
    }

    public void stageDelivery(BlockPos startPos, BlockPos endPos, ItemStack delivery) {
        Conveyance.LOGGER.info("Staged delivery from {} to {}, carrying {}", startPos.toShortString(), endPos.toShortString(), delivery.getItemName().getString());

        List<Delivery> stage = new ArrayList<>(deliveries);
        stage.add(new Delivery(startPos, endPos, delivery));
        deliveries = stage;
        sync();
    }

    public void popDelivery(Delivery delivery) {
        List<Delivery> stage = new ArrayList<>(deliveries);
        stage.remove(delivery);
        deliveries = stage;
        sync();
    }

    public void clearDeliveries() {
        List<Delivery> stage = new ArrayList<>(deliveries);
        stage.clear();
        deliveries = stage;
        sync();
    }

    public void readData(ValueInput readView) {
        deliveries = readView.read("Deliveries", Delivery.CODEC.listOf()).orElse(new ArrayList<>());
        points = readView.read("Points", BlockPos.CODEC.listOf()).orElse(new ArrayList<>());
    }

    public void writeData(ValueOutput writeView) {
        if (!deliveries.isEmpty()) writeView.store("Deliveries", Delivery.CODEC.listOf(), deliveries);
        if (!points.isEmpty()) writeView.store("Points", BlockPos.CODEC.listOf(), points);
    }

    public static LevelHandler unload(Level level) {
        return level.getComponent(KEY);
    }

    public static LevelHandler unload(CommandContext<CommandSourceStack> stackCommandContext) {
        return unload(stackCommandContext.getSource().getLevel());
    }

    public static class Delivery {
        public static final Codec<Delivery> CODEC;

        public final BlockPos startPos;
        public final BlockPos endPos;

        public final ItemStack delivery;

        public int progress;

        public Delivery(BlockPos startPos, BlockPos endPos, ItemStack delivery) {
            this.startPos = startPos;
            this.endPos = endPos;

            this.delivery = delivery;

            this.progress = this.calculate();
        }

        public void tick(Level level, LevelHandler levelHandler) {
            if (this.progress > 0) {
                this.progress--;
                if (this.progress <= 0) {
                    levelHandler.popDelivery(this);
                    this.deliver(level, levelHandler);
                }
            }
        }

        public void deliver(Level level, LevelHandler levelHandler) {
            Conveyance.LOGGER.info("Ended delivery, going from {} to {}, delivering {}", startPos, endPos, delivery.getItemName().getString());

            if (level instanceof ServerLevel serverLevel) {
                ItemEntity item = new ItemEntity(EntityTypes.ITEM, serverLevel);

                item.setItem(delivery);
                item.setPos(LevelUtil.blockPosToVec(endPos));

                Conveyance.LOGGER.info(item.blockPosition().toShortString());

                serverLevel.addFreshEntity(item);
            }
        }

        public int calculate() {
            return Math.toIntExact(Math.round(Math.hypot((this.startPos.getX() + this.startPos.getZ()), (this.endPos.getX() + this.endPos.getZ())) / 10));
        }

        public BlockPos getStartPos() {
            return startPos;
        }

        public BlockPos getEndPos() {
            return endPos;
        }

        public ItemStack getDelivery() {
            return delivery;
        }

        static {
            CODEC = RecordCodecBuilder.create(codec -> codec.group(
                    BlockPos.CODEC.fieldOf("startPos").forGetter(Delivery::getStartPos),
                    BlockPos.CODEC.fieldOf("endPos").forGetter(Delivery::getEndPos),

                    ItemStack.CODEC.fieldOf("delivery").forGetter(Delivery::getDelivery)
            ).apply(codec, Delivery::new));
        }
    }
}

