//package xyz.chemthunder.conveyance.core.util;
//
//import com.mojang.serialization.Codec;
//import com.mojang.serialization.codecs.RecordCodecBuilder;
//import net.minecraft.core.BlockPos;
//import net.minecraft.world.entity.EntityTypes;
//import net.minecraft.world.entity.item.ItemEntity;
//import net.minecraft.world.item.ItemStack;
//import net.minecraft.world.level.Level;
//import org.chemthunder.arboreal.api.util.LevelUtil;
//import org.chemthunder.arboreal.api.util.NetworkingUtil;
//import xyz.chemthunder.conveyance.core.networking.clientbound.SyncLevelHandlerPayload;
//
//import java.util.ArrayList;
//import java.util.List;
//
///**
// * @author Chemthunder
// *
// * <p>Assume per level</p>
// *
// * <p>To get delivery time, take the x and z values (added together) of both block positions, get hypoteneuse of that, then divide by 20</p>
// * <p></p>
// * <code>Math.toIntExact(Math.round(Math.hypot((startPos.getX() + startPos.getZ()), (endPos.getX() + endPos.getZ())) / 20))</code>
// */
//@SuppressWarnings("unused")
//public class LevelHandler {
//    public final Level level;
//
//    public List<BlockPos> pointPositions = new ArrayList<>();
//    public List<Delivery> deliveries = new ArrayList<>();
//
//    public LevelHandler(Level level) {
//        this.level = level;
//    }
//
//    public List<BlockPos> getPointPositions() {
//        return pointPositions;
//    }
//
//    public List<Delivery> getDeliveries() {
//        return deliveries;
//    }
//
//    public void tick() {
//        for (Delivery delivery : deliveries) {
//            delivery.tick();
//        }
//    }
//
//    public void sync() {
//        if (!level.isClientSide()) {
//            NetworkingUtil.sendToAll(level, new SyncLevelHandlerPayload(pointPositions));
//        }
//    }
//
//    public static class Delivery {
//        private final Level level;
//        private final LevelHandler levelHandler;
//
//        public final BlockPos startPos;
//        public final BlockPos endPos;
//
//        public final ItemStack delivery;
//
//        public int progress;
//
//        public Delivery(Level level, BlockPos startPos, BlockPos endPos, ItemStack delivery) {
//            this.level = level;
//            this.levelHandler = CUtil.levelHandler(level);
//
//            this.startPos = startPos;
//            this.endPos = endPos;
//            this.delivery = delivery;
//
//            this.progress = this.calculate();
//        }
//
//        public BlockPos getStartPos() {
//            return startPos;
//        }
//
//        public BlockPos getEndPos() {
//            return endPos;
//        }
//
//        public ItemStack getDelivery() {
//            return delivery;
//        }
//
//        public void tick() {
//            if (this.progress > 0) {
//                this.progress--;
//                if (this.progress <= 0) {
//                    levelHandler.deliveries.remove(this);
//                    this.deliver();
//                }
//            }
//        }
//
//        public void deliver() {
//            ItemEntity itemEntity = new ItemEntity(EntityTypes.ITEM, level);
//
//            itemEntity.setItem(delivery);
//
//            itemEntity.setPos(LevelUtil.blockPosToVec(endPos));
//
//            level.addFreshEntity(itemEntity);
//        }
//
//        public int calculate() {
//            return Math.toIntExact(Math.round(Math.hypot((startPos.getX() + startPos.getZ()), (endPos.getX() + endPos.getZ())) / 20));
//        }
//
//        public static final Codec<Delivery> CODEC = RecordCodecBuilder.create(codec -> codec.group(
//
//        ))
//    }
//
//    public static final Codec<LevelHandler> CODEC = RecordCodecBuilder.create(codec -> codec.group(
//            BlockPos.CODEC.listOf().fieldOf("points").forGetter(LevelHandler::getPointPositions)
//    ));
//}
