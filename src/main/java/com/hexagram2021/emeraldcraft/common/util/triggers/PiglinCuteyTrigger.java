package com.hexagram2021.emeraldcraft.common.util.triggers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

public class PiglinCuteyTrigger extends SimpleCriterionTrigger<PiglinCuteyTrigger.TriggerInstance> {
	@Override
	public Codec<PiglinCuteyTrigger.TriggerInstance> codec() {
		return PiglinCuteyTrigger.TriggerInstance.CODEC;
	}

	public void trigger(ServerPlayer player) {
		this.trigger(player, instance -> true);
	}

	@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
	public record TriggerInstance(Optional<Holder<LootItemCondition>> player) implements SimpleCriterionTrigger.SimpleInstance {
		public static final Codec<PiglinCuteyTrigger.TriggerInstance> CODEC = RecordCodecBuilder.create(
				instance -> instance.group(
						LootItemCondition.CODEC.optionalFieldOf("player").forGetter(PiglinCuteyTrigger.TriggerInstance::player)
				).apply(instance, PiglinCuteyTrigger.TriggerInstance::new)
		);
	}
}
