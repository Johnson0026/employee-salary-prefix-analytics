import java.util.Arrays;
import java.util.Random;

/**
 * Executable test runner for {@link FenwickTree}.
 * Exits with status 0 if all tests pass, or status 1 if any check fails.
 */
public class FenwickTreeTest {

    private static int testsPassed = 0;
    private static int testsFailed = 0;

    public static void main(String[] args) {
        runTest("Sample Case and Dry-Run Tree Values", FenwickTreeTest::testSampleCase);
        runTest("Positive, Negative, Same-Value, and Repeated Updates", FenwickTreeTest::testUpdatesAndDeltas);
        runTest("Boundary Cases (Single Employee, Zeros, Edges)", FenwickTreeTest::testBoundaryCases);
        runTest("Invalid Inputs and State Preservation", FenwickTreeTest::testInvalidInputsAndStatePreservation);
        runTest("Extreme Deltas (Long.MIN_VALUE / Long.MAX_VALUE)", FenwickTreeTest::testExtremeDeltas);
        runTest("Totals Exceeding Integer.MAX_VALUE", FenwickTreeTest::testLargeTotalsBeyondIntMax);
        runTest("Large Dataset (100,000 Employees) Interleaved Operations", FenwickTreeTest::testLargeDataset100k);
        runTest("Randomized Differential Test (Fixed Seed 42)", FenwickTreeTest::testRandomizedDifferential);

        System.out.println("\n==================================================");
        System.out.println("Test Summary: " + testsPassed + " passed, " + testsFailed + " failed");
        System.out.println("==================================================");

        if (testsFailed > 0) {
            System.exit(1);
        }
    }

    private static void runTest(String name, Runnable testBody) {
        try {
            testBody.run();
            testsPassed++;
            System.out.println("[PASS] " + name);
        } catch (Throwable t) {
            testsFailed++;
            System.out.println("[FAIL] " + name + " -> " + t.getMessage());
            t.printStackTrace(System.out);
        }
    }

    private static void testSampleCase() {
        long[] initial = {25000L, 30000L, 28000L, 35000L, 32000L};
        FenwickTree ft = new FenwickTree(initial);

        long[] expectedInitialTree = {0L, 25000L, 55000L, 28000L, 118000L, 32000L};
        assertArrayEquals(expectedInitialTree, ft.getTreeArrayCopy(), "Initial Fenwick tree mismatch");

        assertEquals(0L, ft.prefixSum(0), "prefixSum(0)");
        assertEquals(83000L, ft.prefixSum(3), "prefixSum(3) before update");
        assertEquals(93000L, ft.rangeSum(2, 4), "rangeSum(2, 4) before update");
        assertEquals(150000L, ft.prefixSum(5), "prefixSum(5) before update");

        ft.updateSalary(2, 40000L);

        long[] expectedUpdatedTree = {0L, 25000L, 65000L, 28000L, 128000L, 32000L};
        assertArrayEquals(expectedUpdatedTree, ft.getTreeArrayCopy(), "Updated Fenwick tree mismatch");

        assertEquals(40000L, ft.getSalary(2), "getSalary(2) after update");
        assertEquals(93000L, ft.prefixSum(3), "prefixSum(3) after update");
        assertEquals(103000L, ft.rangeSum(2, 4), "rangeSum(2, 4) after update");
        assertEquals(160000L, ft.prefixSum(5), "prefixSum(5) after update");
    }

    private static void testUpdatesAndDeltas() {
        FenwickTree ft = new FenwickTree(new long[]{10000L, 20000L, 30000L});

        // Positive delta
        ft.add(1, 5000L);
        assertEquals(15000L, ft.getSalary(1), "After +5000");
        assertEquals(65000L, ft.prefixSum(3), "Total after +5000");

        // Negative delta
        ft.add(2, -5000L);
        assertEquals(15000L, ft.getSalary(2), "After -5000");
        assertEquals(60000L, ft.prefixSum(3), "Total after -5000");

        // Salary decrease via updateSalary
        ft.updateSalary(3, 12000L);
        assertEquals(12000L, ft.getSalary(3), "After decrease to 12000");
        assertEquals(42000L, ft.prefixSum(3), "Total after decrease");

        // Same-value update
        ft.updateSalary(2, 15000L);
        assertEquals(15000L, ft.getSalary(2), "Same-value update salary");
        assertEquals(42000L, ft.prefixSum(3), "Same-value update total");

        // Repeated updates at the same index
        ft.updateSalary(1, 0L);
        ft.add(1, 1000L);
        ft.add(1, 2000L);
        ft.updateSalary(1, 25000L);
        assertEquals(25000L, ft.getSalary(1), "Repeated updates final salary");
        assertEquals(52000L, ft.prefixSum(3), "Repeated updates final total");
    }

    private static void testBoundaryCases() {
        // Single employee with 0 salary
        FenwickTree singleZero = new FenwickTree(new long[]{0L});
        assertEquals(0L, singleZero.prefixSum(0), "Single employee prefixSum(0)");
        assertEquals(0L, singleZero.prefixSum(1), "Single employee prefixSum(1)");
        assertEquals(0L, singleZero.rangeSum(1, 1), "Single employee rangeSum(1,1)");
        singleZero.updateSalary(1, FenwickTree.MAX_SALARY);
        assertEquals(FenwickTree.MAX_SALARY, singleZero.getSalary(1), "Single employee max salary");
        assertEquals(FenwickTree.MAX_SALARY, singleZero.rangeSum(1, 1), "Single employee max rangeSum");

        // First, last, single-position range, and full range
        FenwickTree ft = new FenwickTree(new long[]{0L, 500L, 0L, 900L});
        assertEquals(0L, ft.rangeSum(1, 1), "First position range");
        assertEquals(900L, ft.rangeSum(4, 4), "Last position range");
        assertEquals(500L, ft.rangeSum(2, 2), "Middle single-position range");
        assertEquals(1400L, ft.rangeSum(1, 4), "Full range");
        assertEquals(0L, ft.prefixSum(0), "prefixSum(0)");
    }

    private static void testInvalidInputsAndStatePreservation() {
        assertThrows(() -> new FenwickTree(null), "Null array");
        assertThrows(() -> new FenwickTree(new long[]{}), "Empty array (0 employees)");
        assertThrows(() -> new FenwickTree(new long[FenwickTree.MAX_EMPLOYEES + 1]), "100,001 employees");
        assertThrows(() -> new FenwickTree(new long[]{-1L}), "Negative initial salary");
        assertThrows(() -> new FenwickTree(new long[]{FenwickTree.MAX_SALARY + 1L}), "Exceeds max initial salary");

        FenwickTree ft = new FenwickTree(new long[]{1000L, 2000L, 3000L});
        long[] originalSalaries = ft.getSalariesArrayCopy();
        long[] originalTree = ft.getTreeArrayCopy();

        // Out-of-bounds queries
        assertThrows(() -> ft.prefixSum(-1), "prefixSum(-1)");
        assertThrows(() -> ft.prefixSum(4), "prefixSum(n + 1)");
        assertThrows(() -> ft.rangeSum(0, 2), "rangeSum(0, 2)");
        assertThrows(() -> ft.rangeSum(1, 4), "rangeSum(1, n + 1)");
        assertThrows(() -> ft.rangeSum(3, 2), "Reversed rangeSum(3, 2)");
        assertThrows(() -> ft.getSalary(0), "getSalary(0)");
        assertThrows(() -> ft.getSalary(4), "getSalary(n + 1)");

        // Out-of-bounds updates and invalid resulting salaries
        assertThrows(() -> ft.add(0, 100L), "add(0, 100)");
        assertThrows(() -> ft.add(4, 100L), "add(n + 1, 100)");
        assertThrows(() -> ft.add(1, -1001L), "add causing negative salary");
        assertThrows(() -> ft.add(2, FenwickTree.MAX_SALARY), "add exceeding MAX_SALARY");
        assertThrows(() -> ft.updateSalary(0, 500L), "updateSalary(0, 500)");
        assertThrows(() -> ft.updateSalary(4, 500L), "updateSalary(n + 1, 500)");
        assertThrows(() -> ft.updateSalary(1, -1L), "updateSalary negative");
        assertThrows(() -> ft.updateSalary(1, FenwickTree.MAX_SALARY + 1L), "updateSalary above MAX_SALARY");

        // Ensure state was completely preserved
        assertArrayEquals(originalSalaries, ft.getSalariesArrayCopy(), "Salaries mutated after rejected calls");
        assertArrayEquals(originalTree, ft.getTreeArrayCopy(), "Tree mutated after rejected calls");
        assertEquals(6000L, ft.prefixSum(3), "Total intact after rejected calls");
    }

    private static void testExtremeDeltas() {
        FenwickTree ft = new FenwickTree(new long[]{50000L, FenwickTree.MAX_SALARY, 0L});
        long[] originalSalaries = ft.getSalariesArrayCopy();
        long[] originalTree = ft.getTreeArrayCopy();

        assertThrows(() -> ft.add(1, Long.MIN_VALUE), "Long.MIN_VALUE delta");
        assertThrows(() -> ft.add(1, Long.MAX_VALUE), "Long.MAX_VALUE delta");
        assertThrows(() -> ft.add(2, Long.MAX_VALUE), "Long.MAX_VALUE on MAX_SALARY");
        assertThrows(() -> ft.add(3, Long.MIN_VALUE), "Long.MIN_VALUE on 0");
        assertThrows(() -> ft.add(3, -1L), "Negative delta on 0");
        assertThrows(() -> ft.add(2, 1L), "Positive delta on MAX_SALARY");

        assertArrayEquals(originalSalaries, ft.getSalariesArrayCopy(), "Salaries intact after extreme deltas");
        assertArrayEquals(originalTree, ft.getTreeArrayCopy(), "Tree intact after extreme deltas");
    }

    private static void testLargeTotalsBeyondIntMax() {
        long s = 3_000_000_000L; // > Integer.MAX_VALUE (2,147,483,647)
        FenwickTree ft = new FenwickTree(new long[]{s, s, s, s});
        assertEquals(12_000_000_000L, ft.prefixSum(4), "Sum > Integer.MAX_VALUE");
        assertEquals(6_000_000_000L, ft.rangeSum(2, 3), "Range sum > Integer.MAX_VALUE");

        ft.updateSalary(2, 1_000_000_000_000L);
        assertEquals(1_009_000_000_000L, ft.prefixSum(4), "Sum with 10^12 salary");
    }

    private static void testLargeDataset100k() {
        int n = FenwickTree.MAX_EMPLOYEES; // 100,000
        long[] salaries = new long[n];
        for (int i = 0; i < n; i++) {
            salaries[i] = 1000L;
        }

        FenwickTree ft = new FenwickTree(salaries);
        assertEquals(100_000_000L, ft.prefixSum(n), "Initial 100k total");
        assertEquals(50_000_000L, ft.rangeSum(25_001, 75_000), "Initial 100k mid range");

        ft.updateSalary(1, 5000L);          // +4000
        ft.updateSalary(50_000, 10_000L);   // +9000
        ft.updateSalary(100_000, 0L);       // -1000
        // Net change: +4000 + 9000 - 1000 = +12000

        assertEquals(50_009_000L, ft.rangeSum(25_001, 75_000), "Updated 100k mid range");
        assertEquals(100_012_000L, ft.prefixSum(n), "Updated 100k total");
        assertEquals(100_007_000L, ft.rangeSum(2, n), "Updated 100k range [2..n]");
    }

    private static void testRandomizedDifferential() {
        Random rng = new Random(42L);
        int n = 200;
        long[] naive = new long[n];
        for (int i = 0; i < n; i++) {
            naive[i] = rng.nextInt(1_000_000);
        }

        FenwickTree ft = new FenwickTree(naive);

        for (int step = 0; step < 1000; step++) {
            int op = rng.nextInt(4);
            if (op == 0) {
                // updateSalary
                int idx = rng.nextInt(n) + 1;
                long newVal = rng.nextInt(2_000_000);
                naive[idx - 1] = newVal;
                ft.updateSalary(idx, newVal);
            } else if (op == 1) {
                // add
                int idx = rng.nextInt(n) + 1;
                long delta = rng.nextInt(10_001) - 5_000L;
                long candidate = naive[idx - 1] + delta;
                if (candidate >= 0 && candidate <= FenwickTree.MAX_SALARY) {
                    naive[idx - 1] = candidate;
                    ft.add(idx, delta);
                }
            } else if (op == 2) {
                // prefixSum
                int k = rng.nextInt(n + 1);
                long expected = 0L;
                for (int i = 0; i < k; i++) {
                    expected += naive[i];
                }
                assertEquals(expected, ft.prefixSum(k), "Random prefixSum(" + k + ") at step " + step);
            } else {
                // rangeSum
                int a = rng.nextInt(n) + 1;
                int b = rng.nextInt(n) + 1;
                int left = Math.min(a, b);
                int right = Math.max(a, b);
                long expected = 0L;
                for (int i = left - 1; i < right; i++) {
                    expected += naive[i];
                }
                assertEquals(expected, ft.rangeSum(left, right),
                        "Random rangeSum(" + left + ", " + right + ") at step " + step);
            }
        }
    }

    private static void assertEquals(long expected, long actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message + " | expected: " + expected + ", actual: " + actual);
        }
    }

    private static void assertArrayEquals(long[] expected, long[] actual, String message) {
        if (!Arrays.equals(expected, actual)) {
            throw new AssertionError(
                    message + " | expected: " + Arrays.toString(expected) + ", actual: " + Arrays.toString(actual));
        }
    }

    private static void assertThrows(Runnable action, String label) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Expected IllegalArgumentException for: " + label);
    }
}
