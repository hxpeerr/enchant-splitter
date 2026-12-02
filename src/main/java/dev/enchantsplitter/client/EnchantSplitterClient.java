package dev.enchantsplitter.client;

import dev.enchantsplitter.EnchantSplitter;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;

public class EnchantSplitterClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		MenuScreens.register(EnchantSplitter.splitterMenu, SplitterScreen::new);
	}
}
