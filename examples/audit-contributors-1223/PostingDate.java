// 审计演示样例 · 顺延周末入账日期，仅使用模拟数据。
public final class PostingDate {
    static java.time.LocalDate adjust(java.time.LocalDate day) {
        return switch (day.getDayOfWeek()) {
            case SATURDAY -> day.plusDays(2);
            case SUNDAY -> day.plusDays(1);
            default -> day;
        };
    }

    public static void main(String[] args) {
        assert adjust(java.time.LocalDate.of(2026, 12, 19)).getDayOfMonth() == 21;
        assert adjust(java.time.LocalDate.of(2026, 12, 20)).getDayOfMonth() == 21;
        assert adjust(java.time.LocalDate.of(2026, 12, 21)).getDayOfMonth() == 21;
    }
}
