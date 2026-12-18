package xyz.chemthunder.conveyance.core.index;

import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import org.chemthunder.arboreal.api.core.task.AttachmentTask;
import xyz.chemthunder.conveyance.core.Conveyance;
import xyz.chemthunder.conveyance.core.util.MonolithManager;

/**
 * @author Chemthunder
 */
public interface CAttachmentTypes {
    AttachmentTask task = Conveyance.MAIN.createTask(AttachmentTask::new);

    AttachmentType<MonolithManager> MANAGER_HOLDER = task.create("manager_holder",
            builder -> builder
                    .persistent(MonolithManager.CODEC)
                    .syncWith(ByteBufCodecs.fromCodec(MonolithManager.CODEC), AttachmentSyncPredicate.all())
                    .initializer(MonolithManager::new)
    );
}
