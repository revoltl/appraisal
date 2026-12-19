package com.ruivo.appraisal.compat;

import com.ruivo.appraisal.compat.actuallyadditions.ActuallyAdditionsIntegration;
import com.ruivo.appraisal.compat.ae2.AppliedEnergisticsIntegration;
import com.ruivo.appraisal.compat.allthemodium.AllTheModiumIntegration;
import com.ruivo.appraisal.compat.alltheores.AllTheOresIntegration;
import com.ruivo.appraisal.compat.bigreactors.BigReactorsIntegration;
import com.ruivo.appraisal.compat.create.CreateIntegration;
import com.ruivo.appraisal.compat.draconicevolution.DraconicEvolutionIntegration;
import com.ruivo.appraisal.compat.excessiveutilities.ExcessiveUtilitiesIntegration;
import com.ruivo.appraisal.compat.forbiddenarcanus.ForbiddenArcanusIntegration;
import com.ruivo.appraisal.compat.forcecraft.ForceCraftIntegration;
import com.ruivo.appraisal.compat.immersiveengineering.ImmersiveEngineeringIntegration;
import com.ruivo.appraisal.compat.ironsspellbooks.IronsSpellbooksIntegration;
import com.ruivo.appraisal.compat.mekanism.MekanismIntegration;
import com.ruivo.appraisal.compat.mekmm.MekMMIntegration;
import com.ruivo.appraisal.compat.modernindustrialization.ModernIndustrializationIntegration;
import com.ruivo.appraisal.compat.mysticalagriculture.MysticalAgricultureIntegration;
import com.ruivo.appraisal.compat.occultism.OccultismIntegration;
import com.ruivo.appraisal.compat.oritech.OritechIntegration;
import com.ruivo.appraisal.compat.powah.PowahIntegration;
import com.ruivo.appraisal.compat.railcraft.RailcraftIntegration;
import com.ruivo.appraisal.compat.rftools.RFToolsIntegration;
import com.ruivo.appraisal.compat.silentgear.SilentGearIntegration;
import com.ruivo.appraisal.compat.xycraftworld.XyCraftWorldIntegration;
import com.ruivo.appraisal.recipe.AppraisalRecipe;
import net.minecraftforge.fml.ModList;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * 内置联动的注册表。每个联动只在对应模组存在时注册，按注册顺序依次增补。
 */
public final class Integrations {

    private static final List<AppraisalIntegration> ALL = new ArrayList<>();

    private Integrations() {
    }

    /** 同矿只保留先注册的来源。手写产物优先于所有联动，All The Ores 优先于其它矿石模组。 */
    public static void registerAll() {
        registerIfLoaded("alltheores", AllTheOresIntegration::new);
        registerIfLoaded("mekanism", MekanismIntegration::new);
        registerIfLoaded("thermal", com.ruivo.appraisal.compat.thermal.ThermalIntegration::new);
        registerIfLoaded("biggerreactors", com.ruivo.appraisal.compat.biggerreactors.BiggerReactorsIntegration::new);
        registerIfLoaded("create", CreateIntegration::new);
        registerIfLoaded("actuallyadditions", ActuallyAdditionsIntegration::new);
        registerIfLoaded("ae2", AppliedEnergisticsIntegration::new);
        registerIfLoaded("immersiveengineering", ImmersiveEngineeringIntegration::new);
        registerIfLoaded("powah", PowahIntegration::new);
        registerIfLoaded("modern_industrialization", ModernIndustrializationIntegration::new);
        registerIfLoaded("rftoolsbase", RFToolsIntegration::new);
        registerIfLoaded("mysticalagriculture", MysticalAgricultureIntegration::new);
        registerIfLoaded("irons_spellbooks", IronsSpellbooksIntegration::new);
        registerIfLoaded("allthemodium", AllTheModiumIntegration::new);
        registerIfLoaded("bigreactors", BigReactorsIntegration::new);
        registerIfLoaded("draconicevolution", DraconicEvolutionIntegration::new);
        registerIfLoaded("oritech", OritechIntegration::new);
        registerIfLoaded("railcraft", RailcraftIntegration::new);
        registerIfLoaded("mekmm", MekMMIntegration::new);
        registerIfLoaded("xycraft_world", XyCraftWorldIntegration::new);
        registerIfLoaded("silentgear", SilentGearIntegration::new);
        registerIfLoaded("forcecraft", ForceCraftIntegration::new);
        registerIfLoaded("excessive_utilities", ExcessiveUtilitiesIntegration::new);
        registerIfLoaded("forbidden_arcanus", ForbiddenArcanusIntegration::new);
        registerIfLoaded("occultism", OccultismIntegration::new);
    }

    private static void registerIfLoaded(String modId, Supplier<AppraisalIntegration> factory) {
        if (ModList.get().isLoaded(modId)) {
            register(factory.get());
        }
    }

    public static void register(AppraisalIntegration integration) {
        ALL.add(integration);
    }

    public static AppraisalRecipe augment(AppraisalRecipe recipe) {
        AppraisalRecipe result = recipe;
        for (AppraisalIntegration integration : ALL) {
            result = integration.augment(result);
        }
        return result;
    }
}
