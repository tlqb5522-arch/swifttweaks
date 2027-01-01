package com.tranquoc.swifttweaks.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.tranquoc.swifttweaks.client.AdvancementWindow;
import net.minecraft.client.gui.screens.advancements.AdvancementTabType;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(AdvancementTabType.class)
public abstract class AdvancementTabTypeMixin {
	@ModifyExpressionValue(method = {"getMax", "extractRenderState"}, at = @At(value = "FIELD", opcode = Opcodes.GETFIELD, target = "Lnet/minecraft/client/gui/screens/advancements/AdvancementTabType;max:I"))
	private int swifttweaks$moreTabs(int old) {
		return AdvancementWindow.grown() ? AdvancementWindow.tabs((AdvancementTabType) (Object) this) : old;
	}

	@ModifyConstant(method = "getX", constant = @Constant(intValue = 248))
	private int swifttweaks$rightSide(int old) {
		return AdvancementWindow.width() - 4;
	}

	@ModifyConstant(method = "getY", constant = @Constant(intValue = 136))
	private int swifttweaks$bottomSide(int old) {
		return AdvancementWindow.height() - 4;
	}
}
