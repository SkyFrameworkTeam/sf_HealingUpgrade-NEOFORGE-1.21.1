package com.skyframework.healingupgrade;

import com.mojang.brigadier.Command;
import com.skyframework.healingupgrade.client.ClientCooldown;
import com.skyframework.healingupgrade.client.HealingUpgradeClient;
import com.skyframework.healingupgrade.config.HealingUpgradeConfig;
import com.skyframework.healingupgrade.heal.PartyHealService;
import com.skyframework.healingupgrade.network.CooldownSyncPayload;
import com.skyframework.healingupgrade.recipe.ConfigShapedRecipeSerializer;
import com.skyframework.healingupgrade.upgrade.HealingUpgradeContainer;
import com.skyframework.healingupgrade.upgrade.HealingUpgradeItem;
import com.skyframework.healingupgrade.upgrade.HealingUpgradeWrapper;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerRegistry;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(HealingUpgradeMod.MOD_ID)
public class HealingUpgradeMod {
	public static final String MOD_ID = "sf_healingupgrade";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final ResourceLocation HEALING_UPGRADE_ID = id("healing_upgrade");
	/** Pestana creativa de Sophisticated Backpacks (ModItems.CREATIVE_MODE_TABS.register("main", ...)). */
	private static final ResourceKey<CreativeModeTab> SB_CREATIVE_TAB =
			ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath("sophisticatedbackpacks", "main"));
	private static final ResourceLocation SB_SMITHING_UPGRADE = ResourceLocation.fromNamespaceAndPath("sophisticatedbackpacks", "smithing_upgrade");

	private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
	private static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, MOD_ID);

	public static final DeferredItem<HealingUpgradeItem> HEALING_UPGRADE = ITEMS.register(HEALING_UPGRADE_ID.getPath(), HealingUpgradeItem::new);
	// data/sf_healingupgrade/recipe/healing_upgrade.json usa este tipo; los ingredientes salen de la config.
	public static final DeferredHolder<RecipeSerializer<?>, ConfigShapedRecipeSerializer> CONFIG_SHAPED =
			RECIPE_SERIALIZERS.register("config_shaped", () -> ConfigShapedRecipeSerializer.INSTANCE);

	public static final UpgradeContainerType<HealingUpgradeWrapper, HealingUpgradeContainer> HEALING_TYPE =
			new UpgradeContainerType<>(HealingUpgradeContainer::new);

	public HealingUpgradeMod(IEventBus modBus) {
		HealingUpgradeConfig.load();

		ITEMS.register(modBus);
		RECIPE_SERIALIZERS.register(modBus);
		modBus.addListener(HealingUpgradeMod::onCommonSetup);
		modBus.addListener(HealingUpgradeMod::onBuildCreativeTabs);
		modBus.addListener(HealingUpgradeMod::onRegisterPayloads);

		NeoForge.EVENT_BUS.addListener(HealingUpgradeMod::onRegisterCommands);
		NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> PartyHealService.clearCooldowns());

		if (FMLEnvironment.dist == Dist.CLIENT) {
			HealingUpgradeClient.init(modBus);
		}
	}

	private static void onCommonSetup(FMLCommonSetupEvent event) {
		// Misma API publica que usa Sophisticated Backpacks en ModItems.registerContainers().
		event.enqueueWork(() -> UpgradeContainerRegistry.register(HEALING_UPGRADE_ID, HEALING_TYPE));
	}

	private static void onBuildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
		if (!event.getTabKey().equals(SB_CREATIVE_TAB)) {
			return;
		}
		// Junto a las demas mejoras de la mochila (justo despues de la de herreria), o al final si no esta.
		Item smithing = BuiltInRegistries.ITEM.get(SB_SMITHING_UPGRADE);
		ItemStack anchor = event.getParentEntries().stream().filter(stack -> stack.is(smithing)).findFirst().orElse(null);
		ItemStack ours = new ItemStack(HEALING_UPGRADE.get());
		if (anchor != null) {
			event.insertAfter(anchor, ours, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
		} else {
			event.accept(ours);
		}
	}

	private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
		event.registrar("1").optional().playToClient(CooldownSyncPayload.TYPE, CooldownSyncPayload.STREAM_CODEC,
				(payload, context) -> ClientCooldown.set(payload.remainingTicks()));
	}

	private static void onRegisterCommands(RegisterCommandsEvent event) {
		event.getDispatcher().register(
				Commands.literal(MOD_ID)
						.requires(source -> source.hasPermission(2))
						.then(Commands.literal("reload").executes(ctx -> {
							HealingUpgradeConfig.load();
							ctx.getSource().sendSuccess(() -> Component.translatable("sf_healingupgrade.command.reloaded"), true);
							return Command.SINGLE_SUCCESS;
						})));
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
