# Calculator

採用 Command Pattern 實作、支援 Undo / Redo 的計算機模組，屬於 `liyong-lucky-draw` 的附屬模組。

## 概述
- 將運算封裝為 Command 物件，讓狀態轉移明確且可還原。
- 維護 Undo 與 Redo 歷史紀錄，支援前後步進操作。

## 使用與測試
- 測試（在 repo 根目錄執行）：`mvn -pl amway-calculator test`
- 執行：`mvn -pl amway-calculator compile` 後 `java -cp amway-calculator/target/classes com.liyong.calculator.CalculatorStarter`，輸入如 `123+134`，支援 `/undo`、`/redo`、`/clear`、`/exit`。
- 涵蓋基本運算、邊界條件（例如除以零）與 Undo / Redo 堆疊行為。

## 設計重點
- 維持運算可預期，避免在目標計算機狀態之外產生副作用。
- 在執行 Undo 後若進行新運算，清空 Redo 紀錄。