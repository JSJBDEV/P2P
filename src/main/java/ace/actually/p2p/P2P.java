package ace.actually.p2p;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.UUID;

@Mod(P2P.MODID)
@Mod.EventBusSubscriber(modid = P2P.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class P2P
{

    public static final String MODID = "p2p";


    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);


    // Creates a new food item with the id "examplemod:example_id", nutrition 1 and saturation 2
    public static final RegistryObject<Item> POCKETWATCH = ITEMS.register("pocketwatch", () -> new PocketWatchItem(new Item.Properties()));

    // Creates a creative tab with the id "examplemod:example_tab" for the example item, that is placed after the combat tab


    public static final ResourceLocation POINTS = ResourceLocation.fromNamespaceAndPath("p2p","points");
    public P2P(FMLJavaModLoadingContext context)
    {
        IEventBus modEventBus = context.getModEventBus();

        ITEMS.register(modEventBus);


        MinecraftForge.EVENT_BUS.register(this);


    }

    @SubscribeEvent
    public void registerCommands(RegisterCommandsEvent event){
       P2PCommands.register(event.getDispatcher());
    }

    @SubscribeEvent
    public void tick(TickEvent.ServerTickEvent event)
    {
        CompoundTag points = event.getServer().getCommandStorage().get(POINTS);
        ListTag tag = points.getList("positions", Tag.TAG_INT_ARRAY);
        if(tag.isEmpty())
        {
            RandomSource randomSource = RandomSource.create(event.getServer().overworld().getSeed());
            for (int i = 0; i < 100; i++) {
                tag.add(new IntArrayTag(new int[] {randomSource.nextInt(-1000,1000),randomSource.nextInt(-1000,1000)}));
            }
            points.put("positions",tag);
            event.getServer().getCommandStorage().set(POINTS,points);
        }
        for (int i = 0; i < tag.size(); i++) {
            int[] pos = tag.getIntArray(i);

            for (int j = event.getServer().overworld().getSeaLevel(); j < 200; j++) {

                int finalJ = j;
                event.getServer().overworld().players().forEach(a->
                {
                    if(a.getTags().contains("p2p_sr"))
                    {
                        event.getServer().overworld().sendParticles(a,DustParticleOptions.REDSTONE,false,pos[0]+0.5f, finalJ,pos[1]+0.5f,1,0,0,0,0);
                    }
                });
            }
        }
    }

    public static String playerNameFromUUID(MinecraftServer server, String uuid)
    {
        CompoundTag points = server.getCommandStorage().get(POINTS);
        CompoundTag uuidToName = points.getCompound("uuidToName");
        if(uuidToName.contains(uuid))
        {
            return uuidToName.getString(uuid);
        }
        ServerPlayer player = server.getPlayerList().getPlayer(UUID.fromString(uuid));
        if(player==null) return uuid;
        String name = player.getScoreboardName();
        uuidToName.putString(uuid,name);
        points.put("uuidToName",uuidToName);
        server.getCommandStorage().set(POINTS,points);
        return name;
    }
}
