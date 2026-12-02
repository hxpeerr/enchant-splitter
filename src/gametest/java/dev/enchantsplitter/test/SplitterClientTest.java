package dev.enchantsplitter.test;

import dev.enchantsplitter.EnchantSplitter;
import dev.enchantsplitter.SplitterMenu;
import dev.enchantsplitter.client.SplitterScreen;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;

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

			// place the splitter next to the player and look at it
			BlockPos pos = world.getServer().computeOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().get(0);
				BlockPos p = player.blockPosition().east(2);
				player.level().setBlockAndUpdate(p, EnchantSplitter.splitterBlock.defaultBlockState());
				return p;
			});
			world.getServer().runCommand("tp @p " + (pos.getX() - 0.9) + " " + pos.getY() + " " + (pos.getZ() + 0.5) + " facing " + (pos.getX() + 0.5) + " " + (pos.getY() + 0.5) + " " + (pos.getZ() + 0.5));
			world.getServer().runCommand("clear @p");
			context.waitTicks(15);
			context.takeScreenshot("block-world");
			world.getServer().runCommand("tp @p " + (pos.getX() - 0.5) + " " + (pos.getY() + 1.0) + " " + (pos.getZ() - 1.6) + " facing " + (pos.getX() + 0.5) + " " + (pos.getY() + 0.4) + " " + (pos.getZ() + 0.5));
			context.waitTicks(15);
			context.takeScreenshot("block-world-2");
			world.getServer().runOnServer(server -> server.getPlayerList().getPlayers().get(0).getInventory().setItem(0, new ItemStack(EnchantSplitter.splitterItem)));

			world.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().get(0);
				Level level = player.level();
				player.openMenu(level.getBlockState(pos).getMenuProvider(level, pos));
			});
			context.waitForScreen(SplitterScreen.class);
			context.waitTicks(5);
			context.takeScreenshot("splitter-empty");

			// a book with 3 enchantments plus two plain books
			world.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().get(0);
				SplitterMenu menu = (SplitterMenu)player.containerMenu;
				menu.getSlot(SplitterMenu.SOURCE_SLOT).set(multiBook(player));
				menu.getSlot(SplitterMenu.BOOK_SLOT).set(new ItemStack(Items.BOOK, 2));
			});
			context.waitTicks(5);
			context.takeScreenshot("splitter-list");

			// click the 2nd row with the real mouse
			double[] cursor = context.computeOnClient(mc -> {
				double scale = mc.getWindow().getGuiScale();
				double left = (mc.getWindow().getGuiScaledWidth() - 176) / 2.0;
				double top = (mc.getWindow().getGuiScaledHeight() - 166) / 2.0;
				return new double[] {(left + 34 + 40) * scale, (top + 17 + 13 + 5) * scale};
			});
			context.getInput().setCursorPos(cursor[0], cursor[1]);
			context.waitTicks(3);
			context.takeScreenshot("splitter-hover");
			context.getInput().pressMouse(0);
			context.waitTicks(5);
			context.takeScreenshot("splitter-selected");

			// server-side: selection previewed exactly one enchantment, and taking it splits the book
			String taken = world.getServer().computeOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().get(0);
				SplitterMenu menu = (SplitterMenu)player.containerMenu;
				check(menu.getSelected() == 1, "row 1 should be selected, was " + menu.getSelected());
				ItemStack result = menu.getSlot(SplitterMenu.RESULT_SLOT).getItem();
				check(result.is(Items.ENCHANTED_BOOK), "result should be an enchanted book");
				ItemEnchantments stored = result.get(DataComponents.STORED_ENCHANTMENTS);
				check(stored != null && stored.size() == 1, "result should hold exactly one enchantment");
				menu.clicked(SplitterMenu.RESULT_SLOT, 0, ContainerInput.PICKUP, player);
				ItemStack carried = menu.getCarried();
				check(carried.is(Items.ENCHANTED_BOOK) && carried.get(DataComponents.STORED_ENCHANTMENTS).equals(stored), "carried should be the result");
				check(SplitterMenu.entries(menu.getSlot(SplitterMenu.SOURCE_SLOT).getItem()).size() == 2, "source should have 2 enchantments left");
				check(menu.getSlot(SplitterMenu.BOOK_SLOT).getItem().getCount() == 1, "one plain book should be used up");
				check(menu.getSelected() == -1, "selection should reset");
				check(menu.getSlot(SplitterMenu.RESULT_SLOT).getItem().isEmpty(), "result should clear");
				return stored.toString();
			});
			System.out.println("[splitter-test] split off: " + taken);
			context.waitTicks(5);
			context.takeScreenshot("splitter-after-take");

			// split the second one; last remaining enchantment can't be split further
			world.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().get(0);
				SplitterMenu menu = (SplitterMenu)player.containerMenu;
				menu.setCarried(ItemStack.EMPTY);
				check(menu.clickMenuButton(player, 0), "select first of two");
				menu.clicked(SplitterMenu.RESULT_SLOT, 0, ContainerInput.QUICK_MOVE, player);
				check(SplitterMenu.entries(menu.getSlot(SplitterMenu.SOURCE_SLOT).getItem()).size() == 1, "one enchantment left");
				check(menu.getSlot(SplitterMenu.BOOK_SLOT).getItem().isEmpty(), "plain books used up");
				check(!menu.clickMenuButton(player, 0), "cannot split the last enchantment");
				check(!SplitterMenu.isSplittable(menu.getSlot(SplitterMenu.SOURCE_SLOT).getItem()), "no longer splittable");
				List<ItemStack> inventory = player.getInventory().getNonEquipmentItems();
				long books = inventory.stream().filter(s -> s.is(Items.ENCHANTED_BOOK)).count();
				check(books == 1, "shift-click should deliver the book to the inventory, found " + books);
			});
			context.waitTicks(5);
			context.takeScreenshot("splitter-final");
		}
	}
}
