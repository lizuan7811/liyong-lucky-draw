# liyong-lucky-draw

Java 後端練習專案，包含兩個模組：電商轉盤抽獎 REST API（Spring Boot + PostgreSQL + JWT），以及 Command Pattern 計算機（undo / redo）。核心練習主題是**高併發下的一致性**：防超抽、防重複抽、額度扣減。

> 個人練習專案（原為 take-home assignment），不是正式上線系統。未使用 Redis；水平擴展僅止於 stateless 設計，未做 DDD 重構。

## 模組

| 模組 | 內容 |
|---|---|
| `amway-luckydraw` | 抽獎 API：3 種獎品各有庫存與中獎機率（含銘謝惠顧合計 100%），支援單次／多次抽獎、防重複、防超抽、每人次數上限、獎品動態配置、JWT 權限分級（USER / ADMIN） |
| `amway-calculator` | CLI 計算機：Command Pattern + Factory，undo / redo 雙堆疊，BigDecimal 精度至小數第六位 |

## 架構分層（抽獎模組）

```
controller   REST API、request/response DTO、參數驗證
service      抽獎主流程：冪等重放、額度與庫存扣減、機率抽選
database     JPA entity 與 repository（含條件更新 query）
config       Spring Security + JWT、OpenAPI、dev seed
filter       JWT 認證 filter
handler      全域例外處理
```

## 關鍵設計決策與取捨

- **防超抽靠條件更新，不靠先查再改**：扣庫存用 `UPDATE ... SET stock_remaining = stock_remaining - 1 WHERE stock_remaining > 0`，影響 0 列即代表抽完、落入銘謝惠顧。check-then-act 在併發下會超賣，原子條件更新不會。
- **防重複抽靠冪等 key**：`draw_records` 以 `(user_id, event_id, idempotency_key, draw_index)` unique 約束保證同一請求重送回傳原結果、不重複扣次數；批次抽獎以 draw_index 區分每一抽。
- **機率用萬分比整數**（`probability_bp`）：避免浮點誤差；三獎品總和 ≤ 10000，剩餘即銘謝惠顧；獎品抽完後其機率落入銘謝惠顧，不重新分配。
- **一致性來源是 PostgreSQL 交易**：扣額度、扣庫存、寫紀錄在同一交易完成。未引入 Redis——在這個規模下 DB 交易已足夠，少一個元件少一份一致性風險。
- **stateless**：不保存 session，狀態全在 DB，JWT 驗證，可水平擴展（本機以 RKE2 驗證，外部可用下方 docker compose）。

## 怎麼跑

前置：JDK 21、Docker（或本機 PostgreSQL + Maven）。

一鍵啟動（DB + app，含 schema 與 seed 資料）：

```bash
docker compose up --build
```

啟動後開啟 `http://localhost:9099/swagger-ui.html`。
測試帳號（僅本機）：`user / user123`（USER）、`admin / admin123`（ADMIN）。

不用 Docker 的跑法見 [amway-luckydraw/README.md](amway-luckydraw/README.md)。

計算機：

```bash
mvn -pl amway-calculator compile
java -cp amway-calculator/target/classes com.liyong.calculator.CalculatorStarter
```

## 怎麼測

```bash
mvn test
```

涵蓋：機率區間落點與邊界、獎品抽完落入銘謝惠顧、次數上限、冪等重送、計算機運算與 undo / redo 堆疊行為。`AmwayLuckydrawApplicationTests.contextLoads` 需要可連線的 PostgreSQL 與環境變數（見 `amway-luckydraw/.env.example`）；CI 執行其餘單元測試。

## 已知限制

- 尚無並發整合測試證明防超抽（目前為 mock 單元測試），列為後續補強。
- 領域模型為傳統分層（entity 為資料載體、規則在 service），未做 DDD 聚合重構。
