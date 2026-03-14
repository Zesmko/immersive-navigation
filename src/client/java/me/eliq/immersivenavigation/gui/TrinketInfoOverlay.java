package me.eliq.immersivenavigation.gui;

import me.eliq.immersivenavigation.ImmersiveNavigation;
import me.eliq.immersivenavigation.registry.ModItems;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public class TrinketInfoOverlay implements HudRenderCallback {
    private static final Identifier BAROMETER_ICON =
            Identifier.of(ImmersiveNavigation.MOD_ID, "textures/gui/sprites/barometer.png");
    private static final Identifier SEXTANT_ICON =
            Identifier.of(ImmersiveNavigation.MOD_ID, "textures/gui/sprites/sextant.png");

    private static final int ROW_HEIGHT = 20;
    int rowNum = 0;

    @Override
    public void onHudRender(DrawContext drawContext, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null) return;
        if (client.options.debugEnabled) return;

        rowNum = 0;

        if (client.player.getInventory().contains(new ItemStack(ModItems.SEXTANT))) {
            drawSextantInfo(drawContext, client, client.player);
        }

        if (client.player.getInventory().contains(new ItemStack(ModItems.BAROMETER))) {
            drawBarometerInfo(drawContext, client, client.player);
        }
    }

    private void drawSextantInfo(DrawContext drawContext, MinecraftClient client, PlayerEntity player) {
        if (!ImmersiveNavigation.config.sextantOverlay) return;
        if (player.getWorld().getRegistryKey() != World.OVERWORLD) return;
        if (!player.getWorld().isSkyVisible(player.getBlockPos())) return;

        float latitude = (float) player.getBlockZ() / ImmersiveNavigation.config.sextantBlocksPerDegree;
        float longitude = (float) player.getBlockX() / ImmersiveNavigation.config.sextantBlocksPerDegree;

        int tens = (int) Math.pow(10, ImmersiveNavigation.config.sextantDecimalPlaces);
        latitude = (float) Math.round(latitude * tens) / tens;
        longitude = (float) Math.round(longitude * tens) / tens;

        String latLetter = latitude > 0 ? "S" : "N";
        String lonLetter = longitude > 0 ? "E" : "W";

        drawContext.drawTexture(SEXTANT_ICON, 2, 2 + ROW_HEIGHT * rowNum, 0, 0, 16, 16, 16, 16);
        drawContext.drawText(
                client.textRenderer,
                Text.translatable(
                        "gui.immersivenavigation.sextant.coordinates",
                        Math.abs(latitude), latLetter, Math.abs(longitude), lonLetter
                ),
                20,
                5 + ROW_HEIGHT * rowNum,
                Colors.WHITE,
                true
        );
        rowNum++;
    }

    private void drawBarometerInfo(DrawContext drawContext, MinecraftClient client, PlayerEntity player) {
        if (!ImmersiveNavigation.config.barometerOverlay) return;
        if (!(player.getWorld().getRegistryKey() == World.OVERWORLD || player.getWorld().getRegistryKey() == World.NETHER)) return;

        int difference = player.getBlockY() - player.getWorld().getSeaLevel();
        Text message;

        if (player.getWorld().getRegistryKey() == World.NETHER) {
            difference -= ImmersiveNavigation.config.netherDepth;
        }

        if (difference == 0) {
            message = Text.translatable("gui.immersivenavigation.barometer.at_sea_level");
        } else if (difference > 0) {
            message = Text.translatable("gui.immersivenavigation.barometer.above_sea_level", difference);
        } else {
            message = Text.translatable("gui.immersivenavigation.barometer.below_sea_level", -difference);
        }

        drawContext.drawTexture(BAROMETER_ICON, 2, 2 + ROW_HEIGHT * rowNum, 0, 0, 16, 16, 16, 16);
        drawContext.drawText(client.textRenderer, message, 20, 5 + ROW_HEIGHT * rowNum, Colors.WHITE, true);
        rowNum++;
    }
}