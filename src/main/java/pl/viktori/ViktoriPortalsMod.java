package pl.viktori;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public class ViktoriPortalsMod implements ModInitializer {

    public static final String MOD_ID = "viktori-portals";

    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info(MOD_ID + " initializing");
        ServerLifecycleEvents.SERVER_STARTED.register(JsonManager::load);

        CommandRegistrationCallback.EVENT.register(TeleportPlayerCommand::register);

        // Destroying sign
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
            if (world instanceof ServerWorld && blockEntity instanceof SignBlockEntity) {
                if (PortalExitMap.INSTANCE.containsPortalExit(pos)) {
                    PortalExitMap.INSTANCE.removePortalExit(pos);
                    JsonManager.save(world.getServer());
                }
            }
            return true;
        });

        // Chunk loading: scan everything and save changes
        ServerChunkEvents.CHUNK_LOAD.register((world, chunk) -> {
            if (world.isClient()) return;

            boolean changed = false;
            for (BlockEntity be : chunk.getBlockEntities().values()) {
                if (be instanceof SignBlockEntity sign) {
                    if (updatePotentialPortalExit(sign.getPos(), PortalSignHelper.signTextToStringList(sign.getFrontText()))) {
                        changed = true;
                    }
                }
            }
            if (changed) {
                JsonManager.save(world.getServer());
            }
        });
    }

    public static boolean updatePotentialPortalExit(BlockPos pos, List<String> stringList) {
        Optional<String> portalName = PortalSignHelper.INSTANCE.getExitValueFromSignText(stringList);
        return portalName.filter(s -> PortalExitMap.INSTANCE.updatePortalExit(pos, s)).isPresent();
    }

}