package client.podium.module.modules.misc;
import client.podium.event.EventHandler;
import client.podium.event.events.RenderHudEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.BooleanSetting;
import client.podium.PodiumClient;
import net.minecraft.client.MinecraftClient;
public class DebugInformation extends Module {
    private final BooleanSetting modules  = new BooleanSetting("Module Count", true);
    private final BooleanSetting entities = new BooleanSetting("Entity Count", false);
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public DebugInformation() { super("Debug Information", "Shows internal Podium debug statistics", Category.MISC); addSettings(modules, entities); }
    @EventHandler public void onRender(RenderHudEvent event) {
        int py = mc.getWindow().getScaledHeight() - 20;
        if (modules.getValue()) {
            int enabled = PodiumClient.get().getModuleManager().getEnabledModules().size();
            event.getContext().drawTextWithShadow(mc.textRenderer, "Modules: " + enabled + "/" + PodiumClient.get().getModuleManager().getModules().size(), 2, py, 0xFF888888);
            py -= 10;
        }
        if (entities.getValue() && mc.world != null) {
            event.getContext().drawTextWithShadow(mc.textRenderer, "Entities: " + mc.world.getEntities().spliterator().getExactSizeIfKnown(), 2, py, 0xFF888888);
        }
    }
}
