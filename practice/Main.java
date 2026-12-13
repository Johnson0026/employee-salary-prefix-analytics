/**
 * Standalone practice version of Employee Salary Prefix Analytics for live coding.
 * Note: This simplified version assumes valid inputs; see src/FenwickTree.java
 * and src/Main.java for full input validation and error handling.
 */
public class Main {

    private final int n;
    private final long[] salaries;
    private final long[] tree;

    public Main(long[] initialSalaries) {
        this.n = initialSalaries.length;
        this.salaries = new long[n + 1];
        this.tree = new long[n + 1];
        for (int i = 0; i < n; i++) {
            add(i + 1, initialSalaries[i]);
        }
    }

    public void add(int index, long delta) {
        salaries[index] += delta;
        for (int i = index; i <= n; i += i & -i) {
            tree[i] += delta;
        }
    }

    public void updateSalary(int index, long newSalary) {
        long delta = newSalary - salaries[index];
        add(index, delta);
    }

    public long prefixSum(int k) {
        long sum = 0;
        for (int i = k; i > 0; i -= i & -i) {
            sum += tree[i];
        }
        return sum;
    }

    public long rangeSum(int left, int right) {
        return prefixSum(right) - prefixSum(left - 1);
    }

    public static void main(String[] args) {
        long[] sample = {25000, 30000, 28000, 35000, 32000};
        Main ft = new Main(sample);

        System.out.println("Before correction:");
        System.out.println("prefixSum(0)   = " + ft.prefixSum(0));
        System.out.println("prefixSum(3)   = " + ft.prefixSum(3));
        System.out.println("rangeSum(2, 4) = " + ft.rangeSum(2, 4));
        System.out.println("prefixSum(5)   = " + ft.prefixSum(5));

        ft.updateSalary(2, 40000);

        System.out.println("\nAfter updateSalary(2, 40000):");
        System.out.println("prefixSum(3)   = " + ft.prefixSum(3));
        System.out.println("rangeSum(2, 4) = " + ft.rangeSum(2, 4));
        System.out.println("prefixSum(5)   = " + ft.prefixSum(5));
    }
}
