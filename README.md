# Warehouse Inventory Manager

A small Java inventory app built around retail data. It stores the same products and transactions in three different data structures (a hash map, an AVL tree and a sorted array), plus an optimized combination of two of them, then times each operation so the structures can be compared.

By George, Ansh and Preet.

## Requirements

- Java (JDK) 11 or newer. Tested on Java 21.
- No other libraries. The dataset is already in the repo.

Check your version with `java -version`.

## Run the app

```
git clone https://github.com/georgeklv/warehouse-manager.git
cd warehouse-manager
javac *.java
java Main
```

Run these from the repo folder, so the program can find `data/online_retail.csv`.

The app asks two questions, then shows a menu:

1. **Which data:** `1` for the transaction log (528,341 invoice lines) or `2` for the product log (3,926 products with simulated stock).
2. **Which structure:** `1` Hash Map, `2` AVL Tree, `3` Sorted Array, `4` Optimized (Hash Map + AVL Tree).
3. **Menu:** look up, change stock (or quantity, for the transaction log), range, low stock (or low quantity) report, delete, count. Every operation prints how long it took. `0` quits.

### Sample session (transaction log, AVL tree)

```
Which data would you like to use?
  1. Transaction log   (~530,000 invoice lines)
  2. Product log       (~4,000 products)
> 1

Which data structure would you like to test?
  ...
> 2

Great choice! Loading...
Inserted 528341 lines in 196.181 ms

--------------------- MENU ---------------------
  ...
  3. Transactions in a code range
  ...
> 3

From code: 536365-
To code: 536365-Z
7 results:
    StockCode: 536365-21730, Description: GLASS STAR FROSTED T-LIGHT HOLDER, Stock: 6
    StockCode: 536365-22752, Description: SET 7 BABUSHKA NESTING BOXES, Stock: 2
    ...
Time: 0.011 ms
```

Exact times depend on your machine.

### Codes to try

| Data | Look up / change / delete | Range (from, to) | Low stock / quantity below |
|---|---|---|---|
| Transaction log | `536365-85123A` | `536365-` to `536365-Z` (one whole invoice) | `-1000` |
| Product log | `85123A` | `22720` to `22729` | `5` |

## Run the benchmark

```
javac *.java
java Benchmark
```

It takes about a minute. It times insert, get, range, low stock and delete for every structure at 1k, 10k, 100k and 500k invoice lines, and prints the median of 5 runs per operation in microseconds. The tables are tab-separated, so they paste straight into a spreadsheet.

Close other heavy programs first, since they slow down the timings.

## Files

| File | What it is |
|---|---|
| `Main.java` | Loads the CSV, builds the products, runs the menu |
| `Benchmark.java` | Times every structure at each size |
| `ProductIndex.java` | The interface every structure implements |
| `HashMapIndex.java` | Hash map version (`java.util.HashMap`) |
| `AVLIndex.java` | AVL tree version |
| `SortedArrayIndex.java` | Sorted array version (binary search) |
| `OptimizedIndex.java` | Hash map for lookups + AVL tree for range queries |
| `Product.java`, `Transaction.java` | One product, and one row of the CSV |
| `data/online_retail.csv` | The dataset |
|`report.pdf` | The Final Project Report for CIS 350 |

## Data

**Online Retail**, by Daqing Chen, UCI Machine Learning Repository: https://archive.ics.uci.edu/dataset/352/online+retail (DOI 10.24432/C5BW33), licensed [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). It's every sale of a UK online gift shop from Dec 2010 to Dec 2011, converted from `.xlsx` to CSV with no rows changed. See `data/SOURCE.md`.

### extra details:
- Rows whose stock code doesn't start with a digit (postage, fees, manual adjustments) are skipped, leaving 538,914 rows.
- The dataset has no stock levels, so **starting stock in the product log is simulated**: units sold over the year plus a random 0–200 (fixed seed) and every sale is then replayed as a stock change.
