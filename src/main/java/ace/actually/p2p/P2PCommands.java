package ace.actually.p2p;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.concurrent.CompletableFuture;

public class P2PCommands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher){
        dispatcher.register(Commands.literal("p2p")
                .then(Commands.literal("leaderboards")
                        .then(Commands.argument("route",StringArgumentType.string()).suggests(P2PCommands::suggestRoutes).executes(command ->
                        {
                            ServerPlayer player = command.getSource().getPlayer();
                            String route = StringArgumentType.getString(command,"route").replace("v",",").replace("to","->");
                            CompoundTag points = command.getSource().getServer().getCommandStorage().get(P2P.POINTS);
                            CompoundTag times = points.getCompound("times");
                            ListTag timesForPos = times.getList(route,Tag.TAG_LIST);
                            player.sendSystemMessage(Component.literal(route+" ").append(Component.translatable("pocketwatch.leaderboard")));
                            for (int i = 0; i < timesForPos.size(); i++) {
                                CompoundTag iTime = timesForPos.getCompound(i);
                                player.sendSystemMessage(Component.literal(P2P.playerNameFromUUID(command.getSource().getServer(),iTime.getString("uuid")))
                                        .append(": "+(iTime.getLong("time")/20)+" ").append(Component.translatable("pocketwatch.seconds")));
                            }

                            return Command.SINGLE_SUCCESS;
                        })))
                .then(Commands.literal("look")
                        .then(Commands.argument("point", StringArgumentType.string()).suggests(P2PCommands::suggestPoints).executes(command ->
                        {
                            String[] pos = StringArgumentType.getString(command,"point").split("v");
                            ServerPlayer sp = command.getSource().getPlayer();
                            sp.lookAt(EntityAnchorArgument.Anchor.EYES,new Vec3(Integer.parseInt(pos[0]),sp.getY(),Integer.parseInt(pos[1])));
                            return Command.SINGLE_SUCCESS;
                        }
        ))));
    }

    private static CompletableFuture<Suggestions> suggestPoints(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder)
    {
        CompoundTag points = context.getSource().getServer().getCommandStorage().get(P2P.POINTS);
        ListTag positions = points.getList("positions", Tag.TAG_INT_ARRAY);
        for (int i = 0; i < positions.size(); i++) {
            int[] v = positions.getIntArray(i);
            builder.suggest(v[0]+"v"+v[1]);
        }
        return builder.buildFuture();
    }

    private static CompletableFuture<Suggestions> suggestRoutes(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder)
    {
        CompoundTag points = context.getSource().getServer().getCommandStorage().get(P2P.POINTS);
        CompoundTag times = points.getCompound("times");
        for(String key: times.getAllKeys())
        {
            builder.suggest(key.replace(",","v").replace("->","to"));
        }
        return builder.buildFuture();
    }

}
