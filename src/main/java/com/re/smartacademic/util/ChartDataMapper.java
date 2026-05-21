package com.re.smartacademic.util;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * EXT-4: Chuyển kết quả query GROUP BY thành format Chart.js.
 *
 * Chart.js yêu cầu 2 mảng riêng: labels[] và data[].
 * Utility này tách Object[] từ JPQL ra đúng format đó,
 * tránh xử lý lẫn lộn logic UI trong Service hay Controller.
 *
 * Ví dụ đầu vào (từ countGroupByStatus):
 *   [ [PENDING, 3], [COMPLETED, 10], [CANCELLED, 2] ]
 *
 * Đầu ra:
 *   { "labels": ["PENDING","COMPLETED","CANCELLED"],
 *     "data":   [3, 10, 2] }
 */
public final class ChartDataMapper {

    private ChartDataMapper() {}

    /**
     * Map List<Object[]> có dạng [label, value] → { labels[], data[] }
     *
     * @param rows   kết quả query, mỗi row là Object[2]: [label, Number]
     * @return Map với key "labels" (List<String>) và "data" (List<Number>)
     */
    public static Map<String, List<?>> toChartData(List<Object[]> rows) {
        List<String> labels = rows.stream()
                .map(row -> row[0] != null ? row[0].toString() : "N/A")
                .toList();

        List<Number> data = rows.stream()
                .map(row -> row[1] instanceof Number n ? n : 0)
                .toList();

        Map<String, List<?>> result = new LinkedHashMap<>();
        result.put("labels", labels);
        result.put("data", data);
        return result;
    }
}