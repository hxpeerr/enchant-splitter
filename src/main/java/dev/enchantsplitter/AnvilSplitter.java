package dev.enchantsplitter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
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
 * yields a book holding one of them. The anvil's rename field names which one.
 */
public final class AnvilSplitter {
	private AnvilSplitter() {}

	/** One enchantment stored on a book. */
	public record Entry(Holder<Enchantment> enchantment, int level) {}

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

	/**
	 * Index of the enchantment named by {@code query}, or -1 when the query names none of them. A blank query selects
	 * the first enchantment in registry-id order. The query matches the full id ({@code minecraft:mending}), the id
	 * path ({@code mending}) or the display name ({@code Mending}), case-insensitively.
	 */
	public static int selectIndex(List<Entry> entries, String query) {
		if (entries.isEmpty()) {
			return -1;
		}
		if (query == null || query.isBlank()) {
			return 0;
		}
		String wanted = query.trim().toLowerCase(Locale.ROOT);
		for (int i = 0; i < entries.size(); i++) {
			if (matches(entries.get(i).enchantment(), wanted)) {
				return i;
			}
		}
		return -1;
	}

	private static boolean matches(Holder<Enchantment> enchantment, String wanted) {
		var key = enchantment.unwrapKey();
		if (key.isPresent()) {
			var id = key.get().identifier();
			if (id.toString().equals(wanted) || id.getPath().equals(wanted)) {
				return true;
			}
		}
		return enchantment.value().description().getString().toLowerCase(Locale.ROOT).equals(wanted);
	}

	/** A book carrying only the enchantment at {@code index}, or empty when that index is not splittable. */
	public static ItemStack splitResult(ItemStack source, int index) {
		List<Entry> entries = entries(source);
		if (entries.size() < 2 || index < 0 || index >= entries.size()) {
			return ItemStack.EMPTY;
		}
		Entry entry = entries.get(index);
		return EnchantmentHelper.createBook(new EnchantmentInstance(entry.enchantment(), entry.level()));
	}

	/** Removes the enchantment at {@code index} from {@code source} in place. */
	public static void strip(ItemStack source, int index) {
		List<Entry> entries = entries(source);
		if (entries.size() < 2 || index < 0 || index >= entries.size()) {
			return;
		}
		Holder<Enchantment> target = entries.get(index).enchantment();
		EnchantmentHelper.updateEnchantments(source, enchantments -> enchantments.removeIf(target::equals));
	}
}
