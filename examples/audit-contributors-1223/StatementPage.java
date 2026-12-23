// 审计演示样例 · 处理流水分页末页与空结果，仅使用模拟数据。
public final class StatementPage {
    static int pages(int rows, int size) {
        if (rows < 0 || size <= 0) {
            throw new IllegalArgumentException("分页参数无效");
        }
        return rows == 0 ? 0 : (rows - 1) / size + 1;
    }

    public static void main(String[] args) {
        assert pages(0, 20) == 0;
        assert pages(20, 20) == 1;
        assert pages(21, 20) == 2;
        assert pages(Integer.MAX_VALUE, 2) == 1073741824;
    }
}
