package com.itheima.financialsystem.Controller;

import com.itheima.financialsystem.Common.Result.Result;
import com.itheima.financialsystem.Service.DateService;
import com.itheima.financialsystem.pojo.VO.ExpenseVO;
import com.itheima.financialsystem.pojo.VO.IncomeVO;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDate;

@RestController
@RequestMapping("/date")
public class DateController {
    @Autowired
    private DateService dateService;

    @GetMapping("/expensedate")
    public Result<ExpenseVO> getExpenseDate(@DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
                                            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        ExpenseVO vo = dateService.getExpenseDate(begin, end);
        return Result.success(vo);
    }

    @GetMapping("/incomedate")
    public Result<IncomeVO> getIncomeDate(@DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
                                          @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        IncomeVO vo = dateService.getIncomeDate(begin, end);
        return Result.success(vo);
    }

    @GetMapping("/export")
    public void export(@DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
                       @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end,
                       HttpServletResponse response) {
        dateService.exportaccountData(begin, end, response);
    }
}