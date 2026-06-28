package com.itheima.financialsystem.Mapper;

import com.itheima.financialsystem.pojo.DTO.DateQueryDTO;
import com.itheima.financialsystem.pojo.DTO.ExpensePageQueryDTO;
import com.itheima.financialsystem.pojo.entity.financeExpense;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface ExpenseMapper {
    void insert(financeExpense expense);
    void deleteById(Integer expenseId);
    void update(financeExpense expense);
    financeExpense getById(Integer expenseId);
    List<financeExpense> pageQuery(ExpensePageQueryDTO expensePageQueryDTO);
    Long countPageQuery(ExpensePageQueryDTO expensePageQueryDTO);
    List<financeExpense> listByDateRange(DateQueryDTO dateQueryDTO);
}