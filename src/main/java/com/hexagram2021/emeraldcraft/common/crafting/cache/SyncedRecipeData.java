package com.hexagram2021.emeraldcraft.common.crafting.cache;

import com.hexagram2021.emeraldcraft.common.crafting.CarpentryTableRecipe;
import com.hexagram2021.emeraldcraft.common.crafting.GlassKilnRecipe;
import com.hexagram2021.emeraldcraft.common.crafting.MeatGrinderRecipe;
import com.hexagram2021.emeraldcraft.common.crafting.MelterRecipe;
import com.hexagram2021.emeraldcraft.common.crafting.MineralTableRecipe;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SelectableRecipe;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * Since 1.21.2 recipes are not sent to clients any more. Vanilla instead synchronizes the few things a client needs
 * to know about recipes for its menus: sets of items that some slots accept ({@code RecipePropertySet}) and the
 * selectable stonecutter recipes. Neither is extensible, so this is Emerald Craft's own equivalent: the server
 * builds it from its recipes and sends it with {@code ClientboundRecipeSyncPacket} when a player joins and when
 * datapacks are reloaded.
 *
 * @param inputs			Items accepted as input by the recipes of some workstations.
 * @param carpentryRecipes	The carpentry table recipes. Like the vanilla stonecutter ones, they do not contain the
 *                          recipe itself on clients, only what the screen shows.
 */
public record SyncedRecipeData(Map<InputSet, Set<Holder<Item>>> inputs, SelectableRecipe.SingleInputSet<CarpentryTableRecipe> carpentryRecipes) {
	public static final SyncedRecipeData EMPTY = new SyncedRecipeData(Map.of(), SelectableRecipe.SingleInputSet.empty());

	private static final StreamCodec<RegistryFriendlyByteBuf, Set<Holder<Item>>> ITEM_SET_STREAM_CODEC = ByteBufCodecs.holderRegistry(Registries.ITEM)
			.apply(ByteBufCodecs.list())
			.map(Set::copyOf, List::copyOf);

	public static final StreamCodec<RegistryFriendlyByteBuf, SyncedRecipeData> STREAM_CODEC = StreamCodec.of(
			(buf, data) -> {
				for (InputSet inputSet : InputSet.values()) {
					ITEM_SET_STREAM_CODEC.encode(buf, data.inputs.getOrDefault(inputSet, Set.of()));
				}
				SelectableRecipe.SingleInputSet.<CarpentryTableRecipe>noRecipeCodec().encode(buf, flattenTags(data.carpentryRecipes));
			},
			buf -> {
				Map<InputSet, Set<Holder<Item>>> inputs = new EnumMap<>(InputSet.class);
				for (InputSet inputSet : InputSet.values()) {
					inputs.put(inputSet, ITEM_SET_STREAM_CODEC.decode(buf));
				}
				return new SyncedRecipeData(inputs, SelectableRecipe.SingleInputSet.<CarpentryTableRecipe>noRecipeCodec().decode(buf));
			}
	);

	/**
	 * What the connected server sent us. Only used by logical clients.
	 */
	private static SyncedRecipeData clientData = EMPTY;

	@Nullable
	private static SyncedRecipeData serverData = null;
	private static WeakReference<RecipeManager> serverDataSource = new WeakReference<>(null);

	/**
	 * @return	The data for the logical side of {@code level}.
	 */
	public static SyncedRecipeData get(Level level) {
		if (level instanceof ServerLevel serverLevel) {
			return getServerData(serverLevel.recipeAccess(), serverLevel.enabledFeatures());
		}
		return clientData;
	}

	/**
	 * The recipe manager is replaced when datapacks are reloaded, so the data is rebuilt whenever it changes.
	 */
	public static synchronized SyncedRecipeData getServerData(RecipeManager recipeManager, FeatureFlagSet enabledFeatures) {
		if (serverData == null || serverDataSource.get() != recipeManager) {
			serverData = build(recipeManager, enabledFeatures);
			serverDataSource = new WeakReference<>(recipeManager);
		}
		return serverData;
	}

	public static void setClientData(SyncedRecipeData data) {
		clientData = data;
	}

	public boolean acceptsInput(InputSet inputSet, ItemStack itemStack) {
		return this.inputs.getOrDefault(inputSet, Set.of()).contains(itemStack.getItemHolder());
	}

	@SuppressWarnings("unchecked")
	private static SyncedRecipeData build(RecipeManager recipeManager, FeatureFlagSet enabledFeatures) {
		Map<InputSet, Set<Holder<Item>>> inputs = new EnumMap<>(InputSet.class);
		for (InputSet inputSet : InputSet.values()) {
			inputs.put(inputSet, new HashSet<>());
		}
		List<SelectableRecipe.SingleInputEntry<CarpentryTableRecipe>> carpentryRecipes = new ArrayList<>();
		for (RecipeHolder<?> holder : recipeManager.getRecipes()) {
			Recipe<?> recipe = holder.value();
			for (InputSet inputSet : InputSet.values()) {
				inputSet.extractor.apply(recipe).filter(ingredient -> isIngredientEnabled(enabledFeatures, ingredient))
						.ifPresent(ingredient -> ingredient.items().forEach(inputs.get(inputSet)::add));
			}
			if (recipe instanceof CarpentryTableRecipe carpentryTableRecipe &&
					isIngredientEnabled(enabledFeatures, carpentryTableRecipe.input()) &&
					carpentryTableRecipe.resultDisplay().isEnabled(enabledFeatures)) {
				carpentryRecipes.add(new SelectableRecipe.SingleInputEntry<>(
						carpentryTableRecipe.input(),
						new SelectableRecipe<>(carpentryTableRecipe.resultDisplay(), Optional.of((RecipeHolder<CarpentryTableRecipe>)holder))
				));
			}
		}
		// Before 1.21.2 the recipes shown by the carpentry table were sorted by the translation key of their result.
		carpentryRecipes.sort(Comparator.comparing(entry -> entry.recipe().recipe().map(holder -> holder.value().getResult().getItem().getDescriptionId()).orElse("")));
		inputs.replaceAll((inputSet, items) -> Set.copyOf(items));
		return new SyncedRecipeData(inputs, new SelectableRecipe.SingleInputSet<>(List.copyOf(carpentryRecipes)));
	}

	/**
	 * When datapacks are reloaded, this data is sent before the new tags are. An ingredient that names a tag the client
	 * does not know yet could not be decoded, so tags are sent as the items they contain.
	 */
	private static SelectableRecipe.SingleInputSet<CarpentryTableRecipe> flattenTags(SelectableRecipe.SingleInputSet<CarpentryTableRecipe> recipes) {
		List<SelectableRecipe.SingleInputEntry<CarpentryTableRecipe>> entries = new ArrayList<>(recipes.size());
		for (SelectableRecipe.SingleInputEntry<CarpentryTableRecipe> entry : recipes.entries()) {
			Ingredient input = entry.input();
			if (input.isVanilla()) {
				List<Holder<Item>> items = input.items().toList();
				if (items.isEmpty()) {
					// An empty tag: no item can select this recipe on either side.
					continue;
				}
				input = Ingredient.of(HolderSet.direct(items));
			}
			entries.add(new SelectableRecipe.SingleInputEntry<>(input, entry.recipe()));
		}
		return new SelectableRecipe.SingleInputSet<>(entries);
	}

	private static boolean isIngredientEnabled(FeatureFlagSet enabledFeatures, Ingredient ingredient) {
		return ingredient.items().allMatch(item -> item.value().isEnabled(enabledFeatures));
	}

	public enum InputSet {
		GLASS_KILN(recipe -> recipe instanceof GlassKilnRecipe glassKilnRecipe ? Optional.of(glassKilnRecipe.input()) : Optional.empty()),
		MINERAL_TABLE(recipe -> recipe instanceof MineralTableRecipe mineralTableRecipe ? Optional.of(mineralTableRecipe.input()) : Optional.empty()),
		MELTER(recipe -> recipe instanceof MelterRecipe melterRecipe ? Optional.of(melterRecipe.ingredient()) : Optional.empty()),
		MEAT_GRINDER(recipe -> recipe instanceof MeatGrinderRecipe meatGrinderRecipe ? Optional.of(meatGrinderRecipe.input()) : Optional.empty());

		private final Function<Recipe<?>, Optional<Ingredient>> extractor;

		InputSet(Function<Recipe<?>, Optional<Ingredient>> extractor) {
			this.extractor = extractor;
		}

		public boolean test(Level level, ItemStack itemStack) {
			return SyncedRecipeData.get(level).acceptsInput(this, itemStack);
		}
	}
}
