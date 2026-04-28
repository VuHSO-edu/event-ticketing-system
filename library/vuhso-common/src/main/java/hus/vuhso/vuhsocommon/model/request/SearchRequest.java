package hus.vuhso.vuhsocommon.model.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import hus.vuhso.vuhsocommon.model.Pagination;
import hus.vuhso.vuhsocommon.model.SortField;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SearchRequest<T> {
    private T filter;
    private Pagination pagination;
    private List<SortField> sorts;

    public SearchRequest() {}

    public T getFilter() { return filter; }
    public void setFilter(T filter) { this.filter = filter; }
    public Pagination getPagination() { return pagination; }
    public void setPagination(Pagination pagination) { this.pagination = pagination; }
    public List<SortField> getSorts() { return sorts; }
    public void setSorts(List<SortField> sorts) { this.sorts = sorts; }
}
