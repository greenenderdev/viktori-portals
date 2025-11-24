package pl.viktori;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.util.Collection;

public class TeleportPlayerCommand {

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher, CommandRegistryAccess access, CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("teleport_player")
            .requires(source -> source.hasPermissionLevel(2)) // Requires OP
            .then(CommandManager.argument("target", EntityArgumentType.players()) // Argument 1: Player
                .then(CommandManager.argument("portalName", StringArgumentType.greedyString()) // Argument 2: Portal Name (no spaces)
                    .suggests(PORTAL_SUGGESTIONS)
                    .executes(TeleportPlayerCommand::executeTeleport)
                )
            )
        );
    }

    private static final SuggestionProvider<ServerCommandSource> PORTAL_SUGGESTIONS = (context, builder) -> {
        for (String name : PortalExitMap.INSTANCE.getAllNames()) {
            builder.suggest(name);
        }
        return builder.buildFuture();
    };

    private static int executeTeleport(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        Collection<ServerPlayerEntity> players = EntityArgumentType.getPlayers(context, "target");
        String portalName = StringArgumentType.getString(context, "portalName");

        var posOpt = PortalExitMap.INSTANCE.getDestinationForPortalName(portalName);

        if (posOpt.isEmpty()) {
            context.getSource().sendError(Text.of("DId not found portal with name: " + portalName));
            return 0;
        }

        BlockPos targetPos = posOpt.get();
        ServerCommandSource source = context.getSource();

        for (ServerPlayerEntity player : players) {
            performTeleport(player, targetPos);
            player.requestTeleport(
                targetPos.getX() + 0.5,
                targetPos.getY(),
                targetPos.getZ() + 0.5
            );
            source.sendFeedback(() -> Text.of("Teleported " + player.getName().getString() + " to " + portalName), true);
            executeTeleportEffects(player);
        }
        return 1;
    }

    public static void performTeleport(ServerPlayerEntity player, BlockPos targetPos) {
        player.requestTeleport(
            targetPos.getX() + 0.5,
            targetPos.getY(),
            targetPos.getZ() + 0.5
        );
        executeTeleportEffects(player);
    }

    private static void executeTeleportEffects(ServerPlayerEntity player) {
        player.playSound(net.minecraft.sound.SoundEvents.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.0f);

        player.getEntityWorld().spawnParticles(
            net.minecraft.particle.ParticleTypes.PORTAL,
            player.getX(), player.getY() + 1.0, player.getZ(),
            550,  // Ilość cząsteczek
            0.5, 1.0, 0.5,
            0.01
        );
    }
}