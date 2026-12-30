package info.mudbourn.mmscompat.client.label;

import info.mudbourn.mmscompat.label.LiveLabels;
import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IClientRegistrar;
import mcp.mobius.waila.api.ICommonAccessor;
import mcp.mobius.waila.api.IEntityAccessor;
import mcp.mobius.waila.api.IEventListener;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.IWailaClientPlugin;
import mcp.mobius.waila.api.IWailaConfig;
import mcp.mobius.waila.api.WailaConstants;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public final class LiveLabelWthitPlugin implements IWailaClientPlugin, IEventListener {
    private static final int PRIORITY = 4000;

    @Override
    public void register(IClientRegistrar registrar) {
        registrar.eventListener(
            this,
            PRIORITY
        );
    }

    @Override
    public String getHoveredItemModName(ItemStack stack, IPluginConfig config) {
        return LiveLabels.of(stack);
    }

    @Override
    public void onHandleTooltip(ITooltip tooltip, ICommonAccessor accessor, IPluginConfig config) {
        String label = label(accessor);

        if (label == null || !config.getBoolean(WailaConstants.CONFIG_SHOW_MOD_NAME)) {
            return;
        }

        tooltip.setLine(
            WailaConstants.MOD_NAME_TAG,
            IWailaConfig.get().getFormatter().modName(label)
        );
    }

    private static String label(ICommonAccessor accessor) {
        if (accessor instanceof IBlockAccessor block && block.getBlock() != null) {
            return LiveLabels.of(block.getBlock());
        }

        if (accessor instanceof IEntityAccessor entity && entity.getEntity() instanceof ItemEntity item) {
            return LiveLabels.of(item.getItem());
        }

        return null;
    }
}
