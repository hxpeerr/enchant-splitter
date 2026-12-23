package dev.enchantsplitter.mixin;

import dev.enchantsplitter.AnvilSplitter;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Splits a multi-enchantment book in an anvil: put the book in the first slot and a plain book in the second, and the
 * result is a book holding only the first enchantment. Taking it strips that enchantment and uses up one plain book.
 *
 * <p>The input and result containers live on {@code ItemCombinerMenu}, so they are reached through the public
 * {@link Slot#container} field rather than shadowed here.
 */
@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin {
	@Shadow @Final private DataSlot cost;

	private Container enchant_splitter$input() {
		return ((AnvilMenu)(Object)this).getSlot(AnvilMenu.INPUT_SLOT).container;
	}

	private Container enchant_splitter$result() {
		return ((AnvilMenu)(Object)this).getSlot(AnvilMenu.RESULT_SLOT).container;
	}

	private boolean enchant_splitter$isSplitting() {
		Container input = this.enchant_splitter$input();
		return AnvilSplitter.isSplittable(input.getItem(AnvilMenu.INPUT_SLOT))
			&& input.getItem(AnvilMenu.ADDITIONAL_SLOT).is(Items.BOOK);
	}

	@Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
	private void enchant_splitter$createResult(CallbackInfo ci) {
		if (!this.enchant_splitter$isSplitting()) {
			return;
		}
		this.enchant_splitter$result().setItem(0, AnvilSplitter.splitResult(this.enchant_splitter$input().getItem(AnvilMenu.INPUT_SLOT)));
		this.cost.set(0);
		ci.cancel();
	}

	@Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
	private void enchant_splitter$mayPickup(Player player, boolean hasStack, CallbackInfoReturnable<Boolean> cir) {
		if (this.enchant_splitter$isSplitting() && !this.enchant_splitter$result().getItem(0).isEmpty()) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "onTake", at = @At("HEAD"), cancellable = true)
	private void enchant_splitter$onTake(Player player, ItemStack stack, CallbackInfo ci) {
		if (!this.enchant_splitter$isSplitting()) {
			return;
		}
		AnvilMenu menu = (AnvilMenu)(Object)this;
		Container input = this.enchant_splitter$input();
		AnvilSplitter.stripFirst(input.getItem(AnvilMenu.INPUT_SLOT));
		menu.getSlot(AnvilMenu.INPUT_SLOT).setChanged();
		ItemStack books = input.getItem(AnvilMenu.ADDITIONAL_SLOT);
		books.shrink(1);
		input.setItem(AnvilMenu.ADDITIONAL_SLOT, books.isEmpty() ? ItemStack.EMPTY : books);
		ci.cancel();
	}
}
