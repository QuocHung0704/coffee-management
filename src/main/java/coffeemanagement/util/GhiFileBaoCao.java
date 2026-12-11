package coffeemanagement.util;

import coffeemanagement.dto.BaoCaoView;
import coffeemanagement.dto.CotBaoCao;
import coffeemanagement.exception.BusinessException;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public final class GhiFileBaoCao {

    private static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter LUC_LAP = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");
    private static final byte[] BOM_UTF8 = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};

    private GhiFileBaoCao() {}

    public static byte[] txt(BaoCaoView baoCao) {
        StringBuilder sb = new StringBuilder();
        sb.append(baoCao.tieuDe().toUpperCase()).append("\r\n");
        sb.append(baoCao.khoangNgay()).append("\r\n");
        sb.append("Lập lúc: ").append(LocalDateTime.now().format(LUC_LAP)).append("\r\n\r\n");
        sb.append(String.join("\t", baoCao.cot().stream().map(CotBaoCao::tieuDe).toList())).append("\r\n");
        for (List<Object> hang : baoCao.dong()) {
            sb.append(dongVanBan(baoCao.cot(), hang)).append("\r\n");
        }
        sb.append(dongVanBan(baoCao.cot(), baoCao.tong())).append("\r\n");
        if (baoCao.ghiChu() != null) {
            sb.append("\r\nGhi chú: ").append(baoCao.ghiChu()).append("\r\n");
        }
        return coBom(sb.toString());
    }

    public static byte[] sql(BaoCaoView baoCao) {
        String bang = "BAOCAO_" + baoCao.muc().name();
        List<CotBaoCao> cot = baoCao.cot();
        String dsCot = String.join(", ", cot.stream().map(CotBaoCao::tenCot).toList());
        StringBuilder sb = new StringBuilder();
        sb.append("-- ").append(baoCao.tieuDe()).append("\r\n");
        sb.append("-- ").append(baoCao.khoangNgay()).append("\r\n");
        sb.append("-- Lập lúc: ").append(LocalDateTime.now().format(LUC_LAP)).append("\r\n");
        if (baoCao.ghiChu() != null) {
            sb.append("-- Ghi chú: ").append(baoCao.ghiChu()).append("\r\n");
        }
        sb.append("\r\nIF OBJECT_ID('").append(bang).append("', 'U') IS NOT NULL DROP TABLE ").append(bang).append(";\r\n");
        sb.append("CREATE TABLE ").append(bang).append(" (\r\n");
        for (int i = 0; i < cot.size(); i++) {
            sb.append("    ").append(cot.get(i).tenCot()).append(' ').append(kieuSql(cot.get(i)))
                    .append(i < cot.size() - 1 ? ",\r\n" : "\r\n");
        }
        sb.append(");\r\n\r\n");
        for (List<Object> hang : baoCao.dong()) {
            sb.append("INSERT INTO ").append(bang).append(" (").append(dsCot).append(") VALUES (");
            for (int i = 0; i < cot.size(); i++) {
                sb.append(giaTriSql(cot.get(i), hang.get(i))).append(i < cot.size() - 1 ? ", " : "");
            }
            sb.append(");\r\n");
        }
        sb.append("\r\n-- ").append(dongVanBan(cot, baoCao.tong()).replace('\t', ' ')).append("\r\n");
        return coBom(sb.toString());
    }

    public static byte[] xlsx(BaoCaoView baoCao) {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet(baoCao.muc().getNhan());
            List<CotBaoCao> cot = baoCao.cot();

            Font fontDam = workbook.createFont();
            fontDam.setBold(true);
            Font fontTieuDe = workbook.createFont();
            fontTieuDe.setBold(true);
            fontTieuDe.setFontHeightInPoints((short) 14);

            CellStyle kieuTieuDe = workbook.createCellStyle();
            kieuTieuDe.setFont(fontTieuDe);
            CellStyle kieuDauCot = khung(workbook.createCellStyle());
            kieuDauCot.setFont(fontDam);
            kieuDauCot.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            kieuDauCot.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            CellStyle kieuChu = khung(workbook.createCellStyle());
            CellStyle kieuNgay = khung(workbook.createCellStyle());
            kieuNgay.setDataFormat(workbook.createDataFormat().getFormat("dd/mm/yyyy"));
            CellStyle kieuSo = khung(workbook.createCellStyle());
            kieuSo.setDataFormat(workbook.createDataFormat().getFormat("#,##0"));
            CellStyle kieuTongChu = khung(workbook.createCellStyle());
            kieuTongChu.setFont(fontDam);
            CellStyle kieuTongSo = khung(workbook.createCellStyle());
            kieuTongSo.setFont(fontDam);
            kieuTongSo.setDataFormat(workbook.createDataFormat().getFormat("#,##0"));

            int soDong = 0;
            Row tieuDe = sheet.createRow(soDong++);
            Cell oTieuDe = tieuDe.createCell(0);
            oTieuDe.setCellValue(baoCao.tieuDe().toUpperCase());
            oTieuDe.setCellStyle(kieuTieuDe);
            sheet.createRow(soDong++).createCell(0).setCellValue(baoCao.khoangNgay());
            sheet.createRow(soDong++).createCell(0).setCellValue("Lập lúc: " + LocalDateTime.now().format(LUC_LAP));
            if (cot.size() > 1) {
                sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, cot.size() - 1));
                sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, cot.size() - 1));
                sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, cot.size() - 1));
            }
            soDong++;

            Row dauCot = sheet.createRow(soDong++);
            for (int i = 0; i < cot.size(); i++) {
                Cell o = dauCot.createCell(i);
                o.setCellValue(cot.get(i).tieuDe());
                o.setCellStyle(kieuDauCot);
            }
            for (List<Object> hang : baoCao.dong()) {
                Row dong = sheet.createRow(soDong++);
                for (int i = 0; i < cot.size(); i++) {
                    Cell o = dong.createCell(i);
                    Object giaTri = hang.get(i);
                    switch (cot.get(i).kieu()) {
                        case NGAY -> {
                            o.setCellValue((LocalDate) giaTri);
                            o.setCellStyle(kieuNgay);
                        }
                        case SO, TIEN -> {
                            o.setCellValue(((Number) giaTri).doubleValue());
                            o.setCellStyle(kieuSo);
                        }
                        case CHU -> {
                            o.setCellValue(String.valueOf(giaTri));
                            o.setCellStyle(kieuChu);
                        }
                    }
                }
            }
            Row tong = sheet.createRow(soDong++);
            for (int i = 0; i < cot.size(); i++) {
                Cell o = tong.createCell(i);
                Object giaTri = baoCao.tong().get(i);
                if (giaTri instanceof Number so) {
                    o.setCellValue(so.doubleValue());
                    o.setCellStyle(kieuTongSo);
                } else {
                    o.setCellValue(String.valueOf(giaTri));
                    o.setCellStyle(kieuTongChu);
                }
            }
            if (baoCao.ghiChu() != null) {
                sheet.createRow(soDong + 1).createCell(0).setCellValue("Ghi chú: " + baoCao.ghiChu());
            }
            for (int i = 0; i < cot.size(); i++) {
                sheet.setColumnWidth(i, doRongCot(baoCao, i) * 256);
            }
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new BusinessException("Không tạo được file Excel, vui lòng thử lại.");
        }
    }

    public static String dinhDangSo(Object giaTri) {
        DecimalFormat dinhDang = new DecimalFormat("#,##0", DecimalFormatSymbols.getInstance(Locale.forLanguageTag("vi-VN")));
        return dinhDang.format(giaTri);
    }

    private static String dongVanBan(List<CotBaoCao> cot, List<Object> hang) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cot.size(); i++) {
            Object giaTri = hang.get(i);
            if (i > 0) {
                sb.append('\t');
            }
            if (giaTri instanceof LocalDate ngay) {
                sb.append(ngay.format(NGAY));
            } else if (giaTri instanceof Number) {
                sb.append(dinhDangSo(giaTri));
            } else {
                sb.append(giaTri);
            }
        }
        return sb.toString();
    }

    private static String kieuSql(CotBaoCao cot) {
        return switch (cot.kieu()) {
            case NGAY -> "date";
            case SO -> "int";
            case TIEN -> "decimal(18, 2)";
            case CHU -> "nvarchar(255)";
        };
    }

    private static String giaTriSql(CotBaoCao cot, Object giaTri) {
        return switch (cot.kieu()) {
            case NGAY -> "'" + giaTri + "'";
            case SO -> String.valueOf(((Number) giaTri).longValue());
            case TIEN -> ((BigDecimal) giaTri).setScale(2, RoundingMode.HALF_UP).toPlainString();
            case CHU -> "N'" + String.valueOf(giaTri).replace("'", "''") + "'";
        };
    }

    private static int doRongCot(BaoCaoView baoCao, int cot) {
        int rong = baoCao.cot().get(cot).tieuDe().length();
        for (List<Object> hang : baoCao.dong()) {
            Object giaTri = hang.get(cot);
            String chu = giaTri instanceof Number ? dinhDangSo(giaTri) : String.valueOf(giaTri);
            rong = Math.max(rong, chu.length());
        }
        return Math.min(rong + 4, 60);
    }

    private static CellStyle khung(CellStyle kieu) {
        kieu.setBorderTop(BorderStyle.THIN);
        kieu.setBorderBottom(BorderStyle.THIN);
        kieu.setBorderLeft(BorderStyle.THIN);
        kieu.setBorderRight(BorderStyle.THIN);
        return kieu;
    }

    private static byte[] coBom(String noiDung) {
        byte[] than = noiDung.getBytes(StandardCharsets.UTF_8);
        byte[] ketQua = new byte[BOM_UTF8.length + than.length];
        System.arraycopy(BOM_UTF8, 0, ketQua, 0, BOM_UTF8.length);
        System.arraycopy(than, 0, ketQua, BOM_UTF8.length, than.length);
        return ketQua;
    }
}
