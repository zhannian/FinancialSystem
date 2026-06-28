package com.itheima.financialsystem.Service.Impl;

import com.itheima.financialsystem.Common.Context.BaseContext;
import com.itheima.financialsystem.Mapper.ExpenseMapper;
import com.itheima.financialsystem.Mapper.IncomeMapper;
import com.itheima.financialsystem.Service.DateService;
import com.itheima.financialsystem.Service.ExcelExportService;
import com.itheima.financialsystem.pojo.DTO.DateQueryDTO;
import com.itheima.financialsystem.pojo.VO.ExpenseVO;
import com.itheima.financialsystem.pojo.VO.IncomeVO;
import com.itheima.financialsystem.pojo.entity.financeExpense;
import com.itheima.financialsystem.pojo.entity.financeIncome;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class DateServiceImpl implements DateService {

    @Autowired
    private ExpenseMapper expenseMapper;
    @Autowired
    private IncomeMapper incomeMapper;
    @Autowired
    private ExcelExportService excelExportService;

    private DateQueryDTO buildDateQueryDTO(LocalDate begin, LocalDate end, Integer userId) {
        DateQueryDTO dto = new DateQueryDTO();
        dto.setBeginTime(begin.atStartOfDay());
        dto.setEndTime(end.atTime(LocalTime.MAX));
        dto.setUserId(userId);
        return dto;
    }

    @Override
    public ExpenseVO getExpenseDate(LocalDate begin, LocalDate end) {
        String role = BaseContext.getCurrentRole();
        Integer userId = "user".equals(role) ? Math.toIntExact(BaseContext.getCurrentId()) : null;
        DateQueryDTO dto = buildDateQueryDTO(begin, end, userId);
        List<financeExpense> records = expenseMapper.listByDateRange(dto);
        double total = records.stream().mapToDouble(financeExpense::getExpenseAmount).sum();
        return ExpenseVO.builder().totalExpense(total).records(records).build();
    }

    @Override
    public IncomeVO getIncomeDate(LocalDate begin, LocalDate end) {
        String role = BaseContext.getCurrentRole();
        Integer userId = "user".equals(role) ? Math.toIntExact(BaseContext.getCurrentId()) : null;
        DateQueryDTO dto = buildDateQueryDTO(begin, end, userId);
        List<financeIncome> records = incomeMapper.listByDateRange(dto);
        double total = records.stream().mapToDouble(financeIncome::getIncomeAmount).sum();
        return IncomeVO.builder().totalIncome(total).records(records).build();
    }

    @Override
    public void exportaccountData(LocalDate begin, LocalDate end, HttpServletResponse response) {
        String role = BaseContext.getCurrentRole();
        Integer userId = "user".equals(role) ? Math.toIntExact(BaseContext.getCurrentId()) : null;
        DateQueryDTO dto = buildDateQueryDTO(begin, end, userId);
        excelExportService.export(dto, response);
    }
}