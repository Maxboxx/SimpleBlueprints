package maxboxx.blueprints.graphics.world;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.pipeline.IndexType;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderPassRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class Pipeline {
	private final RenderPipeline pipeline;

	private Identifier texture;
	private boolean hasLightmap;
	private boolean hasModelOffset;

	public Pipeline(RenderPipeline pipeline) {
		this.pipeline = pipeline;
		this.texture = null;
		this.hasLightmap = false;
		this.hasModelOffset = false;
	}

	public Pipeline setTexture(Identifier texture) {
		this.texture = texture;
		return this;
	}

	public Pipeline useLightmap() {
		this.hasLightmap = true;
		return this;
	}

	public Pipeline useModelOffset() {
		this.hasModelOffset = true;
		return this;
	}

	public RenderPipeline getPipeline() {
		return pipeline;
	}

	public void draw(LevelRenderPassRenderContext context, WorldGraphic graphic, Vector4f color) {
		if (graphic.indexCount <= 0) return;

		//StagedVertexBuffer.ExecuteInfo info = graphic.getExecuteInfo();

		//if (info == null) {
		//	return;
		//}

		Vec3 pos = context.levelState().cameraRenderState.pos;
		Vector3f offset = new Vector3f(-(float)pos.x, -(float)pos.y, -(float)pos.z).add(graphic.origin());

		if (!hasModelOffset) {
			RenderSystem.getModelViewStack().pushMatrix().translate(offset);
			offset = new Vector3f();
		}

		RenderSystem.AutoStorageIndexBuffer autoIndices = RenderSystem.getSequentialBuffer(pipeline.getPrimitiveTopology());
		GpuBuffer indices = autoIndices.getBuffer(graphic.indexCount);
		IndexType indexType = autoIndices.type();

		GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(
			RenderSystem.getModelViewMatrixCopy(),
			color,
			offset,
			new Matrix4f()
		);

		RenderPass renderPass = context.renderPass();

		renderPass.pushDebugGroup(() -> "Simple Blueprints Render Pipeline");

		renderPass.setPipeline(RenderSystem.getCompiledPipeline(this.pipeline, renderPass.activeSubpass()));

        //ScissorState scissorState = RenderSystem.getScissorStateForRenderTypeDraws();

        //if (scissorState.enabled()) {
        //    renderPass.enableScissor(scissorState.x(), scissorState.y(), scissorState.width(), scissorState.height());
        //}

        RenderSystem.bindDefaultUniforms(renderPass);
        renderPass.setUniform("DynamicTransforms", dynamicTransforms);

		if (this.texture != null) {
			TextureHandle tex = Minecraft.getInstance().getTextureManager().getTexture(this.texture);

			renderPass.setUniform(
				"Sampler0",
				tex.textureView(),
				tex.sampler()
			);
		}

		if (hasLightmap) {
			renderPass.setUniform(
				"Sampler2",
				Minecraft.getInstance().gameRenderer.lightmap(),
				RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR)
			);
		}

        renderPass.setVertexBuffer(0, graphic.vertexBuffer.currentBuffer().slice());

        renderPass.setIndexBuffer(indices, indexType);
        renderPass.drawIndexed(graphic.indexCount, 1, 0, 0, 0);

		if (!hasModelOffset) {
			RenderSystem.getModelViewStack().popMatrix();
		}

		renderPass.popDebugGroup();
		//graphic.endFrame();
	}
}
