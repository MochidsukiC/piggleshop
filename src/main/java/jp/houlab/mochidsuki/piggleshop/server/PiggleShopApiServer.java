package jp.houlab.mochidsuki.piggleshop.server;

import jp.houlab.mochidsuki.piggleshop.service.PriceService;
import jp.houlab.mochidsuki.piggleshop.service.TransactionService;
import jp.houlab.mochidsuki.piggleshop.util.JsonUtil;
import jp.moyashi.phoneos.server.network.VirtualHttpRequest;
import jp.moyashi.phoneos.server.network.VirtualHttpResponse;
import jp.moyashi.phoneos.server.network.VirtualHttpServer;

import java.math.BigDecimal;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * PiggleShopのバックエンドAPIサーバー。
 * WebScreenからのリクエストを処理する。
 *
 * IPvMアドレス: 2-piggleshop
 *
 * エンドポイント:
 * - GET /api/price/{itemId} - 単一アイテム価格取得
 * - GET /api/prices?items=... - 複数アイテム価格一括取得
 * - GET /api/status - APIステータス確認
 * - POST /api/purchase - 購入処理（取引記録）
 */
public class PiggleShopApiServer implements VirtualHttpServer {

    public static final String SERVER_ID = "piggleshop";

    private final PriceService priceService;
    private final TransactionService transactionService;

    public PiggleShopApiServer() {
        this.priceService = new PriceService();
        this.transactionService = new TransactionService(priceService);
    }

    @Override
    public String getServerId() {
        return SERVER_ID;
    }

    @Override
    public VirtualHttpResponse handleRequest(VirtualHttpRequest request) {
        String path = request.getPath();
        String method = request.getMethod();

        System.out.println("[PiggleShopApi] " + method + " " + path);

        try {
            // パスからクエリパラメータを分離
            String queryString = "";
            if (path.contains("?")) {
                int idx = path.indexOf("?");
                queryString = path.substring(idx + 1);
                path = path.substring(0, idx);
            }

            // ルーティング
            if (path.startsWith("/api/price/")) {
                return handleGetPrice(path);
            } else if ("/api/prices".equals(path)) {
                return handleGetPrices(queryString);
            } else if ("/api/status".equals(path)) {
                return handleStatus();
            } else if ("/api/purchase".equals(path) && "POST".equals(method)) {
                return handlePurchase(request);
            } else {
                return VirtualHttpResponse.notFound();
            }
        } catch (Exception e) {
            System.err.println("[PiggleShopApi] Error: " + e.getMessage());
            e.printStackTrace();
            return VirtualHttpResponse.error(e.getMessage());
        }
    }

    /**
     * GET /api/price/{itemId}
     * 単一アイテムの価格取得
     */
    private VirtualHttpResponse handleGetPrice(String path) {
        String itemId = path.substring("/api/price/".length());

        // URLデコード
        itemId = URLDecoder.decode(itemId, StandardCharsets.UTF_8);

        PriceService.PriceResult result = priceService.getPrice(itemId);

        Map<String, Object> response = new HashMap<>();
        response.put("itemId", itemId);
        response.put("price", result.price.toString());
        response.put("isLive", result.isLive);
        response.put("source", result.source);

        return VirtualHttpResponse.json(JsonUtil.toJson(response));
    }

    /**
     * GET /api/prices?items=minecraft:diamond,minecraft:iron_ingot
     * 複数アイテムの価格一括取得
     */
    private VirtualHttpResponse handleGetPrices(String queryString) {
        Map<String, String> params = parseQueryString(queryString);
        String itemsParam = params.getOrDefault("items", "");

        List<String> itemIds = Arrays.stream(itemsParam.split(","))
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .collect(Collectors.toList());

        Map<String, Object> prices = new HashMap<>();

        for (String itemId : itemIds) {
            PriceService.PriceResult result = priceService.getPrice(itemId);
            Map<String, Object> priceInfo = new HashMap<>();
            priceInfo.put("price", result.price.toString());
            priceInfo.put("isLive", result.isLive);
            priceInfo.put("source", result.source);
            prices.put(itemId, priceInfo);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("prices", prices);
        response.put("apiAvailable", priceService.isAPIAvailable());

        return VirtualHttpResponse.json(JsonUtil.toJson(response));
    }

    /**
     * GET /api/status
     * APIステータス確認
     */
    private VirtualHttpResponse handleStatus() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "ok");
        response.put("apiAvailable", priceService.isAPIAvailable());
        response.put("timestamp", System.currentTimeMillis());
        response.put("version", "1.0.0");

        return VirtualHttpResponse.json(JsonUtil.toJson(response));
    }

    /**
     * POST /api/purchase
     * 購入処理（取引記録）
     */
    private VirtualHttpResponse handlePurchase(VirtualHttpRequest request) {
        // リクエストボディをパース
        Map<String, Object> body = JsonUtil.fromJson(request.getBody());

        String buyerUuid = (String) body.get("buyerUuid");
        String itemId = (String) body.get("itemId");

        // 数値の型変換
        int quantity;
        Object qtyObj = body.get("quantity");
        if (qtyObj instanceof Long) {
            quantity = ((Long) qtyObj).intValue();
        } else if (qtyObj instanceof Integer) {
            quantity = (Integer) qtyObj;
        } else {
            quantity = Integer.parseInt(qtyObj.toString());
        }

        BigDecimal unitPrice = new BigDecimal(body.get("unitPrice").toString());

        // 取引記録
        boolean transactionRecorded = transactionService.recordPurchase(
            buyerUuid, itemId, quantity, unitPrice
        );

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("transactionRecorded", transactionRecorded);
        response.put("itemId", itemId);
        response.put("quantity", quantity);
        response.put("totalPrice", unitPrice.multiply(BigDecimal.valueOf(quantity)).toString());

        return VirtualHttpResponse.json(JsonUtil.toJson(response));
    }

    /**
     * クエリ文字列をパースする。
     */
    private Map<String, String> parseQueryString(String queryString) {
        Map<String, String> params = new HashMap<>();
        if (queryString == null || queryString.isEmpty()) {
            return params;
        }
        for (String pair : queryString.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                params.put(kv[0], URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            } else if (kv.length == 1) {
                params.put(kv[0], "");
            }
        }
        return params;
    }

    @Override
    public String getDescription() {
        return "PiggleShop API Server (2-" + SERVER_ID + ")";
    }
}
