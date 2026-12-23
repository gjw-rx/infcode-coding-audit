// 审计演示样例 · 拆分取款金额与剩余零钞，仅使用模拟数据。
public final class CashAllocation {
    static int[] split(int amount, int denomination) {
        if (amount < 0 || denomination <= 0) {
            throw new IllegalArgumentException("金额或面额无效");
        }
        int notes = amount / denomination;
        int remainder = amount % denomination;
        return new int[] { notes, remainder };
    }

    public static void main(String[] args) {
        assert split(265, 50)[0] == 5;
        assert split(265, 50)[1] == 15;
        assert split(100, 100)[1] == 0;
    }
}
