package maxboxx.blueprints.graphics.world;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

public class RenderTypeUtil {
	public static RenderType createFromPipeline(String name, RenderPipeline pipeline, Identifier texture) {
		RenderSetup renderSetup = RenderSetup.builder(pipeline)
			.withTexture("Sampler0", texture)
			.useLightmap()
			.useOverlay()
			.affectsCrumbling()
			.sortOnUpload()
			.setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
			.createRenderSetup();
		return RenderType.create(name, renderSetup);
	}
}
