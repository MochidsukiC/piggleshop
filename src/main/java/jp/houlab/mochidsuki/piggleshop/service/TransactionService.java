package jp.houlab.mochidsuki.piggleshop.service;

import jp.houlab.mochidsuki.autoeconomicmanagementmod.common.db.entity.TransactionLogs;
import jp.houlab.mochidsuki.piggleshop.api.AutoEconomicAPIProvider;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 取引記録サービス。
 * 購入完了時にAutoEconomicManagementModに取引を記録。
 */
public class TransactionService {

    private final AutoEconomicAPIProvider apiProvider;
    private final PriceService priceService;

    /** ショップのUUID（売り手として記録） */
    public static final String SELLER_UUID = "PIGGLE-SHOP-NPC";

    /** 取引タイプ */
    public static final String TRANSACTION_TYPE = "SHOP";

    public TransactionService(PriceService priceService) {
        this.apiProvider = AutoEconomicAPIProvider.getInstance();
        this.priceService = priceService;
    }

    /**
     * 購入取引を記録する。
     *
     * @param buyerUuid 購入者のUUID
     * @param itemId アイテムID
     * @param quantity 数量
     * @param unitPrice 単価
     * @return 記録成功した場合true
     */
    public boolean recordPurchase(String buyerUuid, String itemId, int quantity, BigDecimal unitPrice) {
        return apiProvider.getAPI().map(api -> {
            try {
                TransactionLogs transaction = buildTransaction(
                    buyerUuid, itemId, quantity, unitPrice
                );
                boolean success = api.addTransaction(transaction);
                if (success) {
                    System.out.println("[PiggleShop] Transaction recorded: " +
                        itemId + " x" + quantity + " @ " + unitPrice);
                }
                return success;
            } catch (Exception e) {
                System.err.println("[PiggleShop] Failed to record transaction: " + e.getMessage());
                return false;
            }
        }).orElseGet(() -> {
            System.out.println("[PiggleShop] Transaction not recorded (API unavailable): " +
                itemId + " x" + quantity);
            return false;
        });
    }

    /**
     * TransactionLogsエンティティを構築する。
     */
    private TransactionLogs buildTransaction(
            String buyerUuid, String itemId, int quantity, BigDecimal unitPrice) {

        TransactionLogs transaction = new TransactionLogs();
        transaction.setTransactionId(UUID.randomUUID().toString());
        transaction.setTimestamp(LocalDateTime.now());
        transaction.setItemId(itemId);
        transaction.setItemNbtHash(null); // 通常アイテムはNBTなし
        transaction.setQuantity(quantity);
        transaction.setUnitPrice(unitPrice);
        transaction.setSellerUuid(SELLER_UUID);
        transaction.setBuyerUuid(buyerUuid);
        transaction.setTransactionType(TRANSACTION_TYPE);

        // サーバー基準価格（現在のAPI価格）
        PriceService.PriceResult priceResult = priceService.getPrice(itemId);
        transaction.setServerStandardPrice(priceResult.price);

        return transaction;
    }

    /**
     * APIが利用可能かどうか。
     */
    public boolean isAPIAvailable() {
        return apiProvider.isAvailable();
    }
}
