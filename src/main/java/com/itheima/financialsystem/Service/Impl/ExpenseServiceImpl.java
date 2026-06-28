package com.itheima.financialsystem.Service.Impl;

import com.itheima.financialsystem.Common.Context.BaseContext;
import com.itheima.financialsystem.Common.Result.PageResult;
import com.itheima.financialsystem.Mapper.ExpenseMapper;
import com.itheima.financialsystem.Service.ExpenseService;
import com.itheima.financialsystem.pojo.DTO.ApprovalDTO;
import com.itheima.financialsystem.pojo.DTO.DateQueryDTO;
import com.itheima.financialsystem.pojo.DTO.ExpenseDTO;
import com.itheima.financialsystem.pojo.DTO.ExpensePageQueryDTO;
import com.itheima.financialsystem.pojo.VO.ExpenseDateVO;
import com.itheima.financialsystem.pojo.entity.financeExpense;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
public class ExpenseServiceImpl implements ExpenseService {

    @Autowired
    private ExpenseMapper expenseMapper;

    @Override
    public void save(ExpenseDTO expenseDTO) {
        financeExpense expense = new financeExpense();
        BeanUtils.copyProperties(expenseDTO, expense);
        expense.setCreateTime(LocalDateTime.now());
        expense.setUpdateTime(LocalDateTime.now());
        String role = BaseContext.getCurrentRole();
        expense.setStatus("admin".equals(role) ? "approved" : "pending");
        expenseMapper.insert(expense);
    }

    @Override
    public void deleteById(Integer expenseId) {
        expenseMapper.deleteById(expenseId);
    }

    @Override
    public void update(ExpenseDTO expenseDTO) {
        financeExpense expense = new financeExpense();
        BeanUtils.copyProperties(expenseDTO, expense);
        expense.setUpdateTime(LocalDateTime.now());
        expenseMapper.update(expense);
    }

    @Override
    public financeExpense getById(Integer expenseId) {
        return expenseMapper.getById(expenseId);
    }

    @Override
    public PageResult pageQuery(ExpensePageQueryDTO expensePageQueryDTO) {
        Integer page = expensePageQueryDTO.getPage();
        Integer pageSize = expensePageQueryDTO.getPageSize();
        if (page == null || pageSize == null) { return new PageResult(0, Collections.emptyList()); }
        expensePageQueryDTO.setOffset((page - 1) * pageSize);
        Long total = expenseMapper.countPageQuery(expensePageQueryDTO);
        if (total == null || total == 0) {
            return new PageResult(0, Collections.emptyList());
        }
        List<financeExpense> records = expenseMapper.pageQuery(expensePageQueryDTO);
        return new PageResult(total, records);
    }

    @Override
    public ExpenseDateVO queryByDate(DateQueryDTO dateQueryDTO) {
        List<financeExpense> records = expenseMapper.listByDateRange(dateQueryDTO);
        double totalExpense = records.stream().mapToDouble(financeExpense::getExpenseAmount).sum();
        return ExpenseDateVO.builder().totalExpense(totalExpense).records(records).build();
    }

    @Override
    public void approve(ApprovalDTO approvalDTO) {
        financeExpense expense = expenseMapper.getById(approvalDTO.getId());
        if (expense == null) return;
        expense.setStatus(approvalDTO.getStatus());
        expense.setReviewerId(Math.toIntExact(BaseContext.getCurrentId()));
        expense.setReviewTime(LocalDateTime.now());
        expense.setReviewComment(approvalDTO.getReviewComment());
        expense.setUpdateTime(LocalDateTime.now());
        expenseMapper.update(expense);
    }
}