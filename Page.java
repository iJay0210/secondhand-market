import java.util.List;

public class Page<T> {
    private final List<T> items;
    private final int total;
    private final int page;
    private final int pageSize;

    public Page(List<T> items, int total, int page, int pageSize) {
        this.items = items;
        this.total = total;
        this.page = page;
        this.pageSize = pageSize;
    }

    public List<T> getItems() {
        return items;
    }

    public int getTotal() {
        return total;
    }

    public int getPage() {
        return page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public int getTotalPages() {
        return (total + pageSize - 1) / pageSize;
    }

    public boolean hasNext() {
        return page < getTotalPages();
    }

    @Override
    public String toString() {
        return "第 " + page + "/" + getTotalPages() + "页，共 " + total + " 条，本页 " + items.size() + " 条";
    }
}
