package xyz.chemthunder.conveyance.core;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.resources.Identifier;
import org.chemthunder.arboreal.api.core.Arboreal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import xyz.chemthunder.conveyance.core.command.DebugCommand;

/**
 * @author Chemthunder
 */
public class Conveyance implements ModInitializer {
	public static final String MOD_ID = "conveyance";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final Arboreal MAIN = new Arboreal(MOD_ID);

	public void onInitialize() {
		CommandRegistrationCallback.EVENT.register(DebugCommand::load);
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
