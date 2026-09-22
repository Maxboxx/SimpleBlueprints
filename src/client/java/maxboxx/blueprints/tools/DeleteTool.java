package maxboxx.blueprints.tools;

import maxboxx.blueprints.BlueprintManager;
import maxboxx.blueprints.data.Settings;
import maxboxx.blueprints.utils.BlockUtil;
import maxboxx.blueprints.utils.CommandUtil;
import maxboxx.blueprints.utils.TickUtil;
import maxboxx.blueprints.utils.Txt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;

import java.util.Optional;

public class DeleteTool extends BlueprintTool {
	public DeleteTool() {
		super("delete");
	}

	@Override
	public boolean isAvailable() {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null) return false;

		return BlueprintManager.hasSelection() && player.isCreative();
	}

	@Override
	public Optional<Component> getAction(ToolAction action) {
		return switch (action) {
			case MIDDLE -> Optional.of(Txt.key("delete.clear"));
			default -> Optional.empty();
		};
	}

	@Override
	public void performAction(LocalPlayer player, ToolAction action) {
		if (!player.isCreative()) return;

		switch (action) {
			case MIDDLE -> {
				if (BlueprintManager.hasSelection()) {
					if (Settings.CONFIRM_DELETE.getValue()) {
						setConfirmation(new Confirmation(
							Txt.key("delete.confirm"),
							Txt.key("delete.confirm.confirm"),
							Txt.key("delete.confirm.cancel"),
							() -> deleteBlocks(player)
						));
					}
					else {
						deleteBlocks(player);
					}
				}
			}
		}
	}

	private void deleteBlocks(LocalPlayer player) {
		CommandUtil.hideCommandOutput();
		TickUtil.TemporaryFreeze freeze = TickUtil.temporaryFreeze(player);
		BlockUtil.fillBlocks(player, BlueprintManager.getSelectionMin(), BlueprintManager.getSelectionMax(), Blocks.AIR.defaultBlockState(), BlockUtil.PlaceMode.EVERYTHING);
		freeze.unfreeze();
		CommandUtil.restoreCommandOutput();
	}
}
