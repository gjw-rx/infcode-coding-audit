// 审计演示样例 · 校验单笔与当日累计转账额度，仅使用模拟数据。
public final class TransferLimit {
    static boolean allows(long amount, long single, long daily, long used) {
        if (amount <= 0 || used < 0 || used > daily) {
            return false;
        }
        long remaining = daily - used;
        return amount <= Math.min(single, remaining);
    }

    public static void main(String[] args) {
        assert allows(400, 500, 900, 500);
        assert !allows(401, 500, 900, 500);
        assert !allows(501, 500, 900, 0);
        assert !allows(0, 500, 900, 0);
    }
}
