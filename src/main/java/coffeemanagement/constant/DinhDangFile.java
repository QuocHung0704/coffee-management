package coffeemanagement.constant;

public enum DinhDangFile {
    TXT(".txt", "Text File", "text/plain; charset=UTF-8"),
    XLSX(".xlsx", "Excel File", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
    SQL(".sql", "SQL File", "application/sql; charset=UTF-8");

    private final String duoi;
    private final String nhan;
    private final String contentType;

    DinhDangFile(String duoi, String nhan, String contentType) {
        this.duoi = duoi;
        this.nhan = nhan;
        this.contentType = contentType;
    }

    public String getDuoi() {
        return duoi;
    }

    public String getNhan() {
        return nhan;
    }

    public String getContentType() {
        return contentType;
    }
}
