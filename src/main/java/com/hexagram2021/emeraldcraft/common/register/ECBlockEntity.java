package com.hexagram2021.emeraldcraft.common.register;

import java.util.Set;
import com.hexagram2021.emeraldcraft.common.blocks.entity.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

@SuppressWarnings("DataFlowIssue")
public final class ECBlockEntity {
	public static final DeferredRegister<BlockEntityType<?>> REGISTER = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MODID);

	public static final RegistryObject<BlockEntityType<GlassKilnBlockEntity>> GLASS_KILN = REGISTER.register(
			"glass_kiln", () -> new BlockEntityType<>(
					GlassKilnBlockEntity::new, Set.of(ECBlocks.WorkStation.GLASS_KILN.get())
			)
	);
	public static final RegistryObject<BlockEntityType<MineralTableBlockEntity>> MINERAL_TABLE = REGISTER.register(
			"mineral_table", () -> new BlockEntityType<>(
					MineralTableBlockEntity::new, Set.of(ECBlocks.WorkStation.MINERAL_TABLE.get())
			)
	);
	public static final RegistryObject<BlockEntityType<ContinuousMinerBlockEntity>> CONTINUOUS_MINER = REGISTER.register(
			"continuous_miner", () -> new BlockEntityType<>(
					ContinuousMinerBlockEntity::new, Set.of(ECBlocks.WorkStation.CONTINUOUS_MINER.get())
			)
	);
	public static final RegistryObject<BlockEntityType<IceMakerBlockEntity>> ICE_MAKER = REGISTER.register(
			"ice_maker", () -> new BlockEntityType<>(
					IceMakerBlockEntity::new, Set.of(ECBlocks.WorkStation.ICE_MAKER.get())
			)
	);
	public static final RegistryObject<BlockEntityType<MelterBlockEntity>> MELTER = REGISTER.register(
			"melter", () -> new BlockEntityType<>(
					MelterBlockEntity::new, Set.of(ECBlocks.WorkStation.MELTER.get())
			)
	);
	public static final RegistryObject<BlockEntityType<RabbleFurnaceBlockEntity>> RABBLE_FURNACE = REGISTER.register(
			"rabble_furnace", () -> new BlockEntityType<>(
					RabbleFurnaceBlockEntity::new, Set.of(ECBlocks.WorkStation.RABBLE_FURNACE.get())
			)
	);
	public static final RegistryObject<BlockEntityType<MeatGrinderBlockEntity>> MEAT_GRINDER = REGISTER.register(
			"meat_grinder", () -> new BlockEntityType<>(
					MeatGrinderBlockEntity::new, Set.of(ECBlocks.WorkStation.MEAT_GRINDER.get())
			)
	);
	public static final RegistryObject<BlockEntityType<CookstoveBlockEntity>> COOKSTOVE = REGISTER.register(
			"cookstove", () -> new BlockEntityType<>(
					CookstoveBlockEntity::new, Set.of(ECBlocks.WorkStation.COOKSTOVE.get())
			)
	);

	public static void init(BusGroup bus) {
		REGISTER.register(bus);
	}
}