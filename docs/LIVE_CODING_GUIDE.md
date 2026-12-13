# Live Coding, Logic & Workflow Guide

This guide prepares you to write the core Fenwick Tree from memory in front of faculty, trace any input on paper, explain the submitted application's exact execution flow, and answer viva follow-ups.

---

## 1. Standalone Practice Program (`practice/Main.java`)

For live coding, use [practice/Main.java](file:///Users/johnson/Downloads/dsa/practice/Main.java) — a minimal, self-contained version with the same 1-based indexing, `long` types, and method names (`add`, `updateSalary`, `prefixSum`, `rangeSum`) as the submitted project.

> **Important:** `practice/Main.java` uses a fixed sample array and assumes valid inputs so you can focus on the algorithm. In the submitted application, all bounds, overflow, and format checks are enforced in [src/FenwickTree.java](file:///Users/johnson/Downloads/dsa/src/FenwickTree.java) (`add`, `updateSalary`, `prefixSum`, `rangeSum`, `getSalary`, and constructor) and [src/Main.java](file:///Users/johnson/Downloads/dsa/src/Main.java) (`readIntInRange`, `readLongInRange`).

Because both `src/Main.java` and `practice/Main.java` define a `Main` class, compile the practice version into its own output directory:
```bash
mkdir -p out-practice
javac -d out-practice practice/Main.java
java -cp out-practice Main
```

---

## 2. Exact Whiteboard Coding Sequence (7 Steps)

Follow this order if asked to write the code from scratch:

### Step 1: Declare `n` and the two `n + 1` arrays
```java
private final int n;
private final long[] salaries;
private final long[] tree;
```
- **Explanation:** `n` is the employee count. Both arrays have length `n + 1` so index `0` is unused and employees live at positions `1..n`.
- **Say while writing:** *"I'll declare two 1-indexed `long` arrays of size `n + 1`—one for exact salaries and one for the Fenwick Tree totals."*

### Step 2: Write `add(int index, long delta)`
```java
public void add(int index, long delta) {
    salaries[index] += delta;
    for (int i = index; i <= n; i += i & -i) {
        tree[i] += delta;
    }
}
```
- **Explanation:** First update `salaries[index]` by `delta`. Then walk upward through every tree cell `i <= n` whose block contains `index` by adding `i & -i` (the lowest set bit).
- **Say while writing:** *"When an employee's salary changes by `delta`, I update the salary array and climb the tree using `i += i & -i` to update every covering block."*

### Step 3: Write `prefixSum(int k)`
```java
public long prefixSum(int k) {
    long sum = 0;
    for (int i = k; i > 0; i -= i & -i) {
        sum += tree[i];
    }
    return sum;
}
```
- **Explanation:** Initialize `sum = 0`. While `i > 0`, add `tree[i]` (which covers `[i - lowbit(i) + 1, i]`) and jump to `i - (i & -i)`. When `k == 0`, the loop skips and returns `0`.
- **Say while writing:** *"To get the prefix sum up to `k`, I accumulate `tree[i]` and strip the lowest set bit with `i -= i & -i` until I reach `0`."*

### Step 4: Write `rangeSum(int left, int right)`
```java
public long rangeSum(int left, int right) {
    return prefixSum(right) - prefixSum(left - 1);
}
```
- **Explanation:** Subtract the sum before `left` (`1..left-1`) from the sum up to `right` (`1..right`) to get the inclusive sum `[left..right]`.
- **Say while writing:** *"An inclusive range sum is simply `prefixSum(right)` minus `prefixSum(left - 1)`."*

### Step 5: Write `updateSalary(int index, long newSalary)`
```java
public void updateSalary(int index, long newSalary) {
    long delta = newSalary - salaries[index];
    add(index, delta);
}
```
- **Explanation:** Compute `delta` using the stored `salaries[index]`, then reuse `add` so both arrays stay in sync.
- **Say while writing:** *"To replace a salary, I compute `delta = newSalary - salaries[index]` and delegate to `add`."*

### Step 6: Write the constructor
```java
public Main(long[] initialSalaries) {
    this.n = initialSalaries.length;
    this.salaries = new long[n + 1];
    this.tree = new long[n + 1];
    for (int i = 0; i < n; i++) {
        add(i + 1, initialSalaries[i]);
    }
}
```
- **Explanation:** Allocate the `n + 1` arrays and insert each initial salary once at 1-based position `i + 1` using `add`, building the tree in $O(n \log n)$ time.
- **Say while writing:** *"In the constructor, I allocate both arrays and insert each starting salary once at position `i + 1` via `add`."*

### Step 7: Write `main` and hand-check the output
```java
public static void main(String[] args) {
    long[] sample = {25000, 30000, 28000, 35000, 32000};
    Main ft = new Main(sample);
    System.out.println("prefixSum(3) = " + ft.prefixSum(3));     // 83000
    System.out.println("rangeSum(2, 4) = " + ft.rangeSum(2, 4)); // 93000
    ft.updateSalary(2, 40000);
    System.out.println("prefixSum(3) = " + ft.prefixSum(3));     // 93000
    System.out.println("rangeSum(2, 4) = " + ft.rangeSum(2, 4)); // 103000
}
```
- **Say while writing:** *"Finally, I test the sample dataset before and after correcting employee 2 from ₹30,000 to ₹40,000."*

### Loop Conditions & Common Pitfalls
- **Why `i <= n` with `+=` in `add`:** Updates move toward larger parent blocks up to `n`. Reversing to `-=` would only touch smaller prefix blocks and miss ancestors like `tree[4]`.
- **Why `i > 0` with `-=` in `prefixSum`:** Queries move toward `0` across disjoint blocks. Reversing to `+=` would walk past `k` toward `n`.
- **Why `add` must NEVER start at index `0`:** `0 & -0` is `0`, so `i += i & -i` becomes `0 + 0 = 0` — an **infinite loop**.

---

## 3. Complete Workflow of the Submitted Application

1. **Startup & Initialization:**
   - `Main.main` prints the banner and calls `Main.initializeDataset(scanner)`.
   - User picks `1` (sample) or `2` (custom). `readIntInRange` / `readLongInRange` validate numbers and bounds.
   - `new FenwickTree(initialSalaries)` validates the array (`1 <= n <= 100,000`, salaries in `[0, 10^12]`), allocates `salaries[n + 1]` and `tree[n + 1]`, and calls `add(i + 1, initialSalaries[i])` for each employee.
   - `Main.runMenuLoop` displays the 6-option menu.
2. **Prefix Query (Menu `2`):**
   - `Main.handlePrefixQuery` reads `k` via `readIntInRange(scanner, ..., 0, n)`.
   - Calls `fenwickTree.prefixSum(k)`, which validates `0 <= k <= n`, walks `i = k; i > 0; i -= i & -i`, sums `tree[i]`, and returns the `long` total.
3. **Range Query (Menu `3`):**
   - `Main.handleRangeQuery` reads `left` and `right` (`1..n`), then calls `fenwickTree.rangeSum(left, right)`.
   - `FenwickTree.rangeSum` validates `1 <= left <= right <= n` and returns `prefixSum(right) - prefixSum(left - 1)`.
4. **Salary Correction (Menu `4`):**
   - `Main.handleSalaryUpdate` reads `index` (`1..n`), calls `fenwickTree.getSalary(index)` to show the old salary, reads `newSalary` (`0..10^12`), and calls `fenwickTree.updateSalary(index, newSalary)`.
   - `FenwickTree.updateSalary` reads `oldSalary = salaries[index]`, computes `delta = newSalary - oldSalary`, and calls `add(index, delta)`.
   - `FenwickTree.add` validates `index` and overflow-safe salary bounds, updates `salaries[index]`, and updates `tree[i]` along `i += i & -i`.
   - Rerunning menu `2` or `3` reads the updated `tree[]` and immediately reflects the new total.
5. **Invalid Input Handling:**
   - Non-numeric input (`Integer.parseInt` / `Long.parseLong` `NumberFormatException`), out-of-range values, or reversed ranges (`left > right` caught in `handleRangeQuery`) print an error message and re-prompt without modifying `salaries[]` or `tree[]`. EOF (`!scanner.hasNextLine()`) exits cleanly.

> **Why `salaries[]` is needed alongside `tree[]`:** `tree[i]` stores a block sum over `[i - lowbit(i) + 1, i]`, not the individual salary at `i`. Keeping `salaries[]` gives $O(1)$ `getSalary(index)` and lets `updateSalary` compute `delta = newSalary - salaries[index]` directly.

---

## 4. Manual Dry Run on Paper

### Understanding `i & -i` (lowbit)
- `lowbit(3)`: `3` in binary is `0011`, `-3` in two's complement is `1101` → `0011 & 1101 = 0001` = **`1`**. So `tree[3]` covers **1** element: `[3, 3]`.
- `lowbit(4)`: `4` in binary is `0100`, `-4` in two's complement is `1100` → `0100 & 1100 = 0100` = **`4`**. So `tree[4]` covers **4** elements: `[1, 4]`.
- **Queries subtract `lowbit(i)`** to jump to the element just before the current block (`3 - 1 = 2`, `2 - 2 = 0`).
- **Updates add `lowbit(i)`** to jump to the next larger block that still encloses `index` (`2 + 2 = 4`, `4 + 4 = 8`).

### A. Tree Construction: `[25000, 30000, 28000, 35000, 32000]`

| Step | Call | Tree Indices Visited | `tree[1..5]` After Step |
| :---: | :--- | :--- | :--- |
| 1 | `add(1, 25000)` | `1 → 2 → 4` (`8 > 5`) | `[25000, 25000, 0, 25000, 0]` |
| 2 | `add(2, 30000)` | `2 → 4` (`8 > 5`) | `[25000, 55000, 0, 55000, 0]` |
| 3 | `add(3, 28000)` | `3 → 4` (`8 > 5`) | `[25000, 55000, 28000, 83000, 0]` |
| 4 | `add(4, 35000)` | `4` (`8 > 5`) | `[25000, 55000, 28000, 118000, 0]` |
| 5 | `add(5, 32000)` | `5` (`6 > 5`) | `[25000, 55000, 28000, 118000, 32000]` |

### B. Tracing `prefixSum(3)` (Before Update)

| Iteration | `i` | `lowbit(i)` | `tree[i]` | Running `sum` | Next `i = i - lowbit(i)` |
| :---: | :---: | :---: | :---: | :---: | :---: |
| 1 | `3` | `1` | `28000` | `28000` | `2` |
| 2 | `2` | `2` | `55000` | `83000` | `0` (stop) |

### C. Tracing `updateSalary(2, 40000)`
- `oldSalary = salaries[2] = 30000`, `newSalary = 40000`, `delta = 40000 - 30000 = +10000`.
- `salaries[2]` becomes `40000`.
- Tree path:
  - `i = 2`: `tree[2] = 55000 + 10000 = 65000`, next `2 + 2 = 4`.
  - `i = 4`: `tree[4] = 118000 + 10000 = 128000`, next `4 + 4 = 8 > 5` (stop).
- Updated `tree[1..5]`: `[25000, 65000, 28000, 128000, 32000]`.

### D. Tracing `rangeSum(2, 4)` (After Update)
- `prefixSum(4)` visits `4` → `tree[4] = 128000`.
- `prefixSum(1)` visits `1` → `tree[1] = 25000`.
- `rangeSum(2, 4) = 128000 - 25000 = 103000`.

### E. Practice Dry Run (Salary Decrease)

**Question:** Given initial salaries `[10000, 20000, 15000, 25000]` ($n = 4$):
1. Write the initial `tree[1..4]`.
2. Perform `updateSalary(3, 5000)` (a salary decrease). Show `delta`, the tree indices visited, and the updated `tree[1..4]`.
3. Compute `rangeSum(2, 4)` after the update.

<details>
<summary><strong>Worked Answer (try on paper before expanding)</strong></summary>

1. **Initial `tree[1..4]`:**
   - `tree[1] = 10000` (`[1..1]`)
   - `tree[2] = 10000 + 20000 = 30000` (`[1..2]`)
   - `tree[3] = 15000` (`[3..3]`)
   - `tree[4] = 10000 + 20000 + 15000 + 25000 = 70000` (`[1..4]`)
   - Result: `[10000, 30000, 15000, 70000]`
2. **`updateSalary(3, 5000)`:**
   - `delta = 5000 - 15000 = -10000`
   - `salaries[3]` becomes `5000`
   - Path: `i = 3` (`tree[3] = 15000 - 10000 = 5000`) → `i = 4` (`tree[4] = 70000 - 10000 = 60000`) → `8 > 4` (stop)
   - Updated `tree[1..4]`: `[10000, 30000, 5000, 60000]`
3. **`rangeSum(2, 4)`:**
   - `prefixSum(4) - prefixSum(1) = 60000 - 10000 = 50000` (check: `20000 + 5000 + 25000 = 50000`).

</details>

---

## 5. Viva Speeches & Follow-Up Answers

### 30-Second Introduction
> "My project is **Employee Salary Prefix Analytics**, Case Study No. 42. It models an HR payroll sequence of up to 100,000 employees using a 1-indexed **Fenwick Tree** in Java 17. It supports $O(\log n)$ prefix sums, inclusive range sums, and single-employee salary corrections, plus $O(1)$ individual lookups, using `long` arithmetic so totals up to $10^{17}$ never overflow."

### 2-Minute Algorithm Explanation
> "A Fenwick Tree stores partial sums in an array `tree` of size `n + 1`, where `tree[i]` holds the sum of `lowbit(i)` elements ending at `i`, and `lowbit(i)` is computed in one bitwise step as `i & -i`. To answer `prefixSum(k)`, we start at `k`, add `tree[i]`, and subtract `lowbit(i)` until `i` reaches `0`, which partitions `[1..k]` into disjoint blocks in $O(\log n)$ time. Range sums reuse two prefix queries: `prefixSum(right) - prefixSum(left - 1)`. For a salary replacement, we also keep a `salaries` array so we can compute `delta = newSalary - salaries[index]` in $O(1)$ time and propagate `delta` upward using `i += i & -i` up to `n`, again in $O(\log n)$ time."

### 5-Minute End-to-End Explanation (with Live Correction)
> Combine the 30-second intro and 2-minute algorithm explanation, then walk through the live demo on `[25000, 30000, 28000, 35000, 32000]`: show initial `prefixSum(3) = 83000` (`tree[3] + tree[2]`), `rangeSum(2, 4) = 93000` (`tree[4] - tree[1]`), run `updateSalary(2, 40000)` (delta `+10000` updating `tree[2]` and `tree[4]`), and re-run both queries to show `93000` and `103000`. Conclude with the 8-suite test runner (`FenwickTreeTest`) including invalid-input preservation and the `n = 100,000` benchmark.

### Quick Answers to Likely Follow-Ups
- **Why use a Fenwick Tree for this workload?** Both queries and updates run in $O(\log n)$ time with only `n + 1` auxiliary slots, beating $O(n)$ queries in a plain array and $O(n)$ updates in a static prefix array.
- **Why don't we add the full new salary during an update?** Because the old salary is already included in the tree sums; adding `newSalary` would double-count `oldSalary`. We must add `delta = newSalary - oldSalary`.
- **What happens if the new salary is lower or unchanged?** If lower, `delta` is negative and subtracts from `salaries[index]` and covering `tree[i]` cells. If unchanged, `delta` is `0` and all totals stay identical.
- **Why does `rangeSum` subtract `prefixSum(left - 1)`?** `prefixSum(right)` includes `1..(left - 1)` plus `left..right`; subtracting `prefixSum(left - 1)` removes the unwanted prefix and leaves `left..right` inclusive.
- **Why does `prefixSum(0)` return `0`, and why is `add(0, delta)` invalid?** `prefixSum(0)` is the empty prefix needed when `left = 1` (`left - 1 = 0`). `add(0, delta)` is invalid because `0 & -0 = 0`, which would loop infinitely.
- **Why are queries/updates $O(\log n)$ while build is $O(n \log n)$?** Each `add` or `prefixSum` touches at most $\lfloor \log_2 n \rfloor + 1$ indices. Building calls `add` once for each of the $n$ employees, giving $O(n \log n)$.
- **How much memory does the actual implementation use?** Two `long[]` arrays of length `n + 1`: `salaries` and `tree`, totaling $2(n + 1)$ `long` values ($O(n)$ space).
- **How would you check by hand that an invalid correction leaves totals unchanged?** In `FenwickTree.add`, both `validateEmployeeIndex(index)` and the overflow-safe range check run *before* `salaries[index] = ...` or the `tree[i]` loop. If either throws `IllegalArgumentException`, neither array is touched.

---

## 6. Mock Practical (5 Tasks)

1. **Write a method:** Write `getSalary(int index)` with bounds validation (`1 <= index <= n`) from memory.
2. **Predict the output:** Starting from `[10, 20, 30, 40, 50]`, what is `tree[4]` after construction? What is `rangeSum(2, 5)` after `add(3, -10)`?
3. **Trace an index path:** For $n = 10$, list the exact indices visited by `add(3, 500)` and `prefixSum(7)`.
4. **Fix the bug:** Spot and fix the bug in this snippet:
   ```java
   public long prefixSum(int k) {
       long sum = 0;
       for (int i = k; i >= 0; i -= i & -i) {
           sum += tree[i];
       }
       return sum;
   }
   ```
5. **Overflow check:** Why is `if (salaries[index] + delta < 0)` unsafe when `delta = Long.MIN_VALUE` and `salaries[index] = 50000`? How does `src/FenwickTree.java` check it safely?

<details>
<summary><strong>Solutions to Mock Practical (solve all 5 before expanding)</strong></summary>

1. ```java
   public long getSalary(int index) {
       if (index < 1 || index > n) {
           throw new IllegalArgumentException("Invalid index: " + index);
       }
       return salaries[index];
   }
   ```
2. Initial `tree[4] = 10 + 20 + 30 + 40 = 100`. After `add(3, -10)`, salaries are `[10, 20, 20, 40, 50]`, so `rangeSum(2, 5) = 20 + 20 + 40 + 50 = 130`.
3. `add(3, 500)` ($n = 10$): `3 → 4 → 8` (next `16 > 10`, stop). `prefixSum(7)`: `7 → 6 → 4` (next `0`, stop).
4. **Bug:** `i >= 0` causes an infinite loop when `i` reaches `0` because `0 - (0 & -0) = 0`. **Fix:** Change `i >= 0` to `i > 0`.
5. `50000L + Long.MIN_VALUE` is valid in math, Wait: `Long.MIN_VALUE` is `-9223372036854775808`; adding `+50000` stays negative, **but** if `salaries[index] = 50000` and `delta = Long.MAX_VALUE`, `50000L + Long.MAX_VALUE` **overflows signed `long` and wraps around to a negative number**, bypassing `> MAX_SALARY`! `src/FenwickTree.java` avoids any overflow by checking `delta < MIN_SALARY - currentSalary || delta > MAX_SALARY - currentSalary`.

</details>
