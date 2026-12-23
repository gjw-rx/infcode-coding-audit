// 审计演示样例 · 判断卡片在到期月份内是否有效，仅使用模拟数据。
public final class CardExpiry {
    static boolean active(String expiry, String month) {
        java.time.YearMonth end = java.time.YearMonth.parse(expiry);
        java.time.YearMonth current = java.time.YearMonth.parse(month);
        return !current.isAfter(end);
    }

    public static void main(String[] args) {
        assert active("2027-01", "2026-12");
        assert active("2027-01", "2027-01");
        assert !active("2027-01", "2027-02");
    }
}
