package dev.enchantsplitter.mixin;

import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Exposes {@code ItemCombinerMenu.access} so the anvil hook can play the use sound and wear the anvil. */
@Mixin(ItemCombinerMenu.class)
public interface ItemCombinerMenuAccessor {
	@Accessor("access")
	ContainerLevelAccess enchant_splitter$access();
}
