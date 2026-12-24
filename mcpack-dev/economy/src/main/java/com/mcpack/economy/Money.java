package com.mcpack.economy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 金额小数口径（D-266，用户 2026-12-24 定）：价值表本来就允许小数（木板 1 / 台阶 0.5 / 木棍 0.5 / 烤土豆 4.58），
 * 回收价和余额都不再向上取整成整数。
 * 计算全程用 double，只在两处落到「分」（0.01）：进余额（{@link Balance}）和显示（{@link #fmt}）。
 * 显示去掉多余尾零：0.45 / 28.8 / 12。
 */
public final class Money {

    private Money() {
    }

    /** 四舍五入到分（0.01）。负值同样对称处理。 */
    public static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    /** 显示用：不带多余尾零的十进制字符串。 */
    public static String fmt(double v) {
        double r = round2(v);
        if (r == 0.0) {
            return "0";
        }
        BigDecimal d = BigDecimal.valueOf(r).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros();
        if (d.scale() < 0) {
            d = d.setScale(0);
        }
        return d.toPlainString();
    }
}
