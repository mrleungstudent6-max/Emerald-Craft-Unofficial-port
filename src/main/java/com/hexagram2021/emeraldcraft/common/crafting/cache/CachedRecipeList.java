package com.hexagram2021.emeraldcraft.common.crafting.cache;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.lang.ref.WeakReference;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

/**
 * A cached view of all recipes of one type.
 * <p>
 * Since 1.21.2 recipes only exist on the logical server: for a client level every method returns nothing.
 * See {@link SyncedRecipeData} for what clients are told about recipes.
 */
@Mod.EventBusSubscriber(modid = MODID)
@SuppressWarnings("unused")
public class CachedRecipeList<R extends Recipe<?>> {
	public static final int INVALID_RELOAD_COUNT = -1;
	private static int reloadCount = 0;

	private final Supplier<RecipeType<R>> type;
	private final Class<R> recipeClass;
	private Map<ResourceLocation, RecipeHolder<R>> recipes = Map.of();
	private WeakReference<RecipeManager> cachedFrom = new WeakReference<>(null);
	private int cachedAtReloadCount = INVALID_RELOAD_COUNT;

	public CachedRecipeList(Supplier<RecipeType<R>> type, Class<R> recipeClass) {
		this.type = type;
		this.recipeClass = recipeClass;
	}

	@SubscribeEvent
	public static void onTagsUpdated(TagsUpdatedEvent event) {
		++reloadCount;
	}

	public static int getReloadCount() {
		return reloadCount;
	}

	public Collection<R> getRecipes(Level level) {
		return this.getCache(level).values().stream().map(RecipeHolder::value).toList();
	}

	public Collection<RecipeHolder<R>> getRecipeHolders(Level level) {
		return this.getCache(level).values();
	}

	public Collection<ResourceLocation> getRecipeNames(Level level) {
		return this.getCache(level).keySet();
	}

	@Nullable
	public R getById(Level level, ResourceLocation name) {
		RecipeHolder<R> holder = this.getHolderById(level, name);
		return holder == null ? null : holder.value();
	}

	@Nullable
	public RecipeHolder<R> getHolderById(Level level, ResourceLocation name) {
		return this.getCache(level).get(name);
	}

	private synchronized Map<ResourceLocation, RecipeHolder<R>> getCache(Level level) {
		if(!(level instanceof ServerLevel serverLevel)) {
			return Map.of();
		}
		RecipeManager manager = serverLevel.recipeAccess();
		if(this.cachedAtReloadCount == reloadCount && this.cachedFrom.get() == manager) {
			return this.recipes;
		}
		Map<ResourceLocation, RecipeHolder<R>> recipes = new LinkedHashMap<>();
		for(RecipeHolder<?> holder: manager.getRecipes()) {
			if(holder.value().getType() != this.type.get()) {
				continue;
			}
			List<? extends RecipeHolder<?>> subRecipes = holder.value() instanceof IListRecipe listRecipe ? listRecipe.getSubRecipes() : List.of(holder);
			for(RecipeHolder<?> subRecipe: subRecipes) {
				ResourceKey<Recipe<?>> id = subRecipe.id();
				recipes.put(id.location(), new RecipeHolder<>(id, this.recipeClass.cast(subRecipe.value())));
			}
		}
		this.recipes = Objects.requireNonNull(recipes);
		this.cachedFrom = new WeakReference<>(manager);
		this.cachedAtReloadCount = reloadCount;
		return this.recipes;
	}
}
