// 审计演示样例 · 检查网点编号格式，仅使用模拟数据。
public final class BranchNumber {
    static boolean valid(String code) {
        if (code == null || code.length() != 6) {
            return false;
        }
        return code.chars().allMatch(c -> c >= '0' && c <= '9');
    }

    public static void main(String[] args) {
        assert valid("000021");
        assert !valid("0021");
        assert !valid("A00021");
        assert !valid(null);
    }
}
