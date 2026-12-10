package com.hexagram2021.emeraldcraft.common.crafting.cache;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.event.RecipesUpdatedEvent;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

@Mod.EventBusSubscriber(modid = MODID)
@SuppressWarnings("unused")
public class CachedRecipeList<R extends Recipe<?>> {
	public static final int INVALID_RELOAD_COUNT = -1;
	private static int reloadCount = 0;

	private final Supplier<RecipeType<R>> type;
	private final Class<R> recipeClass;
	@Nullable
	private Map<ResourceLocation, RecipeHolder<R>> recipes;
	private boolean cachedDataIsClient;
	private int cachedAtReloadCount = INVALID_RELOAD_COUNT;

	public CachedRecipeList(Supplier<RecipeType<R>> type, Class<R> recipeClass) {
		this.type = type;
		this.recipeClass = recipeClass;
	}

	@SubscribeEvent
	public static void onTagsUpdated(TagsUpdatedEvent event) {
		++reloadCount;
	}

	@SubscribeEvent
	public static void onRecipeUpdatedClient(RecipesUpdatedEvent event) {
		++reloadCount;
	}

	public static int getReloadCount() {
		return reloadCount;
	}

	public Collection<R> getRecipes(Level level) {
		updateCache(level.getRecipeManager(), level.isClientSide());
		return Objects.requireNonNull(this.recipes).values().stream().map(RecipeHolder::value).toList();
	}

	public Collection<RecipeHolder<R>> getRecipeHolders(Level level) {
		updateCache(level.getRecipeManager(), level.isClientSide());
		return Objects.requireNonNull(this.recipes).values();
	}

	public Collection<ResourceLocation> getRecipeNames(Level level) {
		updateCache(level.getRecipeManager(), level.isClientSide());
		return Objects.requireNonNull(this.recipes).keySet();
	}

	@Nullable
	public R getById(Level level, ResourceLocation name) {
		RecipeHolder<R> holder = this.getHolderById(level, name);
		return holder == null ? null : holder.value();
	}

	@Nullable
	public RecipeHolder<R> getHolderById(Level level, ResourceLocation name) {
		updateCache(level.getRecipeManager(), level.isClientSide());
		return Objects.requireNonNull(this.recipes).get(name);
	}

	private void updateCache(RecipeManager manager, boolean isClient) {
		if(this.recipes != null && this.cachedAtReloadCount == reloadCount && (!this.cachedDataIsClient || isClient)) {
			return;
		}
		this.recipes = manager.getRecipes().stream()
				.filter(holder -> holder.value().getType() == this.type.get())
				.flatMap(holder -> {
					if(holder.value() instanceof IListRecipe listRecipe) {
						return listRecipe.getSubRecipes().stream();
					}
					return Stream.of(holder);
				})
				.map(holder -> new RecipeHolder<>(holder.id(), this.recipeClass.cast(holder.value())))
				.collect(Collectors.toMap(RecipeHolder::id, Function.identity()));
		this.cachedDataIsClient = isClient;
		this.cachedAtReloadCount = reloadCount;
	}
}
