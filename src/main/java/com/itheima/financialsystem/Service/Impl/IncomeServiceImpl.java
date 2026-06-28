package com.itheima.financialsystem.Service.Impl;

import com.itheima.financialsystem.Common.Context.BaseContext;
import com.itheima.financialsystem.Common.Result.PageResult;
import com.itheima.financialsystem.Mapper.IncomeMapper;
import com.itheima.financialsystem.Service.IncomeService;
import com.itheima.financialsystem.pojo.DTO.ApprovalDTO;
import com.itheima.financialsystem.pojo.DTO.DateQueryDTO;
import com.itheima.financialsystem.pojo.DTO.IncomeDTO;
import com.itheima.financialsystem.pojo.DTO.IncomePageQueryDTO;
import com.itheima.financialsystem.pojo.VO.IncomeDateVO;
import com.itheima.financialsystem.pojo.entity.financeIncome;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
public class IncomeServiceImpl implements IncomeService {

    @Autowired
    private IncomeMapper incomeMapper;

    @Override
    public void save(IncomeDTO incomeDTO) {
        financeIncome income = new financeIncome();
        BeanUtils.copyProperties(incomeDTO, income);
        income.setCreateTime(LocalDateTime.now());
        income.setUpdateTime(LocalDateTime.now());
        String role = BaseContext.getCurrentRole();
        income.setStatus("admin".equals(role) ? "approved" : "pending");
        incomeMapper.insert(income);
    }

    @Override
    public void deleteById(Integer incomeId) {
        incomeMapper.deleteById(incomeId);
    }

    @Override
    public void update(IncomeDTO incomeDTO) {
        financeIncome income = new financeIncome();
        BeanUtils.copyProperties(incomeDTO, income);
        income.setUpdateTime(LocalDateTime.now());
        incomeMapper.update(income);
    }

    @Override
    public financeIncome getById(Integer incomeId) {
        return incomeMapper.getById(incomeId);
    }

    @Override
    public PageResult pageQuery(IncomePageQueryDTO incomePageQueryDTO) {
        Integer page = incomePageQueryDTO.getPage();
        Integer pageSize = incomePageQueryDTO.getPageSize();
        if (page == null || pageSize == null) { return new PageResult(0, Collections.emptyList()); }
        incomePageQueryDTO.setOffset((page - 1) * pageSize);
        Long total = incomeMapper.countPageQuery(incomePageQueryDTO);
        if (total == null || total == 0) {
            return new PageResult(0, Collections.emptyList());
        }
        List<financeIncome> records = incomeMapper.pageQuery(incomePageQueryDTO);
        return new PageResult(total, records);
    }

    @Override
    public IncomeDateVO queryByDate(DateQueryDTO dateQueryDTO) {
        List<financeIncome> records = incomeMapper.listByDateRange(dateQueryDTO);
        double totalIncome = records.stream().mapToDouble(financeIncome::getIncomeAmount).sum();
        return IncomeDateVO.builder().totalIncome(totalIncome).records(records).build();
    }

    @Override
    public void approve(ApprovalDTO approvalDTO) {
        financeIncome income = incomeMapper.getById(approvalDTO.getId());
        if (income == null) return;
        income.setStatus(approvalDTO.getStatus());
        income.setReviewerId(Math.toIntExact(BaseContext.getCurrentId()));
        income.setReviewTime(LocalDateTime.now());
        income.setReviewComment(approvalDTO.getReviewComment());
        income.setUpdateTime(LocalDateTime.now());
        incomeMapper.update(income);
    }
}