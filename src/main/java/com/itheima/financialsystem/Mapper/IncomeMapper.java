package com.itheima.financialsystem.Mapper;

import com.itheima.financialsystem.pojo.DTO.DateQueryDTO;
import com.itheima.financialsystem.pojo.DTO.IncomePageQueryDTO;
import com.itheima.financialsystem.pojo.entity.financeIncome;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface IncomeMapper {
    void insert(financeIncome income);
    void deleteById(Integer incomeId);
    void update(financeIncome income);
    financeIncome getById(Integer incomeId);
    List<financeIncome> pageQuery(IncomePageQueryDTO incomePageQueryDTO);
    Long countPageQuery(IncomePageQueryDTO incomePageQueryDTO);
    List<financeIncome> listByDateRange(DateQueryDTO dateQueryDTO);
}