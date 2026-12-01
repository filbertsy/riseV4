package client.podium.module.modules.world;
import client.podium.event.EventHandler;
import client.podium.event.events.RenderHudEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
public class BlockInformation extends Module {
    private final NumberSetting x = new NumberSetting("X", 10, 0, 1920, 1);
    private final NumberSetting y = new NumberSetting("Y", 290, 0, 1080, 1);
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public BlockInformation() { super("Block Information", "Shows targeted block name and position", Category.WORLD); addSettings(x, y); }
    @EventHandler public void onRender(RenderHudEvent event) {
        if (mc.crosshairTarget == null || mc.crosshairTarget.getType() != HitResult.Type.BLOCK) return;
        BlockHitResult hit = (BlockHitResult) mc.crosshairTarget;
        String name = mc.world.getBlockState(hit.getBlockPos()).getBlock().getName().getString();
        event.getContext().drawTextWithShadow(mc.textRenderer, "Block: " + name, x.getIntValue(), y.getIntValue(), 0xFFFFFFFF);
        event.getContext().drawTextWithShadow(mc.textRenderer, hit.getBlockPos().toShortString(), x.getIntValue(), y.getIntValue()+10, 0xFFAAAAAA);
    }
}
