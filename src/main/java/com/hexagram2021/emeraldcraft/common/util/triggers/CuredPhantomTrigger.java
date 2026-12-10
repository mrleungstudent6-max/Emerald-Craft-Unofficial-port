package com.hexagram2021.emeraldcraft.common.util.triggers;

import com.hexagram2021.emeraldcraft.common.entities.mobs.MantaEntity;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.CriterionValidator;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.level.storage.loot.LootContext;

import java.util.Optional;

public class CuredPhantomTrigger extends SimpleCriterionTrigger<CuredPhantomTrigger.TriggerInstance> {
	@Override
	public Codec<CuredPhantomTrigger.TriggerInstance> codec() {
		return CuredPhantomTrigger.TriggerInstance.CODEC;
	}

	public void trigger(ServerPlayer player, Phantom phantom, MantaEntity manta) {
		LootContext phantomContext = EntityPredicate.createContext(player, phantom);
		LootContext mantaContext = EntityPredicate.createContext(player, manta);
		this.trigger(player, instance -> instance.matches(phantomContext, mantaContext));
	}

	@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
	public record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<ContextAwarePredicate> phantom, Optional<ContextAwarePredicate> manta)
			implements SimpleCriterionTrigger.SimpleInstance {
		public static final Codec<CuredPhantomTrigger.TriggerInstance> CODEC = RecordCodecBuilder.create(
				instance -> instance.group(
						EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(CuredPhantomTrigger.TriggerInstance::player),
						EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("phantom").forGetter(CuredPhantomTrigger.TriggerInstance::phantom),
						EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("manta").forGetter(CuredPhantomTrigger.TriggerInstance::manta)
				).apply(instance, CuredPhantomTrigger.TriggerInstance::new)
		);

		public boolean matches(LootContext phantomContext, LootContext mantaContext) {
			if(this.phantom.isPresent() && !this.phantom.get().matches(phantomContext)) {
				return false;
			}
			return this.manta.isEmpty() || this.manta.get().matches(mantaContext);
		}

		@Override
		public void validate(CriterionValidator validator) {
			SimpleCriterionTrigger.SimpleInstance.super.validate(validator);
			validator.validateEntity(this.phantom, ".phantom");
			validator.validateEntity(this.manta, ".manta");
		}
	}
}
