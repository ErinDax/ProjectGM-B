package cn.erindax.projectgmb.mixin;

import cn.erindax.projectgmb.ProjectGmB;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.types.Type;
import net.minecraft.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Util.class)
public abstract class UtilDataFixerMixin {
	@Inject(method = "fetchChoiceType", at = @At("HEAD"), cancellable = true)
	private static void projectgmb$skipOwnTypes(DSL.TypeReference type, String choiceName,
			CallbackInfoReturnable<Type<?>> cir) {
		if (choiceName != null && choiceName.startsWith(ProjectGmB.MOD_ID + ":")) {
			cir.setReturnValue(null);
		}
	}
}
