package dev.enchantsplitter.test;

import dev.enchantsplitter.AnvilSplitter;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class SplitterClientTest implements FabricClientGameTest {
	private static void check(boolean ok, String message) {
		if (!ok) {
			throw new AssertionError(message);
		}
	}

	private static ItemStack multiBook(ServerPlayer player) {
		var lookup = player.level().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
		ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
		book.enchant(lookup.getOrThrow(Enchantments.MENDING), 1);
		book.enchant(lookup.getOrThrow(Enchantments.UNBREAKING), 3);
		book.enchant(lookup.getOrThrow(Enchantments.EFFICIENCY), 5);
		return book;
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getServer().runCommand("gamemode creative @a");
			context.waitTicks(20);

			// place an anvil next to the player and look at it
			BlockPos pos = world.getServer().computeOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().get(0);
				BlockPos p = player.blockPosition().east(2);
				player.level().setBlockAndUpdate(p, Blocks.ANVIL.defaultBlockState());
				return p;
			});
			world.getServer().runCommand("tp @p " + (pos.getX() - 0.9) + " " + pos.getY() + " " + (pos.getZ() + 0.5) + " facing " + (pos.getX() + 0.5) + " " + (pos.getY() + 0.5) + " " + (pos.getZ() + 0.5));
			world.getServer().runCommand("clear @p");
			context.waitTicks(15);
			context.takeScreenshot("anvil-world");

			world.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().get(0);
				Level level = player.level();
				player.openMenu(level.getBlockState(pos).getMenuProvider(level, pos));
			});
			context.waitForScreen(AnvilScreen.class);
			context.waitTicks(5);
			context.takeScreenshot("anvil-empty");

			// a book with 3 enchantments plus two plain books
			world.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().get(0);
				AnvilMenu menu = (AnvilMenu)player.containerMenu;
				menu.getSlot(AnvilMenu.INPUT_SLOT).set(multiBook(player));
				menu.getSlot(AnvilMenu.ADDITIONAL_SLOT).set(new ItemStack(Items.BOOK, 2));
			});
			context.waitTicks(5);
			context.takeScreenshot("anvil-result");

			// server-side: the result previews exactly one enchantment, and taking it splits the book
			String taken = world.getServer().computeOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().get(0);
				AnvilMenu menu = (AnvilMenu)player.containerMenu;
				check(menu.getCost() == 0, "splitting should cost no XP levels, was " + menu.getCost());
				ItemStack result = menu.getSlot(AnvilMenu.RESULT_SLOT).getItem();
				check(result.is(Items.ENCHANTED_BOOK), "result should be an enchanted book");
				ItemEnchantments stored = result.get(DataComponents.STORED_ENCHANTMENTS);
				check(stored != null && stored.size() == 1, "result should hold exactly one enchantment");
				check(stored.keySet().stream().anyMatch(h -> h.is(Enchantments.EFFICIENCY)), "result should carry efficiency, the first enchantment by registry id");
				menu.clicked(AnvilMenu.RESULT_SLOT, 0, ContainerInput.PICKUP, player);
				ItemStack carried = menu.getCarried();
				check(carried.is(Items.ENCHANTED_BOOK), "carried should be an enchanted book");
				ItemEnchantments carriedStored = carried.get(DataComponents.STORED_ENCHANTMENTS);
				check(carriedStored != null && carriedStored.size() == 1, "carried should hold exactly one enchantment");
				check(carriedStored.keySet().stream().anyMatch(h -> h.is(Enchantments.EFFICIENCY)), "carried should be the efficiency book");
				check(AnvilSplitter.entries(menu.getSlot(AnvilMenu.INPUT_SLOT).getItem()).size() == 2, "source should have 2 enchantments left");
				check(menu.getSlot(AnvilMenu.ADDITIONAL_SLOT).getItem().getCount() == 1, "one plain book should be used up");
				ItemStack next = menu.getSlot(AnvilMenu.RESULT_SLOT).getItem();
				ItemEnchantments nextStored = next.get(DataComponents.STORED_ENCHANTMENTS);
				check(nextStored != null && nextStored.size() == 1, "result should preview the next split");
				check(nextStored.keySet().stream().anyMatch(h -> h.is(Enchantments.MENDING)), "the next preview should be mending, the first of the two left");
				check(player.getInventory().add(carried), "the split book should fit in the inventory");
				menu.setCarried(ItemStack.EMPTY);
				return carriedStored.toString();
			});
			System.out.println("[splitter-test] split off: " + taken);
			context.waitTicks(5);
			context.takeScreenshot("anvil-after-take");

			// name the second enchantment in the rename field instead of taking the first
			world.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().get(0);
				AnvilMenu menu = (AnvilMenu)player.containerMenu;
				menu.setCarried(ItemStack.EMPTY);
				// a name not on the book should leave the result empty rather than falling back
				check(menu.setItemName("silk_touch"), "the rename field should accept a non-matching name");
				check(menu.getSlot(AnvilMenu.RESULT_SLOT).getItem().isEmpty(), "non-matching name should leave result empty");
				check(menu.getCost() == 0, "non-matching name should cost 0, was " + menu.getCost());
				check(menu.setItemName("unbreaking"), "the rename field should accept a new name");
				ItemStack named = menu.getSlot(AnvilMenu.RESULT_SLOT).getItem();
				ItemEnchantments namedStored = named.get(DataComponents.STORED_ENCHANTMENTS);
				check(namedStored != null && namedStored.size() == 1, "named result should hold exactly one enchantment");
				check(namedStored.keySet().stream().anyMatch(h -> h.is(Enchantments.UNBREAKING)), "naming unbreaking should select unbreaking, not the first enchantment");
				menu.clicked(AnvilMenu.RESULT_SLOT, 0, ContainerInput.QUICK_MOVE, player);
				List<AnvilSplitter.Entry> left = AnvilSplitter.entries(menu.getSlot(AnvilMenu.INPUT_SLOT).getItem());
				check(left.size() == 1, "one enchantment left, found " + left.size() + " " + left + " input=" + menu.getSlot(AnvilMenu.INPUT_SLOT).getItem() + " books=" + menu.getSlot(AnvilMenu.ADDITIONAL_SLOT).getItem() + " result=" + menu.getSlot(AnvilMenu.RESULT_SLOT).getItem() + " carried=" + menu.getCarried());
				check(left.get(0).enchantment().is(Enchantments.MENDING), "mending should be the one left behind, found " + left);
				check(menu.getSlot(AnvilMenu.ADDITIONAL_SLOT).getItem().isEmpty(), "plain books used up, found " + menu.getSlot(AnvilMenu.ADDITIONAL_SLOT).getItem());
				check(!AnvilSplitter.isSplittable(menu.getSlot(AnvilMenu.INPUT_SLOT).getItem()), "no longer splittable");
				check(menu.getSlot(AnvilMenu.RESULT_SLOT).getItem().isEmpty(), "result should clear, found " + menu.getSlot(AnvilMenu.RESULT_SLOT).getItem());
				check(menu.getCost() == 0, "cost should stay 0 after the final split, was " + menu.getCost());
				List<ItemStack> inventory = player.getInventory().getNonEquipmentItems();
				long books = inventory.stream().filter(s -> s.is(Items.ENCHANTED_BOOK)).count();
				check(books == 2, "both split books should be in the inventory, found " + books + " " + inventory.stream().filter(s -> s.is(Items.ENCHANTED_BOOK)).toList());
			});
			context.waitTicks(5);
			context.takeScreenshot("anvil-final");
		}
	}
}
