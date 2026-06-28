package com.itheima.financialsystem.pojo.VO;

import com.itheima.financialsystem.pojo.entity.financeIncome;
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
public class IncomeDateVO implements Serializable {
    private double totalIncome;
    private List<financeIncome> records;
}
