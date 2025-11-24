package pl.viktori.mixin;

import net.minecraft.block.AbstractPressurePlateBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.PressurePlateBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SignText;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCollisionHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.viktori.PortalExitMap;
import pl.viktori.PortalSignHelper;
import pl.viktori.TeleportPlayerCommand;

import java.util.Optional;

@Mixin(AbstractPressurePlateBlock.class)
public class WarpedPlateMixin {

    private static int MAX_Y_DIFFERENCE = 5;
    private static int MAX_X_DIFFERENCE = 1;

    @Inject(at = @At("HEAD"), method = "onEntityCollision")
    private void onSteppedOn(BlockState state, World world, BlockPos pos, Entity entity, EntityCollisionHandler handler, boolean bl, CallbackInfo ci) {

        if (world.isClient()) {
            return;
        }

        if (!state.isOf(Blocks.WARPED_PRESSURE_PLATE)) {
            return;
        }

        if (entity instanceof ServerPlayerEntity player) {
            boolean isPressed = state.get(PressurePlateBlock.POWERED);
            if (!isPressed) {
                for (int y = pos.getY(); y <= pos.getY() + MAX_Y_DIFFERENCE; y++) {
                    for (int x = pos.getX() - MAX_X_DIFFERENCE; x <= pos.getX() + MAX_X_DIFFERENCE; x++) {
                        for (int z = pos.getZ() - MAX_X_DIFFERENCE; z <= pos.getZ() + MAX_X_DIFFERENCE; z++) {
                            BlockPos entrancePos = new BlockPos(x, y, z);
                            Optional<BlockPos> destinationPos = teleportPresentAndActive(world, player, entrancePos);
                            if (destinationPos.isPresent()) {
                                TeleportPlayerCommand.performTeleport(player, destinationPos.get());
                                return;
                            }
                        }
                    }
                }
            }
        }
    }

    private Optional<BlockPos> teleportPresentAndActive(World world, ServerPlayerEntity player, BlockPos pos) {
        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (blockEntity instanceof SignBlockEntity signEntity) {
            SignText frontText = signEntity.getFrontText();
            // Optional: signEntity.getBackText(); for back text
            Optional<String> entrance = PortalSignHelper.INSTANCE.getEntranceValueFromSignText(frontText);
            if (entrance.isPresent()) {
                return PortalExitMap.INSTANCE.getDestinationForPortalName(entrance.get());
            }
        }
        return Optional.empty();
    }

}