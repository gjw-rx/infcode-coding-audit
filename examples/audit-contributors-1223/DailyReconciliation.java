// 审计演示样例 · 计算日终借贷差额并核对期末余额，仅使用模拟数据。
public final class DailyReconciliation {
    static long difference(long opening, long incoming, long outgoing, long closing) {
        long balance = Math.addExact(opening, incoming);
        long expected = Math.subtractExact(balance, outgoing);
        return Math.subtractExact(expected, closing);
    }

    public static void main(String[] args) {
        assert difference(900, 300, 150, 1050) == 0;
        assert difference(900, 300, 150, 1000) == 50;
        assert difference(0, 0, 0, 30) == -30;
    }
}
