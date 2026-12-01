package client.podium.module.modules.render;

import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import net.minecraft.block.*;
import net.minecraft.block.AbstractBlock;

import java.util.Set;

public class XRay extends Module {

    public enum OreSet { OVERWORLD, NETHER, END, ALL }

    private final ModeSetting<OreSet> ores = new ModeSetting<>("Ores", OreSet.OVERWORLD, OreSet.values());
    private final NumberSetting opacity = new NumberSetting("Opacity", 1.0, 0.1, 1.0, 0.05);

    private static final Set<Block> OVERWORLD_ORES = Set.of(
        Blocks.COAL_ORE, Blocks.IRON_ORE, Blocks.GOLD_ORE, Blocks.DIAMOND_ORE,
        Blocks.EMERALD_ORE, Blocks.LAPIS_ORE, Blocks.REDSTONE_ORE,
        Blocks.DEEPSLATE_COAL_ORE, Blocks.DEEPSLATE_IRON_ORE, Blocks.DEEPSLATE_GOLD_ORE,
        Blocks.DEEPSLATE_DIAMOND_ORE, Blocks.DEEPSLATE_EMERALD_ORE, Blocks.DEEPSLATE_LAPIS_ORE,
        Blocks.DEEPSLATE_REDSTONE_ORE, Blocks.ANCIENT_DEBRIS
    );

    private static final Set<Block> NETHER_ORES = Set.of(
        Blocks.NETHER_GOLD_ORE, Blocks.NETHER_QUARTZ_ORE, Blocks.ANCIENT_DEBRIS
    );

    public XRay() {
        super("X-Ray", "Makes non-ore blocks transparent to reveal ores", Category.RENDER);
        addSettings(ores, opacity);
    }

    public boolean isOreBlock(AbstractBlock.AbstractBlockState state) {
        Block block = state.getBlock();
        return switch (ores.getValue()) {
            case OVERWORLD -> OVERWORLD_ORES.contains(block);
            case NETHER    -> NETHER_ORES.contains(block);
            case END       -> false; // No end ores
            case ALL       -> OVERWORLD_ORES.contains(block) || NETHER_ORES.contains(block);
        };
    }

    @Override
    protected void onDisable() {
        // Force chunk re-render on disable
        if (net.minecraft.client.MinecraftClient.getInstance().worldRenderer != null) {
            net.minecraft.client.MinecraftClient.getInstance().worldRenderer.reload();
        }
    }

    @Override
    protected void onEnable() {
        if (net.minecraft.client.MinecraftClient.getInstance().worldRenderer != null) {
            net.minecraft.client.MinecraftClient.getInstance().worldRenderer.reload();
        }
    }
}
