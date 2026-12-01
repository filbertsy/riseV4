package client.podium.module.modules.render;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderWorldEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.render.ESPUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.ItemEntity;

public class DroppedItemESP extends Module {
    private final ColorSetting color = new ColorSetting("Color", new java.awt.Color(0xFFFFDD44));
    private final BooleanSetting rareOnly = new BooleanSetting("Rare Only", false);
    private final NumberSetting range = new NumberSetting("Range", 32, 5, 64, 1);
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public DroppedItemESP() {
        super("Dropped Item ESP", "Highlights dropped items with clean boxes", Category.RENDER);
        addSettings(color, rareOnly, range);
    }

    @EventHandler
    public void onRenderWorld(RenderWorldEvent event) {
        if (mc.world == null || mc.player == null) return;
        for (ItemEntity item : mc.world.getEntitiesByClass(ItemEntity.class,
                mc.player.getBoundingBox().expand(range.getValue()), entity -> entity.isAlive())) {
            if (rareOnly.getValue() && item.getStack().getRarity().ordinal() < 2) continue;
            ESPUtil.drawEntityBox(event, item, color.getValue(), 0.04);
        }
    }
}
