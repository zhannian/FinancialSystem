package com.itheima.financialsystem.Service;

import com.itheima.financialsystem.Common.Result.PageResult;
import com.itheima.financialsystem.pojo.DTO.ApprovalDTO;
import com.itheima.financialsystem.pojo.DTO.DateQueryDTO;
import com.itheima.financialsystem.pojo.DTO.ExpenseDTO;
import com.itheima.financialsystem.pojo.DTO.ExpensePageQueryDTO;
import com.itheima.financialsystem.pojo.VO.ExpenseDateVO;
import com.itheima.financialsystem.pojo.entity.financeExpense;

public interface ExpenseService {
    void save(ExpenseDTO expenseDTO);
    void deleteById(Integer expenseId);
    void update(ExpenseDTO expenseDTO);
    financeExpense getById(Integer expenseId);
    PageResult pageQuery(ExpensePageQueryDTO expensePageQueryDTO);
    ExpenseDateVO queryByDate(DateQueryDTO dateQueryDTO);
    void approve(ApprovalDTO approvalDTO);
}