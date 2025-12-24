package jp.houlab.mochidsuki.piggleshop.service;

import jp.houlab.mochidsuki.piggleshop.api.AutoEconomicAPIProvider;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * アイテム価格取得サービス。
 * AutoEconomicAPIから価格を取得し、フォールバック価格も提供。
 */
public class PriceService {

    private final AutoEconomicAPIProvider apiProvider;

    // フォールバック用のデフォルト価格マップ
    private static final Map<String, BigDecimal> DEFAULT_PRICES = new HashMap<>();

    static {
        // 基本的なアイテムのデフォルト価格
        DEFAULT_PRICES.put("minecraft:diamond", new BigDecimal("1000"));
        DEFAULT_PRICES.put("minecraft:iron_ingot", new BigDecimal("50"));
        DEFAULT_PRICES.put("minecraft:gold_ingot", new BigDecimal("100"));
        DEFAULT_PRICES.put("minecraft:emerald", new BigDecimal("500"));
        DEFAULT_PRICES.put("minecraft:netherite_ingot", new BigDecimal("5000"));
        DEFAULT_PRICES.put("minecraft:coal", new BigDecimal("10"));
        DEFAULT_PRICES.put("minecraft:copper_ingot", new BigDecimal("30"));
        DEFAULT_PRICES.put("minecraft:lapis_lazuli", new BigDecimal("40"));
        DEFAULT_PRICES.put("minecraft:redstone", new BigDecimal("20"));
        DEFAULT_PRICES.put("minecraft:quartz", new BigDecimal("25"));
        // 食料
        DEFAULT_PRICES.put("minecraft:bread", new BigDecimal("15"));
        DEFAULT_PRICES.put("minecraft:cooked_beef", new BigDecimal("30"));
        DEFAULT_PRICES.put("minecraft:golden_apple", new BigDecimal("200"));
        DEFAULT_PRICES.put("minecraft:enchanted_golden_apple", new BigDecimal("10000"));
        // ブロック
        DEFAULT_PRICES.put("minecraft:oak_log", new BigDecimal("5"));
        DEFAULT_PRICES.put("minecraft:cobblestone", new BigDecimal("2"));
        DEFAULT_PRICES.put("minecraft:dirt", new BigDecimal("1"));
        // ツール・装備
        DEFAULT_PRICES.put("minecraft:diamond_sword", new BigDecimal("2500"));
        DEFAULT_PRICES.put("minecraft:diamond_pickaxe", new BigDecimal("3500"));
        DEFAULT_PRICES.put("minecraft:netherite_sword", new BigDecimal("15000"));
    }

    public PriceService() {
        this.apiProvider = AutoEconomicAPIProvider.getInstance();
    }

    /**
     * 指定アイテムの現在価格を取得する。
     * APIが利用不可の場合はフォールバック価格を返す。
     *
     * @param itemId アイテムID（例: "minecraft:diamond"）
     * @return 価格情報
     */
    public PriceResult getPrice(String itemId) {
        // APIから価格取得を試みる
        Optional<BigDecimal> apiPrice = apiProvider.getAPI()
            .flatMap(api -> api.getCurrentPrice(itemId));

        if (apiPrice.isPresent()) {
            return new PriceResult(apiPrice.get(), true, "live");
        }

        // フォールバック価格
        BigDecimal fallbackPrice = DEFAULT_PRICES.getOrDefault(itemId, new BigDecimal("1"));
        return new PriceResult(fallbackPrice, false, "fallback");
    }

    /**
     * 複数アイテムの価格を一括取得する。
     */
    public Map<String, PriceResult> getPrices(List<String> itemIds) {
        Map<String, PriceResult> results = new HashMap<>();
        for (String itemId : itemIds) {
            results.put(itemId, getPrice(itemId));
        }
        return results;
    }

    /**
     * APIが利用可能かどうか。
     */
    public boolean isAPIAvailable() {
        return apiProvider.isAvailable();
    }

    /**
     * デフォルト価格を追加する（拡張用）。
     */
    public static void addDefaultPrice(String itemId, BigDecimal price) {
        DEFAULT_PRICES.put(itemId, price);
    }

    /**
     * 価格取得結果を表すクラス。
     */
    public static class PriceResult {
        public final BigDecimal price;
        public final boolean isLive;
        public final String source;

        public PriceResult(BigDecimal price, boolean isLive, String source) {
            this.price = price;
            this.isLive = isLive;
            this.source = source;
        }

        @Override
        public String toString() {
            return "PriceResult{price=" + price + ", isLive=" + isLive + ", source='" + source + "'}";
        }
    }
}
