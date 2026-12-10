package com.hexagram2021.emeraldcraft.common.blocks.entity;

import com.hexagram2021.emeraldcraft.common.util.FuelHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.Recipe;
import com.google.common.collect.Lists;
import com.hexagram2021.emeraldcraft.common.blocks.workstation.MelterBlock;
import com.hexagram2021.emeraldcraft.common.crafting.ContainerRecipeInput;
import com.hexagram2021.emeraldcraft.common.crafting.MelterRecipe;
import com.hexagram2021.emeraldcraft.common.crafting.menu.MelterMenu;
import com.hexagram2021.emeraldcraft.common.register.ECBlockEntity;
import com.hexagram2021.emeraldcraft.common.register.ECRecipes;
import com.hexagram2021.emeraldcraft.network.ClientboundFluidSyncPacket;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.RecipeCraftingHolder;
import net.minecraft.world.inventory.StackedContentsCompatible;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.SidedInvWrapper;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;

public class MelterBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer, RecipeCraftingHolder, StackedContentsCompatible, Tank, ISynchronizableContainer {
	public static final int MAX_FLUID_LEVEL = FluidType.BUCKET_VOLUME * 10;
	public static final int TANK_OUTPUT = 0;
	public static final int COUNT_TANKS = 1;

	private static final int[] SLOTS_FOR_UP = new int[]{2, 0};
	private static final int[] SLOTS_FOR_DOWN = new int[]{3, 1};
	private static final int[] SLOTS_FOR_SIDES = new int[]{2, 1};

	protected NonNullList<ItemStack> items = NonNullList.withSize(MelterMenu.SLOT_COUNT, ItemStack.EMPTY);
	int litTime;
	int litDuration;
	int meltingProgress;
	int meltingTotalTime;
	final FluidTank tank = new FluidTank(MAX_FLUID_LEVEL) {
		@Override
		protected void onContentsChanged() {
			super.onContentsChanged();
			MelterBlockEntity.this.markDirty();
		}
	};
	protected final ContainerData dataAccess = new ContainerData() {
		public int get(int index) {
			return switch (index) {
				case 0 -> MelterBlockEntity.this.litTime;
				case 1 -> MelterBlockEntity.this.litDuration;
				case 2 -> MelterBlockEntity.this.meltingProgress;
				case 3 -> MelterBlockEntity.this.meltingTotalTime;
				default -> 0;
			};
		}

		public void set(int index, int value) {
			switch (index) {
				case 0 -> MelterBlockEntity.this.litTime = value;
				case 1 -> MelterBlockEntity.this.litDuration = value;
				case 2 -> MelterBlockEntity.this.meltingProgress = value;
				case 3 -> MelterBlockEntity.this.meltingTotalTime = value;
			}
		}

		public int getCount() {
			return MelterMenu.DATA_COUNT;
		}
	};
	private static final com.mojang.serialization.Codec<java.util.Map<ResourceKey<Recipe<?>>, Integer>> RECIPES_USED_CODEC = com.mojang.serialization.Codec.unboundedMap(Recipe.KEY_CODEC, com.mojang.serialization.Codec.INT);
	private final Reference2IntOpenHashMap<ResourceKey<Recipe<?>>> recipesUsed = new Reference2IntOpenHashMap<>();
	private final RecipeManager.CachedCheck<ContainerRecipeInput, MelterRecipe> quickCheck;

	public MelterBlockEntity(BlockPos pos, BlockState state) {
		super(ECBlockEntity.MELTER.get(), pos, state);
		this.quickCheck = RecipeManager.createCheck(ECRecipes.MELTER_TYPE.get());
	}

	private boolean isLit() {
		return this.litTime > 0;
	}

	@SuppressWarnings({"DataFlowIssue", "ConstantValue"})
	public static void serverTick(Level level, BlockPos pos, BlockState blockState, MelterBlockEntity blockEntity) {
		if(!(level instanceof ServerLevel serverLevel)) {
			return;
		}
		boolean isBurning = blockEntity.isLit();
		boolean changed = false;
		if (blockEntity.isLit()) {
			--blockEntity.litTime;
		}

		ItemStack fuelItemStack = blockEntity.items.get(MelterMenu.FUEL_SLOT);
		boolean inputExists = !blockEntity.items.get(MelterMenu.INGREDIENT_SLOT).isEmpty();
		boolean fuelExists = !fuelItemStack.isEmpty();
		if (blockEntity.isLit() || fuelExists && inputExists) {
			MelterRecipe recipe;
			if (inputExists) {
				recipe = blockEntity.quickCheck.getRecipeFor(new ContainerRecipeInput(blockEntity), serverLevel).map(RecipeHolder::value).orElse(null);
			} else {
				recipe = null;
			}
			if (!blockEntity.isLit() && blockEntity.canBurn(recipe, blockEntity.items)) {
				blockEntity.litTime = blockEntity.getBurnDuration(fuelItemStack);
				blockEntity.litDuration = blockEntity.litTime;
				if (blockEntity.isLit()) {
					changed = true;
					if (fuelItemStack.getCraftingRemainder() != null) {
						blockEntity.items.set(MelterMenu.FUEL_SLOT, com.hexagram2021.emeraldcraft.common.util.BlockUtil.remainderOf(fuelItemStack));
					} else if (!fuelItemStack.isEmpty()) {
						fuelItemStack.shrink(1);
						if (fuelItemStack.isEmpty()) {
							blockEntity.items.set(MelterMenu.FUEL_SLOT, com.hexagram2021.emeraldcraft.common.util.BlockUtil.remainderOf(fuelItemStack));
						}
					}
				}
			}

			if (blockEntity.isLit() && blockEntity.canBurn(recipe, blockEntity.items)) {
				++blockEntity.meltingProgress;
				if (blockEntity.meltingProgress >= blockEntity.meltingTotalTime) {
					blockEntity.meltingProgress = 0;
					blockEntity.meltingTotalTime = getTotalMeltTime(level, blockEntity);
					blockEntity.burn(recipe, blockEntity.items);

					changed = true;
				}
			} else {
				blockEntity.meltingProgress = 0;
			}
		} else if (!blockEntity.isLit() && blockEntity.meltingProgress > 0) {
			blockEntity.meltingProgress = Math.clamp(blockEntity.meltingProgress - 2, 0, blockEntity.meltingTotalTime);
		}

		if (isBurning != blockEntity.isLit()) {
			changed = true;
			blockState = blockState.setValue(MelterBlock.LIT, blockEntity.isLit());
			level.setBlock(pos, blockState, Block.UPDATE_ALL);
		}

		ItemStack resultInput = blockEntity.items.get(MelterMenu.RESULT_INPUT_SLOT);
		ItemStack resultOutput = blockEntity.items.get(MelterMenu.RESULT_OUTPUT_SLOT);
		FluidStack fluidStack = blockEntity.tank.getFluid();
		Item bucket = com.hexagram2021.emeraldcraft.common.util.FluidUtil.getBucketItem(fluidStack.getFluid());
		if(!resultInput.isEmpty()) {
			if(resultInput.is(bucket)) {
				if(fluidStack.getAmount() <= MAX_FLUID_LEVEL - FluidType.BUCKET_VOLUME) {
					if(resultOutput.isEmpty()) {
						blockEntity.items.set(MelterMenu.RESULT_OUTPUT_SLOT, new ItemStack(Items.BUCKET));
					} else if(resultOutput.is(Items.BUCKET) && resultOutput.getCount() < resultOutput.getMaxStackSize()) {
						resultOutput.grow(1);
					} else {
						return;
					}
					resultInput.shrink(1);
					fluidStack.grow(FluidType.BUCKET_VOLUME);
					changed = true;
				}
			} else if(resultInput.is(Items.BUCKET)) {
				if(fluidStack.getAmount() >= FluidType.BUCKET_VOLUME) {
					if(resultOutput.isEmpty()) {
						blockEntity.items.set(MelterMenu.RESULT_OUTPUT_SLOT, new ItemStack(bucket));
					} else if(resultOutput.is(bucket) && resultOutput.getCount() < resultOutput.getMaxStackSize()) {
						resultOutput.grow(1);
					} else {
						return;
					}
					resultInput.shrink(1);
					fluidStack.shrink(FluidType.BUCKET_VOLUME);
					changed = true;
				}
			} else if(fluidStack.isEmpty()) {
				IFluidHandlerItem c = resultInput.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).orElse(null);
				if(c != null) {
					if(resultOutput.isEmpty()) {
						blockEntity.items.set(MelterMenu.RESULT_OUTPUT_SLOT, new ItemStack(Items.BUCKET));
					} else if(resultOutput.is(Items.BUCKET) && resultOutput.getCount() < resultOutput.getMaxStackSize()) {
						resultOutput.grow(1);
					} else {
						return;
					}
					blockEntity.tank.setFluid(c.getFluidInTank(0));
					resultInput.shrink(1);
					changed = true;
				}
			}

			if (changed) {
				blockEntity.markDirty();
				setChanged(level, pos, blockState);
			}
		}
	}

	@Contract("null,_->false")
	private boolean canBurn(@Nullable MelterRecipe recipe, NonNullList<ItemStack> container) {
		if (recipe == null || container.get(0).isEmpty()) {
			return false;
		}
		FluidStack fluidStack = this.tank.getFluid();
		if (!recipe.resultFluid().isFluidEqual(fluidStack)) {
			return fluidStack.isEmpty();
		}
		return recipe.resultFluid().getAmount() + fluidStack.getAmount() <= MAX_FLUID_LEVEL;
	}

	@SuppressWarnings("UnusedReturnValue")
	@Contract("null,_->false")
	private boolean burn(@Nullable MelterRecipe recipe, NonNullList<ItemStack> container) {
		if (this.canBurn(recipe, container)) {
			ItemStack itemstack = container.get(0);
			this.tank.fill(recipe.resultFluid(), IFluidHandler.FluidAction.EXECUTE);

			itemstack.shrink(1);
			return true;
		}
		return false;
	}

	@Override
	public boolean stillValid(Player player) {
		return Container.stillValidBlockEntity(this, player);
	}

	@Override
	protected void loadAdditional(ValueInput nbt) {
		super.loadAdditional(nbt);
		this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
		ContainerHelper.loadAllItems(nbt, this.items);
		this.litTime = nbt.getIntOr("BurnTime", 0);
		// The level (and with it the fuel values) is not known yet when loading, so the total burn time is saved like vanilla furnaces do since 1.21.2.
		this.litDuration = nbt.getInt("BurnTimeTotal").orElseGet(() -> Math.max(this.litTime, this.getBurnDuration(this.items.get(1))));
		this.meltingProgress = nbt.getIntOr("MeltTime", 0);
		this.meltingTotalTime = nbt.getIntOr("MeltTimeTotal", 0);
		this.tank.readFrom(nbt);
		this.recipesUsed.clear();
		this.recipesUsed.putAll(nbt.read("RecipesUsed", RECIPES_USED_CODEC).orElse(java.util.Map.of()));
	}

	@Override
	protected void saveAdditional(ValueOutput nbt) {
		super.saveAdditional(nbt);
		nbt.putInt("BurnTime", this.litTime);
		nbt.putInt("BurnTimeTotal", this.litDuration);
		nbt.putInt("MeltTime", this.meltingProgress);
		nbt.putInt("MeltTimeTotal", this.meltingTotalTime);
		this.tank.writeTo(nbt);
		ContainerHelper.saveAllItems(nbt, this.items);
		nbt.store("RecipesUsed", RECIPES_USED_CODEC, new java.util.HashMap<>(this.recipesUsed));
	}

	@Override
	public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
		return this.saveWithoutMetadata(registries);
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public void setChanged() {
		super.setChanged();
		if (this.level != null) {
			this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
		}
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
		return Component.translatable("container.melter");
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
		ItemStack itemstack = this.items.get(index);
		boolean flag = !itemStack.isEmpty() && ItemStack.isSameItemSameComponents(itemStack, itemstack);
		this.items.set(index, itemStack);
		if (itemStack.getCount() > this.getMaxStackSize()) {
			itemStack.setCount(this.getMaxStackSize());
		}

		if (index == 0 && !flag) {
			this.meltingTotalTime = getTotalMeltTime(Objects.requireNonNull(this.level), this);
			this.meltingProgress = 0;
			this.setChanged();
		}
	}

	@Override
	public boolean canPlaceItem(int index, ItemStack itemStack) {
		if (index == MelterMenu.RESULT_INPUT_SLOT || index == MelterMenu.RESULT_OUTPUT_SLOT) {
			return itemStack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).isPresent();
		}
		if (index != MelterMenu.FUEL_SLOT) {
			return true;
		}
		ItemStack fuelItemStack = this.items.get(MelterMenu.FUEL_SLOT);
		return FuelHelper.isFuel(itemStack, null) || itemStack.is(Items.BUCKET) && !fuelItemStack.is(Items.BUCKET);
	}

	protected int getBurnDuration(ItemStack itemStack) {
		return FuelHelper.burnDuration(this.level, this, itemStack, null);
	}

	private static int getTotalMeltTime(Level level, MelterBlockEntity blockEntity) {
		if(!(level instanceof ServerLevel serverLevel)) {
			return MelterRecipe.MELTING_TIME;
		}
		return blockEntity.quickCheck.getRecipeFor(new ContainerRecipeInput(blockEntity), serverLevel).map(holder -> holder.value().meltingTime()).orElse(MelterRecipe.MELTING_TIME);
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
		List<RecipeHolder<?>> list = Lists.newArrayList();

		for(Reference2IntMap.Entry<ResourceKey<Recipe<?>>> entry : this.recipesUsed.reference2IntEntrySet()) {
			if(this.level instanceof ServerLevel serverLevel) {
				serverLevel.recipeAccess().byKey(entry.getKey()).ifPresent(list::add);
			}
		}
		player.awardRecipes(list);

		this.recipesUsed.clear();
	}

	@Override
	public void fillStackedContents(StackedItemContents contents) {
		for(ItemStack itemstack : this.items) {
			contents.accountStack(itemstack);
		}
	}

	@Override
	public int[] getSlotsForFace(Direction direction) {
		if (direction == Direction.DOWN) {
			return SLOTS_FOR_DOWN;
		}
		if (direction == Direction.UP) {
			return SLOTS_FOR_UP;
		}
		return SLOTS_FOR_SIDES;
	}

	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack itemStack, @Nullable Direction direction) {
		return this.canPlaceItem(index, itemStack);
	}

	@Override
	public boolean canTakeItemThroughFace(int index, ItemStack itemStack, Direction direction) {
		if (direction == Direction.DOWN && index == 1) {
			return itemStack.is(Items.WATER_BUCKET) || itemStack.is(Items.BUCKET);
		}
		return true;
	}

	@Override
	protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
		return new MelterMenu(id, inventory, this, this.dataAccess);
	}

	@Override
	public FluidStack getFluidStack(int tank) {
		if(tank >= COUNT_TANKS) {
			throw new IndexOutOfBoundsException(tank);
		}
		return this.tank.getFluid();
	}

	@Override
	public void setFluidStack(int tank, FluidStack fluidStack) {
		if(tank >= COUNT_TANKS) {
			throw new IndexOutOfBoundsException(tank);
		}
		this.tank.setFluid(fluidStack);
	}

	@Override
	public int getTankSize() {
		return COUNT_TANKS;
	}

	private boolean dirty = false;
	@Override
	public void markDirty() {
		this.dirty = true;
	}

	@Override
	public void clearDirty() {
		this.dirty = false;
	}

	@Override
	public boolean isDirty() {
		return this.dirty;
	}

	@Override
	public ClientboundFluidSyncPacket getSyncPacket() {
		return new ClientboundFluidSyncPacket(List.of(this.tank.getFluid()));
	}

	//Forge Compat
	LazyOptional<? extends IItemHandler>[] handlers =
			SidedInvWrapper.create(this, Direction.UP, Direction.DOWN, Direction.NORTH);
	private final LazyOptional<IFluidHandler> fluidHandlerWrapper = LazyOptional.of(() -> this.tank);

	@Override @NotNull
	public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction facing) {
		if (!this.remove) {
			if(facing != null && capability == ForgeCapabilities.ITEM_HANDLER) {
				if (facing == Direction.UP) {
					return handlers[0].cast();
				}
				if (facing == Direction.DOWN) {
					return handlers[1].cast();
				}
				return handlers[2].cast();
			}
			if (capability == ForgeCapabilities.FLUID_HANDLER) {
				return this.fluidHandlerWrapper.cast();
			}
		}
		return super.getCapability(capability, facing);
	}

	@Override
	public void invalidateCaps() {
		super.invalidateCaps();
		for (LazyOptional<? extends IItemHandler> handler : handlers) {
			handler.invalidate();
		}
		this.fluidHandlerWrapper.invalidate();
	}

	@Override
	public void reviveCaps() {
		super.reviveCaps();
		this.handlers = SidedInvWrapper.create(this, Direction.UP, Direction.DOWN, Direction.NORTH);
	}
}
