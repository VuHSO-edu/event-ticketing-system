package hus.vuhso.vuhsocommon.util;

import hus.vuhso.vuhsocommon.model.Pagination;

import java.util.Collection;

public class PaginationUtils {
    private PaginationUtils() {}

    public static int getPageNumber(Pagination pagination) {
        return pagination != null ? pagination.getPage() : 0;
    }

    public static int getPageSize(Collection<?> data, Pagination pagination) {
        if (pagination != null) {
            return pagination.getSize();
        }
        if (data != null) {
            return data.size();
        }
        return 0;
    }

    public static int getTotalPages(long totalElements, int pageSize) {
        return pageSize == 0 ? 0 : (int) Math.ceil((double) totalElements / (double) pageSize);
    }

    public static int getNumberOfElements(Collection<?> data) {
        return data != null ? data.size() : 0;
    }
}
