package com.hexagram2021.emeraldcraft.common.blocks.entity;

import com.hexagram2021.emeraldcraft.common.util.FuelHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.Recipe;
import com.google.common.collect.Lists;
import com.hexagram2021.emeraldcraft.common.blocks.workstation.RabbleFurnaceBlock;
import com.hexagram2021.emeraldcraft.common.crafting.RabbleFurnaceRecipe;
import com.hexagram2021.emeraldcraft.common.crafting.menu.RabbleFurnaceMenu;
import com.hexagram2021.emeraldcraft.common.register.ECBlockEntity;
import com.hexagram2021.emeraldcraft.common.register.ECRecipes;
import com.hexagram2021.emeraldcraft.common.util.PartialRecipeCachedCheck;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.RecipeCraftingHolder;
import net.minecraft.world.inventory.StackedContentsCompatible;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import com.hexagram2021.emeraldcraft.common.crafting.ContainerRecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.SidedInvWrapper;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;

public class RabbleFurnaceBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer, RecipeCraftingHolder, StackedContentsCompatible {
	public static final int SLOT_INPUT = 0;
	public static final int SLOT_MIX1 = 1;
	public static final int SLOT_MIX2 = 2;
	public static final int SLOT_FUEL = 3;
	public static final int SLOT_RESULT = 4;
	public static final int NUM_SLOTS = 5;
	protected static final int DATA_LIT_TIME = 0;
	protected static final int DATA_LIT_DURATION = 1;
	protected static final int DATA_COOKING_PROGRESS = 2;
	protected static final int DATA_COOKING_TOTAL_TIME = 3;
	public static final int NUM_DATA_VALUES = 4;
	private static final int[] SLOTS_FOR_UP = new int[]{SLOT_INPUT, SLOT_MIX1, SLOT_MIX2};
	private static final int[] SLOTS_FOR_DOWN = new int[]{SLOT_RESULT, SLOT_FUEL};
	private static final int[] SLOTS_FOR_SIDES = new int[]{SLOT_FUEL, SLOT_MIX1, SLOT_MIX2};
	public static final int BURN_COOL_SPEED = 2;
	protected NonNullList<ItemStack> items = NonNullList.withSize(NUM_SLOTS, ItemStack.EMPTY);
	int litTime;
	int litDuration;
	int cookingProgress;
	int cookingTotalTime;
	protected final ContainerData dataAccess = new ContainerData() {
		public int get(int index) {
			return switch (index) {
				case DATA_LIT_TIME -> RabbleFurnaceBlockEntity.this.litTime;
				case DATA_LIT_DURATION -> RabbleFurnaceBlockEntity.this.litDuration;
				case DATA_COOKING_PROGRESS -> RabbleFurnaceBlockEntity.this.cookingProgress;
				case DATA_COOKING_TOTAL_TIME -> RabbleFurnaceBlockEntity.this.cookingTotalTime;
				default -> 0;
			};
		}

		public void set(int index, int value) {
			switch (index) {
				case DATA_LIT_TIME -> RabbleFurnaceBlockEntity.this.litTime = value;
				case DATA_LIT_DURATION -> RabbleFurnaceBlockEntity.this.litDuration = value;
				case DATA_COOKING_PROGRESS -> RabbleFurnaceBlockEntity.this.cookingProgress = value;
				case DATA_COOKING_TOTAL_TIME -> RabbleFurnaceBlockEntity.this.cookingTotalTime = value;
			}

		}

		public int getCount() {
			return NUM_DATA_VALUES;
		}
	};
	private static final com.mojang.serialization.Codec<java.util.Map<ResourceKey<Recipe<?>>, Integer>> RECIPES_USED_CODEC = com.mojang.serialization.Codec.unboundedMap(Recipe.KEY_CODEC, com.mojang.serialization.Codec.INT);
	private final Reference2IntOpenHashMap<ResourceKey<Recipe<?>>> recipesUsed = new Reference2IntOpenHashMap<>();
	private final RecipeManager.CachedCheck<ContainerRecipeInput, RabbleFurnaceRecipe> quickCheck;
	private final PartialRecipeCachedCheck<Container, RabbleFurnaceRecipe> partialQuickCheck;

	public RabbleFurnaceBlockEntity(BlockPos pos, BlockState state) {
		super(ECBlockEntity.RABBLE_FURNACE.get(), pos, state);
		this.quickCheck = RecipeManager.createCheck(ECRecipes.RABBLE_FURNACE_TYPE.get());
		this.partialQuickCheck = PartialRecipeCachedCheck.createCheck(ECRecipes.RABBLE_FURNACE_TYPE.get());
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return this.items;
	}

	@Override
	protected void setItems(NonNullList<ItemStack> items) {
		this.items = items;
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable("container.rabble_furnace");
	}


	@Override
	protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
		return new RabbleFurnaceMenu(id, inventory, this, this.dataAccess, this.partialQuickCheck);
	}

	private boolean isLit() {
		return this.litTime > 0;
	}

	@Override
	protected void loadAdditional(ValueInput nbt) {
		super.loadAdditional(nbt);
		this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
		ContainerHelper.loadAllItems(nbt, this.items);
		this.litTime = nbt.getIntOr("BurnTime", 0);
		this.cookingProgress = nbt.getIntOr("CookTime", 0);
		this.cookingTotalTime = nbt.getIntOr("CookTimeTotal", 0);
		// The level (and with it the fuel values) is not known yet when loading, so the total burn time is saved like vanilla furnaces do since 1.21.2.
		this.litDuration = nbt.getInt("BurnTimeTotal").orElseGet(() -> Math.max(this.litTime, this.getBurnDuration(this.items.get(SLOT_FUEL))));
		this.recipesUsed.clear();
		this.recipesUsed.putAll(nbt.read("RecipesUsed", RECIPES_USED_CODEC).orElse(java.util.Map.of()));
	}

	@Override
	protected void saveAdditional(ValueOutput nbt) {
		super.saveAdditional(nbt);
		nbt.putInt("BurnTime", this.litTime);
		nbt.putInt("BurnTimeTotal", this.litDuration);
		nbt.putInt("CookTime", this.cookingProgress);
		nbt.putInt("CookTimeTotal", this.cookingTotalTime);
		ContainerHelper.saveAllItems(nbt, this.items);
		nbt.store("RecipesUsed", RECIPES_USED_CODEC, new java.util.HashMap<>(this.recipesUsed));
	}

	public static void serverTick(Level level, BlockPos pos, BlockState blockState, RabbleFurnaceBlockEntity blockEntity) {
		if(!(level instanceof ServerLevel serverLevel)) {
			return;
		}
		boolean isBurning = blockEntity.isLit();
		boolean changed = false;
		if (blockEntity.isLit()) {
			--blockEntity.litTime;
		}

		ItemStack fuelItemStack = blockEntity.items.get(SLOT_FUEL);
		boolean inputExists = !blockEntity.items.get(SLOT_INPUT).isEmpty();
		boolean fuelExists = !fuelItemStack.isEmpty();
		if (blockEntity.isLit() || fuelExists && inputExists) {
			RecipeHolder<RabbleFurnaceRecipe> recipeHolder;
			if (inputExists) {
				recipeHolder = blockEntity.quickCheck.getRecipeFor(new ContainerRecipeInput(blockEntity), serverLevel).orElse(null);
			} else {
				recipeHolder = null;
			}
			RabbleFurnaceRecipe recipe = recipeHolder == null ? null : recipeHolder.value();
			int i = blockEntity.getMaxStackSize();
			if (!blockEntity.isLit() && blockEntity.canBurn(level.registryAccess(), recipe, blockEntity.items, i)) {
				blockEntity.litTime = blockEntity.getBurnDuration(fuelItemStack);
				blockEntity.litDuration = blockEntity.litTime;
				if (blockEntity.isLit()) {
					changed = true;
					if (fuelItemStack.getCraftingRemainder() != null) {
						blockEntity.items.set(SLOT_FUEL, com.hexagram2021.emeraldcraft.common.util.BlockUtil.remainderOf(fuelItemStack));
					} else if (!fuelItemStack.isEmpty()) {
						fuelItemStack.shrink(1);
						if (fuelItemStack.isEmpty()) {
							blockEntity.items.set(SLOT_FUEL, com.hexagram2021.emeraldcraft.common.util.BlockUtil.remainderOf(fuelItemStack));
						}
					}
				}
			}

			if (blockEntity.isLit() && blockEntity.canBurn(level.registryAccess(), recipe, blockEntity.items, i)) {
				++blockEntity.cookingProgress;
				if (blockEntity.cookingProgress >= blockEntity.cookingTotalTime) {
					blockEntity.cookingProgress = 0;
					blockEntity.cookingTotalTime = getTotalCookTime(level, blockEntity);
					if (blockEntity.burn(level.registryAccess(), recipe, blockEntity.items, i)) {
						blockEntity.setRecipeUsed(recipeHolder);
					}

					changed = true;
				}
			} else {
				blockEntity.cookingProgress = 0;
			}
		} else if (!blockEntity.isLit() && blockEntity.cookingProgress > 0) {
			blockEntity.cookingProgress = Math.clamp(blockEntity.cookingProgress - BURN_COOL_SPEED, 0, blockEntity.cookingTotalTime);
		}

		if (isBurning != blockEntity.isLit()) {
			changed = true;
			blockState = blockState.setValue(RabbleFurnaceBlock.LIT, blockEntity.isLit());
			level.setBlock(pos, blockState, Block.UPDATE_ALL);
		}

		if (changed) {
			setChanged(level, pos, blockState);
		}

	}

	private boolean canBurn(RegistryAccess registryAccess, @Nullable RabbleFurnaceRecipe recipe, NonNullList<ItemStack> container, int maxCount) {
		if (!container.get(SLOT_INPUT).isEmpty() && recipe != null) {
			ItemStack itemstack = recipe.assemble(new ContainerRecipeInput(this));
			if (itemstack.isEmpty()) {
				return false;
			}
			ItemStack resultSlot = container.get(SLOT_RESULT);
			if (resultSlot.isEmpty()) {
				return true;
			}
			if (!ItemStack.isSameItem(resultSlot, itemstack)) {
				return false;
			}
			if (resultSlot.getCount() + itemstack.getCount() <= maxCount && resultSlot.getCount() + itemstack.getCount() <= resultSlot.getMaxStackSize()) {
				return true;
			}
			return resultSlot.getCount() + itemstack.getCount() <= itemstack.getMaxStackSize();
		}
		return false;
	}

	private boolean burn(RegistryAccess registryAccess, @Nullable RabbleFurnaceRecipe recipe, NonNullList<ItemStack> container, int maxCount) {
		if (recipe != null && this.canBurn(registryAccess, recipe, container, maxCount)) {
			ItemStack input = container.get(SLOT_INPUT);
			ItemStack mix1 = container.get(SLOT_MIX1);
			ItemStack mix2 = container.get(SLOT_MIX2);
			ItemStack result = recipe.assemble(new ContainerRecipeInput(this));
			ItemStack resultSlot = container.get(SLOT_RESULT);
			if (resultSlot.isEmpty()) {
				container.set(SLOT_RESULT, result.copy());
			} else if (resultSlot.is(result.getItem())) {
				resultSlot.grow(result.getCount());
			}

			input.shrink(1);
			if(!mix1.isEmpty()) {
				mix1.shrink(1);
			}
			if(!mix2.isEmpty()) {
				mix2.shrink(1);
			}
			return true;
		}
		return false;
	}

	protected int getBurnDuration(ItemStack itemStack) {
		return FuelHelper.burnDuration(this.level, this, itemStack, ECRecipes.RABBLE_FURNACE_TYPE.get()) / 2;
	}

	private static int getTotalCookTime(Level level, RabbleFurnaceBlockEntity blockEntity) {
		if(!(level instanceof ServerLevel serverLevel)) {
			return RabbleFurnaceRecipe.RABBLING_TIME;
		}
		return blockEntity.quickCheck.getRecipeFor(new ContainerRecipeInput(blockEntity), serverLevel).map(holder -> holder.value().rabblingTime()).orElse(RabbleFurnaceRecipe.RABBLING_TIME);
	}

	@Override
	public int[] getSlotsForFace(Direction direction) {
		if (direction == Direction.DOWN) {
			return SLOTS_FOR_DOWN;
		} else {
			return direction == Direction.UP ? SLOTS_FOR_UP : SLOTS_FOR_SIDES;
		}
	}

	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack itemStack, @Nullable Direction direction) {
		return this.canPlaceItem(index, itemStack);
	}

	@Override
	public boolean canTakeItemThroughFace(int index, ItemStack itemStack, Direction direction) {
		if (direction == Direction.DOWN && index == SLOT_FUEL) {
			return itemStack.is(Items.WATER_BUCKET) || itemStack.is(Items.BUCKET);
		}
		return true;
	}

	@Override
	public int getContainerSize() {
		return this.items.size();
	}

	@Override
	public boolean isEmpty() {
		for(ItemStack itemstack : this.items) {
			if (!itemstack.isEmpty()) {
				return false;
			}
		}

		return true;
	}

	@Override
	public ItemStack getItem(int index) {
		return this.items.get(index);
	}

	@Override
	public ItemStack removeItem(int index, int count) {
		return ContainerHelper.removeItem(this.items, index, count);
	}

	@Override
	public ItemStack removeItemNoUpdate(int index) {
		return ContainerHelper.takeItem(this.items, index);
	}

	@Override
	public void setItem(int index, ItemStack itemStack) {
		ItemStack slot = this.items.get(index);
		boolean flag = !itemStack.isEmpty() && ItemStack.isSameItemSameComponents(itemStack, slot);
		this.items.set(index, itemStack);
		if (itemStack.getCount() > this.getMaxStackSize()) {
			itemStack.setCount(this.getMaxStackSize());
		}

		if ((index == SLOT_INPUT || index == SLOT_MIX1 || index == SLOT_MIX2) && !flag) {
			this.cookingTotalTime = getTotalCookTime(Objects.requireNonNull(this.level), this);
			this.cookingProgress = 0;
			this.setChanged();
		}

	}

	@Override
	public boolean stillValid(Player player) {
		return Container.stillValidBlockEntity(this, player);
	}

	@Override
	public boolean canPlaceItem(int index, ItemStack itemStack) {
		if (index == SLOT_RESULT) {
			return false;
		}
		if (index != SLOT_FUEL) {
			return true;
		}
		ItemStack fuelItemStack = this.items.get(SLOT_FUEL);
		return FuelHelper.isFuel(itemStack, ECRecipes.RABBLE_FURNACE_TYPE.get()) || itemStack.is(Items.BUCKET) && !fuelItemStack.is(Items.BUCKET);
	}

	@Override
	public void clearContent() {
		this.items.clear();
	}

	@Override
	public void setRecipeUsed(@Nullable RecipeHolder<?> recipe) {
		if (recipe != null) {
			ResourceKey<Recipe<?>> resourcelocation = recipe.id();
			this.recipesUsed.addTo(resourcelocation, 1);
		}
	}

	@Override @Nullable
	public RecipeHolder<?> getRecipeUsed() {
		return null;
	}

	@Override
	public void awardUsedRecipes(Player player, List<ItemStack> items) {
	}

	public void awardUsedRecipesAndPopExperience(ServerPlayer player) {
		List<RecipeHolder<?>> list = this.getRecipesToAwardAndPopExperience(player.level(), player.position());
		player.awardRecipes(list);
		this.recipesUsed.clear();
	}

	public List<RecipeHolder<?>> getRecipesToAwardAndPopExperience(ServerLevel level, Vec3 pos) {
		List<RecipeHolder<?>> list = Lists.newArrayList();

		for(Reference2IntMap.Entry<ResourceKey<Recipe<?>>> entry : this.recipesUsed.reference2IntEntrySet()) {
			level.recipeAccess().byKey(entry.getKey()).ifPresent(recipe -> {
				list.add(recipe);
				createExperience(level, pos, entry.getIntValue(), ((RabbleFurnaceRecipe)recipe.value()).experience());
			});
		}

		return list;
	}

	private static void createExperience(ServerLevel level, Vec3 pos, int count, float exp) {
		int i = Mth.floor((float)count * exp);
		float f = Mth.frac((float)count * exp);
		if (f != 0.0F && Math.random() < (double)f) {
			++i;
		}

		ExperienceOrb.award(level, pos, i);
	}

	@Override
	public void fillStackedContents(StackedItemContents contents) {
		for(ItemStack itemstack : this.items) {
			contents.accountStack(itemstack);
		}

	}

	//Forge Compat
	LazyOptional<? extends IItemHandler>[] handlers =
			SidedInvWrapper.create(this, Direction.UP, Direction.DOWN, Direction.NORTH);

	@Override @NotNull
	public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction facing) {
		if (!this.remove && facing != null && capability == ForgeCapabilities.ITEM_HANDLER) {
			if (facing == Direction.UP)
				return handlers[0].cast();
			else if (facing == Direction.DOWN)
				return handlers[1].cast();
			else
				return handlers[2].cast();
		}
		return super.getCapability(capability, facing);
	}

	@Override
	public void invalidateCaps() {
		super.invalidateCaps();
		for (LazyOptional<? extends IItemHandler> handler : handlers)
			handler.invalidate();
	}

	@Override
	public void reviveCaps() {
		super.reviveCaps();
		this.handlers = SidedInvWrapper.create(this, Direction.UP, Direction.DOWN, Direction.NORTH);
	}

	@Override
	public void preRemoveSideEffects(BlockPos blockPos, BlockState blockState) {
		super.preRemoveSideEffects(blockPos, blockState);
		if (this.level instanceof ServerLevel serverLevel) {
			this.getRecipesToAwardAndPopExperience(serverLevel, Vec3.atCenterOf(blockPos));
		}
	}
}
