// 审计演示样例 · 覆盖退款窗口边界和超过期限的场景，仅使用模拟数据。
public final class RefundWindow {
    static boolean open(int paidDay, int requestDay, int days) {
        long elapsed = (long) requestDay - paidDay;
        return elapsed >= 0 && elapsed <= days;
    }

    public static void main(String[] args) {
        assert open(10, 10, 0);
        assert open(10, 17, 7);
        assert !open(10, 18, 7);
        assert !open(10, 9, 7);
    }
}
