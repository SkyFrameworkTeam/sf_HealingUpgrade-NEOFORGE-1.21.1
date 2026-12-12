package com.skyframework.healingupgrade.client;

import com.skyframework.healingupgrade.HealingUpgradeMod;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeGuiManager;

/** Solo se carga en el cliente (ver HealingUpgradeMod). */
public final class HealingUpgradeClient {
	private HealingUpgradeClient() {
	}

	public static void init(IEventBus modBus) {
		// Mismo evento en el que Sophisticated Backpacks registra sus pestanas (ModItemsClient.onMenuScreenRegister).
		modBus.addListener((RegisterMenuScreensEvent event) ->
				UpgradeGuiManager.registerTab(HealingUpgradeMod.HEALING_TYPE, HealingUpgradeTab::new));
		NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> ClientCooldown.reset());
	}
}
