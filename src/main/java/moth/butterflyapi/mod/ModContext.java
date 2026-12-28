package moth.butterflyapi.mod;

import moth.butterflyapi.client.ClientRegistrar;
import moth.butterflyapi.block.Blocks;
import moth.butterflyapi.item.Items;
import moth.butterflyapi.itemgroup.TabBuilder;
import moth.butterflyapi.itemgroup.Tabs;
import moth.butterflyapi.plush.PlushDefinition;
import moth.butterflyapi.registry.Registrar;
import moth.butterflyapi.text.TextFonts;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
//? if >=1.21.11 {
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
//?}
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class ModContext extends RegistrationContext {
    private final Registrar registrar;
    private final Tabs tabs;
    private final Items items;
    private final Blocks blocks;
    @Nullable
    private ClientRegistrar clientRegistrar;

    private ModContext(String modId, String modName, Logger logger) {
        super(modId, modName, logger);
        this.registrar = new Registrar(this);
        this.tabs = new Tabs(this);
        this.items = new Items(this);
        this.blocks = new Blocks(this);
    }

    public static ModContext of(String modId) {
        return new ModContext(modId, modId, LoggerFactory.getLogger(modId));
    }

    public static ModContext of(String modId, String modName) {
        return new ModContext(modId, modName, LoggerFactory.getLogger(modName));
    }

    public PlushDefinition.Builder plush(String path) {
        return PlushDefinition.builder(this, path);
    }

    public Identifier font(String path) {
        return TextFonts.register(id(path));
    }

    public Registrar registrar() {
        return registrar;
    }

    public Tabs tabs() {
        return tabs;
    }

    public Items items() {
        return items;
    }

    public Blocks blocks() {
        return blocks;
    }

    public ClientRegistrar client() {
        if (FabricLoader.getInstance().getEnvironmentType() != EnvType.CLIENT) {
            throw new IllegalStateException("Client registration helpers are only available on the physical client");
        }
        if (clientRegistrar == null) {
            clientRegistrar = new ClientRegistrar(this);
        }
        return clientRegistrar;
    }

    public ResourceKey<CreativeModeTab> tabKey(String path) {
        return tabs.key(path);
    }

    public String tabTranslationKey(String path) {
        return tabs.translationKey(path);
    }

    public TabBuilder tabBuilder(String path) {
        return tabs.builder(path);
    }

    public CreativeModeTab tab(String path, ItemLike icon, ItemLike... entries) {
        return tabs.create(path, icon, entries);
    }

    public CreativeModeTab tab(String path, ItemLike icon, String translationKey, ItemLike... entries) {
        return tabs.create(path, icon, translationKey, entries);
    }

    public CreativeModeTab tab(String path, Supplier<ItemStack> icon, Component displayName, Consumer<CreativeModeTab.Output> entries) {
        return tabs.create(path, icon, displayName, entries);
    }

    public void addTo(ResourceKey<CreativeModeTab> group, ItemLike... entries) {
        tabs.addTo(group, entries);
    }

    public void addTo(ResourceKey<CreativeModeTab> group, Collection<? extends ItemLike> entries) {
        tabs.addTo(group, entries);
    }

    public void cutout(Block... blocks) {
        client().cutout(blocks);
    }

    public void cutoutMipped(Block... blocks) {
        client().cutoutMipped(blocks);
    }

    public void translucent(Block... blocks) {
        client().translucent(blocks);
    }

    public <T extends Entity> void entityRenderer(EntityType<? extends T> entityType, EntityRendererProvider<T> factory) {
        client().entity(entityType, factory);
    }

//? if >=1.21.11 {
    public <T extends BlockEntity, S extends BlockEntityRenderState> void blockEntityRenderer(
            BlockEntityType<? extends T> blockEntityType,
            BlockEntityRendererProvider<T, S> factory
    ) {
        client().blockEntity(blockEntityType, factory);
    }
//?} else {
/*
    public <T extends BlockEntity> void blockEntityRenderer(
            BlockEntityType<? extends T> blockEntityType,
            BlockEntityRendererProvider<T> factory
    ) {
        client().blockEntity(blockEntityType, factory);
    }
*///?}

    public <T extends AbstractContainerMenu, U extends Screen & MenuAccess<T>> void screen(MenuType<? extends T> screenHandlerType, MenuScreens.ScreenConstructor<T, U> provider) {
        client().screen(screenHandlerType, provider);
    }

    public void modelLayer(ModelLayerLocation layer, net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.TexturedModelDataProvider provider) {
        client().modelLayer(layer, provider);
    }

    public <T extends ParticleOptions> void particleFactory(ParticleType<T> particleType, net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry.PendingParticleFactory<T> factory) {
        client().particle(particleType, factory);
    }
}
