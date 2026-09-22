package maxboxx.blueprints.utils;

import com.mojang.brigadier.Command;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.Level;

public class TickUtil {
	public static TemporaryFreeze temporaryFreeze(LocalPlayer player) {
		return new TemporaryFreeze(player);
	}

	public static void freeze(LocalPlayer player) {
		CommandUtil.sendCommand(player, "tick", "freeze");
	}

	public static void unfreeze(LocalPlayer player) {
		CommandUtil.sendCommand(player, "tick", "unfreeze");
	}

	public static void setFrozen(LocalPlayer player, boolean frozen) {
		if (frozen) {
			freeze(player);
		}
		else {
			unfreeze(player);
		}
	}

	public static boolean isFrozen(LocalPlayer player) {
		return isFrozen(player.level());
	}

	public static boolean isFrozen(Level level) {
		return level.tickRateManager().isFrozen();
	}

	public static class TemporaryFreeze {
		private boolean wasFrozen = false;
		private final LocalPlayer player;

		private TemporaryFreeze(LocalPlayer player) {
			CommandUtil.addCustom(() -> {
				wasFrozen = isFrozen(player);

				if (!wasFrozen) {
					CommandUtil.sendCommandInstant(player, "tick", "freeze");
				}
			});

			this.player = player;
		}

		public void unfreeze() {
			if (!wasFrozen) {
				TickUtil.unfreeze(player);
			}
		}
	}
}
