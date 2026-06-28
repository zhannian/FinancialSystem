package com.itheima.financialsystem.Controller;

import com.itheima.financialsystem.Common.Result.PageResult;
import com.itheima.financialsystem.Common.Result.Result;
import com.itheima.financialsystem.Service.IncomeService;
import com.itheima.financialsystem.pojo.DTO.ApprovalDTO;
import com.itheima.financialsystem.pojo.DTO.IncomeDTO;
import com.itheima.financialsystem.pojo.DTO.IncomePageQueryDTO;
import com.itheima.financialsystem.pojo.entity.financeIncome;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/income")
public class IncomeController {
    @Autowired private IncomeService incomeService;

    @PostMapping public Result save(@RequestBody IncomeDTO incomeDTO) { incomeService.save(incomeDTO); return Result.success(); }
    @DeleteMapping("/{id}") public Result deleteById(@PathVariable Integer id) { incomeService.deleteById(id); return Result.success(); }
    @PutMapping public Result update(@RequestBody IncomeDTO incomeDTO) { incomeService.update(incomeDTO); return Result.success(); }
    @GetMapping("/{id}") public Result<financeIncome> getById(@PathVariable Integer id) { return Result.success(incomeService.getById(id)); }

    @GetMapping("/page")
    public Result<PageResult> pageQuery(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            Integer userId, String incomeType, String incomeSource,
            @RequestParam(required = false) String beginTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) String status) {
        IncomePageQueryDTO dto = new IncomePageQueryDTO();
        dto.setPage(page); dto.setPageSize(pageSize);
        dto.setUserId(userId); dto.setIncomeType(incomeType); dto.setIncomeSource(incomeSource);
        dto.setBeginTime(beginTime); dto.setEndTime(endTime); dto.setStatus(status);
        return Result.success(incomeService.pageQuery(dto));
    }

    @PutMapping("/approve")
    public Result approve(@RequestBody ApprovalDTO approvalDTO) {
        incomeService.approve(approvalDTO);
        return Result.success();
    }
}