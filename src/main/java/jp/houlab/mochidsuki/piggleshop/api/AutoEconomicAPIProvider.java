package jp.houlab.mochidsuki.piggleshop.api;

import jp.houlab.mochidsuki.autoeconomicmanagementmod.common.api.AutoEconomicAPI;

import java.util.Optional;

/**
 * AutoEconomicAPIへの安全なアクセスを提供するプロバイダー。
 * - Lazy initialization
 * - APIの可用性チェック
 * - エラーハンドリング（MOD未インストール時も安全に動作）
 */
public class AutoEconomicAPIProvider {

    private static AutoEconomicAPIProvider instance;
    private AutoEconomicAPI api;
    private boolean apiChecked = false;
    private boolean apiAvailable = false;
    private long lastCheckTime = 0;
    private static final long CHECK_INTERVAL_MS = 5000; // 5秒間隔で再チェック

    private AutoEconomicAPIProvider() {
    }

    public static synchronized AutoEconomicAPIProvider getInstance() {
        if (instance == null) {
            instance = new AutoEconomicAPIProvider();
        }
        return instance;
    }

    /**
     * APIが利用可能かどうかを確認する。
     * キャッシュされた結果を使用し、一定間隔で再チェック。
     */
    public boolean isAvailable() {
        long now = System.currentTimeMillis();
        if (!apiChecked || now - lastCheckTime > CHECK_INTERVAL_MS) {
            refreshAPI();
            lastCheckTime = now;
        }
        return apiAvailable;
    }

    /**
     * APIインスタンスを取得する。
     * @return AutoEconomicAPI（利用不可の場合はOptional.empty()）
     */
    public Optional<AutoEconomicAPI> getAPI() {
        if (!isAvailable()) {
            return Optional.empty();
        }
        return Optional.ofNullable(api);
    }

    /**
     * APIの再取得を試みる。
     */
    private void refreshAPI() {
        try {
            // AutoEconomicManagementModForgeクラスを動的にロードしてAPIを取得
            Class<?> forgeClass = Class.forName(
                "jp.houlab.mochidsuki.autoeconomicmanagementmod.forge.AutoEconomicManagementModForge"
            );
            java.lang.reflect.Method getApiMethod = forgeClass.getMethod("getAPI");
            Object result = getApiMethod.invoke(null);

            if (result instanceof AutoEconomicAPI) {
                api = (AutoEconomicAPI) result;
                apiAvailable = api != null && api.isAvailable();
            } else {
                api = null;
                apiAvailable = false;
            }
        } catch (ClassNotFoundException e) {
            // AutoEconomicManagementModがインストールされていない
            System.out.println("[PiggleShop] AutoEconomicManagementMod not installed - using fallback prices");
            api = null;
            apiAvailable = false;
        } catch (Exception e) {
            // その他のエラー
            System.err.println("[PiggleShop] Error accessing AutoEconomicAPI: " + e.getMessage());
            api = null;
            apiAvailable = false;
        }
        apiChecked = true;
    }

    /**
     * APIの状態をリセットする（テスト用）。
     */
    public void reset() {
        apiChecked = false;
        apiAvailable = false;
        api = null;
        lastCheckTime = 0;
    }
}
