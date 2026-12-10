package com.hexagram2021.emeraldcraft.common.world.structures.camp;

import com.hexagram2021.emeraldcraft.api.camp.CampType;
import com.hexagram2021.emeraldcraft.api.camp.CampTypes;
import com.hexagram2021.emeraldcraft.common.register.ECStructurePieceTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

public class CampPieces {
	private static final Identifier BADLANDS_CAMP = Identifier.fromNamespaceAndPath(MODID, "camp/badlands_camp");
	private static final Identifier BIRCH_CAMP = Identifier.fromNamespaceAndPath(MODID, "camp/birch_camp");
	private static final Identifier DESERT_CAMP = Identifier.fromNamespaceAndPath(MODID, "camp/desert_camp");
	private static final Identifier JUNGLE_CAMP = Identifier.fromNamespaceAndPath(MODID, "camp/jungle_camp");
	private static final Identifier PLAINS_CAMP = Identifier.fromNamespaceAndPath(MODID, "camp/plains_camp");
	private static final Identifier SAVANNA_CAMP = Identifier.fromNamespaceAndPath(MODID, "camp/savanna_camp");
	private static final Identifier SNOW_CAMP = Identifier.fromNamespaceAndPath(MODID, "camp/snow_camp");
	private static final Identifier STONY_CAMP = Identifier.fromNamespaceAndPath(MODID, "camp/stony_camp");
	private static final Identifier SWAMP_CAMP = Identifier.fromNamespaceAndPath(MODID, "camp/swamp_camp");
	private static final Identifier TAIGA_CAMP = Identifier.fromNamespaceAndPath(MODID, "camp/taiga_camp");

	public static void addPieces(StructureTemplateManager structureManager, BlockPos pos, Rotation rotation, StructurePiecesBuilder pieces, CampType type) {
		if (CampTypes.BADLANDS.equals(type)) {
			pieces.addPiece(new CampPiece(structureManager, BADLANDS_CAMP, pos, rotation));
		} else if (CampTypes.BIRCH.equals(type)) {
			pieces.addPiece(new CampPiece(structureManager, BIRCH_CAMP, pos, rotation));
		} else if (CampTypes.DESERT.equals(type)) {
			pieces.addPiece(new CampPiece(structureManager, DESERT_CAMP, pos, rotation));
		} else if (CampTypes.JUNGLE.equals(type)) {
			pieces.addPiece(new CampPiece(structureManager, JUNGLE_CAMP, pos, rotation));
		} else if (CampTypes.PLAINS.equals(type)) {
			pieces.addPiece(new CampPiece(structureManager, PLAINS_CAMP, pos, rotation));
		} else if (CampTypes.SAVANNA.equals(type)) {
			pieces.addPiece(new CampPiece(structureManager, SAVANNA_CAMP, pos, rotation));
		} else if (CampTypes.SNOW.equals(type)) {
			pieces.addPiece(new CampPiece(structureManager, SNOW_CAMP, pos, rotation));
		} else if (CampTypes.STONY.equals(type)) {
			pieces.addPiece(new CampPiece(structureManager, STONY_CAMP, pos, rotation));
		} else if (CampTypes.SWAMP.equals(type)) {
			pieces.addPiece(new CampPiece(structureManager, SWAMP_CAMP, pos, rotation));
		} else if (CampTypes.TAIGA.equals(type)) {
			pieces.addPiece(new CampPiece(structureManager, TAIGA_CAMP, pos, rotation));
		} else {
			Identifier camp = CampTypes.getCampWithType(type);
			if (camp == null) {
				throw new IllegalArgumentException("Unknown camp type: " + type);
			}
			pieces.addPiece(new CampPiece(structureManager, camp, pos, rotation));
		}
	}

	public static class CampPiece extends TemplateStructurePiece {
		public CampPiece(StructureTemplateManager structureManager, Identifier location, BlockPos pos, Rotation rotation) {
			super(ECStructurePieceTypes.CAMP_TYPE, 0, structureManager, location, location.toString(), makeSettings(rotation), pos.offset(-3, 0, -3));
		}

		public CampPiece(StructurePieceSerializationContext context, CompoundTag tag) {
			super(ECStructurePieceTypes.CAMP_TYPE, tag, context.structureTemplateManager(), (location) -> makeSettings(Rotation.valueOf(tag.getStringOr("Rot", "NONE"))));
		}

		private static StructurePlaceSettings makeSettings(Rotation rotation) {
			return (new StructurePlaceSettings())
					.setRotation(rotation)
					.setMirror(Mirror.LEFT_RIGHT)
					.setRotationPivot(new BlockPos(5, 1, 5))
					.addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
		}


		@Override
		protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
			super.addAdditionalSaveData(context, tag);
			tag.putString("Rot", this.placeSettings.getRotation().name());
		}

		@Override
		protected void handleDataMarker(String function, BlockPos pos, ServerLevelAccessor level, RandomSource random, BoundingBox sbb) { }
	}
}
