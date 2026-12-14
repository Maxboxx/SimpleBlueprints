package maxboxx.blueprints.mixin.client;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.apache.commons.lang3.NotImplementedException;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

@Mixin(StructureTemplate.class)
public interface StructureTemplateMixins {
	@Accessor("palettes")
	List<StructureTemplate.Palette> getStructurePalettes();

	@Invoker("<init>")
	static StructureTemplate createEmpty() {
		throw new NotImplementedException();
	}

	@Invoker("fillFromWorld")
	void fillFromLevel(final Level level, final BlockPos position, final Vec3i size, final boolean includeEntities, final List<Block> ignoreBlocks);
}
