import java.util.Scanner;

/**
 * Interactive console application for Employee Salary Prefix Analytics
 * (Case Study No. 42 — Fenwick Tree / Binary Indexed Tree).
 */
public class Main {

    private static final long[] SAMPLE_SALARIES = {25000L, 30000L, 28000L, 35000L, 32000L};
    private static final int PREVIEW_THRESHOLD = 20;
    private static final int PREVIEW_EDGE_COUNT = 10;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        printBanner();
        FenwickTree fenwickTree = initializeDataset(scanner);
        if (fenwickTree == null) {
            System.out.println("Input ended. Exiting.");
            return;
        }

        runMenuLoop(scanner, fenwickTree);
    }

    private static void printBanner() {
        System.out.println("==========================================================");
        System.out.println("  Employee Salary Prefix Analytics (Case Study No. 42)");
        System.out.println("  Data Structure: 1-Indexed Fenwick Tree (BIT)");
        System.out.println("==========================================================");
    }

    private static FenwickTree initializeDataset(Scanner scanner) {
        while (true) {
            System.out.println("\nChoose initial dataset:");
            System.out.println("  1. Load sample dataset [25000, 30000, 28000, 35000, 32000]");
            System.out.println("  2. Enter custom employee salaries");

            Integer choice = readIntInRange(scanner, "Enter choice (1 or 2): ", 1, 2);
            if (choice == null) {
                return null;
            }

            if (choice == 1) {
                FenwickTree tree = new FenwickTree(SAMPLE_SALARIES);
                System.out.println("Loaded sample dataset with " + tree.size() + " employees.");
                return tree;
            }

            Integer count = readIntInRange(
                    scanner,
                    "Enter number of employees (" + FenwickTree.MIN_EMPLOYEES
                            + " to " + FenwickTree.MAX_EMPLOYEES + "): ",
                    FenwickTree.MIN_EMPLOYEES,
                    FenwickTree.MAX_EMPLOYEES);
            if (count == null) {
                return null;
            }

            long[] customSalaries = new long[count];
            for (int i = 0; i < count; i++) {
                Long salary = readLongInRange(
                        scanner,
                        "  Salary for employee " + (i + 1) + " (0 to " + FenwickTree.MAX_SALARY + "): ",
                        FenwickTree.MIN_SALARY,
                        FenwickTree.MAX_SALARY);
                if (salary == null) {
                    return null;
                }
                customSalaries[i] = salary;
            }

            FenwickTree tree = new FenwickTree(customSalaries);
            System.out.println("Loaded custom dataset with " + tree.size() + " employees.");
            return tree;
        }
    }

    private static void runMenuLoop(Scanner scanner, FenwickTree fenwickTree) {
        while (true) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. View current salaries");
            System.out.println("2. Query prefix total (positions 1 to k)");
            System.out.println("3. Query inclusive range total (positions left to right)");
            System.out.println("4. Replace one employee's salary");
            System.out.println("5. Run built-in sample walkthrough");
            System.out.println("6. Exit");

            Integer choice = readIntInRange(scanner, "Select an option (1-6): ", 1, 6);
            if (choice == null) {
                System.out.println("\nEnd of input reached. Exiting cleanly.");
                return;
            }

            
            switch (choice) {
                case 1 -> displaySalaries(fenwickTree);
                case 2 -> {
                    if (!handlePrefixQuery(scanner, fenwickTree)) {
                        System.out.println("\nEnd of input reached. Exiting cleanly.");
                        return;
                    }
                }
                case 3 -> {
                    if (!handleRangeQuery(scanner, fenwickTree)) {
                        System.out.println("\nEnd of input reached. Exiting cleanly.");
                        return;
                    }
                }
                case 4 -> {
                    if (!handleSalaryUpdate(scanner, fenwickTree)) {
                        System.out.println("\nEnd of input reached. Exiting cleanly.");
                        return;
                    }
                }
                case 5 -> runSampleWalkthrough();
                case 6 -> {
                    System.out.println("Exiting Employee Salary Prefix Analytics. Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid menu choice.");
            }
        }
    }

    private static void displaySalaries(FenwickTree fenwickTree) {
        int n = fenwickTree.size();
        System.out.println("\nCurrent Salaries (Total employees: " + n + "):");
        if (n <= PREVIEW_THRESHOLD) {
            for (int i = 1; i <= n; i++) {
                System.out.println("  Position " + i + ": ₹" + fenwickTree.getSalary(i));
            }
        } else {
            System.out.println("  (Showing first " + PREVIEW_EDGE_COUNT + " and last "
                    + PREVIEW_EDGE_COUNT + " positions)");
            for (int i = 1; i <= PREVIEW_EDGE_COUNT; i++) {
                System.out.println("  Position " + i + ": ₹" + fenwickTree.getSalary(i));
            }
            System.out.println("  ...");
            for (int i = n - PREVIEW_EDGE_COUNT + 1; i <= n; i++) {
                System.out.println("  Position " + i + ": ₹" + fenwickTree.getSalary(i));
            }
        }
        System.out.println("Total payroll across all " + n + " employees: ₹" + fenwickTree.prefixSum(n));
    }

    private static boolean handlePrefixQuery(Scanner scanner, FenwickTree fenwickTree) {
        Integer k = readIntInRange(
                scanner,
                "Enter prefix end position k (0 to " + fenwickTree.size() + "): ",
                0,
                fenwickTree.size());
        if (k == null) {
            return false;
        }

        long total = fenwickTree.prefixSum(k);
        System.out.println("prefixSum(" + k + ") = ₹" + total);
        return true;
    }

    private static boolean handleRangeQuery(Scanner scanner, FenwickTree fenwickTree) {
        int n = fenwickTree.size();
        while (true) {
            Integer left = readIntInRange(scanner, "Enter left position (1 to " + n + "): ", 1, n);
            if (left == null) {
                return false;
            }
            Integer right = readIntInRange(scanner, "Enter right position (1 to " + n + "): ", 1, n);
            if (right == null) {
                return false;
            }

            try {
                long total = fenwickTree.rangeSum(left, right);
                System.out.println("rangeSum(" + left + ", " + right + ") = ₹" + total);
                return true;
            } catch (IllegalArgumentException ex) {
                System.out.println("Error: " + ex.getMessage() + " Please try again.");
            }
        }
    }

    private static boolean handleSalaryUpdate(Scanner scanner, FenwickTree fenwickTree) {
        int n = fenwickTree.size();
        Integer index = readIntInRange(
                scanner,
                "Enter employee position to update (1 to " + n + "): ",
                1,
                n);
        if (index == null) {
            return false;
        }

        long oldSalary = fenwickTree.getSalary(index);
        System.out.println("Current salary at position " + index + ": ₹" + oldSalary);

        Long newSalary = readLongInRange(
                scanner,
                "Enter new salary (0 to " + FenwickTree.MAX_SALARY + "): ",
                FenwickTree.MIN_SALARY,
                FenwickTree.MAX_SALARY);
        if (newSalary == null) {
            return false;
        }

        long delta = newSalary - oldSalary;
        fenwickTree.updateSalary(index, newSalary);

        String signedDelta = (delta >= 0 ? "+" : "") + delta;
        System.out.println("Updated position " + index + ": old=₹" + oldSalary
                + ", new=₹" + fenwickTree.getSalary(index)
                + ", delta=" + signedDelta);
        return true;
    }

    /**
     * Runs the built-in sample walkthrough on a fresh FenwickTree instance
     * so the user's active dataset is never modified.
     */
    private static void runSampleWalkthrough() {
        System.out.println("\n==========================================================");
        System.out.println("  Built-in Sample Walkthrough (Fresh Sample Instance)");
        System.out.println("==========================================================");

        FenwickTree sample = new FenwickTree(SAMPLE_SALARIES);
        System.out.println("Initial salaries (positions 1..5): " + formatOneIndexed(sample.getSalariesArrayCopy()));
        System.out.println("Initial Fenwick tree (1..5):       " + formatOneIndexed(sample.getTreeArrayCopy()));

        long p0 = sample.prefixSum(0);
        long p3Before = sample.prefixSum(3);
        long r24Before = sample.rangeSum(2, 4);
        long p5Before = sample.prefixSum(5);

        System.out.println("\nInitial Queries:");
        System.out.println("  prefixSum(0)    = ₹" + p0);
        System.out.println("  prefixSum(3)    = ₹" + p3Before
                + "  [visits tree indices 3 -> 2; adds tree[3] + tree[2]]");
        System.out.println("  rangeSum(2, 4)  = ₹" + r24Before
                + "  [prefixSum(4) - prefixSum(1)]");
        System.out.println("  prefixSum(5)    = ₹" + p5Before);

        long oldSalary = sample.getSalary(2);
        long newSalary = 40000L;
        long delta = newSalary - oldSalary;
        sample.updateSalary(2, newSalary);

        System.out.println("\nPoint Correction: updateSalary(2, 40000)");
        System.out.println("  Old salary = ₹" + oldSalary + ", New salary = ₹" + sample.getSalary(2)
                + ", Delta = +" + delta);
        System.out.println("  Update path: index 2 -> 4 (next index 8 exceeds n = " + sample.size() + ")");
        System.out.println("  Updated salaries (1..5):           " + formatOneIndexed(sample.getSalariesArrayCopy()));
        System.out.println("  Updated Fenwick tree (1..5):       " + formatOneIndexed(sample.getTreeArrayCopy()));

        long p3After = sample.prefixSum(3);
        long r24After = sample.rangeSum(2, 4);
        long p5After = sample.prefixSum(5);

        System.out.println("\nQueries After Correction:");
        System.out.println("  getSalary(2)    = ₹" + sample.getSalary(2));
        System.out.println("  prefixSum(3)    = ₹" + p3After);
        System.out.println("  rangeSum(2, 4)  = ₹" + r24After);
        System.out.println("  prefixSum(5)    = ₹" + p5After);
        System.out.println("==========================================================");
    }

    private static String formatOneIndexed(long[] array) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 1; i < array.length; i++) {
            if (i > 1) {
                sb.append(", ");
            }
            sb.append(array[i]);
        }
        sb.append("]");
        return sb.toString();
    }

    private static Integer readIntInRange(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return null;
            }
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                System.out.println("Error: Input cannot be empty. Please enter an integer.");
                continue;
            }
            try {
                int value = Integer.parseInt(line);
                if (value < min || value > max) {
                    System.out.println("Error: Value must be between " + min + " and " + max + ".");
                    continue;
                }
                return value;
            } catch (NumberFormatException ex) {
                System.out.println("Error: '" + line + "' is not a valid integer. Please try again.");
            }
        }
    }

    private static Long readLongInRange(Scanner scanner, String prompt, long min, long max) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return null;
            }
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                System.out.println("Error: Input cannot be empty. Please enter a whole number.");
                continue;
            }
            try {
                long value = Long.parseLong(line);
                if (value < min || value > max) {
                    System.out.println("Error: Value must be between " + min + " and " + max + ".");
                    continue;
                }
                return value;
            } catch (NumberFormatException ex) {
                System.out.println("Error: '" + line + "' is not a valid whole number. Please try again.");
            }
        }
    }
}
