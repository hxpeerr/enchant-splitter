package dev.enchantsplitter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/**
 * Splitting logic shared by the anvil hook: an enchanted book carrying two or more enchantments, plus a plain book,
 * yields a book holding only the first enchantment.
 */
public final class AnvilSplitter {
	private AnvilSplitter() {}

	/** One enchantment stored on a book. */
	public record Entry(Holder<Enchantment> enchantment, int level) {}

	/** The enchantments stored on an enchanted book, in a stable order (so client and server agree on the first one). */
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

	/** A book carrying only the first enchantment of {@code source}, or empty when there is nothing to split. */
	public static ItemStack splitResult(ItemStack source) {
		List<Entry> entries = entries(source);
		if (entries.size() < 2) {
			return ItemStack.EMPTY;
		}
		Entry first = entries.get(0);
		return EnchantmentHelper.createBook(new EnchantmentInstance(first.enchantment(), first.level()));
	}

	/** Removes the first enchantment of {@code source} in place. */
	public static void stripFirst(ItemStack source) {
		List<Entry> entries = entries(source);
		if (entries.size() < 2) {
			return;
		}
		Holder<Enchantment> target = entries.get(0).enchantment();
		EnchantmentHelper.updateEnchantments(source, enchantments -> enchantments.removeIf(target::equals));
	}
}
