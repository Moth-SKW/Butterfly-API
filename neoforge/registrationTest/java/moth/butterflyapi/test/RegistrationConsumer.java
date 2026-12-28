package moth.butterflyapi.test;

import java.util.function.Function;
import moth.butterflyapi.ButterflyApi;
import moth.butterflyapi.mod.ModContext;
import moth.butterflyapi.registry.NeoForgeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@Mod("registration_test")
public final class RegistrationConsumer {
    private static final ModContext MOD = ButterflyApi.mod("registration_test");

    public RegistrationConsumer(IEventBus modBus) {
        NeoForgeRegistration.register(modBus, Content::initialize);
        modBus.addListener(RegistrationConsumer::verify);
    }

    private static final class Content {
        static final Item ITEM = MOD.item("item", (Function<Item.Properties, Item>) Item::new);
        static final Block BLOCK = MOD.blocks().create("block", Block::new);
        static final Block BARE = MOD.blockBuilder("bare", Block::new).noItem().register().block();
        static final SoundEvent SOUND = MOD.sound("chime");

        static void initialize() {
            try {
                MOD.item("item", ITEM);
            } catch (IllegalStateException expected) {
                if (expected.getMessage().contains("Duplicate registration")) return;
                throw expected;
            }
            throw new AssertionError("Duplicate item was accepted");
        }
    }

    private static void verify(GatherDataEvent.Server event) {
        if (BuiltInRegistries.ITEM.getValue(MOD.id("item")) != Content.ITEM
                || BuiltInRegistries.BLOCK.getValue(MOD.id("block")) != Content.BLOCK
                || !(BuiltInRegistries.ITEM.getValue(MOD.id("block")) instanceof BlockItem item)
                || item.getBlock() != Content.BLOCK || Content.BLOCK.asItem() != item
                || BuiltInRegistries.BLOCK.getValue(MOD.id("bare")) != Content.BARE
                || BuiltInRegistries.ITEM.containsKey(MOD.id("bare"))
                || BuiltInRegistries.SOUND_EVENT.getValue(MOD.id("chime")) != Content.SOUND) {
            throw new AssertionError("Registration did not preserve the consumer's objects and keys");
        }
        MOD.logger().info("Butterfly registration consumer passed");
    }
}
