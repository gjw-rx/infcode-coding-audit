// 审计演示样例 · 汇总批次入账金额并排除冲正记录，仅使用模拟数据。
public final class BatchSummary {
    static long incoming(long... records) {
        long sum = 0;
        for (long amount : records) {
            if (amount > 0) {
                sum = Math.addExact(sum, amount);
            }
        }
        return sum;
    }

    public static void main(String[] args) {
        assert incoming(100, 20, -5) == 120;
        assert incoming(-7, 0) == 0;
        assert incoming() == 0;
    }
}
