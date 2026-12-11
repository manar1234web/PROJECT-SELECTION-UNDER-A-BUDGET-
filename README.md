#  Selection Under a Budget 
(0/1 Knapsack: Greedy vs. Dynamic Programming)

##  Overview
A comparative algorithm design and analysis project in **Java** (`KnapsackProject.java`) that models **project selection under a limited budget** as the classic **0/1 Knapsack** problem. Each candidate project `i` has a cost `c_i` and an expected profit `p_i`, and must be either funded completely or skipped (`0` or `1`) to maximize total profit within a fixed budget `W`.

The project implements, verifies, and benchmarks two core algorithmic paradigms:
* **Greedy Algorithm (Profit-to-Cost Ratio):** A fast heuristic sorting projects by `profit / cost` in descending order.
* **Dynamic Programming (DP):** An exact optimization approach with full traceback for project recovery and an `O(W)` space-optimized variant for large-scale benchmarks.

---

##  Key Features & Implementations
* **Ratio-Based Greedy Solver (`greedy` & `greedyValue`):** Sorts projects in descending order of profit-to-cost ratio (`profit / cost`) in `O(n log n)` time and `O(n)` space, paired with a value-only variant (`greedyValue`) for fair runtime benchmarking without list allocation.
* **Exact Dynamic Programming with Traceback (`dp`):** Builds a 2D DP table `T[n + 1][W + 1]` in `O(n * W)` time and space, then backtracks from `(n, W)` to reconstruct the exact set of selected projects.
* **Memory-Saving Dynamic Programming (`dpValueOnly`):** Uses a 1D array `best[W + 1]` iterating backward from `W` down to `cost`, reducing space complexity from `O(n * W)` to `O(W)` (avoiding ~4 GB memory allocation when `n = 10,000` and `W = 100,000`).
* **Exhaustive Brute-Force Verifier (`brute`):** Enumerates all `2^n` subsets on small instances (`n = 12`) to validate 100% optimality of the DP implementation.
* **JVM Warm-Up & Median Benchmarking:** Runs global JIT warm-ups (30 iterations) and per-input warm-ups (5 iterations), taking the median of 15 timed runs (`System.nanoTime()`) to eliminate garbage collection spikes.

---

##  Complexity Analysis (Table 4.1)

Greedy is fast (`O(n log n)`) and uses `O(n)` space but is not optimal, whereas DP guarantees optimality in `O(n * W)` time with `O(n * W)` or `O(W)` space, and Brute force is optimal but exponential in `n`.

| Method | Time | Space | Optimal? |
| :--- | :---: | :---: | :---: |
| **Greedy** | `O(n log n)` | `O(n)` | No |
| **DP (full table)** | `O(n * W)` | `O(n * W)` | Yes |
| **DP (value only)** | `O(n * W)` | `O(W)` | Yes |
| **Brute force** | `O(2^n * n)` | `O(1)` | Yes |

---

##  Algorithm Design & Core Implementation

### Greedy Algorithm Pseudocode (`Greedy(projects, W)`)
Computes `profit / cost` for every project, sorts projects in descending order of ratio, and greedily funds each project that fits within the remaining budget without revisiting earlier decisions.

![Greedy Pseudocode](Report.png)

### Dynamic Programming Pseudocode & Traceback (`DP(projects, W)`)
Defines the bottom-up recurrence `T[i][w] = max(T[i-1][w], T[i-1][w - cost[i]] + profit[i])` with base case `T[0][0..W] = 0`, followed by backward traceback from `(n, W)` to recover the selected projects.

![Dynamic Programming Pseudocode](Report%20(1).png)

### Greedy Java Implementation (`greedy` & `greedyValue`)
Shows the core logic of the ratio-based Greedy solver (`greedy`), which clones and sorts projects in descending order of `profit / cost` and selects non-overlapping fits within the budget in `O(n log n)` time and `O(n)` space, alongside `greedyValue` used for fair runtime benchmarking without list allocation.

![Greedy Java Implementation](Report%20(2).png)

### Dynamic Programming Java Implementation (`dp` & `dpValueOnly`)
Shows the core logic of the exact Dynamic Programming solver (`dp`) with 2D table construction and backward traceback to recover chosen projects in `O(n * W)` time and space, paired with the space-optimized `dpValueOnly` variant using a 1D array in `O(W)` space for large-scale benchmarks.

![Dynamic Programming Java Implementation](Report%20(3).png)

### Full Source Code
* **Run & View Complete Java Code on JDoodle:** [KnapsackProject on JDoodle](https://www.jdoodle.com/ia/j72y-cp47-devv)

---

##  Demo, Verification & Experimental Results

### 1. Three-Project Demo (`W = 50`)
On the three-project demo (`A`: cost 10, profit 60, ratio 6.0; `B`: cost 20, profit 100, ratio 5.0; `C`: cost 30, profit 120, ratio 4.0) with budget `W = 50`, Greedy selects `A` and `B` (`cost = 30`, `profit = 160`, leaving 20 units unused — about 27% below optimum), whereas DP with traceback selects `B` and `C` (`cost = 50`, `profit = 220`), achieving the optimal profit.

![Demo Output Budget 50](Report%20(4).png)

### 2. Worked DP Table & Traceback Example (`W = 50` — Table 2.2.1)
Optimal profit = `220` (`T[3][50]`). Traceback selects `C (30, 120)` then `B (20, 100)` → Selected: `B & C` (`cost = 50`, `profit = 220`).

| `T[i][w]` | `0` | `10` | `20` | `30` | `40` | `50` |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| **`i = 0`** | 0 | 0 | 0 | 0 | 0 | 0 |
| **`i = 1 (A)`** | 0 | 60 | 60 | 60 | 60 | 60 |
| **`i = 2 (B)`** | 0 | 60 | 100 | 160 | 160 | 160 |
| **`i = 3 (C)`** | 0 | 60 | 100 | 160 | 180 | 220 |

### 3. Correctness Verification (300 Random Tests, `n = 12`)
Across 300 random test cases (`n = 12`, costs in `[1, 100]`, profits in `[1, 500]`, budget `W` in `[50, 349]`), `dp()` matched the brute-force optimum in **300 / 300 (100%)** cases, value-only variants matched full versions in **300 / 300 (100%)** cases, and Greedy was suboptimal in **123 / 300 (41.0%)** tests.

![Correctness Check Output](Report%20(6).png)

---

### 4. Experiment 1 — Scaling Project Count `n` (`Budget = 10 * n` — Table 5.2)

Greedy takes `0.008–1.275 ms` across `n` from 100 to 10,000, while DP rises to `112.494 ms`. From `n = 5,000` to `10,000` the work grows 4 times and the time about 3.9 times, matching the quadratic prediction. Greedy is not monotonic: at `n = 5,000` (`0.741 ms`) it is faster than at `n = 2,000` (`1.081 ms`), likely because of measurement noise.

| `n` | Budget | Greedy (ms) | DP (ms) | Greedy Profit | DP Profit |
| :---: | :---: | :---: | :---: | :---: | :---: |
| 100 | 1,000 | 0.008 | 0.01 | 12,163 | 12,163 |
| 500 | 5,000 | 0.267 | 0.344 | 63,221 | 63,231 |
| 1,000 | 10,000 | 0.543 | 1.146 | 128,878 | 128,901 |
| 2,000 | 20,000 | 1.081 | 4.537 | 258,691 | 258,691 |
| 5,000 | 50,000 | 0.741 | 28.915 | 648,537 | 648,547 |
| 10,000 | 100,000 | 1.275 | 112.494 | 1,277,283 | 1,277,287 |

#### Experiment 1 — Console Output
Console output for varying `n` with `Budget = 10 * n` (median of 15 runs), showing runtimes and total profits.

![Experiment 1 Console Output](Report%20(8).png)

#### Experiment 1 — Execution Time vs. `n` (Linear & Log Scale)
Greedy stays under `1.3 ms` while DP rises up to `112.494 ms` as `n` increases (`W = 10n`, ~88x slower at `n = 10,000`).

![Experiment 1 Execution Time Graph](Report%20(7).png)

---

### 5. Experiment 2 — Scaling Budget `W` (`n = 1,000` — Table 5.3)

Greedy stays between `0.074` and `0.100 ms` regardless of the budget, while DP scales linearly up to `58.048 ms` at `W = 500,000`.

| `n` | Budget | Greedy (ms) | DP (ms) | Greedy Profit | DP Profit |
| :---: | :---: | :---: | :---: | :---: | :---: |
| 1,000 | 1,000 | 0.081 | 0.114 | 39,493 | 39,567 |
| 1,000 | 5,000 | 0.074 | 0.486 | 88,230 | 88,260 |
| 1,000 | 10,000 | 0.078 | 1.137 | 124,528 | 124,567 |
| 1,000 | 50,000 | 0.08 | 5.621 | 249,997 | 250,000 |
| 1,000 | 100,000 | 0.077 | 11.377 | 250,084 | 250,084 |
| 1,000 | 500,000 | 0.1 | 58.048 | 250,084 | 250,084 |

#### Experiment 2 — Execution Time vs. Budget `W` (Linear & Log Scale)
Greedy stays between `0.074` and `0.100 ms` regardless of the budget, while DP scales linearly up to `58.048 ms` at `W = 500,000` (~580x slower than Greedy).

![Experiment 2 Execution Time Graph](Report%20(9).png)

---

### 6. Profit Gap & Solution Quality Analysis

#### Greedy Profit Gap vs. DP Optimum (Experiments 1 & 2)
Greedy profit gaps stay very small on large random inputs (up to **0.187%** / gap `74` at `W = 1,000` in Experiment 2, and **0.018%** / gap `23` at `n = 1,000` in Experiment 1), dropping to **0.000%** once `W >= 100,000` covers all profitable projects.

![Greedy Profit Gap Graph](Report%20(10).png)

---

##  Conclusions & Recommendations
* **Choose Greedy (`O(n log n)`):** Ideal when speed and low memory matter most and small profit gaps on large inputs are acceptable.
* **Choose Dynamic Programming (`O(n * W)`):** Ideal when exact optimal selection is needed and `n * W` is manageable; use `dpValueOnly` (`O(W)` space) when only the maximum profit is required for large budgets.
* **Practical Trade-off:** On small or tight budgets (`n = 3` or `n = 12`), skipping one large project can waste significant budget capacity, whereas on large random instances with many small projects, Greedy closely tracks the DP optimum.

---

##  Team Members (Group 10 — Shaqra University)
* **Abrar Ibrahim** — Greedy algorithm: design, pseudocode, Java implementation and analysis
* **Manar Alsubaihi** — Dynamic Programming: design, pseudocode, Java implementation and analysis
* **Elan Almajmaj** — Experiments, tables and graphs, correctness testing
