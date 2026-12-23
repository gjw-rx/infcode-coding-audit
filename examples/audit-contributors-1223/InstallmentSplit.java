// 审计演示样例 · 将分期余数并入末期并核对本金合计，仅使用模拟数据。
public final class InstallmentSplit {
    static long amount(long principal, int periods, int index) {
        if (principal < 0 || periods <= 0 || index < 1 || index > periods) {
            throw new IllegalArgumentException("分期参数无效");
        }
        long base = principal / periods;
        return index == periods ? base + principal % periods : base;
    }

    public static void main(String[] args) {
        assert amount(100, 3, 1) == 33;
        assert amount(100, 3, 3) == 34;
        assert amount(101, 1, 1) == 101;
        assert amount(2, 4, 4) == 2;
    }
}
