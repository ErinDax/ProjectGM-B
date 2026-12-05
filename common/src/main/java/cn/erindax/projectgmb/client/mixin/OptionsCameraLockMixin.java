package cn.erindax.projectgmb.client.mixin;

import cn.erindax.projectgmb.client.ClientView;
import net.minecraft.client.CameraType;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public abstract class OptionsCameraLockMixin {
	@Inject(method = "setCameraType", at = @At("HEAD"), cancellable = true)
	private void projectgmb$lockCamera(CameraType type, CallbackInfo ci) {
		if (ClientView.blocks(type)) {
			ci.cancel();
		}
	}
}
