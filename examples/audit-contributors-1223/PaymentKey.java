// 审计演示样例 · 生成渠道与流水号组成的去重键，仅使用模拟数据。
public final class PaymentKey {
    static String key(String channel, String serial) {
        String source = channel.strip().toUpperCase(java.util.Locale.ROOT);
        String order = serial.strip();
        if (source.isEmpty() || order.isEmpty()) {
            throw new IllegalArgumentException("缺少渠道或流水号");
        }
        return source.length() + ":" + source + ":" + order;
    }

    public static void main(String[] args) {
        assert key("app", "0001").equals(key(" APP ", "0001"));
        assert !key("POS", "0001").equals(key("APP", "0001"));
        assert !key("A:B", "C").equals(key("A", "B:C"));
    }
}
