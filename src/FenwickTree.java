import java.util.Arrays;

/**
 * Fenwick Tree (Binary Indexed Tree) for Employee Salary Prefix Analytics.
 *
 * <p>Maintains two 1-indexed arrays of length {@code n + 1}:
 * <ul>
 *   <li>{@code salaries}: exact current salary of each employee at positions {@code 1..n}.</li>
 *   <li>{@code tree}: Fenwick Tree array where {@code tree[i]} stores the sum of salaries
 *       over the range {@code [i - lowbit(i) + 1, i]}, with {@code lowbit(i) = i & -i}.</li>
 * </ul>
 *
 * <p>All salaries, deltas, and totals use {@code long} so that up to 100,000 employees
 * earning up to ₹1,000,000,000,000 each (maximum sum 10^17) fit without overflow.
 */
public class FenwickTree {

    public static final int MIN_EMPLOYEES = 1;
    public static final int MAX_EMPLOYEES = 100_000;
    public static final long MIN_SALARY = 0L;
    public static final long MAX_SALARY = 1_000_000_000_000L;

    private final int n;
    private final long[] salaries;
    private final long[] tree;

    /**
     * Constructs a Fenwick Tree from a 0-indexed array of initial employee salaries.
     * Uses repeated Fenwick point additions, resulting in O(n log n) build time.
     *
     * @param initialSalaries 0-indexed array of initial whole-rupee salaries
     * @throws IllegalArgumentException if the array is null, size is outside [1, 100000],
     *                                  or any salary is outside [0, 1000000000000]
     */
    public FenwickTree(long[] initialSalaries) {
        if (initialSalaries == null) {
            throw new IllegalArgumentException("Initial salaries array must not be null.");
        }
        if (initialSalaries.length < MIN_EMPLOYEES || initialSalaries.length > MAX_EMPLOYEES) {
            throw new IllegalArgumentException(
                    "Employee count must be between " + MIN_EMPLOYEES + " and " + MAX_EMPLOYEES + ".");
        }

        for (int i = 0; i < initialSalaries.length; i++) {
            validateSalary(initialSalaries[i], "Employee " + (i + 1));
        }

        this.n = initialSalaries.length;
        this.salaries = new long[n + 1];
        this.tree = new long[n + 1];

        for (int i = 0; i < n; i++) {
            add(i + 1, initialSalaries[i]);
        }
    }

    /**
     * Adds a signed {@code delta} to the salary of the employee at 1-based {@code index}.
     * Validates both the index and the resulting salary before mutating either array.
     *
     * @param index 1-based employee position ({@code 1 <= index <= n})
     * @param delta signed change in rupees
     * @throws IllegalArgumentException if {@code index} is out of bounds or the resulting
     *                                  salary would fall outside [0, 1000000000000]
     */
    public void add(int index, long delta) {
        validateEmployeeIndex(index);

        long currentSalary = salaries[index];
        // Overflow-safe check for: MIN_SALARY <= currentSalary + delta <= MAX_SALARY
        if (delta < MIN_SALARY - currentSalary || delta > MAX_SALARY - currentSalary) {
            throw new IllegalArgumentException(
                    "Resulting salary for employee " + index + " must stay between "
                            + MIN_SALARY + " and " + MAX_SALARY + ".");
        }

        salaries[index] = currentSalary + delta;
        for (int i = index; i <= n; i += i & -i) {
            tree[i] += delta;
        }
    }

    /**
     * Replaces the salary of the employee at 1-based {@code index} with {@code newSalary}.
     * Computes {@code delta = newSalary - oldSalary} and delegates to {@link #add(int, long)}.
     *
     * @param index     1-based employee position ({@code 1 <= index <= n})
     * @param newSalary new salary in whole rupees ({@code 0 <= newSalary <= 1000000000000})
     * @throws IllegalArgumentException if {@code index} or {@code newSalary} is invalid
     */
    public void updateSalary(int index, long newSalary) {
        validateEmployeeIndex(index);
        validateSalary(newSalary, "New salary");

        long oldSalary = salaries[index];
        long delta = newSalary - oldSalary;
        add(index, delta);
    }

    /**
     * Returns the sum of salaries from position 1 through {@code k} inclusive.
     * Allows {@code k == 0}, returning {@code 0}.
     *
     * @param k 1-based prefix end position ({@code 0 <= k <= n})
     * @return sum of salaries in {@code [1, k]}
     * @throws IllegalArgumentException if {@code k < 0} or {@code k > n}
     */
    public long prefixSum(int k) {
        if (k < 0 || k > n) {
            throw new IllegalArgumentException(
                    "Prefix position k must be between 0 and " + n + " (got " + k + ").");
        }

        long sum = 0L;
        for (int i = k; i > 0; i -= i & -i) {
            sum += tree[i];
        }
        return sum;
    }

    /**
     * Returns the inclusive sum of salaries from position {@code left} through {@code right}.
     *
     * @param left  1-based start position ({@code 1 <= left <= right <= n})
     * @param right 1-based end position ({@code 1 <= left <= right <= n})
     * @return sum of salaries in {@code [left, right]}
     * @throws IllegalArgumentException if {@code left < 1}, {@code right > n}, or {@code left > right}
     */
    public long rangeSum(int left, int right) {
        if (left < 1 || right > n || left > right) {
            throw new IllegalArgumentException(
                    "Range must satisfy 1 <= left <= right <= " + n
                            + " (got left=" + left + ", right=" + right + ").");
        }
        return prefixSum(right) - prefixSum(left - 1);
    }

    /**
     * Reads the current salary of the employee at 1-based {@code index} directly in O(1) time.
     *
     * @param index 1-based employee position ({@code 1 <= index <= n})
     * @return current salary in whole rupees
     * @throws IllegalArgumentException if {@code index} is out of bounds
     */
    public long getSalary(int index) {
        validateEmployeeIndex(index);
        return salaries[index];
    }

    /**
     * Returns the number of employees managed by this tree.
     */
    public int size() {
        return n;
    }

    /**
     * Returns a copy of the 1-indexed salaries array (length {@code n + 1}, index 0 unused).
     */
    public long[] getSalariesArrayCopy() {
        return Arrays.copyOf(salaries, salaries.length);
    }

    /**
     * Returns a copy of the 1-indexed Fenwick Tree array (length {@code n + 1}, index 0 unused).
     */
    public long[] getTreeArrayCopy() {
        return Arrays.copyOf(tree, tree.length);
    }

    private void validateEmployeeIndex(int index) {
        if (index < 1 || index > n) {
            throw new IllegalArgumentException(
                    "Employee position must be between 1 and " + n + " (got " + index + ").");
        }
    }

    private static void validateSalary(long salary, String label) {
        if (salary < MIN_SALARY || salary > MAX_SALARY) {
            throw new IllegalArgumentException(
                    label + " must be between " + MIN_SALARY + " and " + MAX_SALARY
                            + " (got " + salary + ").");
        }
    }
}
