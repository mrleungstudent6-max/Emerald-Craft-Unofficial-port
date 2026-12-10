package com.hexagram2021.emeraldcraft.common.register;

import com.hexagram2021.emeraldcraft.common.fluids.ECFluid;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.capability.wrappers.FluidBucketWrapper;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.apache.commons.lang3.mutable.Mutable;
import org.apache.commons.lang3.mutable.MutableObject;

import java.util.function.Consumer;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

public final class ECFluids {
	public static final DeferredRegister<Fluid> REGISTER = DeferredRegister.create(ForgeRegistries.FLUIDS, MODID);
	public static final DeferredRegister<FluidType> TYPE_REGISTER = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, MODID);

	public static final FluidEntry<ECFluid> RESIN = FluidEntry.register(
			"resin",
			Identifier.fromNamespaceAndPath(MODID, "block/fluid/resin_still"), Identifier.fromNamespaceAndPath(MODID, "block/fluid/resin_flowing"),
			ECFluidTags.RESIN, ECFluid::new
	);
	public static final FluidEntry<ECFluid> MELTED_EMERALD = FluidEntry.register(
			"melted_emerald",
			Identifier.fromNamespaceAndPath(MODID, "block/fluid/melted_emerald_still"), Identifier.fromNamespaceAndPath(MODID, "block/fluid/melted_emerald_flowing"),
			ECFluidTags.MELTED_EMERALD, ECFluid::new
	);
	public static final FluidEntry<ECFluid> MELTED_IRON = FluidEntry.register(
			"melted_iron",
			Identifier.fromNamespaceAndPath(MODID, "block/fluid/melted_iron_still"), Identifier.fromNamespaceAndPath(MODID, "block/fluid/melted_iron_flowing"),
			ECFluidTags.MELTED_IRON, ECFluid::new
	);
	public static final FluidEntry<ECFluid> MELTED_GOLD = FluidEntry.register(
			"melted_gold",
			Identifier.fromNamespaceAndPath(MODID, "block/fluid/melted_gold_still"), Identifier.fromNamespaceAndPath(MODID, "block/fluid/melted_gold_flowing"),
			ECFluidTags.MELTED_GOLD, ECFluid::new
	);
	public static final FluidEntry<ECFluid> MELTED_COPPER = FluidEntry.register(
			"melted_copper",
			Identifier.fromNamespaceAndPath(MODID, "block/fluid/melted_copper_still"), Identifier.fromNamespaceAndPath(MODID, "block/fluid/melted_copper_flowing"),
			ECFluidTags.MELTED_COPPER, ECFluid::new
	);
	public static final FluidEntry<ECFluid> MELTED_ZINC = FluidEntry.register(
			"melted_zinc",
			Identifier.fromNamespaceAndPath(MODID, "block/fluid/melted_zinc_still"), Identifier.fromNamespaceAndPath(MODID, "block/fluid/melted_zinc_flowing"),
			ECFluidTags.MELTED_ZINC, ECFluid::new
	);
	public static final FluidEntry<ECFluid> MELTED_ALUMINUM = FluidEntry.register(
			"melted_aluminum",
			Identifier.fromNamespaceAndPath(MODID, "block/fluid/melted_aluminum_still"), Identifier.fromNamespaceAndPath(MODID, "block/fluid/melted_aluminum_flowing"),
			ECFluidTags.MELTED_ALUMINUM, ECFluid::new
	);
	public static final FluidEntry<ECFluid> MELTED_LEAD = FluidEntry.register(
			"melted_lead",
			Identifier.fromNamespaceAndPath(MODID, "block/fluid/melted_lead_still"), Identifier.fromNamespaceAndPath(MODID, "block/fluid/melted_lead_flowing"),
			ECFluidTags.MELTED_LEAD, ECFluid::new
	);
	public static final FluidEntry<ECFluid> MELTED_SILVER = FluidEntry.register(
			"melted_silver",
			Identifier.fromNamespaceAndPath(MODID, "block/fluid/melted_silver_still"), Identifier.fromNamespaceAndPath(MODID, "block/fluid/melted_silver_flowing"),
			ECFluidTags.MELTED_SILVER, ECFluid::new
	);
	public static final FluidEntry<ECFluid> MELTED_NICKEL = FluidEntry.register(
			"melted_nickel",
			Identifier.fromNamespaceAndPath(MODID, "block/fluid/melted_nickel_still"), Identifier.fromNamespaceAndPath(MODID, "block/fluid/melted_nickel_flowing"),
			ECFluidTags.MELTED_NICKEL, ECFluid::new
	);
	public static final FluidEntry<ECFluid> MELTED_URANIUM = FluidEntry.register(
			"melted_uranium",
			Identifier.fromNamespaceAndPath(MODID, "block/fluid/melted_uranium_still"), Identifier.fromNamespaceAndPath(MODID, "block/fluid/melted_uranium_flowing"),
			ECFluidTags.MELTED_URANIUM, ECFluid::new
	);

	/**
	 * Since 26.4 there is only one fluid per entry (source and flowing states belong to the same fluid). The former
	 * {@code flowing_*} fluids are no longer registered.
	 */
	public record FluidEntry<T extends Fluid>(RegistryObject<T> still, ECItems.ItemEntry<BucketItem> bucket,
											  RegistryObject<FluidType> type) {
		public T getStill() {
			return this.still.get();
		}

		public BucketItem getBucket() {
			return this.bucket.get();
		}

		public static <T extends Fluid> FluidEntry<T> register(String name, Identifier stillTex, Identifier flowingTex,
															   TagKey<Fluid> fluidTag, FluidMaker<T> maker) {
			FluidType.Properties builder = FluidType.Properties.create()
					.descriptionId("fluid.%s.%s".formatted(MODID, name))
					.fallDistanceModifier(0F)
					.canPushEntity(false).canSwim(false).canDrown(false)
					.canExtinguish(true).canConvertToSource(true).supportsBoating(true).canHydrate(true)
					.sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
					.sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
					.sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH);
			RegistryObject<FluidType> type = TYPE_REGISTER.register(name, () -> buildFluidTypeWithTextures(builder, stillTex, flowingTex));
			Mutable<FluidEntry<T>> thisMutable = new MutableObject<>();
			ResourceKey<Item> bucketKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, name + "_bucket"));
			RegistryObject<T> still = REGISTER.register(name, () -> maker.make(
					Fluid.Properties.of().bucketItem(bucketKey).soundEvent(SoundEvents.BUCKET_FILL).explosionResistance(100.0F),
					thisMutable.getValue(), fluidTag
			));
			ECItems.ItemEntry<BucketItem> bucket = ECItems.ItemEntry.register(name+"_bucket", () -> makeBucket(name, still), ECItems.ItemEntry.ItemGroupType.FUNCTIONAL_BLOCKS_AND_MATERIALS);
			FluidEntry<T> entry = new FluidEntry<>(still, bucket, type);
			thisMutable.setValue(entry);
			return entry;
		}

		private static FluidType buildFluidTypeWithTextures(FluidType.Properties builder, Identifier stillTex, Identifier flowingTex) {
			return new FluidType(builder) {
				@Override
				public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
					consumer.accept(new IClientFluidTypeExtensions() {
						@Override
						public Identifier getStillTexture() {
							return stillTex;
						}
						@Override
						public Identifier getFlowingTexture() {
							return flowingTex;
						}
					});
				}
			};
		}

		@FunctionalInterface
		public interface FluidMaker<T extends Fluid> {
			T make(Fluid.Properties properties, FluidEntry<T> entry, TagKey<Fluid> fluidTag);
		}

		private static <T extends Fluid> BucketItem makeBucket(String name, RegistryObject<T> still) {
			return new BucketItem(still.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, name + "_bucket"))).stacksTo(16).craftRemainder(Items.BUCKET)) {
				@Override
				public ICapabilityProvider getCapabilityProvider(ItemStack stack) {
					return new FluidBucketWrapper(stack);
				}
			};
		}
	}

	public static void init(BusGroup bus) {
		REGISTER.register(bus);
		TYPE_REGISTER.register(bus);
	}
}
