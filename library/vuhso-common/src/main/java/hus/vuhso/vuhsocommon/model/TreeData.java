package hus.vuhso.vuhsocommon.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.Transient;
import jakarta.persistence.MappedSuperclass;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@MappedSuperclass
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonIgnoreProperties({"nodeId", "parentNodeId", "childrenTyped"})
public abstract class TreeData<I> {
    @Transient
    private Integer level = 0;

    @Transient
    private List<TreeData<I>> children;

    public abstract I getNodeId();
    public abstract I getParentNodeId();

    public boolean isRoot() {
        return getParentNodeId() == null;
    }

    public boolean hasChildren() {
        return children != null && !children.isEmpty();
    }

    public void setChildren(List<? extends TreeData<I>> children) {
        if (children == null || children.isEmpty()) {
            this.children = new ArrayList<>();
            return;
        }
        this.children = new ArrayList<>(children);
    }

    @SuppressWarnings("unchecked")
    public <T extends TreeData<I>> List<T> getChildrenTyped() {
        if (children == null || children.isEmpty()) {
            return Collections.emptyList();
        }
        return (List<T>) children;
    }

    public Integer getLevel() { return level; }
    public void setLevel(Integer level) { this.level = level; }
    public List<TreeData<I>> getChildren() { return children; }
}
