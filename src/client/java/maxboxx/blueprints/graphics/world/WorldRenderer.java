package maxboxx.blueprints.graphics.world;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.*;
import com.mojang.renderpearl.api.commands.RenderPass;
import maxboxx.blueprints.BlueprintManager;
import maxboxx.blueprints.data.Color;
import maxboxx.blueprints.data.Settings;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderPassRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelTerrainRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.BlockRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.DebugPrimitiveRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector4f;

import java.util.*;

public class WorldRenderer {
	public static final Pipeline FILLED_NO_DEPTH = new Pipeline(
		RenderPipelines.debugPrimitive(
			new RenderPipelines.DebugPrimitiveParameters(DebugPrimitiveRenderPipelineVariant.QUADS, null)
		)
	);

	public static final Pipeline FILLED_QUADS = new Pipeline(
		RenderPipelines.debugPrimitive(
			new RenderPipelines.DebugPrimitiveParameters(DebugPrimitiveRenderPipelineVariant.QUADS, null)
		)
	);

	private static final RenderPipeline TRANSLUCENT_BLOCKS = RenderPipelines.block(new RenderPipelines.BlockParameters(BlockRenderPipelineVariant.TRANSLUCENT, null));

	public static final Pipeline BLOCK_PIPELINE = new Pipeline(TRANSLUCENT_BLOCKS).setTexture(TextureAtlas.LOCATION_BLOCKS).useLightmap().useModelOffset();

	static final StagedVertexBuffer STAGED_BUFFER = new StagedVertexBuffer(() -> "World Graphic Buffer", RenderType.SMALL_BUFFER_SIZE);
	static final ByteBufferBuilder ALLOCATOR = new ByteBufferBuilder(RenderType.SMALL_BUFFER_SIZE);

	private static final HashSet<WorldGraphic> activeGraphics = new HashSet<>();
	private static final HashSet<WorldGraphic> lateGraphics = new HashSet<>();

	public record Context(PoseStack matrices, VertexConsumer builder, LevelTerrainRenderContext context) {

	}

	public static void init() {
		LevelRenderEvents.BEFORE_RENDER_PASS.register(WorldRenderer::prepareGraphics);
		LevelRenderEvents.AFTER_TRANSLUCENT_TERRAIN.register(WorldRenderer::renderGraphics);
		LevelRenderEvents.AFTER_RENDER_PASS.register(_ -> WorldRenderer.endFrame());
	}

	public static void cleanup() {
		STAGED_BUFFER.close();
		ALLOCATOR.close();

		for (WorldGraphic graphic : activeGraphics) {
			graphic.cleanup();
		}

		activeGraphics.clear();

		for (WorldGraphic graphic : lateGraphics) {
			graphic.cleanup();
		}

		lateGraphics.clear();
	}

	public static void addGraphic(WorldGraphic graphic) {
		activeGraphics.add(graphic);
	}

	public static void addLateGraphic(WorldGraphic graphic) {
		lateGraphics.add(graphic);
	}

	public static void removeGraphic(WorldGraphic graphic) {
		activeGraphics.remove(graphic);
		lateGraphics.remove(graphic);
	}

	private static void prepareGraphics(LevelTerrainRenderContext context) {
		Frustum frustum = Minecraft.getInstance().gameRenderer.mainCamera().getCullFrustum();
		Vec3 camPos = Minecraft.getInstance().gameRenderer.mainCamera().position();

		boolean prepared = false;

		for (WorldGraphic graphic : activeGraphics) {
			prepared |= prepareGraphic(context, graphic, frustum, camPos);
		}

		for (WorldGraphic graphic : lateGraphics) {
			prepared |= prepareGraphic(context, graphic, frustum, camPos);
		}

		if (prepared) {
			//STAGED_BUFFER.upload();
		}
	}

	private static void renderGraphics(LevelRenderPassRenderContext context) {
		for (WorldGraphic graphic : activeGraphics) {
			renderGraphic(context, graphic);
		}

		for (WorldGraphic graphic : lateGraphics) {
			renderGraphic(context, graphic);
		}
	}

	private static void endFrame() {
		//STAGED_BUFFER.endFrame();
	}

	private static boolean prepareGraphic(LevelTerrainRenderContext context, WorldGraphic graphic, Frustum frustum, Vec3 camPos) {
		AABB bounds = graphic.bounds();

		if (!frustum.isVisible(bounds)) {
			graphic.renderMode = WorldGraphic.RenderMode.Skip;
			return false;
		}

		int renderDist = Settings.RENDER_DISTANCE.getValue();

		if (renderDist > 0 && bounds.distanceToSqr(camPos) > renderDist * renderDist) {
			graphic.renderMode = WorldGraphic.RenderMode.Skip;
			return false;
		}

		WorldGraphic.RenderMode mode = graphic.mode();
		graphic.renderMode = mode;

		if (mode == WorldGraphic.RenderMode.Render) {
			buildGraphic(context, graphic);
			return true;
		}

		return false;
	}

	private static void renderGraphic(LevelRenderPassRenderContext context, WorldGraphic graphic) {
		if (graphic.renderMode == WorldGraphic.RenderMode.Skip) {
			return;
		}

		Color c = BlueprintManager.getBlockColor();
		Vector4f color = new Vector4f(c.red(), c.green(), c.blue(), BlueprintManager.getBlockAlpha());
		graphic.getPipeline().draw(context, graphic, color);
	}

	private static void buildGraphic(LevelTerrainRenderContext context, WorldGraphic graphic) {
		PoseStack matrices = new PoseStack();
		BufferBuilder builder = graphic.prepareBuilder();
		graphic.render(new Context(matrices, builder, context));
		graphic.generateMesh(builder);
	}
}
