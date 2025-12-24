package jp.houlab.mochidsuki.piggleshop;

import com.mojang.logging.LogUtils;
import jp.houlab.mochidsuki.piggleshop.server.PiggleShopApiServer;
import jp.moyashi.phoneos.forge.event.ModAppRegistry;
import jp.moyashi.phoneos.server.network.SystemServerRegistry;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * Piggle Shop - Minecraft Forge MOD
 * MochiMobileOS上で動作するECアプリケーション
 */
@Mod(PiggleshopMain.MODID)
public class PiggleshopMain {

    public static final String MODID = "piggleshop";
    private static final Logger LOGGER = LogUtils.getLogger();

    public PiggleshopMain() {
        LOGGER.info("Piggle Shop MOD initialized");

        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(this::commonSetup);
    }

    /**
     * MOD共通セットアップ - MochiMobileOSへのアプリ・サーバー登録
     */
    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            // MMOSアプリ登録
            LOGGER.info("Registering Piggle Shop app to MochiMobileOS via ModAppRegistry");
            ModAppRegistry.getInstance().addAvailableApp(new PiggleShopApp());
            LOGGER.info("Piggle Shop app registered successfully");

            // 仮想HTTPサーバー登録
            LOGGER.info("Registering PiggleShop API server");
            SystemServerRegistry.getInstance().registerExternalServer(
                PiggleShopApiServer.SERVER_ID,
                new PiggleShopApiServer()
            );
            LOGGER.info("PiggleShop API server registered at 2-" + PiggleShopApiServer.SERVER_ID);
        });
    }
}
