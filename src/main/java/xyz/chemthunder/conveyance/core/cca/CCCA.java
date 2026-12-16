package xyz.chemthunder.conveyance.core.cca;

import org.ladysnake.cca.api.v8.level.LevelComponentFactoryRegistry;
import org.ladysnake.cca.api.v8.level.LevelComponentInitializer;
import xyz.chemthunder.conveyance.core.cca.level.LevelHandler;

/**
 * @author Chemthunder
 */
public class CCCA implements LevelComponentInitializer {
    public void registerLevelComponentFactories(LevelComponentFactoryRegistry registry) {
        registry.register(LevelHandler.KEY, LevelHandler::new);
    }
}
