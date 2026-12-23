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
				ItemStack result = menu.getSlot(AnvilMenu.RESULT_SLOT).getItem();
				check(result.is(Items.ENCHANTED_BOOK), "result should be an enchanted book");
				ItemEnchantments stored = result.get(DataComponents.STORED_ENCHANTMENTS);
				check(stored != null && stored.size() == 1, "result should hold exactly one enchantment");
				menu.clicked(AnvilMenu.RESULT_SLOT, 0, ContainerInput.PICKUP, player);
				ItemStack carried = menu.getCarried();
				check(carried.is(Items.ENCHANTED_BOOK) && carried.get(DataComponents.STORED_ENCHANTMENTS).equals(stored), "carried should be the result");
				check(AnvilSplitter.entries(menu.getSlot(AnvilMenu.INPUT_SLOT).getItem()).size() == 2, "source should have 2 enchantments left");
				check(menu.getSlot(AnvilMenu.ADDITIONAL_SLOT).getItem().getCount() == 1, "one plain book should be used up");
				return stored.toString();
			});
			System.out.println("[splitter-test] split off: " + taken);
			context.waitTicks(5);
			context.takeScreenshot("anvil-after-take");

			// split the second one; the last remaining enchantment can't be split further
			world.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().get(0);
				AnvilMenu menu = (AnvilMenu)player.containerMenu;
				menu.setCarried(ItemStack.EMPTY);
				menu.clicked(AnvilMenu.RESULT_SLOT, 0, ContainerInput.QUICK_MOVE, player);
				check(AnvilSplitter.entries(menu.getSlot(AnvilMenu.INPUT_SLOT).getItem()).size() == 1, "one enchantment left");
				check(menu.getSlot(AnvilMenu.ADDITIONAL_SLOT).getItem().isEmpty(), "plain books used up");
				check(!AnvilSplitter.isSplittable(menu.getSlot(AnvilMenu.INPUT_SLOT).getItem()), "no longer splittable");
				check(menu.getSlot(AnvilMenu.RESULT_SLOT).getItem().isEmpty(), "result should clear");
				List<ItemStack> inventory = player.getInventory().getNonEquipmentItems();
				long books = inventory.stream().filter(s -> s.is(Items.ENCHANTED_BOOK)).count();
				check(books == 1, "shift-click should deliver the book to the inventory, found " + books);
			});
			context.waitTicks(5);
			context.takeScreenshot("anvil-final");
		}
	}
}
