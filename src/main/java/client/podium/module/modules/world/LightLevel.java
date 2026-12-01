package client.podium.module.modules.world;
import client.podium.event.EventHandler;
import client.podium.event.events.RenderWorldEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.render.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
public class LightLevel extends Module {
    private final NumberSetting range = new NumberSetting("Range", 8, 2, 16, 1);
    private final NumberSetting unsafe = new NumberSetting("Unsafe Below", 8, 0, 15, 1);
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public LightLevel() { super("Light Level", "Shows light level values on blocks in range", Category.WORLD); addSettings(range, unsafe); }
    @EventHandler public void onRenderWorld(RenderWorldEvent event) {
        if (mc.world == null || mc.player == null) return;
        int r = range.getIntValue();
        BlockPos center = mc.player.getBlockPos();
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
            BlockPos pos = center.add(x, 0, z);
            while (!mc.world.getBlockState(pos).isAir() && pos.getY() < 320) pos = pos.up();
            int light = mc.world.getLightLevel(pos);
            int col = light <= unsafe.getIntValue() ? 0xFFFF3333 : 0xFF33FF33;
            Box box = new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX()+1, pos.getY()+0.01, pos.getZ()+1);
            float[] rgba = RenderUtil.argbToRGBA(col);
            RenderUtil.drawBox(event.getMatrixStack(), box, rgba[0], rgba[1], rgba[2], 0.5f);
        }
    }
}
