package de.oredot;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Zeigt neben dem Fadenkreuz einen kleinen Punkt:
 *  - GRUEN = der angeschaute Block ist ein Erz
 *  - ROT   = der angeschaute Block ist kein Erz
 *
 * Geprueft wird der ECHTE Blockzustand im Spiel (nicht die Textur),
 * ein als Erz "getarnter" Stein per Texturpack wird also rot angezeigt.
 */
public class OreDotClient implements ClientModInitializer {
	public static final String MOD_ID = "oredot";

	private static final int GREEN = 0xFF00E000;
	private static final int RED = 0xFFE00000;
	private static final int OUTLINE = 0xFF000000;

	/** Mod-uebergreifender Tag "c:ores" (Fabric/Common-Konvention, enthaelt alle Erze inkl. Mod-Erze). */
	private static final TagKey<Block> C_ORES =
			TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", "ores"));

	/** Mit /Erzmod on bzw. /Erzmod off umschaltbar. Standard: an. */
	private static boolean enabled = true;

	@Override
	public void onInitializeClient() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
			for (String name : new String[] {"Erzmod", "erzmod"}) {
				dispatcher.register(
						LiteralArgumentBuilder.<FabricClientCommandSource>literal(name)
								.then(LiteralArgumentBuilder.<FabricClientCommandSource>literal("on")
										.executes(ctx -> {
											enabled = true;
											ctx.getSource().sendFeedback(Component.literal("Erzmod: AN"));
											return 1;
										}))
								.then(LiteralArgumentBuilder.<FabricClientCommandSource>literal("off")
										.executes(ctx -> {
											enabled = false;
											ctx.getSource().sendFeedback(Component.literal("Erzmod: AUS"));
											return 1;
										})));
			}
		});

		HudElementRegistry.attachElementAfter(
				VanillaHudElements.CROSSHAIR,
				Identifier.fromNamespaceAndPath(MOD_ID, "ore_dot"),
				OreDotClient::extract);
	}

	private static void extract(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft mc = Minecraft.getInstance();
		if (!enabled || mc.level == null || mc.player == null || mc.options.hideGui) {
			return;
		}

		HitResult hit = mc.hitResult;
		if (!(hit instanceof BlockHitResult blockHit) || blockHit.getType() != HitResult.Type.BLOCK) {
			return; // schaut auf Luft/Entity -> nichts anzeigen
		}

		BlockState state = mc.level.getBlockState(blockHit.getBlockPos());
		int color = isOre(state) ? GREEN : RED;

		// Punkt knapp rechts unterhalb der Bildschirmmitte (Fadenkreuz)
		int cx = graphics.guiWidth() / 2;
		int cy = graphics.guiHeight() / 2;
		int x = cx + 6;
		int y = cy + 6;

		graphics.fill(x - 1, y - 1, x + 4, y + 4, OUTLINE); // schwarzer Rand fuer bessere Sichtbarkeit
		graphics.fill(x, y, x + 3, y + 3, color);
	}

	public static boolean isOre(BlockState state) {
		return state.is(C_ORES)
				|| state.is(Blocks.ANCIENT_DEBRIS)
				|| state.is(Blocks.NETHER_QUARTZ_ORE)
				|| state.is(Blocks.NETHER_GOLD_ORE)
				|| state.is(Blocks.COAL_ORE) || state.is(Blocks.DEEPSLATE_COAL_ORE)
				|| state.is(Blocks.IRON_ORE) || state.is(Blocks.DEEPSLATE_IRON_ORE)
				|| state.is(Blocks.COPPER_ORE) || state.is(Blocks.DEEPSLATE_COPPER_ORE)
				|| state.is(Blocks.GOLD_ORE) || state.is(Blocks.DEEPSLATE_GOLD_ORE)
				|| state.is(Blocks.REDSTONE_ORE) || state.is(Blocks.DEEPSLATE_REDSTONE_ORE)
				|| state.is(Blocks.LAPIS_ORE) || state.is(Blocks.DEEPSLATE_LAPIS_ORE)
				|| state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE)
				|| state.is(Blocks.EMERALD_ORE) || state.is(Blocks.DEEPSLATE_EMERALD_ORE);
	}
}
