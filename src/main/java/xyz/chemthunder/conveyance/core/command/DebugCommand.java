package xyz.chemthunder.conveyance.core.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import xyz.chemthunder.conveyance.core.util.MonolithManager;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

/**
 * @author Chemthunder
 */
@SuppressWarnings("unused")
public abstract class DebugCommand {
    public static void load(CommandDispatcher<CommandSourceStack> disp, CommandBuildContext ctx, Commands.CommandSelection sel) {
        disp.register(literal("conveyance").requires(DebugCommand::loads)
                .then(literal("stage")
                        .then(argument("start", BlockPosArgument.blockPos())
                                .then(argument("end", BlockPosArgument.blockPos())
                                        .executes(context -> {
                                            ServerPlayer serverPlayer = context.getSource().getPlayer();

                                            if (serverPlayer != null) {
                                                BlockPos start = BlockPosArgument.getBlockPos(context, "start");
                                                BlockPos end = BlockPosArgument.getBlockPos(context, "end");

                                                if (!serverPlayer.getMainHandItem().isEmpty()) {
                                                    ItemStack stack = serverPlayer.getMainHandItem();

                                                    MonolithManager monolithManager = MonolithManager.get(context.getSource().getLevel());

                                                    monolithManager.stageDelivery(start, end, stack);
//
//                                                    stack.shrink(1);
                                                }
                                            }
                                            return Command.SINGLE_SUCCESS;
                                        })
                                )
                        )
                )
//                .then(literal("clear")
//                        .executes(context -> {
//                            LevelHandler handler = LevelHandler.unload(context);
//                            handler.clearDeliveries();
//                            return Command.SINGLE_SUCCESS;
//                        })
//                )
        );
    }

    public static boolean loads(CommandSourceStack stack) {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }
}
