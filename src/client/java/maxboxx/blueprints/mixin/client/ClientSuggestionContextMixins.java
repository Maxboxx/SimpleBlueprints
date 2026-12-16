package maxboxx.blueprints.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import maxboxx.blueprints.BlueprintManager;
import net.minecraft.client.multiplayer.ClientSuggestionContext;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Mixin(ClientSuggestionContext.class)
public class ClientSuggestionContextMixins {
	@Inject(at = @At("HEAD"), method = "relevantCoordinates", cancellable = true)
	void relevantCoordinates(CallbackInfoReturnable<Collection<SuggestionContext.TextCoordinates>> callbackInfo) {
		if (BlueprintManager.isActive() && BlueprintManager.hasSelection()) {
			List<SuggestionContext.TextCoordinates> list = new ArrayList<>();

			BlockPos min = BlueprintManager.getSelectionMin();
			BlockPos max = BlueprintManager.getSelectionMax();

			list.add(new SuggestionContext.TextCoordinates(String.valueOf(min.getX()), String.valueOf(min.getY()), String.valueOf(min.getZ())));
			list.add(new SuggestionContext.TextCoordinates(String.valueOf(max.getX()), String.valueOf(max.getY()), String.valueOf(max.getZ())));

			callbackInfo.setReturnValue(list);
		}
	}
}
