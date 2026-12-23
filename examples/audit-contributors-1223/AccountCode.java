// 审计演示样例 · 保留账户分类码的前导零，仅使用模拟数据。
public final class AccountCode {
    static String normalize(String raw) {
        String code = raw.strip();
        if (!code.matches("[0-9]{1,4}")) {
            throw new IllegalArgumentException("分类码必须为 1 至 4 位数字");
        }
        return "0".repeat(4 - code.length()) + code;
    }

    public static void main(String[] args) {
        assert normalize("8").equals("0008");
        assert normalize(" 21 ").equals("0021");
        assert normalize("0032").equals("0032");
    }
}
