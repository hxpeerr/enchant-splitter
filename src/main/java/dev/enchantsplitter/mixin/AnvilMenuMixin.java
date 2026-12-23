package dev.enchantsplitter.mixin;

import dev.enchantsplitter.AnvilSplitter;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Splits a multi-enchantment book in an anvil: put the book in the first slot and a plain book in the second, and the
 * result is a book holding one enchantment. Taking it strips that enchantment and uses up one plain book.
 *
 * <p>The anvil's rename field picks which enchantment: blank takes the first in registry-id order, otherwise it is
 * matched against each enchantment's id, id path or display name.
 *
 * <p>The input and result containers live on {@code ItemCombinerMenu}, so they are reached through the public
 * {@link Slot#container} field rather than shadowed here.
 */
@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin {
	@Shadow @Final private DataSlot cost;
	@Shadow private String itemName;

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

	/** Index of the enchantment the rename field names, or -1 when it names none. */
	private int enchant_splitter$selectedIndex() {
		return AnvilSplitter.selectIndex(AnvilSplitter.entries(this.enchant_splitter$input().getItem(AnvilMenu.INPUT_SLOT)), this.itemName);
	}

	@Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
	private void enchant_splitter$createResult(CallbackInfo ci) {
		if (!this.enchant_splitter$isSplitting()) {
			return;
		}
		ItemStack source = this.enchant_splitter$input().getItem(AnvilMenu.INPUT_SLOT);
		this.enchant_splitter$result().setItem(0, AnvilSplitter.splitResult(source, this.enchant_splitter$selectedIndex()));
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
		int index = this.enchant_splitter$selectedIndex();
		if (index < 0) {
			ci.cancel();
			return;
		}
		Container input = this.enchant_splitter$input();
		AnvilSplitter.strip(input.getItem(AnvilMenu.INPUT_SLOT), index);
		ItemStack books = input.getItem(AnvilMenu.ADDITIONAL_SLOT);
		books.shrink(1);
		// Updating ADDITIONAL_SLOT calls setChanged() once with both slots in their final state,
		// avoiding an intermediate createResult() pass while the plain book count is still un-shrunk.
		input.setItem(AnvilMenu.ADDITIONAL_SLOT, books.isEmpty() ? ItemStack.EMPTY : books);
		if (books.isEmpty()) {
			// No plain book left, so vanilla would fall back to renaming the source book and shift-click would take
			// that instead, consuming the source. Clear the result and cost so the quick-move loop stops cleanly.
			this.enchant_splitter$result().setItem(0, ItemStack.EMPTY);
			this.cost.set(0);
		}
		this.enchant_splitter$playUseEffects(player);
		ci.cancel();
	}

	/** Mirrors the sound and wear vanilla {@code onTake} applies, which cancelling it would otherwise skip. */
	private void enchant_splitter$playUseEffects(Player player) {
		ContainerLevelAccess access = ((ItemCombinerMenuAccessor)(Object)this).enchant_splitter$access();
		access.execute((level, pos) -> {
			BlockState state = level.getBlockState(pos);
			if (!player.hasInfiniteMaterials() && state.is(BlockTags.ANVIL) && player.getRandom().nextFloat() < 0.12F) {
				BlockState damaged = AnvilBlock.damage(state);
				if (damaged == null) {
					level.removeBlock(pos, false);
					level.levelEvent(1029, pos, 0);
				} else {
					level.setBlock(pos, damaged, 2);
					level.levelEvent(1030, pos, 0);
				}
			} else {
				level.levelEvent(1030, pos, 0);
			}
		});
	}
}
