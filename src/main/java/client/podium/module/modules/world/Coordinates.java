package client.podium.module.modules.world;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderHudEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.World;

public class Coordinates extends Module {

    private final BooleanSetting nether  = new BooleanSetting("Nether Coords", true);
    private final BooleanSetting biome   = new BooleanSetting("Biome",         true);
    private final BooleanSetting facing  = new BooleanSetting("Facing",        true);
    private final BooleanSetting speed   = new BooleanSetting("Speed",         true);
    private final BooleanSetting bg      = new BooleanSetting("Background",    true);
    private final NumberSetting  x       = new NumberSetting("X", 2, 0, 1920, 1);
    private final NumberSetting  y       = new NumberSetting("Y", 2, 0, 1080, 1);

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public Coordinates() {
        super("Coordinates", "Displays XYZ coordinates and other world info", Category.WORLD);
        addSettings(nether, biome, facing, speed, bg, x, y);
    }

    @EventHandler
    public void onRender(RenderHudEvent event) {
        if (mc.player == null || mc.world == null || mc.textRenderer == null) return;
        DrawContext ctx = event.getContext();
        int px = x.getIntValue(), py = y.getIntValue();

        double wx = mc.player.getX(), wy = mc.player.getY(), wz = mc.player.getZ();
        java.util.List<String> lines = new java.util.ArrayList<>();

        lines.add(String.format("XYZ: %.1f / %.1f / %.1f", wx, wy, wz));

        if (nether.getValue()) {
            RegistryKey<World> dim = mc.world.getRegistryKey();
            if (dim == World.OVERWORLD)
                lines.add(String.format("Nether: %.0f / %.0f", wx / 8, wz / 8));
            else if (dim == World.NETHER)
                lines.add(String.format("Overworld: %.0f / %.0f", wx * 8, wz * 8));
        }

        if (facing.getValue()) {
            String[] dirs = {"South","West","North","East"};
            int idx = (int)(((mc.player.getYaw() % 360 + 360) % 360) / 90);
            lines.add("Facing: " + dirs[idx % 4]);
        }

        if (biome.getValue()) {
            var biomeEntry = mc.world.getBiome(mc.player.getBlockPos());
            String biomeName = biomeEntry.getKey()
                .map(k -> k.getValue().getPath().replace("_", " "))
                .orElse("unknown");
            lines.add("Biome: " + biomeName);
        }

        if (speed.getValue()) {
            double dx = mc.player.getX() - mc.player.prevX;
            double dz = mc.player.getZ() - mc.player.prevZ;
            double bps = Math.sqrt(dx * dx + dz * dz) * 20;
            lines.add(String.format("Speed: %.2f bps", bps));
        }

        int lineH = 10, padding = 4;
        int totalH = lines.size() * lineH + padding * 2;
        int maxW = lines.stream().mapToInt(mc.textRenderer::getWidth).max().orElse(60) + padding * 2;

        if (bg.getValue()) ctx.fill(px, py, px + maxW, py + totalH, 0x88000000);

        for (int i = 0; i < lines.size(); i++) {
            ctx.drawTextWithShadow(mc.textRenderer, lines.get(i),
                px + padding, py + padding + i * lineH, 0xFFFFFFFF);
        }
    }
}
