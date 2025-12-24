# Piggle Shop 開発ドキュメント

このドキュメントは Piggle Shop プロジェクトの技術的な概要、仕様、進捗状況を一元的に管理します。

## プロジェクト仕様書 (Specifications)

### 概要
**Piggle Shop** は、MochiMobileOS (MMOS) 上で動作する **Web技術ベースの総合ECアプリケーション** です。「Amazonのように何でも買える」をコンセプトに、Minecraftサーバー内の経済活動をスマートに統合します。

### 主要機能
- **商品カタログ**: Minecraft内のほぼ全てのアイテムを網羅。
- **動的価格設定**: `AutoEconomicManagementMod` と連携し、AIが算出したリアルタイムの時価で販売。
- **キャッシュレス決済**: 電子マネーアプリ `MoyMoy` と Intent 連携し、スマートな決済を実現。
- **即時納品**: 購入完了後、即座にプレイヤーのインベントリにアイテムを転送。

### 技術スタック
- **プラットフォーム**: MochiMobileOS (Forge依存型外部アプリケーション)
- **UI/UX**: HTML5 / CSS3 / JavaScript (Chromium Embedded Framework 経由)
- **バックエンド**: Java (MMOS仮想ネットワーク上の HTTP Server)
- **API連携**:
  - 価格取得: `AutoEconomicAPI` (AutoEconomicManagementMod)
  - 決済: `Intent API` (MoyMoy)
  - アイテム付与: `Forge Inventory API`

## 現在の仕様 (Current Status)

### 1. アプリケーション形態
- MMOSの `IApplication` インターフェースを実装したJavaアプリ。
- 画面は `WebScreen` を使用してHTMLベースのUIを表示。

### 2. プロジェクト構成
```
src/main/java/jp/houlab/mochidsuki/piggleshop/
├── PiggleshopMain.java           # Forge MODメインクラス、MMOS/サーバー登録
├── PiggleShopApp.java            # IApplication実装
├── api/
│   └── AutoEconomicAPIProvider.java  # AutoEconomicAPI連携
├── service/
│   ├── PriceService.java         # 価格取得サービス
│   └── TransactionService.java   # 取引記録サービス
├── server/
│   └── PiggleShopApiServer.java  # 仮想HTTPサーバー（2-piggleshop）
└── util/
    └── JsonUtil.java             # JSON処理ユーティリティ

src/main/resources/assets/piggleshop/
└── ui/
    └── index.html                # WebUI エントリーポイント
```

### 3. 依存関係
- `libs/mochimobileos-1.1-SNAPSHOT.jar` - MMOSライブラリ
- `libs/autoeconomicmanagementmod-common.jar` - AutoEconomicAPI（compileOnly）

### 4. APIエンドポイント（PiggleShopApiServer）
| メソッド | パス | 説明 |
|---------|------|------|
| GET | `/api/price/{itemId}` | 単一アイテム価格取得 |
| GET | `/api/prices?items=...` | 複数アイテム価格一括取得 |
| GET | `/api/status` | APIステータス確認 |
| POST | `/api/purchase` | 購入処理（取引記録） |

IPvMアドレス: `http://2-piggleshop/`

## 問題 (Issues)
- **MoyMoy APIの未確定**: `MoyMoy` アプリが開発中のため、決済Intentの正確な仕様が未確定（当面はモックで対応予定）。
- **商品リストのフィルタリング**: 全アイテムを対象にするとUIが重くなる可能性があるため、カテゴリ分けと検索ロジックの最適化が必要。
- **インベントリ満杯時の処理**: Amazonの「置き配」のように、足元にドロップする処理の実装が必要。

## TODO
- [x] **プロジェクト初期化**
  - [x] `build.gradle` の構成と依存関係の設定（MMOS, AutoEconomicMod）。
  - [x] MMOS `IApplication` インターフェースの実装。
  - [x] `ModAppRegistry` でのアプリ登録。
- [x] **バックエンド(Java)実装**
  - [x] `AutoEconomicAPI` を利用した価格取得サービスの作成（`PriceService`）。
  - [x] 取引記録サービスの作成（`TransactionService`）。
  - [x] 仮想HTTPサーバーの実装（`PiggleShopApiServer`）。
  - [ ] アイテム納品（Inventory操作）クラスの作成。
- [ ] **フロントエンド(Web)実装**
  - [ ] モダンなECサイト風のUIデザイン（Gemini担当）。
  - [ ] 商品検索・カテゴリフィルタリング機能。
  - [ ] JavaScript APIクライアントの実装。
- [ ] **外部連携**
  - [ ] `MockMoyMoyApp` (テスト用決済アプリ) の作成。
  - [ ] 決済完了後のコールバック処理の実装。
