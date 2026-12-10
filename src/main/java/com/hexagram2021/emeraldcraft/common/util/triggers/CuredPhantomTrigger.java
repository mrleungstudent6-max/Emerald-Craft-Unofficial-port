package com.hexagram2021.emeraldcraft.common.util.triggers;

import com.hexagram2021.emeraldcraft.common.entities.mobs.MantaEntity;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContextSource;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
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
	public record TriggerInstance(Optional<Holder<LootItemCondition>> player, Optional<Holder<LootItemCondition>> phantom, Optional<Holder<LootItemCondition>> manta)
			implements SimpleCriterionTrigger.SimpleInstance {
		public static final Codec<CuredPhantomTrigger.TriggerInstance> CODEC = RecordCodecBuilder.create(
				instance -> instance.group(
						LootItemCondition.CODEC.optionalFieldOf("player").forGetter(CuredPhantomTrigger.TriggerInstance::player),
						LootItemCondition.CODEC.optionalFieldOf("phantom").forGetter(CuredPhantomTrigger.TriggerInstance::phantom),
						LootItemCondition.CODEC.optionalFieldOf("manta").forGetter(CuredPhantomTrigger.TriggerInstance::manta)
				).apply(instance, CuredPhantomTrigger.TriggerInstance::new)
		);

		public boolean matches(LootContext phantomContext, LootContext mantaContext) {
			if(this.phantom.isPresent() && !this.phantom.get().value().test(phantomContext)) {
				return false;
			}
			return this.manta.isEmpty() || this.manta.get().value().test(mantaContext);
		}

		@Override
		public void validate(ValidationContextSource validator) {
			SimpleCriterionTrigger.SimpleInstance.super.validate(validator);
			Validatable.validateHolder(validator.entityContext(), "phantom", this.phantom);
			Validatable.validateHolder(validator.entityContext(), "manta", this.manta);
		}
	}
}
