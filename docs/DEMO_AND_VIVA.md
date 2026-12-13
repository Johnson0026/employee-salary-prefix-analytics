# Presentation Outline, Live Demo Script & Viva Preparation

**Project:** Employee Salary Prefix Analytics (Case Study No. 42)  
**Student:** Johnson Pillai | **Course:** Data Structures & Algorithms III (Semester V)  
**University:** ITM Skills University

> Also see the [Live Coding Guide](file:///Users/johnson/Downloads/dsa/docs/LIVE_CODING_GUIDE.md) for whiteboard coding steps, full app workflow, manual dry-run tables, and a mock practical.

---

## 1. Presentation Outline (7 Slides / Sections)

1. **HR Problem & Motivation:** Fixed-sequence payroll analytics requiring fast prefix totals, inclusive range totals, and single-employee salary corrections.
2. **Data Model & Constraints:** 1-indexed `long[]` arrays for $1 \le n \le 100{,}000$ employees and salaries from ₹0 to ₹$10^{12}$ (max sum $10^{17}$, safely within `long`).
3. **Fenwick Tree (BIT) Architecture:** `tree[i]` stores the sum of `[i - lowbit(i) + 1, i]` where `lowbit(i) = i & -i`; separate `salaries[i]` array enables $O(1)$ lookup and `delta` computation.
4. **Sample Dry Run:** Salaries `[25000, 30000, 28000, 35000, 32000]` → initial tree `[25000, 55000, 28000, 118000, 32000]`; `prefixSum(3)` visits `3 → 2`; `updateSalary(2, 40000)` visits `2 → 4`.
5. **Complexity & Comparison:** $O(\log n)$ queries and updates vs. $O(n)$ in plain or static prefix arrays; $n + 1$ auxiliary storage vs. $4n$ in a typical segment tree.
6. **Testing & Validation:** 8 automated test suites in `FenwickTreeTest` (sample, deltas, boundaries, invalid inputs, `Long.MIN_VALUE`/`Long.MAX_VALUE`, 64-bit totals, 100k dataset, seeded differential test).
7. **Limitations & Future Scope:** Fixed session size, in-memory storage, whole-rupee values, and point-update/sum-query focus.

---

## 2. Live Demo Script (3–5 Minutes)

Start the application from the project root:
```bash
java -cp out Main
```

| Step | Menu Input | Expected Output | What to Say to Faculty |
| :---: | :---: | :--- | :--- |
| 1 | `1` (at startup) | `Loaded sample dataset with 5 employees.` | "I'll load the 5-employee sample dataset: 25,000 through 32,000 rupees." |
| 2 | `1` (View salaries) | Lists positions 1–5 and total `₹150000` | "Here are all five initial salaries and the total payroll of ₹150,000." |
| 3 | `2`, then `3` | `prefixSum(3) = ₹83000` | "Querying the first 3 employees visits tree indices 3 and 2 in O(log n) time and returns ₹83,000." |
| 4 | `3`, then `2`, `4` | `rangeSum(2, 4) = ₹93000` | "An inclusive range from position 2 to 4 subtracts prefixSum(1) from prefixSum(4), giving ₹93,000." |
| 5 | `4`, then `2`, `40000` | `Updated position 2: old=₹30000, new=₹40000, delta=+10000` | "Now I correct employee 2's salary to ₹40,000. The tree computes a +10,000 delta and updates indices 2 and 4." |
| 6 | `2`, then `3` | `prefixSum(3) = ₹93000` | "Rerunning prefixSum(3) immediately reflects the +10,000 correction, now ₹93,000." |
| 7 | `3`, then `2`, `4` | `rangeSum(2, 4) = ₹103000` | "And rangeSum(2, 4) is now ₹103,000." |
| 8 | `5` (Walkthrough) | Prints initial/updated trees `[25000, 55000, ...]` → `[25000, 65000, ...]` | "Option 5 runs the built-in walkthrough on a fresh instance, showing the exact tree array and index paths." |
| 9 | `6` (Exit) | `Exiting Employee Salary Prefix Analytics. Goodbye!` | "And option 6 exits cleanly." |

---

## 3. Viva Questions and Answers

1. **What is `lowbit(i)` and how does `i & -i` compute it?**  
   `lowbit(i)` is the value of the lowest set bit (rightmost `1`) in the binary representation of `i`. Because `-i` is stored in two's complement (`~i + 1`), all bits to the left of the rightmost `1` are inverted while the rightmost `1` stays `1`, so `i & -i` isolates only that bit.

2. **Why does a Fenwick Tree use 1-based indexing?**  
   Bitwise `i & -i` relies on positive indices. At index `0`, `0 & -0` equals `0`, which would cause `add(0, delta)` to loop forever (`i += 0`). Position `0` is therefore reserved as the empty prefix base case (`prefixSum(0) = 0`), and employees occupy `1..n`.

3. **Why do we allow `prefixSum(0)` to return `0`?**  
   `rangeSum(left, right)` computes `prefixSum(right) - prefixSum(left - 1)`. When `left = 1`, `left - 1` is `0`, so `prefixSum(0) = 0` makes the formula work uniformly for all valid ranges without a special `if (left == 1)` branch.

4. **What is the purpose of `delta` in `updateSalary`?**  
   A Fenwick Tree stores partial sums, not raw elements. To replace a salary from `oldSalary` to `newSalary`, we cannot just overwrite `tree[i]`; we must add the difference `delta = newSalary - oldSalary` to every tree cell whose range includes `index`.

5. **How are salary decreases (negative updates) handled?**  
   If `newSalary < oldSalary`, `delta = newSalary - oldSalary` is negative. `add(index, delta)` checks that `salaries[index] + delta >= 0` (no underflow below ₹0) and adds the negative `delta` to `salaries[index]` and the affected `tree[i]` cells.

6. **How does `rangeSum(left, right)` compute an inclusive sum?**  
   `prefixSum(right)` gives the sum of positions `1..right`, and `prefixSum(left - 1)` gives the sum of positions `1..(left - 1)`. Subtracting them cancels `1..(left - 1)` and leaves the inclusive sum of `left..right`.

7. **Why do queries subtract `lowbit(i)` while updates add `lowbit(i)`?**  
   In `prefixSum(k)`, `tree[i]` covers `[i - lowbit(i) + 1, i]`, so subtracting `lowbit(i)` jumps to the end of the preceding disjoint block (`i - lowbit(i)`). In `add(index, delta)`, adding `lowbit(i)` climbs to the next larger ancestor block that also contains `index`.

8. **Why do we maintain both `salaries[]` and `tree[]`?**  
   `salaries[index]` gives $O(1)$ direct salary reads (`getSalary`) and lets `updateSalary` compute `delta = newSalary - salaries[index]` without reconstructing the value from `tree[]`. `tree[]` gives $O(\log n)$ prefix and range sums.

9. **Why is `long` required instead of `int`?**  
   With up to $100{,}000$ employees and salaries up to ₹$10^{12}$, the total payroll can reach $10^{17}$. Java's `int` overflows above $\approx 2.14 \times 10^9$, whereas `long` holds up to $\approx 9.22 \times 10^{18}$.

10. **Why is a Fenwick Tree a better fit here than a static prefix array or a segment tree?**  
    A static prefix array answers queries in $O(1)$ but takes $O(n)$ per salary update. A segment tree also takes $O(\log n)$ for both, but typically uses up to $4n$ auxiliary space and more code, whereas a Fenwick Tree uses only `n + 1` auxiliary slots with a simpler iterative loop.
