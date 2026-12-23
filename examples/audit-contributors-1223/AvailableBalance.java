// 审计演示样例 · 计算冻结与在途扣款后的可用余额，仅使用模拟数据。
public final class AvailableBalance {
    static long available(long ledger, long frozen, long pending) {
        if (ledger < 0 || frozen < 0 || pending < 0) {
            throw new IllegalArgumentException("金额不能为负");
        }
        long spendable = Math.max(0, ledger - frozen);
        return Math.max(0, spendable - pending);
    }

    public static void main(String[] args) {
        assert available(12000, 1500, 500) == 10000;
        assert available(400, 500, 0) == 0;
        assert available(900, 300, 700) == 0;
    }
}
