package tr.alperendemir.headDatabase.config;

import java.time.LocalDate;
import java.util.List;

/** Featured-tag specs: {@code title:id,id…:search:MM-DD:MM-DD}. */
public final class FeaturedTags {

    private FeaturedTags() {
    }

    public static FeaturedTag parse(String spec) {
        String[] parts = spec.split(":");
        String title = parts[0];
        List<Integer> ids = parts.length > 1
                ? List.of(parts[1].split(",")).stream().mapToInt(Integer::parseInt).boxed().toList()
                : List.of();
        String search = parts.length > 2 ? parts[2] : "";
        int[] start = parts.length > 3 ? parseMonthDay(parts[3]) : new int[]{1, 1};
        int[] end = parts.length > 4 ? parseMonthDay(parts[4]) : new int[]{12, 31};
        return new FeaturedTag(title, ids, search, start[0], start[1], end[0], end[1]);
    }

    private static int[] parseMonthDay(String md) {
        String[] p = md.split("-");
        return new int[]{Integer.parseInt(p[0]), Integer.parseInt(p[1])};
    }

    public record FeaturedTag(String title, List<Integer> ids, String search,
                              int startMonth, int startDay, int endMonth, int endDay) {

        public boolean isActive(LocalDate date) {
            int md = date.getMonthValue() * 100 + date.getDayOfMonth();
            int start = startMonth * 100 + startDay;
            int end = endMonth * 100 + endDay;
            return start <= end ? (md >= start && md <= end) : (md >= start || md <= end);
        }
    }
}
