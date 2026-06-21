package lol.danjaye.mixin;

import lol.danjaye.MorePickaxeDamageMod;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemLore;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Mixin(ItemStack.class)
public abstract class ItemWatcher {

	@Shadow public abstract Item getItem();

	@Unique
	private DataComponentMap danjaye$cachedComponents = null;

	private static final ResourceLocation CUSTOM_ATTACK_DAMAGE_ID = ResourceLocation.fromNamespaceAndPath("yourmod", "custom_attack_damage");
	private static final ResourceLocation CUSTOM_ATTACK_SPEED_ID = ResourceLocation.fromNamespaceAndPath("yourmod", "custom_attack_speed");

	private static final DecimalFormat STAT_FORMAT = new DecimalFormat("#.##");

	@Inject(method = "getComponents", at = @At("RETURN"), cancellable = true)
	private void injectCustomStats(CallbackInfoReturnable<DataComponentMap> cir) {
		if (danjaye$cachedComponents != null) {
			cir.setReturnValue(danjaye$cachedComponents);
			return;
		}

		Item item = this.getItem();

		if (MorePickaxeDamageMod.STATS_MAP.containsKey(item)) {
			MorePickaxeDamageMod.Stats customStats = MorePickaxeDamageMod.STATS_MAP.get(item);
			DataComponentMap originalMap = cir.getReturnValue();

			DataComponentMap wrappedMap = new DataComponentMap() {
				@Nullable
				@Override
				@SuppressWarnings("unchecked")
				public <T> T get(DataComponentType<? extends T> componentType) {
					if (componentType == DataComponents.ATTRIBUTE_MODIFIERS) {
						ItemAttributeModifiers originalModifiers = originalMap.get(DataComponents.ATTRIBUTE_MODIFIERS);
						if (originalModifiers == null) {
							originalModifiers = ItemAttributeModifiers.EMPTY;
						}

						ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();

						originalModifiers.modifiers().forEach(entry -> {
							boolean isBaseDamage = entry.attribute().equals(Attributes.ATTACK_DAMAGE)
									&& entry.modifier().operation() == AttributeModifier.Operation.ADD_VALUE;
							boolean isBaseSpeed = entry.attribute().equals(Attributes.ATTACK_SPEED)
									&& entry.modifier().operation() == AttributeModifier.Operation.ADD_VALUE;

							if (!isBaseDamage && !isBaseSpeed) {
								builder.add(entry.attribute(), entry.modifier(), entry.slot());
							}
						});

						builder.add(
								Attributes.ATTACK_DAMAGE,
								new AttributeModifier(CUSTOM_ATTACK_DAMAGE_ID, customStats.attackDamage() - 1.0, AttributeModifier.Operation.ADD_VALUE),
								EquipmentSlotGroup.MAINHAND,
								ItemAttributeModifiers.Display.hidden()
						);

						builder.add(
								Attributes.ATTACK_SPEED,
								new AttributeModifier(CUSTOM_ATTACK_SPEED_ID, customStats.attackSpeed() - 4.0, AttributeModifier.Operation.ADD_VALUE),
								EquipmentSlotGroup.MAINHAND,
								ItemAttributeModifiers.Display.hidden()
						);

						ItemAttributeModifiers modified = builder.build();

						return (T) new ItemAttributeModifiers(modified.modifiers());
					}
					if (componentType == DataComponents.LORE) {
						ItemLore originalLore = originalMap.get(DataComponents.LORE);
						List<Component> lines = new ArrayList<>();

						if (originalLore != null) {
							lines.addAll(originalLore.lines());
							if (!originalLore.lines().isEmpty()) {
								lines.add(Component.literal(""));
							}
						}

						lines.add(Component.literal(""));
						lines.add(Component.literal("§7When in Main Hand:"));
						lines.add(Component.literal(" §2" + STAT_FORMAT.format(customStats.attackDamage()) + " Attack Damage"));
						lines.add(Component.literal(" §2" + STAT_FORMAT.format(customStats.attackSpeed()) + " Attack Speed"));

						return (T) new ItemLore(lines);
					}

					return originalMap.get(componentType);
				}

				@Override
				public Set<DataComponentType<?>> keySet() {
					Set<DataComponentType<?>> keys = new java.util.HashSet<>(originalMap.keySet());
					keys.remove(DataComponents.ATTRIBUTE_MODIFIERS);
					return keys;
				}

				@Override
				public boolean has(DataComponentType<?> componentType) {
					if (componentType == DataComponents.ATTRIBUTE_MODIFIERS) return false;
					return componentType == DataComponents.LORE || originalMap.has(componentType);
				}
			};

			danjaye$cachedComponents = wrappedMap;
			cir.setReturnValue(danjaye$cachedComponents);
		}
	}
}