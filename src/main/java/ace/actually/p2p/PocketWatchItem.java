package ace.actually.p2p;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class PocketWatchItem extends Item {
    public PocketWatchItem(Properties p_41383_) {
        super(p_41383_);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if(!level.isClientSide)
        {
            ItemStack stack = player.getItemInHand(hand);
            if(stack.getItem()==this)
            {
                if(player.isCrouching())
                {
                    player.sendSystemMessage(Component.translatable("pocketwatch.hide_points"));
                    player.removeTag("p2p_sr");
                    return super.use(level, player, hand);
                }
                else
                {
                    if(!player.getTags().contains("p2p_sr"))
                    {
                        player.sendSystemMessage(Component.translatable("pocketwatch.see_points"));
                        player.addTag("p2p_sr");
                        return super.use(level, player, hand);
                    }

                }

                CompoundTag points = level.getServer().getCommandStorage().get(P2P.POINTS);
                ListTag positions = points.getList("positions", Tag.TAG_INT_ARRAY);
                CompoundTag times = points.getCompound("times");
                int[] nearest = null;

                for (int i = 0; i < positions.size(); i++) {
                    int[] pos = positions.getIntArray(i);
                    if(player.distanceToSqr(pos[0],player.getY(),pos[1])<5)
                    {
                        nearest = pos;
                        break;
                    }
                }
                if(nearest==null) return super.use(level, player, hand);


                CompoundTag tag = stack.getOrCreateTag();
                if(tag.contains("lastPos"))
                {
                    int[] v = tag.getIntArray("lastPos");
                    if(v[0]==nearest[0] && v[1]==nearest[1])
                    {
                        return super.use(level, player, hand);
                    }
                    long timeTaken = level.getGameTime()-tag.getLong("timing");
                    player.sendSystemMessage(Component.translatable("pocketwatch.stop").append(" ").append(""+(timeTaken/20f)).append(" ").append(Component.translatable("pocketwatch.seconds")));

                    String route = v[0]+","+v[1]+"->"+nearest[0]+","+nearest[1];
                    ListTag timesForPos = times.getList(route,Tag.TAG_LIST);
                    CompoundTag time = new CompoundTag();
                    time.putString("uuid",player.getStringUUID());
                    time.putLong("time",timeTaken);
                    time.putLong("setAfter",level.getGameTime());
                    timesForPos.add(time);
                    times.put(route,timesForPos);
                    points.put("times",times);
                    level.getServer().getCommandStorage().set(P2P.POINTS,points);
                    player.sendSystemMessage(Component.literal(route+" ").append(Component.translatable("pocketwatch.leaderboard")));
                    for (int i = 0; i < timesForPos.size(); i++) {
                        CompoundTag iTime = timesForPos.getCompound(i);
                        player.sendSystemMessage(Component.literal(P2P.playerNameFromUUID(level.getServer(),iTime.getString("uuid")))
                                .append(": "+(iTime.getLong("time")/20)+" ").append(Component.translatable("pocketwatch.seconds")));
                    }

                    tag.remove("lastPos");
                    tag.remove("timing");
                }
                else
                {
                    tag.putIntArray("lastPos",nearest);
                    tag.putLong("timing",level.getGameTime());
                    player.sendSystemMessage(Component.translatable("pocketwatch.start"));
                }
            }




        }
        return super.use(level, player, hand);
    }
}
