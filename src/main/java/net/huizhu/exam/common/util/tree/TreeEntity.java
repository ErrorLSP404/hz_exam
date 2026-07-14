package net.huizhu.exam.common.util.tree;

public interface TreeEntity<T,E> {

    public Long getId();

    public Long getParentId();

    public void setChildList(T childList);

    public <T> T getChildList();

    public Integer getSort(E e);
}
