// 审计演示样例 · 补充支付返回码与未知状态映射，仅使用模拟数据。
public final class PaymentStatus {
    static String status(String code) {
        return switch (code) {
            case "00" -> "已完成";
            case "01" -> "处理中";
            case "02" -> "已拒绝";
            default -> "待查询";
        };
    }

    public static void main(String[] args) {
        assert status("00").equals("已完成");
        assert status("01").equals("处理中");
        assert status("99").equals("待查询");
    }
}
