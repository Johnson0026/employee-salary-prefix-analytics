# Case Study Report: Employee Salary Prefix Analytics

| Field | Details |
| --- | --- |
| **Project Title** | Employee Salary Prefix Analytics |
| **Case Study No.** | 42 |
| **Subject** | Data Structures & Algorithms III |
| **Student Name** | Johnson Pillai |
| **Programme** | B.Tech CSE, 2024–28 (Semester V) |
| **University** | ITM Skills University |
| **Implementation Language** | Java 17 (Standard Library Only) |

---

## 1. Problem Definition and Computational Model

### 1.1 Problem Statement
An HR system stores employee salaries in a fixed, indexed sequence. During payroll reviews and departmental audits, the system must support three core operations on demand:
1. Calculate the total salary of the first $k$ employees (prefix sum).
2. Calculate the total salary across an inclusive range of employee positions $[left, right]$ (range sum).
3. Correct or replace the salary of a single employee at a given position (point update).

### 1.2 Objectives
- Model the HR salary sequence as a 1-indexed array supporting interleaved sum queries and point updates.
- Implement a **Fenwick Tree (Binary Indexed Tree)** from scratch in Java 17 without external dependencies.
- Maintain exact consistency between the individual salary array and the Fenwick Tree across all valid and rejected operations.
- Validate the implementation against normal, boundary, invalid, extreme-delta, randomized, and large-input (`n = 100,000`) test cases.

### 1.3 Inputs, Outputs, and Constraints
- **Inputs:**
  - Number of employees $n$, where $1 \le n \le 100{,}000$.
  - Initial whole-rupee salaries $S[1 \dots n]$, where $0 \le S[i] \le 1{,}000{,}000{,}000{,}000$ ($10^{12}$).
  - Interleaved operations:
    - `prefixSum(k)` with $0 \le k \le n$
    - `rangeSum(left, right)` with $1 \le left \le right \le n$
    - `updateSalary(index, newSalary)` with $1 \le index \le n$ and $0 \le newSalary \le 10^{12}$
    - `add(index, delta)` with $1 \le index \le n$ and $0 \le S[index] + delta \le 10^{12}$
    - `getSalary(index)` with $1 \le index \le n$
- **Outputs:**
  - Exact 64-bit integer (`long`) totals for prefix and range queries.
  - Updated salary and signed delta (`newSalary - oldSalary`) for corrections.
  - Clear validation errors when inputs violate bounds or format rules, without mutating state.
- **Computational Model:**
  - Standard RAM model with 64-bit signed integer arithmetic (`long` in Java).
  - Maximum possible payroll total is $100{,}000 \times 10^{12} = 10^{17}$, which fits safely within Java's signed `long` range (up to $\approx 9.22 \times 10^{18}$), whereas `int` (max $\approx 2.14 \times 10^9$) would overflow.

---

## 2. Why Fixed Ordering and Fenwick Tree Fit This Workload

1. **Fixed Employee Ordering:** Employee positions $1, 2, \dots, n$ remain fixed during a session. A prefix $1 \dots k$ or contiguous slice $[left, right]$ therefore maps directly to array indices without needing dynamic insertions or deletions.
2. **Mixed Queries and Point Updates:**
   - If salaries were never updated, a static prefix sum array would answer queries in $O(1)$ time, but every salary correction would require rebuilding up to $n$ prefix entries in $O(n)$ time.
   - If updates were frequent and queries rare, a plain array would update in $O(1)$ time, but every prefix or range query would scan up to $n$ elements in $O(n)$ time.
   - A **Fenwick Tree** balances both operations at $O(\log n)$ time per query and $O(\log n)$ time per point update, making it ideal for interleaved HR queries and salary corrections.

---

## 3. Fenwick Tree Invariant, Pseudocode, and Correctness

### 3.1 Core Invariant
Let `lowbit(i) = i & -i` (the value of the least significant set bit in the binary representation of $i$). For every 1-based index $i \in [1, n]$:

$$\text{tree}[i] = \sum_{j = i - \text{lowbit}(i) + 1}^{i} \text{salaries}[j]$$

In other words, `tree[i]` stores the sum of a contiguous block of `lowbit(i)` salaries ending at position $i$.

### 3.2 Pseudocode

```text
function add(index, delta):
    validate 1 <= index <= n
    validate 0 <= salaries[index] + delta <= MAX_SALARY   // overflow-safe check
    salaries[index] = salaries[index] + delta
    i = index
    while i <= n:
        tree[i] = tree[i] + delta
        i = i + (i & -i)

function updateSalary(index, newSalary):
    validate 1 <= index <= n and 0 <= newSalary <= MAX_SALARY
    delta = newSalary - salaries[index]
    add(index, delta)

function prefixSum(k):
    validate 0 <= k <= n
    sum = 0
    i = k
    while i > 0:
        sum = sum + tree[i]
        i = i - (i & -i)
    return sum

function rangeSum(left, right):
    validate 1 <= left <= right <= n
    return prefixSum(right) - prefixSum(left - 1)
```

### 3.3 Correctness Explanation
- **Disjoint Partitioning in `prefixSum(k)`:** Starting at `i = k`, `tree[i]` covers `[i - lowbit(i) + 1, i]`. Subtracting `lowbit(i)` moves `i` to `i - lowbit(i)`, which is the exact position immediately preceding the block just added. Repeating until `i == 0` partitions `[1, k]` into disjoint blocks whose union is `[1, k]`, so summing their `tree[i]` values yields the exact prefix sum. When `k = 0`, the loop does not execute and returns `0`.
- **Ancestor Coverage in `add(index, delta)`:** A cell `tree[j]` contains `index` if and only if `j - lowbit(j) + 1 <= index <= j`. Starting from `i = index`, repeatedly adding `lowbit(i)` visits every index `j <= n` whose responsibility interval `[j - lowbit(j) + 1, j]` includes `index`. Adding `delta` to each such `tree[i]` preserves the invariant for every node in the tree.
- **Range Sum by Inclusion-Exclusion:** Because addition is invertible on integers, the sum over `[left, right]` equals `prefixSum(right) - prefixSum(left - 1)`.

---

## 4. Sample Dry Run

**Initial salaries (positions 1–5):** `[25000, 30000, 28000, 35000, 32000]`

| Position $i$ | `salaries[i]` | `lowbit(i)` | Interval Covered | Initial `tree[i]` |
| :---: | :---: | :---: | :---: | :---: |
| 1 | 25000 | 1 | `[1, 1]` | 25000 |
| 2 | 30000 | 2 | `[1, 2]` | 55000 |
| 3 | 28000 | 1 | `[3, 3]` | 28000 |
| 4 | 35000 | 4 | `[1, 4]` | 118000 |
| 5 | 32000 | 1 | `[5, 5]` | 32000 |

- **Initial tree at positions 1–5:** `[25000, 55000, 28000, 118000, 32000]`
- **`prefixSum(0)`:** `0`
- **`prefixSum(3)`:** Visits `3` (`tree[3] = 28000`, `lowbit(3) = 1`) → `2` (`tree[2] = 55000`, `lowbit(2) = 2`) → `0`. Result: `28000 + 55000 = 83000`.
- **`rangeSum(2, 4)`:** `prefixSum(4) - prefixSum(1) = 118000 - 25000 = 93000`.
- **`prefixSum(5)`:** `tree[5] + tree[4] = 32000 + 118000 = 150000`.
- **`updateSalary(2, 40000)`:**
  - `oldSalary = 30000`, `delta = 40000 - 30000 = +10000`.
  - Updates `salaries[2] = 40000`.
  - Visits tree index `2` (`55000 + 10000 = 65000`) → `4` (`118000 + 10000 = 128000`). Next index `4 + 4 = 8 > 5`, so the loop stops.
- **Updated tree at positions 1–5:** `[25000, 65000, 28000, 128000, 32000]`
- **Post-update queries:**
  - `getSalary(2) = 40000`
  - `prefixSum(3) = 28000 + 65000 = 93000`
  - `rangeSum(2, 4) = prefixSum(4) - prefixSum(1) = 128000 - 25000 = 103000`
  - `prefixSum(5) = 32000 + 128000 = 160000`

---

## 5. Data Structure Comparison

| Data Structure | Build Time | Point Replacement | Prefix / Range Sum | Memory (Input + Auxiliary) |
| --- | --- | --- | --- | --- |
| **Plain Salary Array** | $O(n)$ | $O(1)$ | $O(n)$ | $n$ input + $0$ aux = $O(n)$ |
| **Static Prefix Sum Array** | $O(n)$ | $O(n)$ | $O(1)$ | $n$ input + $(n+1)$ aux = $O(n)$ |
| **Fenwick Tree (This Project)** | $O(n \log n)$ via repeated `add` | $O(\log n)$ | $O(\log n)$ | $(n+1)$ `salaries` + $(n+1)$ `tree` = $O(n)$ |
| **Standard Segment Tree** | $O(n)$ | $O(\log n)$ | $O(\log n)$ | $n$ input + up to $4n$ aux = $O(n)$ |

### Assumptions and Storage Analysis
- **Assumptions:** Plain arrays assume rare queries; static prefix arrays assume no updates; Fenwick Trees assume invertible operations (like addition/subtraction) and fixed size $n$; segment trees assume fixed size $n$ and support general associative operations (e.g., min/max).
- **Input vs. Auxiliary Storage:** This implementation keeps `salaries` (length `n + 1`, 1-indexed) to store exact salaries for $O(1)$ lookup and `delta` computation, plus `tree` (length `n + 1`) as auxiliary storage. Total storage is $2(n + 1)$ `long` values, which is $O(n)$.
- **Fenwick Tree vs. Segment Tree Memory:** Both structures have $O(n)$ asymptotic space complexity. However, a common heap-indexed segment tree allocates $4n$ elements (to safely accommodate non-power-of-two $n$), whereas the Fenwick Tree requires only `n + 1` auxiliary elements—roughly one-quarter of the auxiliary array size.

---

## 6. Complexity of the Java Implementation

| Operation | Method | Time Complexity | Explanation |
| --- | --- | --- | --- |
| Build Tree | `FenwickTree(long[])` | $O(n \log n)$ | Calls `add(i + 1, initialSalaries[i])` for each of the $n$ employees; each `add` takes $O(\log n)$. |
| Point Addition / Replacement | `add`, `updateSalary` | $O(\log n)$ | `index += index & -index` clears/advances set bits up to $n$, visiting at most $\lfloor \log_2 n \rfloor + 1$ cells. |
| Prefix Sum Query | `prefixSum(k)` | $O(\log n)$ | `index -= index & -index` removes the lowest set bit each step, visiting at most $\lfloor \log_2 k \rfloor + 1$ cells. |
| Range Sum Query | `rangeSum(left, right)` | $O(\log n)$ | Performs two `prefixSum` calls (`prefixSum(right) - prefixSum(left - 1)`), each $O(\log n)$. |
| Direct Salary Lookup | `getSalary(index)` | $O(1)$ | Direct array read `salaries[index]`. |
| Space Complexity | Class fields | $O(n)$ | Two `long[]` arrays of length `n + 1`. |

---

## 7. Testing and Validation

All tests are implemented in `test/FenwickTreeTest.java` and executed via `java -cp out FenwickTreeTest`.

| Category | Test Case | Expected Result | Verified Status |
| --- | --- | --- | --- |
| **Normal (Sample)** | Sample `[25000, 30000, 28000, 35000, 32000]` before & after `updateSalary(2, 40000)` | Initial tree `[25000, 55000, 28000, 118000, 32000]`, `prefixSum(3)=83000→93000`, `rangeSum(2,4)=93000→103000`, `prefixSum(5)=150000→160000` | **PASS** (Verified) |
| **Updates & Deltas** | Positive delta, negative delta, salary decrease, same-value update, repeated updates | Exact match on `getSalary` and `prefixSum` after each step | **PASS** (Verified) |
| **Boundary** | Single employee (`n=1`), zero salaries, `prefixSum(0)`, single-position range `[i, i]`, full range `[1, n]` | `prefixSum(0)=0`, single-position and edge ranges return exact values | **PASS** (Verified) |
| **Invalid Inputs** | Null/empty/`100,001` array, negative/`>10^12` salary, out-of-bounds indices, reversed range `rangeSum(3, 2)` | Throws `IllegalArgumentException`; `salaries` and `tree` remain unchanged | **PASS** (Verified) |
| **Extreme Deltas** | `Long.MIN_VALUE`, `Long.MAX_VALUE`, boundary overflow/underflow | Overflow-safe check rejects update without corrupting state | **PASS** (Verified) |
| **64-bit Totals** | Salaries `3,000,000,000` (`> Integer.MAX_VALUE`) and `10^12` | Exact `long` totals (`12,000,000,000` and `1,009,000,000,000`) | **PASS** (Verified) |
| **Large Input** | `n = 100,000` employees with interleaved updates and queries | Initial total `100,000,000`; after updates at `1`, `50000`, `100000`, total `100,012,000` | **PASS** (Verified) |
| **Randomized** | 1,000 random operations (`n = 200`, fixed seed `42L`) vs. naive array scan | 100% agreement between Fenwick Tree and naive $O(n)$ scan | **PASS** (Verified) |

### Sample Console Run (Verified)
Running `Main` with the sample dataset (`1`), prefix query `k = 3`, range query `[2, 4]`, update `updateSalary(2, 40000)`, and re-querying produces:
- `prefixSum(3) = ₹83000` → after update: `prefixSum(3) = ₹93000`
- `rangeSum(2, 4) = ₹93000` → after update: `rangeSum(2, 4) = ₹103000`
- Invalid menu inputs (`abc`, `99`) and reversed ranges (`left=4, right=2`) print clear error messages and allow retry without losing state.

---

## 8. Limitations

1. **Fixed Ordering and Size:** Employee count $n$ and positions $1 \dots n$ are fixed for the session; inserting or deleting employees in the middle is not supported.
2. **In-Memory Storage:** Data lives in RAM for the duration of the terminal session and is not persisted to disk or a database.
3. **Whole-Rupee Amounts:** Salaries are modeled as whole-rupee `long` values; fractional paise are not represented.
4. **Operation Scope:** Optimized for point updates and invertible range sum queries; does not support range updates (e.g., adding a bonus to `[left, right]` in $O(\log n)$) or non-invertible range queries (e.g., range minimum/maximum).

---

## 9. Evaluation Rubric Mapping

| Criterion | Marks | Evidence in Implementation & Documentation |
| --- | :---: | --- |
| **1. Problem Definition and Understanding** | 5 | Section 1 & 2 of this report; `FenwickTree` constants (`MIN_EMPLOYEES`, `MAX_EMPLOYEES`, `MIN_SALARY`, `MAX_SALARY`); 1-indexed modeling in `src/FenwickTree.java`. |
| **2. Implementation of Algorithm** | 5 | `add`, `updateSalary`, `prefixSum`, `rangeSum`, and `getSalary` in `src/FenwickTree.java`; interactive menu and walkthrough in `src/Main.java`. |
| **3. Data Structure and Complexity Analysis** | 5 | Tree invariant, disjoint block proof, $O(n \log n)$ build vs. $O(\log n)$ query/update analysis, and 4-way structure comparison in Sections 3, 5, and 6 of this report. |
| **4. Implementation, Testing and Validation** | 5 | 8-suite test runner in `test/FenwickTreeTest.java` (8/8 passed, exit code 0), console validation in `src/Main.java`, and verified outputs in Section 7. |
