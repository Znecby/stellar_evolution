package dev.znecby.stellar_evolution.recipe.data;

import dev.znecby.stellar_evolution.StellarEvolution;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;

/**
 * 服务端配方数据注册：把各家族的 JSON 加载器挂进 {@code /reload} 链路。
 *
 * <p>服务端快照给机器结算用；客户端 JEI 的快照在 {@code client.ClientRecipeData} 里注册。
 */
@EventBusSubscriber(modid = StellarEvolution.MOD_ID)
public final class RecipeDataEvents {
    @SubscribeEvent
    public static void onAddServerReloadListeners(AddServerReloadListenersEvent event) {
        event.addListener(StellarEvolution.id("petro_recipes"),
                new PetroRecipeLoader(PetroRecipeData::applyServer));
        event.addListener(StellarEvolution.id("bio_recipes"),
                new BioRecipeLoader(BioRecipeData::applyServer));
        event.addListener(StellarEvolution.id("fission_recipes"),
                new FissionRecipeLoader(FissionRecipeData::applyServer));
        event.addListener(StellarEvolution.id("beam_recipes"),
                new BeamRecipeLoader(BeamRecipeData::applyServer));
        event.addListener(StellarEvolution.id("cyclotron_recipes"),
                new CyclotronRecipeLoader(CyclotronRecipeData::applyServer));
        event.addListener(StellarEvolution.id("welding_recipes"),
                new WeldingRecipeLoader(WeldingRecipeData::applyServer));
        event.addListener(StellarEvolution.id("hot_chamber_recipes"),
                new HotChamberRecipeLoader(HotChamberRecipeData::applyServer));
        event.addListener(StellarEvolution.id("machine_recipes"),
                new MachineRecipeLoader(MachineRecipeData::applyServer));
        event.addListener(StellarEvolution.id("process_recipes"),
                new ProcessRecipeLoader(ProcessRecipeData::applyServer));
    }

    private RecipeDataEvents() {}
}
