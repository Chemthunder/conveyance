package xyz.chemthunder.conveyance.core.util;

import net.minecraft.core.BlockPos;

/**
 * @author Chemthunder
 */
public abstract class CUtil {
    public static int calculateDistanceInTicks(BlockPos startPos, BlockPos endPos) {
        return Math.toIntExact(Math.round(Math.hypot((startPos.getX() + startPos.getZ()), (endPos.getX() + endPos.getZ())) / 10));
    }
}
