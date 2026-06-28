package com.itheima.financialsystem.pojo.VO;

import com.itheima.financialsystem.pojo.entity.financeExpense;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseDateVO implements Serializable {
    private double totalExpense;
    private List<financeExpense> records;
}
