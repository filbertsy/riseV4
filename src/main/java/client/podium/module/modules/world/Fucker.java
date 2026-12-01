package client.podium.module.modules.world;
import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.math.Timer;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
public class Fucker extends Module {
    private final StringSetting block = new StringSetting("Block", "dirt");
    private final NumberSetting range = new NumberSetting("Range", 4, 1, 6, 0.5);
    private final Timer timer = new Timer();
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public Fucker() { super("Fucker", "Breaks only a specified block type in range", Category.WORLD); addSettings(block, range); }
    @EventHandler public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null || !timer.hasPassed(50)) return;
        Block target = Registries.BLOCK.get(Identifier.of("minecraft", block.getValue()));
        int r = range.getIntValue();
        BlockPos player = mc.player.getBlockPos();
        for (int x = -r; x <= r; x++) for (int y = -r; y <= r; y++) for (int z = -r; z <= r; z++) {
            BlockPos pos = player.add(x, y, z);
            if (mc.world.getBlockState(pos).getBlock() != target) continue;
            mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(PlayerActionC2SPacket.Action.START_DESTROY_BLOCK, pos, Direction.UP, 0));
            mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK, pos, Direction.UP, 0));
            mc.world.removeBlock(pos, false);
            timer.reset(); return;
        }
    }
}
