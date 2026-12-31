package com.daruks.trashcanslogfix.mixin.client;

import com.daruks.trashcanslogfix.client.BackpackHolster;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.tiviacz.travelersbackpack.client.model.StackModelPart;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Pseudo
@Mixin(StackModelPart.class)
public abstract class StackModelPartMixin {
	/** Guns would be posed like a sword and stick through the wearer; {@link BackpackModelMixin} draws them instead. */
	@ModifyReturnValue(method = "prepare", at = @At("RETURN"), require = 0)
	private List<ItemStack> trashcanslogfix$leaveOutGuns(List<ItemStack> tools) {
		return BackpackHolster.withoutGuns(tools);
	}
}
