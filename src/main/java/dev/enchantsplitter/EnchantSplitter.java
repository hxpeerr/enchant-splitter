package dev.enchantsplitter;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public class EnchantSplitter implements ModInitializer {
	public static final String MOD_ID = "enchant_splitter";

	public static final ResourceKey<Block> SPLITTER_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, id("enchantment_splitter"));
	public static final ResourceKey<Item> SPLITTER_ITEM_KEY = ResourceKey.create(Registries.ITEM, id("enchantment_splitter"));

	public static Block splitterBlock;
	public static Item splitterItem;
	public static MenuType<SplitterMenu> splitterMenu;

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		splitterBlock = Blocks.register(
			SPLITTER_BLOCK_KEY,
			SplitterBlock::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).requiresCorrectToolForDrops().strength(3.5F).sound(SoundType.STONE)
		);

		BlockItem item = new BlockItem(splitterBlock, new Item.Properties().setId(SPLITTER_ITEM_KEY).useBlockDescriptionPrefix());
		item.registerBlocks(Item.BY_BLOCK, item);
		splitterItem = Registry.register(BuiltInRegistries.ITEM, SPLITTER_ITEM_KEY, item);

		splitterMenu = Registry.register(
			BuiltInRegistries.MENU, id("enchantment_splitter"), new MenuType<>(SplitterMenu::new, FeatureFlags.VANILLA_SET)
		);

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
			.register(output -> output.insertAfter(Items.GRINDSTONE, splitterItem));
	}
}
