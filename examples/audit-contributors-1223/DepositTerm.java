// 审计演示样例 · 区分活期与不同期限的存款样例，仅使用模拟数据。
public final class DepositTerm {
    static String describe(int months) {
        return switch (months) {
            case 0 -> "活期";
            case 3, 6 -> "短期";
            case 12, 24, 36 -> "一年及以上";
            default -> "其他期限";
        };
    }

    public static void main(String[] args) {
        assert describe(0).equals("活期");
        assert describe(6).equals("短期");
        assert describe(24).equals("一年及以上");
        assert describe(8).equals("其他期限");
    }
}
