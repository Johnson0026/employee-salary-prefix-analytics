# Employee Salary Prefix Analytics (Case Study No. 42)

**Course:** Data Structures & Algorithms III (Semester V)  
**Student:** Johnson Pillai (B.Tech CSE, 2024–28)  
**University:** ITM Skills University  

An HR salary analytics console application built in Java 17 using a 1-indexed **Fenwick Tree (Binary Indexed Tree)** to support `O(log n)` prefix sum queries, `O(log n)` inclusive range sum queries, `O(log n)` point salary corrections, and `O(1)` individual salary lookups.

---

## Project Structure

```text
.
├── src/
│   ├── FenwickTree.java        # Core 1-indexed Fenwick Tree and salary array
│   └── Main.java               # Interactive terminal application
├── test/
│   └── FenwickTreeTest.java    # Executable test runner (exits nonzero on failure)
├── practice/
│   └── Main.java               # Standalone minimal version for whiteboard/live coding
├── docs/
│   ├── PROJECT_REPORT.md       # Submission-ready case study report
│   ├── DEMO_AND_VIVA.md        # Presentation outline, live demo script, and viva Q&A
│   └── LIVE_CODING_GUIDE.md    # Step-by-step live coding, dry runs, and mock practical
└── README.md                   # Setup, execution, and usage guide
```

---

## Requirements

- **Java Development Kit (JDK) 17** or compatible (`javac` and `java`)
- No external libraries or build tools required (uses only the Java standard library)

---

## Compile, Test, and Run (from Project Root)

### 1. Compile the main application and test suite
```bash
mkdir -p out
javac -d out src/FenwickTree.java src/Main.java test/FenwickTreeTest.java
```

### 2. Run the automated test suite
```bash
java -cp out FenwickTreeTest
```
The test runner exits with status `0` when all tests pass and status `1` if any check fails.

### 3. Run the interactive console application
```bash
java -cp out Main
```

### 4. Compile and run the standalone practice version
Both `src/Main.java` and `practice/Main.java` define a `Main` class, so compile the practice version into its own output directory (`out-practice`):
```bash
mkdir -p out-practice
javac -d out-practice practice/Main.java
java -cp out-practice Main
```

---

## Allowed Inputs and Constraints

| Parameter | Allowed Range | Notes |
| --- | --- | --- |
| Employee count (`n`) | `1` to `100,000` | Fixed for the duration of a session |
| Salary (`salaries[i]`) | `₹0` to `₹1,000,000,000,000` (`10^12`) | Whole rupees stored as `long` |
| Employee position (`index`) | `1` to `n` | 1-based indexing |
| Prefix query (`k`) | `0` to `n` | `prefixSum(0)` returns `0` |
| Range query (`left`, `right`) | `1 <= left <= right <= n` | Inclusive range `[left, right]` |

The console application validates all inputs, prints clear error messages on non-numeric or out-of-range values, preserves the current state, and lets you retry without restarting. End-of-input (EOF) exits cleanly.

---

## Launching the Sample Demonstration

1. Start the application:
   ```bash
   java -cp out Main
   ```
2. At the startup prompt, choose **`1`** to load the sample dataset:
   `[25000, 30000, 28000, 35000, 32000]`
3. From the main menu:
   - Choose **`5`** to run the **built-in sample walkthrough** (uses a fresh sample instance so your active dataset is untouched, and prints the initial tree, query paths, update path, and updated tree).
   - Or step through manually: **`2`** (`k = 3` → `₹83000`), **`3`** (`2`, `4` → `₹93000`), **`4`** (`index = 2`, `newSalary = 40000` → delta `+10000`), then **`2`** (`k = 3` → `₹93000`) and **`3`** (`2`, `4` → `₹103000`).
   - Choose **`6`** to exit.

---

## Documentation

- [Project Report](file:///Users/johnson/Downloads/dsa/docs/PROJECT_REPORT.md) — Formal case study report mapped to the evaluation rubric
- [Demo and Viva Guide](file:///Users/johnson/Downloads/dsa/docs/DEMO_AND_VIVA.md) — Presentation outline, 3–5 minute demo script, and viva questions
- [Live Coding Guide](file:///Users/johnson/Downloads/dsa/docs/LIVE_CODING_GUIDE.md) — Whiteboard coding order, complete app workflow, manual dry runs, and mock practical
