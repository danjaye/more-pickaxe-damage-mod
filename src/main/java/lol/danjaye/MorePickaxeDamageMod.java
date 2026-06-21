package lol.danjaye;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.ResourceLocation;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public class MorePickaxeDamageMod implements ModInitializer {
	public static final String MOD_ID = "more_pickaxe_damage_mod";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Hello Fabric world!");
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	public static final Map<Item, Stats> STATS_MAP = new HashMap<>();

	public record Stats(double attackDamage, double attackSpeed) {}

	static {
		STATS_MAP.put(Items.NETHERITE_PICKAXE, new Stats(16.0, 0.6));
		STATS_MAP.put(Items.DIAMOND_PICKAXE, new Stats(16.0, 0.6));
		STATS_MAP.put(Items.IRON_PICKAXE, new Stats(11.0, 0.7));
		STATS_MAP.put(Items.STONE_PICKAXE, new Stats(10.0, 0.6));
		STATS_MAP.put(Items.WOODEN_PICKAXE, new Stats(7.0, 1.0));
	}
}
