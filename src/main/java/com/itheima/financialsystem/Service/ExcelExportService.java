package com.itheima.financialsystem.Service;

import com.itheima.financialsystem.Mapper.ExpenseMapper;
import com.itheima.financialsystem.Mapper.IncomeMapper;
import com.itheima.financialsystem.pojo.DTO.DateQueryDTO;
import com.itheima.financialsystem.pojo.entity.financeExpense;
import com.itheima.financialsystem.pojo.entity.financeIncome;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.util.List;

@Service
public class ExcelExportService {

    @Autowired
    private ExpenseMapper expenseMapper;
    @Autowired
    private IncomeMapper incomeMapper;

    public void export(DateQueryDTO dateQueryDTO, HttpServletResponse response) {
        try {
            List<financeExpense> expenses = expenseMapper.listByDateRange(dateQueryDTO);
            List<financeIncome> incomes = incomeMapper.listByDateRange(dateQueryDTO);

            double totalIncome = incomes.stream().mapToDouble(financeIncome::getIncomeAmount).sum();
            double totalExpense = expenses.stream().mapToDouble(financeExpense::getExpenseAmount).sum();
            double net = totalIncome - totalExpense;

            // Build date string
            String dateStr = buildDateString(dateQueryDTO);

            // Read template
            InputStream templateStream = getClass().getClassLoader().getResourceAsStream("templates/account.xlsx");
            XSSFWorkbook workbook = new XSSFWorkbook(templateStream);
            Sheet sheet = workbook.getSheetAt(0);

            // ---- Overview section (Row 4, 0-indexed: 3) ----
            Row overviewRow = sheet.getRow(3);
            setCellValue(overviewRow, 2, dateStr, workbook);      // C4: date
            setCellValue(overviewRow, 4, totalIncome, workbook);  // E4: total income
            setCellValue(overviewRow, 6, totalExpense, workbook); // G4: total expense
            setCellValue(overviewRow, 8, net, workbook);          // I4: net

            // ---- Detail section ----
            int dataStartRow = 6; // Row 7 (0-indexed)

            // Clear old data rows (row 7 to 36)
            for (int i = dataStartRow; i <= 35; i++) {
                Row r = sheet.getRow(i);
                if (r != null) {
                    sheet.removeRow(r);
                }
            }

            // Fill income detail (columns B-E)
            int rowIdx = dataStartRow;
            for (financeIncome income : incomes) {
                Row row = sheet.createRow(rowIdx++);
                createCellWithStyle(row, 1, income.getUserId(), workbook);      // B: 用户ID
                createCellWithStyle(row, 2, income.getIncomeId(), workbook);    // C: 收入单号
                createCellWithStyle(row, 3, income.getIncomeAmount(), workbook);// D: 收入金额
                createCellWithStyle(row, 4, income.getIncomeSource(), workbook);// E: 收入来源
            }

            // Fill expense detail (columns F-I), reusing rows if incomes are fewer
            int maxRows = Math.max(incomes.size(), expenses.size());
            int expenseRowIdx = dataStartRow;
            for (financeExpense expense : expenses) {
                Row row = sheet.getRow(expenseRowIdx);
                if (row == null) {
                    row = sheet.createRow(expenseRowIdx);
                }
                createCellWithStyle(row, 5, expense.getUserId(), workbook);      // F: 用户ID
                createCellWithStyle(row, 6, expense.getExpenseId(), workbook);   // G: 支出单号
                createCellWithStyle(row, 7, expense.getExpenseAmount(), workbook);// H: 支出金额
                createCellWithStyle(row, 8, expense.getPayWay(), workbook);      // I: 支付方式
                expenseRowIdx++;
            }

            // Set response headers
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("UTF-8");
            String fileName = URLEncoder.encode("运营数据报表.xlsx", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName);

            workbook.write(response.getOutputStream());
            workbook.close();
            templateStream.close();
        } catch (Exception e) {
            throw new RuntimeException("导出Excel失败", e);
        }
    }

    private String buildDateString(DateQueryDTO dto) {
        if (dto.getDate() != null && !dto.getDate().isEmpty()) {
            return dto.getDate();
        }
        if (dto.getBeginTime() != null && dto.getEndTime() != null) {
            return dto.getBeginTime().toLocalDate() + " ~ " + dto.getEndTime().toLocalDate();
        }
        if (dto.getBeginTime() != null) {
            return dto.getBeginTime().toLocalDate().toString();
        }
        return LocalDate.now().toString();
    }

    private void setCellValue(Row row, int colIndex, Object value, Workbook workbook) {
        Cell cell = row.getCell(colIndex);
        if (cell == null) {
            cell = row.createCell(colIndex);
        }
        CellStyle style = workbook.createCellStyle();
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
            DataFormat format = workbook.createDataFormat();
            style.setDataFormat(format.getFormat("#,##0.00"));
        } else if (value != null) {
            cell.setCellValue(value.toString());
        } else {
            cell.setCellValue("");
        }
        cell.setCellStyle(style);
    }

    private void createCellWithStyle(Row row, int colIndex, Object value, Workbook workbook) {
        Cell cell = row.createCell(colIndex);
        CellStyle style = workbook.createCellStyle();
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
        } else if (value != null) {
            cell.setCellValue(value.toString());
        } else {
            cell.setCellValue("");
        }
        cell.setCellStyle(style);
    }
}