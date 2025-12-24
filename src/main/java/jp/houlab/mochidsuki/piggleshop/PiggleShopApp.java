package jp.houlab.mochidsuki.piggleshop;

import jp.moyashi.phoneos.core.Kernel;
import jp.moyashi.phoneos.core.app.IApplication;
import jp.moyashi.phoneos.core.ui.Screen;
import jp.moyashi.phoneos.core.ui.WebScreen;

/**
 * Piggle Shop - MMOS上で動作するECアプリケーション
 * Minecraftサーバー内で「Amazonのように何でも買える」をコンセプトとしたECシステム
 */
public class PiggleShopApp implements IApplication {

    @Override
    public String getName() {
        return "Piggle Shop";
    }

    @Override
    public String getApplicationId() {
        return "jp.houlab.mochidsuki.piggleshop";
    }

    @Override
    public String getDescription() {
        return "Minecraft内で何でも買えるECショッピングアプリ";
    }

    @Override
    public Screen getEntryScreen(Kernel kernel) {
        // WebScreenを使用してHTML UIを表示
        return WebScreen.create(this, "ui/index.html");
    }

    @Override
    public void onInitialize(Kernel kernel) {
        System.out.println("Piggle Shop initialized!");
    }

    @Override
    public void onDestroy() {
        System.out.println("Piggle Shop destroyed");
    }
}
