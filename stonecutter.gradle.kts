plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "1.21.11"

stonecutter parameters {
    swaps["mod_version"] = "\"${property("mod.version")}\";"
    swaps["minecraft"] = "\"${node.metadata.version}\";"
    constants["unobfuscated_minecraft"] = current.parsed >= "26.1"

    project.extensions.extraProperties["butterflyJava"] = if (current.parsed >= "26.1") 25 else 21
    val fabric = branch.id.isEmpty()
    project.extensions.extraProperties["butterflyLoader"] = if (fabric) "fabric" else branch.id
    constants["fabric"] = fabric
    constants["neoforge"] = branch.id == "neoforge"

    replacements {
        string(current.parsed < "1.21.11") {
            replace("net.minecraft.resources.Identifier", "net.minecraft.resources.ResourceLocation")
            replace("Identifier.", "ResourceLocation.")
            replace("Identifier", "ResourceLocation")
            replace("net.minecraft.world.entity.decoration.painting.PaintingVariant", "net.minecraft.world.entity.decoration.PaintingVariant")
        }
        string(fabric && current.parsed < "1.21.11") {
            replace("net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap", "net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap")
        }

        string(fabric && current.parsed >= "26.1") {
            replace("net.fabricmc.fabric.api.itemgroup.v1", "net.fabricmc.fabric.api.creativetab.v1")
            replace("ItemGroupEvents", "CreativeModeTabEvents")
            replace("FabricItemGroup", "FabricCreativeModeTab")
            replace("ParticleFactoryRegistry", "ParticleProviderRegistry")
            replace("PendingParticleFactory", "PendingParticleProvider")
            replace("EntityModelLayerRegistry", "ModelLayerRegistry")
            replace("TexturedModelDataProvider", "TexturedLayerDefinitionProvider")
            replace("ServerEntityWorldChangeEvents", "ServerEntityLevelChangeEvents")
            replace("AFTER_ENTITY_CHANGE_WORLD", "AFTER_ENTITY_CHANGE_LEVEL")
            replace("AFTER_PLAYER_CHANGE_WORLD", "AFTER_PLAYER_CHANGE_LEVEL")
            replace("PayloadTypeRegistry.playS2C()", "PayloadTypeRegistry.clientboundPlay()")
            replace("PlayerLookup.world", "PlayerLookup.level")
            replace("modifyEntriesEvent", "modifyOutputEvent")
            replace(".registerReloader(", ".registerReloadListener(")
            replace("net.fabricmc.fabric.api.client.rendering.v1.world", "net.fabricmc.fabric.api.client.rendering.v1.level")
            replace("WorldRenderContext", "LevelRenderContext")
            replace("WorldRenderEvents", "LevelRenderEvents")
            replace("BEFORE_DEBUG_RENDER", "BEFORE_GIZMOS")
            replace(".matrices()", ".poseStack()")
            replace("context.consumers()", "context.bufferSource()")
        }

        string(current.parsed >= "26.1") {
            replace("GuiGraphics", "GuiGraphicsExtractor")
            replace(".drawString(", ".text(")
            replace(".drawCenteredString(", ".centeredText(")
            replace(".hLine(", ".horizontalLine(")
            replace(".vLine(", ".verticalLine(")
            replace("net.minecraft.client.renderer.state.LevelRenderState", "net.minecraft.client.renderer.state.level.LevelRenderState")
            replace("net.minecraft.client.renderer.state.CameraRenderState", "net.minecraft.client.renderer.state.level.CameraRenderState")
            replace("net.minecraft.world.level.BlockAndTintGetter", "net.minecraft.client.renderer.block.BlockAndTintGetter")
            replace(
                "Lnet/minecraft/client/renderer/LevelRenderer;addMainPass(Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;Lnet/minecraft/client/renderer/culling/Frustum;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;ZLnet/minecraft/client/renderer/state/LevelRenderState;Lnet/minecraft/client/DeltaTracker;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
                "Lnet/minecraft/client/renderer/LevelRenderer;addMainPass(Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;Lnet/minecraft/client/renderer/culling/Frustum;Lorg/joml/Matrix4fc;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;ZLnet/minecraft/client/renderer/state/level/LevelRenderState;Lnet/minecraft/client/DeltaTracker;Lnet/minecraft/util/profiling/ProfilerFiller;Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;)V"
            )

            replace("com.mojang.blaze3d.platform.DepthTestFunction", "com.mojang.blaze3d.pipeline.DepthStencilState")
            replace("DepthTestFunction.LEQUAL_DEPTH_TEST", "new DepthStencilState(com.mojang.blaze3d.platform.CompareOp.LESS_THAN_OR_EQUAL, false)")
            replace("DepthTestFunction.NO_DEPTH_TEST", "new DepthStencilState(com.mojang.blaze3d.platform.CompareOp.ALWAYS_PASS, false)")
            replace("DepthTestFunction", "DepthStencilState")
            replace(".withDepthTestFunction(", ".withDepthStencilState(")

            replace("import org.joml.Matrix4f;", "import org.joml.Matrix4f;\nimport org.joml.Matrix4fc;")
            replace("render(Matrix4f matrix,", "render(Matrix4fc matrix,")
            replace(
                "new HoverEvent.ShowItem(Objects.requireNonNull(stack, \"stack\").copy())",
                "new HoverEvent.ShowItem(net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(Objects.requireNonNull(stack, \"stack\")))"
            )
        }
    }
}

val targets = stonecutter.versions.map { it.project }

tasks.register("buildFabric") {
    group = "build"
    description = "Builds and collects Fabric binaries and sources for every Minecraft version."
    dependsOn(targets.map { ":${it}:buildAndCollect" })
}

tasks.register("buildAllVersions") {
    group = "build"
    description = "Collects all release-ready versions (Fabric only while NeoForge is in development)."
    dependsOn("buildFabric")
}

tasks.register("checkNeoForge") {
    group = "verification"
    description = "Compiles the NeoForge development port for every Minecraft version."
    dependsOn(targets.map { ":neoforge:${it}:check" })
}

tasks.register("checkAllVersions") {
    group = "verification"
    description = "Runs Fabric checks and verifies NeoForge registration builds."
    dependsOn("checkNeoForge", targets.map { ":${it}:check" })
}

tasks.register("runClient") {
    group = "fabric"
    description = "Starts a Fabric development client for every configured Minecraft version."
    dependsOn(targets.map { ":${it}:runClient" })
}
