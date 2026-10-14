package ru.toxic_dev.items;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ru.toxic_dev.FrsMain;

public final class ModCreativeTabs {

    private static final Identifier identifier = Identifier.fromNamespaceAndPath(FrsMain.MOD_ID, "creative_tab_gm_tools");

    private ModCreativeTabs() {}

    public static final ResourceKey<CreativeModeTab> GM_TOOLS_CREATIVE_TAB_KEY =
            ResourceKey.create(
                    BuiltInRegistries.CREATIVE_MODE_TAB.key(), identifier
            );

    public static final CreativeModeTab GM_TOOLS_CREATIVE_TAB =
            FabricCreativeModeTab.builder()
                    .icon(() -> new ItemStack(Items.NETHER_STAR))
                    .title(Component.translatable("frs.creativeTab.gm_tools"))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.NPC_TUNING_STICK);
                        output.accept(ModItems.GM_SADDLE);
                    })
                    .build();

    /**
     * Регистрирует вкладку в реестре креативных вкладок.
     * Вызывайте этот метод из {@code onInitialize()} вашего главного класса мода.
     */
    public static void register() {
        Registry.register(
                BuiltInRegistries.CREATIVE_MODE_TAB,
                GM_TOOLS_CREATIVE_TAB_KEY,
                GM_TOOLS_CREATIVE_TAB
        );
    }
}
