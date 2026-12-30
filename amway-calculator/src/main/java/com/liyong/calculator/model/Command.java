package com.liyong.calculator.model;

import java.math.BigDecimal;

/**
 * 計算機命令介面：封裝一次運算，支援 execute / undo。
 * @author: Lizuan
 * @date: 2026/12/19
 * @time: 下午 02:09
 **/
public interface Command {
    BigDecimal execute(CalcContext state);

    BigDecimal undo(CalcContext state);

    String description();
}
