package lab.util;

/** Một dòng trong danh sách file của trang level (JavaBean để JSP đọc bằng EL). */
public final class FileView {

    private final String name;
    private final String size;
    private final String url;
    private final String storedAs;

    public FileView(String name, long bytes, String url, String storedAs) {
        this.name = name;
        this.size = FileRules.humanSize(bytes);
        this.url = url;
        this.storedAs = storedAs;
    }

    public String getName() {
        return name;
    }

    public String getSize() {
        return size;
    }

    public String getUrl() {
        return url;
    }

    /** Tên thật trên đĩa (Level 5: UUID). */
    public String getStoredAs() {
        return storedAs;
    }
}
