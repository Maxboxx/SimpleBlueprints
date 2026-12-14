package maxboxx.blueprints.graphics.world;

import com.mojang.blaze3d.vertex.*;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import maxboxx.blueprints.SimpleBlueprints;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryUtil;

public abstract class WorldGraphic {
	private final Pipeline pipeline;

	MappableRingBuffer vertexBuffer = null;
	int indexCount = 0;

	StagedVertexBuffer.Draw draw;
	RenderMode renderMode;

	public enum RenderMode {
		Render,
		Reuse,
		Skip
	}

	protected WorldGraphic(Pipeline pipeline) {
		this.pipeline = pipeline;
	}

	public Pipeline getPipeline() {
		return pipeline;
	}

	public abstract Vector3f origin();

	public abstract AABB bounds();

	public abstract RenderMode mode();

	public abstract void render(WorldRenderer.Context context);

	BufferBuilder prepareBuilder() {
		VertexFormat formatBinding = pipeline.getPipeline().getVertexFormatBinding(0);

		assert formatBinding != null;

		//PrimitiveTopology primitive = pipeline.getPipeline().getPrimitiveTopology();
		//draw = WorldRenderer.STAGED_BUFFER.appendDraw(formatBinding, primitive, primitive == PrimitiveTopology.QUADS ? RenderSystem.getProjectionType().vertexSorting() : null);
		//return WorldRenderer.STAGED_BUFFER.getVertexBuilder(draw);

		return new BufferBuilder(WorldRenderer.ALLOCATOR, pipeline.getPipeline().getPrimitiveTopology(), formatBinding);
	}

	StagedVertexBuffer.ExecuteInfo getExecuteInfo() {
		if (draw == null) return null;
		return WorldRenderer.STAGED_BUFFER.getExecuteInfo(draw);
	}

	public void generateMesh(BufferBuilder buffer) {
		MeshData meshData = buffer.build();

		if (meshData == null) {
			indexCount = 0;
			return;
		}

		MeshData.DrawState drawState = meshData.drawState();
		VertexFormat format = pipeline.getPipeline().getVertexFormatBinding(0);

		assert format != null;

		int vertexSize = drawState.vertexCount() * format.getVertexSize();

		if (vertexBuffer == null || vertexBuffer.size() < vertexSize) {
			if (vertexBuffer != null) vertexBuffer.close();
			vertexBuffer = new MappableRingBuffer(
				() -> SimpleBlueprints.MOD_ID + " persistent mesh",
				GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_MAP_WRITE | GpuBuffer.USAGE_COPY_DST,
				vertexSize
			);
		}

		try (GpuBufferSlice.MappedView mappedView = vertexBuffer.currentBuffer().map(false, true)) {
			MemoryUtil.memCopy(meshData.vertexBuffer(), mappedView.data());
		}

		indexCount = drawState.indexCount();

		meshData.close();
	}


	public void cleanup() {
		if (vertexBuffer != null) {
			vertexBuffer.close();
			vertexBuffer = null;
		}

		indexCount = 0;
	}
}
