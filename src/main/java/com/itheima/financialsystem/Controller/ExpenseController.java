package com.itheima.financialsystem.Controller;

import com.itheima.financialsystem.Common.Result.PageResult;
import com.itheima.financialsystem.Common.Result.Result;
import com.itheima.financialsystem.Service.ExpenseService;
import com.itheima.financialsystem.pojo.DTO.ApprovalDTO;
import com.itheima.financialsystem.pojo.DTO.ExpenseDTO;
import com.itheima.financialsystem.pojo.DTO.ExpensePageQueryDTO;
import com.itheima.financialsystem.pojo.entity.financeExpense;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/expense")
public class ExpenseController {
    @Autowired private ExpenseService expenseService;

    @PostMapping public Result save(@RequestBody ExpenseDTO expenseDTO) { expenseService.save(expenseDTO); return Result.success(); }
    @DeleteMapping("/{id}") public Result deleteById(@PathVariable Integer id) { expenseService.deleteById(id); return Result.success(); }
    @PutMapping public Result update(@RequestBody ExpenseDTO expenseDTO) { expenseService.update(expenseDTO); return Result.success(); }
    @GetMapping("/{id}") public Result<financeExpense> getById(@PathVariable Integer id) { return Result.success(expenseService.getById(id)); }

    @GetMapping("/page")
    public Result<PageResult> pageQuery(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            Integer userId, String expenseType, String payWay,
            @RequestParam(required = false) String beginTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) String status) {
        ExpensePageQueryDTO dto = new ExpensePageQueryDTO();
        dto.setPage(page); dto.setPageSize(pageSize);
        dto.setUserId(userId); dto.setExpenseType(expenseType); dto.setPayWay(payWay);
        dto.setBeginTime(beginTime); dto.setEndTime(endTime); dto.setStatus(status);
        return Result.success(expenseService.pageQuery(dto));
    }

    @PutMapping("/approve")
    public Result approve(@RequestBody ApprovalDTO approvalDTO) {
        expenseService.approve(approvalDTO);
        return Result.success();
    }
}