package com.hexagram2021.emeraldcraft.mixin.vanilla.entity;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.UUIDUtil;

import net.minecraft.world.entity.ConversionParams;
import com.hexagram2021.emeraldcraft.common.entities.mobs.MantaEntity;
import com.hexagram2021.emeraldcraft.common.register.ECEntities;
import com.hexagram2021.emeraldcraft.common.entities.mobs.Convertible;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.ForgeEventFactory;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(Phantom.class)
public class PhantomEntityMixin implements Convertible {
	@Unique
	private int emeraldcraft$phantomConversionTime;
	@Unique
	@Nullable
	private UUID emeraldcraft$conversionStarter;

	@Inject(method = "defineSynchedData", at = @At(value = "TAIL"))
	public void emeraldcraft$definePhantomCureData(SynchedEntityData.Builder builder, CallbackInfo ci) {
		builder.define(Convertible.Ids.DATA_PHANTOM_CONVERTING_ID, false);
	}

	@Override
	public int emeraldcraft$getConversionProgress() {
		Phantom current = (Phantom)(Object)this;
		int ret = 1;
		if (current.getRandom().nextFloat() < 0.01F) {
			int cnt = 0;
			BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
			int x = (int)current.getX();
			int y = (int)current.getY();
			int z = (int)current.getZ();

			for(int dx = x - 4; dx < x + 4 && cnt < 15; ++dx) {
				for(int dy = y - 4; dy < y + 4 && cnt < 15; ++dy) {
					for(int dz = z - 4; dz < z + 4 && cnt < 15; ++dz) {
						BlockState blockstate = current.level().getBlockState(mutable.set(dx, dy, dz));
						if (blockstate.getLightEmission(current.level(), mutable) > 8) {
							if (current.getRandom().nextBoolean()) {
								++ret;
							}

							++cnt;
						}
					}
				}
			}
		}

		return ret;
	}

	@Override
	public int emeraldcraft$getConversionRemainTime() {
		return this.emeraldcraft$phantomConversionTime;
	}

	@Override
	public void emeraldcraft$setConversionRemainTime(int time) {
		this.emeraldcraft$phantomConversionTime = time;
	}

	@Override
	public void emeraldcraft$decreaseConversionRemainTime(int dec) {
		this.emeraldcraft$phantomConversionTime -= dec;
	}

	@Override
	public void emeraldcraft$startConverting(@Nullable UUID player, int time) {
		this.emeraldcraft$conversionStarter = player;
		this.emeraldcraft$phantomConversionTime = time;

		Phantom current = (Phantom)(Object)this;
		current.getEntityData().set(Ids.DATA_PHANTOM_CONVERTING_ID, true);
		current.removeEffect(MobEffects.GLOWING);
		current.addEffect(new MobEffectInstance(MobEffects.STRENGTH, time, Math.min(current.level().getDifficulty().getId() - 1, 0)));
		current.playSound(SoundEvents.ZOMBIE_VILLAGER_CURE);
	}

	@Override
	public void emeraldcraft$finishConversion(ServerLevel level) {
		Phantom current = (Phantom)(Object)this;
		MantaEntity manta = current.convertTo(ECEntities.MANTA, ConversionParams.single(current, true, true), converted -> { });
		if(manta == null) {
			return;
		}

		if (this.emeraldcraft$conversionStarter != null) {
			Player player = level.getPlayerByUUID(this.emeraldcraft$conversionStarter);
			if(player != null) {
				manta.cureFrom(current, player);
			}
		}

		manta.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 200, 0));
		manta.playSound(SoundEvents.ZOMBIE_VILLAGER_CONVERTED);
		ForgeEventFactory.onLivingConvert(current, manta);
	}

	@Override
	public boolean emeraldcraft$isConverting() {
		return ((Phantom)(Object)this).getEntityData().get(Ids.DATA_PHANTOM_CONVERTING_ID);
	}

	@Inject(method = "tick", at = @At(value = "HEAD"))
	public void emeraldcraft$tickConverting(CallbackInfo ci) {
		Phantom current = (Phantom)(Object)this;
		if (!current.level().isClientSide() && current.isAlive() && this.emeraldcraft$isConverting()) {
			int i = this.emeraldcraft$getConversionProgress();
			this.emeraldcraft$decreaseConversionRemainTime(i);
			if (this.emeraldcraft$getConversionRemainTime() <= 0 &&
					ForgeEventFactory.canLivingConvert(current, ECEntities.MANTA, this::emeraldcraft$setConversionRemainTime)) {
				this.emeraldcraft$finishConversion((ServerLevel) current.level());
			}
		}
	}

	@Inject(method = "addAdditionalSaveData", at = @At(value = "TAIL"))
	public void emeraldcraft$addConversionData(ValueOutput nbt, CallbackInfo ci) {
		nbt.putInt("ConversionTime", this.emeraldcraft$isConverting() ? this.emeraldcraft$phantomConversionTime : -1);
		if (this.emeraldcraft$conversionStarter != null) {
			nbt.store("ConversionPlayer", UUIDUtil.CODEC, this.emeraldcraft$conversionStarter);
		}
	}

	@Inject(method = "readAdditionalSaveData", at = @At(value = "TAIL"))
	public void emeraldcraft$readConversionData(ValueInput nbt, CallbackInfo ci) {
		int conversionTime = nbt.getIntOr("ConversionTime", -1);
		if (conversionTime > -1) {
			this.emeraldcraft$startConverting(nbt.read("ConversionPlayer", UUIDUtil.CODEC).orElse(null), conversionTime);
		}
	}

	@Inject(method = "<clinit>", at = @At(value = "TAIL"))
	private static void emeraldcraft$initializeId(CallbackInfo ci) {
		Ids.DATA_PHANTOM_CONVERTING_ID = SynchedEntityData.defineId(Phantom.class, EntityDataSerializers.BOOLEAN);
	}
}
