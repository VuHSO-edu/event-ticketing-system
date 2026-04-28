package hus.vuhso.vuhsocommon.util;

import hus.vuhso.vuhsocommon.enums.SortDirection;
import hus.vuhso.vuhsocommon.model.SortField;
import hus.vuhso.vuhsocommon.model.response.PageableResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

public final class PageableUtils {
    private PageableUtils() {}

    public static Pageable toPageable(hus.vuhso.vuhsocommon.model.request.PageRequest pageRequest) {
        return toPageable(pageRequest, null);
    }

    public static Pageable toPageable(hus.vuhso.vuhsocommon.model.request.PageRequest pageRequest, List<SortField> defaultSorts) {
        int pageNum = pageRequest.getPage();
        int pageSize = pageRequest.getSize();

        Sort sort = buildSort(pageRequest.getSortBy(), pageRequest.getSortDirection(), defaultSorts);

        return PageRequest.of(pageNum, pageSize, sort);
    }

    public static Pageable toPageable(int page, int size) {
        return PageRequest.of(page, size);
    }

    public static Pageable toPageable(int page, int size, Sort sort) {
        return PageRequest.of(page, size, sort);
    }

    public static Sort buildSort(String sortBy, String sortDirection) {
        return buildSort(sortBy, sortDirection, null);
    }

    public static Sort buildSort(String sortBy, String sortDirection, List<SortField> defaultSorts) {
        Sort.Direction direction = parseDirection(sortDirection);

        if (sortBy != null && !sortBy.isBlank()) {
            return Sort.by(direction, sortBy);
        }

        if (defaultSorts != null && !defaultSorts.isEmpty()) {
            Sort.Order[] orders = defaultSorts.stream()
                    .map(sf -> new Sort.Order(
                            sf.getDirection() == SortDirection.DESC ? Sort.Direction.DESC : Sort.Direction.ASC,
                            sf.getField()
                    ))
                    .toArray(Sort.Order[]::new);
            return Sort.by(orders);
        }

        return Sort.unsorted();
    }

    public static Sort.Direction parseDirection(String direction) {
        if ("DESC".equalsIgnoreCase(direction)) {
            return Sort.Direction.DESC;
        }
        return Sort.Direction.ASC;
    }

    public static <T> PageableResponse<T> toPageableResponse(Page<?> page, List<T> content) {
        PageableResponse<T> response = new PageableResponse<>();
        response.setContent(content);
        response.setPageNumber(page.getNumber());
        response.setPageSize(page.getSize());
        response.setTotalPages(page.getTotalPages());
        response.setTotalElements(page.getTotalElements());
        response.setNumberOfElements(page.getNumberOfElements());
        return response;
    }

    public static <T> PageableResponse<T> toPageableResponse(List<T> content, long totalElements, int pageNumber, int pageSize) {
        int totalPages = pageSize > 0 ? (int) Math.ceil((double) totalElements / (double) pageSize) : 0;

        PageableResponse<T> response = new PageableResponse<>();
        response.setContent(content);
        response.setPageNumber(pageNumber);
        response.setPageSize(pageSize);
        response.setTotalPages(totalPages);
        response.setTotalElements(totalElements);
        response.setNumberOfElements(content.size());
        return response;
    }
}
