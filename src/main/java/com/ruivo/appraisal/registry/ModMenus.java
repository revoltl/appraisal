package com.ruivo.appraisal.registry;

import com.ruivo.appraisal.AppraisalMod;
import com.ruivo.appraisal.machine.AppraisalMachineMenu;
import com.ruivo.appraisal.machine.BlockDataCardMenu;
import com.ruivo.appraisal.machine.ModelTrainerMenu;
import com.ruivo.appraisal.machine.PluginBoxMenu;
import com.ruivo.appraisal.machine.ToolPluginMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ModMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, AppraisalMod.MOD_ID);

    public static final Supplier<MenuType<AppraisalMachineMenu>> APPRAISAL_MACHINE =
            MENUS.register("appraisal_machine",
                    () -> IForgeMenuType.create(AppraisalMachineMenu::new));

    public static final Supplier<MenuType<BlockDataCardMenu>> BLOCK_DATA_CARD =
            MENUS.register("block_data_card",
                    () -> IForgeMenuType.create(BlockDataCardMenu::new));

    public static final Supplier<MenuType<ModelTrainerMenu>> MODEL_TRAINER =
            MENUS.register("model_trainer",
                    () -> IForgeMenuType.create(ModelTrainerMenu::new));

    public static final Supplier<MenuType<PluginBoxMenu>> PLUGIN_BOX =
            MENUS.register("plugin_box",
                    () -> IForgeMenuType.create(PluginBoxMenu::new));

    public static final Supplier<MenuType<ToolPluginMenu>> TOOL_PLUGINS =
            MENUS.register("tool_plugins",
                    () -> new MenuType<>(ToolPluginMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private ModMenus() {
    }

    public static void register(IEventBus modBus) {
        MENUS.register(modBus);
    }
}
