package dev.enchantsplitter.client;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import dev.enchantsplitter.EnchantSplitter;
import dev.enchantsplitter.SplitterMenu;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.enchantment.Enchantment;

public class SplitterScreen extends AbstractContainerScreen<SplitterMenu> {
	/** 2x resolution art: a 352x332 region of a 512x512 sheet, drawn at 176x166. */
	private static final Identifier BACKGROUND = EnchantSplitter.id("textures/gui/container/enchantment_splitter.png");

	private static final int LIST_X = 34;
	private static final int LIST_Y = 17;
	private static final int ROW_W = 97;
	private static final int ROW_H = 13;
	private static final int ROWS = 4;
	private static final int TRACK_X = 136;
	private static final int TRACK_W = 5;

	private int scroll;

	public SplitterScreen(SplitterMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		graphics.text(this.font, this.title, this.titleLabelX, 6, -12566464, false);
		graphics.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, -12566464, false);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		super.extractBackground(graphics, mouseX, mouseY, a);
		graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 352, 332, 512, 512);

		List<SplitterMenu.Entry> entries = this.menu.getEntries();
		this.clampScroll(entries.size());
		boolean canSplit = entries.size() >= 2;
		int selected = this.menu.getSelected();

		if (entries.isEmpty()) {
			List<FormattedCharSequence> hint = this.font.split(Component.translatable("gui.enchant_splitter.hint"), ROW_W - 4);
			for (int i = 0; i < hint.size() && i < 4; i++) {
				graphics.text(this.font, hint.get(i), this.leftPos + LIST_X + 3, this.topPos + LIST_Y + 3 + i * ROW_H, 0xFF8C8799, false);
			}
		}

		for (int row = 0; row < ROWS; row++) {
			int index = this.scroll + row;
			if (index >= entries.size()) {
				break;
			}
			SplitterMenu.Entry entry = entries.get(index);
			int x = this.leftPos + LIST_X;
			int y = this.topPos + LIST_Y + row * ROW_H;
			boolean hovered = this.isOverRow(mouseX, mouseY, row);
			if (index == selected) {
				graphics.fill(x, y, x + ROW_W, y + ROW_H - 1, 0xFF7A52C2);
				graphics.fill(x, y, x + 2, y + ROW_H - 1, 0xFFE2C46B);
			} else if (hovered && canSplit) {
				graphics.fill(x, y, x + ROW_W, y + ROW_H - 1, 0xFF3C3750);
			}
			if (hovered && canSplit) {
				graphics.requestCursor(CursorTypes.POINTING_HAND);
			}

			Component name = Enchantment.getFullname(entry.enchantment(), entry.level());
			if (canSplit && (index == selected || hovered) && !entry.enchantment().is(EnchantmentTags.CURSE)) {
				name = name.copy().withStyle(ChatFormatting.WHITE);
			}
			FormattedText fitted = this.font.width(name) > ROW_W - 6 ? this.font.substrByWidth(name, ROW_W - 6 - this.font.width("...")) : name;
			FormattedCharSequence text = Language.getInstance().getVisualOrder(fitted);
			if (fitted != name) {
				text = FormattedCharSequence.composite(text, FormattedCharSequence.forward("...", name.getStyle()));
			}
			graphics.text(this.font, text, x + 4, y + 2, canSplit ? 0xFFFFFFFF : 0xFF77737F, false);
		}

		if (entries.size() > ROWS) {
			int trackX = this.leftPos + TRACK_X;
			int trackY = this.topPos + LIST_Y;
			int trackH = ROWS * ROW_H - 1;
			int maxScroll = entries.size() - ROWS;
			int thumbH = Math.max(8, trackH * ROWS / entries.size());
			int thumbY = trackY + (trackH - thumbH) * this.scroll / maxScroll;
			graphics.fill(trackX, thumbY, trackX + TRACK_W, thumbY + thumbH, 0xFFB8A5E8);
			graphics.fill(trackX, thumbY + thumbH - 1, trackX + TRACK_W, thumbY + thumbH, 0xFF7A52C2);
		}
	}

	@Override
	protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		super.extractTooltip(graphics, mouseX, mouseY);
		List<SplitterMenu.Entry> entries = this.menu.getEntries();
		for (int row = 0; row < ROWS; row++) {
			int index = this.scroll + row;
			if (index >= entries.size() || !this.isOverRow(mouseX, mouseY, row)) {
				continue;
			}
			SplitterMenu.Entry entry = entries.get(index);
			Component name = Enchantment.getFullname(entry.enchantment(), entry.level());
			List<Component> lines = new ArrayList<>();
			lines.add(name);
			if (entries.size() < 2) {
				lines.add(Component.translatable("gui.enchant_splitter.last").withStyle(ChatFormatting.GRAY));
			} else if (!this.menu.hasBook()) {
				lines.add(Component.translatable("gui.enchant_splitter.needs_book").withStyle(ChatFormatting.RED));
			} else if (index != this.menu.getSelected()) {
				lines.add(Component.translatable("gui.enchant_splitter.click").withStyle(ChatFormatting.GRAY));
			}
			if (lines.size() == 1 && this.font.width(name) <= ROW_W - 6) {
				return; // nothing to add beyond what the row already shows
			}
			graphics.setTooltipForNextFrame(this.font, lines, Optional.empty(), mouseX, mouseY);
			return;
		}
	}

	private boolean isOverRow(double mouseX, double mouseY, int row) {
		double x = mouseX - (this.leftPos + LIST_X);
		double y = mouseY - (this.topPos + LIST_Y + row * ROW_H);
		return x >= 0 && x < ROW_W && y >= 0 && y < ROW_H - 1;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() == 0) {
			int size = this.menu.getEntries().size();
			for (int row = 0; row < ROWS; row++) {
				int index = this.scroll + row;
				if (index < size && this.isOverRow(event.x(), event.y(), row) && this.menu.clickMenuButton(this.minecraft.player, index)) {
					Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0F));
					this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, index);
					return true;
				}
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		if (super.mouseScrolled(x, y, scrollX, scrollY)) {
			return true;
		}
		int size = this.menu.getEntries().size();
		if (size > ROWS) {
			this.scroll = Mth.clamp(this.scroll - (int)Math.signum(scrollY), 0, size - ROWS);
		}
		return true;
	}

	private void clampScroll(int size) {
		this.scroll = Mth.clamp(this.scroll, 0, Math.max(0, size - ROWS));
	}
}
