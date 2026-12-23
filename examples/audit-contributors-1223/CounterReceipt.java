// 审计演示样例 · 格式化柜面回单流水号，仅使用模拟数据。
public final class CounterReceipt {
    static String format(int counter, int sequence) {
        if (counter < 1 || counter > 99 || sequence < 1 || sequence > 9999) {
            throw new IllegalArgumentException("柜台编号或流水号越界");
        }
        return String.format(java.util.Locale.ROOT, "%02d-%04d", counter, sequence);
    }

    public static void main(String[] args) {
        assert format(3, 16).equals("03-0016");
        assert format(99, 9999).equals("99-9999");
    }
}
