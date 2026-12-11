import java.util.*;

/**
 * Project Selection under Budget (0/1 Knapsack)
 * Greedy (profit/cost ratio)  vs  Dynamic Programming
 */
public class KnapsackProject {

    static class Project {
        String name; int cost; int profit; double ratio;
        Project(String n, int c, int p) { name = n; cost = c; profit = p; ratio = (double) p / c; }
    }

    static class Result {
        int totalProfit, totalCost; List<Project> chosen = new ArrayList<>();
    }

    // ---------- Algorithm 1: Greedy by ratio : O(n log n) ----------
    static Result greedy(Project[] ps, int budget) {
        Project[] sorted = ps.clone();
        Arrays.sort(sorted, (a, b) -> Double.compare(b.ratio, a.ratio));
        Result r = new Result();
        for (Project p : sorted) {
            if (r.totalCost + p.cost <= budget) {
                r.chosen.add(p); r.totalCost += p.cost; r.totalProfit += p.profit;
            }
        }
        return r;
    }

    // Greedy, value only (same work as greedy() but no list building) -> fair timing vs dpValueOnly
    static int greedyValue(Project[] ps, int budget) {
        Project[] sorted = ps.clone();
        Arrays.sort(sorted, (a, b) -> Double.compare(b.ratio, a.ratio));
        int cost = 0, profit = 0;
        for (Project p : sorted)
            if (cost + p.cost <= budget) { cost += p.cost; profit += p.profit; }
        return profit;
    }

    // ---------- Algorithm 2: DP (with reconstruction) : O(n*W) time and space ----------
    static Result dp(Project[] ps, int budget) {
        int n = ps.length;
        int[][] T = new int[n + 1][budget + 1];
        for (int i = 1; i <= n; i++) {
            int c = ps[i - 1].cost, p = ps[i - 1].profit;
            for (int w = 0; w <= budget; w++) {
                T[i][w] = T[i - 1][w];
                if (c <= w && T[i - 1][w - c] + p > T[i][w])
                    T[i][w] = T[i - 1][w - c] + p;
            }
        }
        Result r = new Result();
        int w = budget;
        for (int i = n; i >= 1; i--) {
            if (T[i][w] != T[i - 1][w]) {      // project i was taken
                r.chosen.add(ps[i - 1]);
                r.totalCost += ps[i - 1].cost;
                r.totalProfit += ps[i - 1].profit;
                w -= ps[i - 1].cost;
            }
        }
        return r;
    }

    // DP value only, O(W) space (used for large benchmarks)
    static int dpValueOnly(Project[] ps, int budget) {
        int[] best = new int[budget + 1];
        for (Project p : ps)
            for (int w = budget; w >= p.cost; w--)
                best[w] = Math.max(best[w], best[w - p.cost] + p.profit);
        return best[budget];
    }

    // Brute force (only to verify correctness on small n)
    static int brute(Project[] ps, int budget) {
        int n = ps.length, best = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            int c = 0, p = 0;
            for (int i = 0; i < n; i++)
                if ((mask & (1 << i)) != 0) { c += ps[i].cost; p += ps[i].profit; }
            if (c <= budget) best = Math.max(best, p);
        }
        return best;
    }

    static void print(String title, Result r) {
        System.out.println(title + ": profit=" + r.totalProfit + ", cost=" + r.totalCost);
        for (Project p : r.chosen)
            System.out.println("   - " + p.name + " (cost=" + p.cost + ", profit=" + p.profit + ")");
    }

    static Project[] randomProjects(int n, Random rnd) {
        Project[] ps = new Project[n];
        for (int i = 0; i < n; i++)
            ps[i] = new Project("P" + (i + 1), 1 + rnd.nextInt(100), 1 + rnd.nextInt(500));
        return ps;
    }

    public static void main(String[] args) {
        // ===== 1) Demo: a case where Greedy is NOT optimal =====
        System.out.println("===== Demo (Budget = 50) =====");
        Project[] demo = {
            new Project("A", 10, 60), new Project("B", 20, 100), new Project("C", 30, 120)
        };
        print("Greedy", greedy(demo, 50));
        print("DP    ", dp(demo, 50));

        // ===== 2) Correctness check: DP vs brute force =====
        System.out.println("\n===== Correctness check (DP vs Brute Force) =====");
        Random rnd = new Random(1);
        boolean ok = true, same = true; int greedyWorse = 0;
        for (int t = 0; t < 300; t++) {
            Project[] ps = randomProjects(12, rnd);
            int budget = 50 + rnd.nextInt(300);
            int d = dp(ps, budget).totalProfit, b = brute(ps, budget), g = greedy(ps, budget).totalProfit;
            if (d != b) ok = false;
            // the fast "value only" versions must agree with the full versions
            if (dpValueOnly(ps, budget) != d || greedyValue(ps, budget) != g) same = false;
            if (g < d) greedyWorse++;
        }
        System.out.println("DP always equals optimal: " + ok);
        System.out.println("Value-only versions match full versions: " + same);
        System.out.println("Greedy was suboptimal in " + greedyWorse + " / 300 random tests");

        // ===== 3) Experiments =====
        globalWarmUp();   // warm up the JIT once, before any measurement

        System.out.println("\n===== Experiment 1: vary n, Budget = 10*n  (median of 15 runs) =====");
        header();
        int[] sizes = {100, 500, 1000, 2000, 5000, 10000};
        for (int n : sizes) {
            Project[] ps = randomProjects(n, new Random(n));
            benchmark(ps, 10 * n, n);
        }

        System.out.println("\n===== Experiment 2: n = 1000, vary Budget  (median of 15 runs) =====");
        header();
        Project[] fixed = randomProjects(1000, new Random(7));
        for (int budget : new int[]{1000, 5000, 10000, 50000, 100000, 500000})
            benchmark(fixed, budget, 1000);
    }

    static void header() {
        System.out.printf("%-8s %-10s %-14s %-14s %-12s %-12s%n",
                "n", "Budget", "Greedy(ms)", "DP(ms)", "GreedyProfit", "DPProfit");
    }

    // Run both algorithms on assorted sizes so the JIT compiles them before timing starts
    static void globalWarmUp() {
        Random r = new Random(99);
        long sink = 0;
        for (int k = 0; k < 30; k++) {
            Project[] ps = randomProjects(1000, r);
            sink += greedyValue(ps, 10000) + dpValueOnly(ps, 10000);
        }
        if (sink == 42) System.out.println();   // keeps the JIT from discarding the work
    }

    static void benchmark(Project[] ps, int budget, int n) {
        int runs = 15;
        for (int i = 0; i < 5; i++) { greedyValue(ps, budget); dpValueOnly(ps, budget); }  // warm-up
        long[] g = new long[runs], d = new long[runs];
        int gp = 0, dpv = 0;
        for (int i = 0; i < runs; i++) {
            long s = System.nanoTime();
            gp = greedyValue(ps, budget);
            g[i] = System.nanoTime() - s;
            s = System.nanoTime();
            dpv = dpValueOnly(ps, budget);
            d[i] = System.nanoTime() - s;
        }
        Arrays.sort(g); Arrays.sort(d);                    // median is robust against GC spikes
        System.out.printf("%-8d %-10d %-14.3f %-14.3f %-12d %-12d%n",
                n, budget, g[runs / 2] / 1e6, d[runs / 2] / 1e6, gp, dpv);
    }
}
