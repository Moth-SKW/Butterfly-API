package moth.butterflyapi.mod;

import moth.butterflyapi.block.BlockBuilder;
import moth.butterflyapi.item.ItemBuilder;
import moth.butterflyapi.item.Items;
import moth.butterflyapi.registry.BlockItemFactory;
import moth.butterflyapi.registry.Registrar;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.slf4j.Logger;

import java.util.Objects;
import java.util.function.Function;

public abstract class RegistrationContext {
    private final String modId;
    private final String modName;
    private final Logger logger;

    RegistrationContext(String modId, String modName, Logger logger) {
        this.modId = validateModId(modId);
        this.modName = Objects.requireNonNull(modName, "modName");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    public abstract Registrar registrar();

    public abstract Items items();

    public <T extends Item> ItemBuilder<T> itemBuilder(String path, Function<Item.Properties, T> factory) {
        return items().builder(path, factory);
    }

    private static String validateModId(String modId) {
        Objects.requireNonNull(modId, "modId");
        Identifier.fromNamespaceAndPath(modId, "bootstrap_check");
        return modId;
    }

    public String modId() {
        return modId;
    }

    public String modName() {
        return modName;
    }

    public Logger logger() {
        return logger;
    }

    public Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(modId, path);
    }

    public ResourceKey<Block> blockKey(String path) {
        return ResourceKey.create(Registries.BLOCK, id(path));
    }

    public BlockBehaviour.Properties blockSettings(String path) {
//? if <1.21.11 {
/*
        return BlockBehaviour.Properties.of();
*///?} else {
        return BlockBehaviour.Properties.of().setId(blockKey(path));
//?}
    }

    public ResourceKey<Item> itemKey(String path) {
        return ResourceKey.create(Registries.ITEM, id(path));
    }

    public Item.Properties itemSettings(String path) {
//? if <1.21.11 {
/*
        return new Item.Properties();
*///?} else {
        return new Item.Properties().setId(itemKey(path));
//?}
    }

    public <T> T register(Registry<? super T> registry, String path, T value) {
        return registrar().register(registry, path, value);
    }

    public <T extends Item> T item(String path, T item) {
        return registrar().item(path, item);
    }

    public <T extends Item> T item(String path, Function<Item.Properties, T> factory) {
        Objects.requireNonNull(factory, "factory");
        return item(path, factory.apply(itemSettings(path)));
    }

    public <T extends Block> T block(String path, T block) {
        return registrar().block(path, block);
    }

    public <T extends Block> T block(String path, Function<BlockBehaviour.Properties, T> factory) {
        Objects.requireNonNull(factory, "factory");
        return block(path, factory.apply(blockSettings(path)));
    }

    public <T extends Block> BlockBuilder<T> blockBuilder(String path, Function<BlockBehaviour.Properties, T> factory) {
        return registrar().blockBuilder(path, factory);
    }

    public <T extends Block> T block(String path, T block, Item.Properties itemSettings) {
        return registrar().block(path, block, itemSettings);
    }

    public <T extends Block> T block(String path, T block, BlockItemFactory<T> itemFactory) {
        return registrar().block(path, block, itemFactory);
    }

    public <T extends Block> T blockOnly(String path, T block) {
        return registrar().blockOnly(path, block);
    }

    public <T extends Block> T door(String path, T block) {
        return registrar().door(path, block);
    }

    public SoundEvent sound(String path) {
        return registrar().sound(path);
    }

    public SoundEvent sound(String path, SoundEvent soundEvent) {
        return registrar().sound(path, soundEvent);
    }

    public Enchantment enchantment(String path, Enchantment enchantment) {
        return registrar().enchantment(path, enchantment);
    }

    public <T extends EntityType<?>> T entity(String path, T entityType) {
        return registrar().entity(path, entityType);
    }

    public <T extends BlockEntityType<?>> T blockEntityType(String path, T blockEntityType) {
        return registrar().blockEntityType(path, blockEntityType);
    }

    public <T extends MenuType<?>> T screenHandler(String path, T screenHandlerType) {
        return registrar().screenHandler(path, screenHandlerType);
    }

    public <T extends MobEffect> T statusEffect(String path, T statusEffect) {
        return registrar().statusEffect(path, statusEffect);
    }

    public <T extends Potion> T potion(String path, T potion) {
        return registrar().potion(path, potion);
    }

    public <T extends RecipeSerializer<?>> T recipeSerializer(String path, T recipeSerializer) {
        return registrar().recipeSerializer(path, recipeSerializer);
    }

    public <T extends RecipeType<?>> T recipeType(String path, T recipeType) {
        return registrar().recipeType(path, recipeType);
    }

    public <T extends ParticleType<?>> T particle(String path, T particleType) {
        return registrar().particle(path, particleType);
    }

    public PaintingVariant painting(String path, PaintingVariant paintingVariant) {
        return registrar().painting(path, paintingVariant);
    }
}
