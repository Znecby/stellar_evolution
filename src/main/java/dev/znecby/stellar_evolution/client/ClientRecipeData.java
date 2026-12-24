package dev.znecby.stellar_evolution.client;

import dev.znecby.stellar_evolution.StellarEvolution;
import dev.znecby.stellar_evolution.recipe.data.BeamRecipeData;
import dev.znecby.stellar_evolution.recipe.data.BeamRecipeLoader;
import dev.znecby.stellar_evolution.recipe.data.BioRecipeData;
import dev.znecby.stellar_evolution.recipe.data.BioRecipeLoader;
import dev.znecby.stellar_evolution.recipe.data.CyclotronRecipeData;
import dev.znecby.stellar_evolution.recipe.data.CyclotronRecipeLoader;
import dev.znecby.stellar_evolution.recipe.data.HotChamberRecipeData;
import dev.znecby.stellar_evolution.recipe.data.HotChamberRecipeLoader;
import dev.znecby.stellar_evolution.recipe.data.MachineRecipeData;
import dev.znecby.stellar_evolution.recipe.data.MachineRecipeLoader;
import dev.znecby.stellar_evolution.recipe.data.FissionRecipeData;
import dev.znecby.stellar_evolution.recipe.data.FissionRecipeLoader;
import dev.znecby.stellar_evolution.recipe.data.PetroRecipeData;
import dev.znecby.stellar_evolution.recipe.data.PetroRecipeLoader;
import dev.znecby.stellar_evolution.recipe.data.ProcessRecipeData;
import dev.znecby.stellar_evolution.recipe.data.ProcessRecipeLoader;
import dev.znecby.stellar_evolution.recipe.data.WeldingRecipeData;
import dev.znecby.stellar_evolution.recipe.data.WeldingRecipeLoader;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;

/**
 * 客户端配方数据注册：JEI 展示走<strong>客户端资源包</strong>里的同一份配方 JSON。
 *
 * <p>资源重载（含多人服务器下发的数据包）时刷新 {@link PetroRecipeData#client()}；
 * 不新增网络同步协议（口径见 {@code docs/design/配方全量数据化方案.md}）。
 */
@EventBusSubscriber(modid = StellarEvolution.MOD_ID, value = Dist.CLIENT)
public final class ClientRecipeData {
    @SubscribeEvent
    public static void onAddClientReloadListeners(AddClientReloadListenersEvent event) {
        event.addListener(StellarEvolution.id("petro_recipes"),
                new PetroRecipeLoader(PetroRecipeData::applyClient));
        event.addListener(StellarEvolution.id("bio_recipes"),
                new BioRecipeLoader(BioRecipeData::applyClient));
        event.addListener(StellarEvolution.id("fission_recipes"),
                new FissionRecipeLoader(FissionRecipeData::applyClient));
        event.addListener(StellarEvolution.id("beam_recipes"),
                new BeamRecipeLoader(BeamRecipeData::applyClient));
        event.addListener(StellarEvolution.id("cyclotron_recipes"),
                new CyclotronRecipeLoader(CyclotronRecipeData::applyClient));
        event.addListener(StellarEvolution.id("welding_recipes"),
                new WeldingRecipeLoader(WeldingRecipeData::applyClient));
        event.addListener(StellarEvolution.id("hot_chamber_recipes"),
                new HotChamberRecipeLoader(HotChamberRecipeData::applyClient));
        event.addListener(StellarEvolution.id("machine_recipes"),
                new MachineRecipeLoader(MachineRecipeData::applyClient));
        event.addListener(StellarEvolution.id("process_recipes"),
                new ProcessRecipeLoader(ProcessRecipeData::applyClient));
    }

    private ClientRecipeData() {}
}
