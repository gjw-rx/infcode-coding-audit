// 审计演示样例 · 按逾期天数划分账龄区间，仅使用模拟数据。
public final class OverdueBuckets {
    static String bucket(int days) {
        if (days <= 0) {
            return "未逾期";
        }
        if (days <= 30) {
            return "1-30";
        }
        return days <= 90 ? "31-90" : "90+";
    }

    public static void main(String[] args) {
        assert bucket(-1).equals("未逾期");
        assert bucket(30).equals("1-30");
        assert bucket(31).equals("31-90");
        assert bucket(90).equals("31-90");
        assert bucket(91).equals("90+");
    }
}
