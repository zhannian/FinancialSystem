package com.itheima.financialsystem.Service;

import com.itheima.financialsystem.pojo.VO.ExpenseVO;
import com.itheima.financialsystem.pojo.VO.IncomeVO;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDate;

public interface DateService {
    ExpenseVO getExpenseDate(LocalDate begin, LocalDate end);
    IncomeVO getIncomeDate(LocalDate begin, LocalDate end);
    void exportaccountData(LocalDate begin, LocalDate end, HttpServletResponse response);
}