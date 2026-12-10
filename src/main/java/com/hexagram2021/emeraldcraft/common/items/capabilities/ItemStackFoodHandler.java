package com.hexagram2021.emeraldcraft.common.items.capabilities;

import com.hexagram2021.emeraldcraft.common.items.foods.FarciFoodItem;
import com.hexagram2021.emeraldcraft.common.register.ECCapabilities;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.Nullable;

/**
 * The fillings are stored in the data component {@link com.hexagram2021.emeraldcraft.common.register.ECDataComponents#FILLINGS} of the item stack since 1.20.5,
 * so this capability provider no longer needs to be serialized. It is only a view of the item stack.
 */
public class ItemStackFoodHandler implements ICapabilityProvider {
	private final FarciFoodStorage foodStorage;
	private final LazyOptional<IFoodStorage> holder;

	public ItemStackFoodHandler(ItemStack itemStack, FarciFoodItem farciFoodItem) {
		this.foodStorage = new FarciFoodStorage(itemStack, farciFoodItem);
		this.holder = LazyOptional.of(() -> this.foodStorage);
	}

	@Override
	public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
		return ECCapabilities.FOOD_CAPABILITY.orEmpty(cap, this.holder);
	}
}
