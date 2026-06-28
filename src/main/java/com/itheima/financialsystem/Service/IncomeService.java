package com.itheima.financialsystem.Service;

import com.itheima.financialsystem.Common.Result.PageResult;
import com.itheima.financialsystem.pojo.DTO.ApprovalDTO;
import com.itheima.financialsystem.pojo.DTO.DateQueryDTO;
import com.itheima.financialsystem.pojo.DTO.IncomeDTO;
import com.itheima.financialsystem.pojo.DTO.IncomePageQueryDTO;
import com.itheima.financialsystem.pojo.VO.IncomeDateVO;
import com.itheima.financialsystem.pojo.entity.financeIncome;

public interface IncomeService {
    void save(IncomeDTO incomeDTO);
    void deleteById(Integer incomeId);
    void update(IncomeDTO incomeDTO);
    financeIncome getById(Integer incomeId);
    PageResult pageQuery(IncomePageQueryDTO incomePageQueryDTO);
    IncomeDateVO queryByDate(DateQueryDTO dateQueryDTO);
    void approve(ApprovalDTO approvalDTO);
}