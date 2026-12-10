package com.hexagram2021.emeraldcraft.common.util.triggers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.predicates.ContextAwarePredicate;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContextSource;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.level.storage.loot.LootContext;

import java.util.Optional;

public class CuredZombifiedPiglinTrigger extends SimpleCriterionTrigger<CuredZombifiedPiglinTrigger.TriggerInstance> {
	@Override
	public Codec<CuredZombifiedPiglinTrigger.TriggerInstance> codec() {
		return CuredZombifiedPiglinTrigger.TriggerInstance.CODEC;
	}

	public void trigger(ServerPlayer player, ZombifiedPiglin zombifiedPiglin, AbstractPiglin piglin) {
		LootContext zombifiedPiglinContext = EntityPredicate.createContext(player, zombifiedPiglin);
		LootContext piglinContext = EntityPredicate.createContext(player, piglin);
		this.trigger(player, instance -> instance.matches(zombifiedPiglinContext, piglinContext));
	}

	@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
	public record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<ContextAwarePredicate> zombifiedPiglin, Optional<ContextAwarePredicate> piglin)
			implements SimpleCriterionTrigger.SimpleInstance {
		public static final Codec<CuredZombifiedPiglinTrigger.TriggerInstance> CODEC = RecordCodecBuilder.create(
				instance -> instance.group(
						EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(CuredZombifiedPiglinTrigger.TriggerInstance::player),
						EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("zombified_piglin").forGetter(CuredZombifiedPiglinTrigger.TriggerInstance::zombifiedPiglin),
						EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("piglin").forGetter(CuredZombifiedPiglinTrigger.TriggerInstance::piglin)
				).apply(instance, CuredZombifiedPiglinTrigger.TriggerInstance::new)
		);

		public boolean matches(LootContext zombifiedPiglinContext, LootContext piglinContext) {
			if(this.zombifiedPiglin.isPresent() && !this.zombifiedPiglin.get().matches(zombifiedPiglinContext)) {
				return false;
			}
			return this.piglin.isEmpty() || this.piglin.get().matches(piglinContext);
		}

		@Override
		public void validate(ValidationContextSource validator) {
			SimpleCriterionTrigger.SimpleInstance.super.validate(validator);
			Validatable.validate(validator.entityContext(), "zombified_piglin", this.zombifiedPiglin);
			Validatable.validate(validator.entityContext(), "piglin", this.piglin);
		}
	}
}
