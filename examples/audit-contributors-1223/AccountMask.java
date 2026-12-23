// 审计演示样例 · 隐藏账户中段并处理短账号，仅使用模拟数据。
public final class AccountMask {
    static String mask(String account) {
        int length = account.length();
        if (length <= 4) {
            return "*".repeat(length);
        }
        return "*".repeat(length - 4) + account.substring(length - 4);
    }

    public static void main(String[] args) {
        assert mask("12345678").equals("****5678");
        assert mask("123").equals("***");
        assert mask("").isEmpty();
    }
}
