package dev.enchantsplitter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/**
 * Slot 0: an enchanted book with two or more enchantments. Slot 1: a plain book. Slot 2: the result.
 * Selecting an enchantment (menu button = index into {@link #entries(ItemStack)}) previews a book carrying only that
 * enchantment; taking it removes the enchantment from the source book and consumes one plain book.
 */
public class SplitterMenu extends AbstractContainerMenu {
	public static final int SOURCE_SLOT = 0;
	public static final int BOOK_SLOT = 1;
	public static final int RESULT_SLOT = 2;
	private static final int INV_START = 3;
	private static final int HOTBAR_START = 30;
	private static final int INV_END = 39;

	/** One enchantment stored on the source book. */
	public record Entry(Holder<Enchantment> enchantment, int level) {}

	private final ContainerLevelAccess access;
	private final DataSlot selected = DataSlot.standalone();
	private final ResultContainer resultContainer = new ResultContainer();
	private final Container input = new SimpleContainer(2) {
		@Override
		public void setChanged() {
			super.setChanged();
			SplitterMenu.this.slotsChanged(this);
		}
	};
	private ItemStack lastSource = ItemStack.EMPTY;

	public SplitterMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, ContainerLevelAccess.NULL);
	}

	public SplitterMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
		super(EnchantSplitter.splitterMenu, containerId);
		this.access = access;

		this.addSlot(new Slot(this.input, SOURCE_SLOT, 12, 22) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return isSplittable(stack);
			}
		});
		this.addSlot(new Slot(this.input, BOOK_SLOT, 12, 50) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return stack.is(Items.BOOK);
			}
		});
		this.addSlot(new Slot(this.resultContainer, 0, 150, 35) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}

			@Override
			public void onTake(Player player, ItemStack carried) {
				SplitterMenu.this.consumeSelection();
				access.execute((level, pos) -> level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 0.8F, 1.2F));
				super.onTake(player, carried);
			}
		});
		this.addStandardInventorySlots(inventory, 8, 84);
		this.addDataSlot(this.selected);
		this.selected.set(-1);
	}

	/** The enchantments stored on an enchanted book, in a stable order (so client and server agree on indices). */
	public static List<Entry> entries(ItemStack stack) {
		if (!stack.is(Items.ENCHANTED_BOOK)) {
			return List.of();
		}
		ItemEnchantments stored = stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
		List<Entry> list = new ArrayList<>(stored.size());
		for (var entry : stored.entrySet()) {
			list.add(new Entry(entry.getKey(), entry.getIntValue()));
		}
		list.sort(Comparator.comparing((Entry e) -> e.enchantment().unwrapKey().map(k -> k.identifier().toString()).orElse("")));
		return list;
	}

	/** An enchanted book that still has something to split off (two or more enchantments). */
	public static boolean isSplittable(ItemStack stack) {
		return entries(stack).size() >= 2;
	}

	public List<Entry> getEntries() {
		return entries(this.input.getItem(SOURCE_SLOT));
	}

	public boolean hasBook() {
		return this.input.getItem(BOOK_SLOT).is(Items.BOOK);
	}

	public int getSelected() {
		return this.selected.get();
	}

	@Override
	public boolean clickMenuButton(Player player, int buttonId) {
		List<Entry> entries = this.getEntries();
		if (entries.size() < 2 || buttonId < 0 || buttonId >= entries.size() || this.selected.get() == buttonId) {
			return false;
		}
		this.selected.set(buttonId);
		this.updateResult();
		return true;
	}

	@Override
	public void slotsChanged(Container container) {
		super.slotsChanged(container);
		if (container == this.input) {
			ItemStack source = this.input.getItem(SOURCE_SLOT);
			if (!ItemStack.matches(source, this.lastSource)) {
				this.lastSource = source.copy();
				this.selected.set(-1);
			}
			this.updateResult();
		}
	}

	private void updateResult() {
		List<Entry> entries = this.getEntries();
		int index = this.selected.get();
		ItemStack result = ItemStack.EMPTY;
		if (entries.size() >= 2 && index >= 0 && index < entries.size() && this.hasBook()) {
			Entry entry = entries.get(index);
			result = EnchantmentHelper.createBook(new EnchantmentInstance(entry.enchantment(), entry.level()));
		}
		this.resultContainer.setItem(0, result);
		this.broadcastChanges();
	}

	/** Called when the result is taken: strip the chosen enchantment from the source and use up one plain book. */
	private void consumeSelection() {
		ItemStack source = this.input.getItem(SOURCE_SLOT);
		List<Entry> entries = entries(source);
		int index = this.selected.get();
		this.selected.set(-1);
		if (index >= 0 && index < entries.size()) {
			Holder<Enchantment> target = entries.get(index).enchantment();
			EnchantmentHelper.updateEnchantments(source, enchantments -> enchantments.removeIf(target::equals));
			this.slots.get(BOOK_SLOT).remove(1); // also notifies the container, which refreshes the result
		}
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		this.access.execute((level, pos) -> this.clearContainer(player, this.input));
	}

	@Override
	public boolean stillValid(Player player) {
		return stillValid(this.access, player, EnchantSplitter.splitterBlock);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slotIndex) {
		ItemStack clicked = ItemStack.EMPTY;
		Slot slot = this.slots.get(slotIndex);
		if (slot != null && slot.hasItem()) {
			ItemStack item = slot.getItem();
			clicked = item.copy();
			if (slotIndex == RESULT_SLOT) {
				if (!this.moveItemStackTo(item, INV_START, INV_END, true)) {
					return ItemStack.EMPTY;
				}
				slot.onQuickCraft(item, clicked);
			} else if (slotIndex < RESULT_SLOT) {
				if (!this.moveItemStackTo(item, INV_START, INV_END, false)) {
					return ItemStack.EMPTY;
				}
			} else if (isSplittable(item)) {
				if (!this.moveItemStackTo(item, SOURCE_SLOT, SOURCE_SLOT + 1, false)) {
					return ItemStack.EMPTY;
				}
			} else if (item.is(Items.BOOK)) {
				if (!this.moveItemStackTo(item, BOOK_SLOT, BOOK_SLOT + 1, false)) {
					return ItemStack.EMPTY;
				}
			} else if (slotIndex < HOTBAR_START) {
				if (!this.moveItemStackTo(item, HOTBAR_START, INV_END, false)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.moveItemStackTo(item, INV_START, HOTBAR_START, false)) {
				return ItemStack.EMPTY;
			}

			if (item.isEmpty()) {
				slot.setByPlayer(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}
			if (item.getCount() == clicked.getCount()) {
				return ItemStack.EMPTY;
			}
			slot.onTake(player, item);
		}
		return clicked;
	}
}
