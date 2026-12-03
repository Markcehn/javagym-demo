import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：3000 mAh，400.0 mA")
    void example() {
        assertEquals("7 小时 30 分钟", Solution.batteryLife(3000, 400.0),
                "batteryLife(3000, 400.0) 应该返回 \"7 小时 30 分钟\"（450 分钟）");
    }

    @Test
    @DisplayName("262.5 分钟要舍去小数，不能四舍五入")
    void truncateNotRound() {
        assertEquals("4 小时 22 分钟", Solution.batteryLife(3500, 800.0),
                "batteryLife(3500, 800.0) 应该返回 \"4 小时 22 分钟\"（262.5 分钟舍去小数是 262）");
    }

    @Test
    @DisplayName("电流带小数：4200 mAh，350.5 mA（示例之外的数据）")
    void fractionalCurrent() {
        assertEquals("11 小时 58 分钟", Solution.batteryLife(4200, 350.5),
                "batteryLife(4200, 350.5) 应该返回 \"11 小时 58 分钟\"（约 718.97 分钟）；"
                        + "如果先把电流转成 int 会得到 720 分钟，四舍五入会得到 719 分钟");
    }

    @Test
    @DisplayName("小电流 7.5 mA，时间超过 100 小时")
    void smallCurrent() {
        assertEquals("346 小时 40 分钟", Solution.batteryLife(2600, 7.5),
                "batteryLife(2600, 7.5) 应该返回 \"346 小时 40 分钟\"（20800 分钟）");
    }

    @Test
    @DisplayName("不足一小时")
    void lessThanHour() {
        assertEquals("0 小时 24 分钟", Solution.batteryLife(100, 250.0),
                "batteryLife(100, 250.0) 应该返回 \"0 小时 24 分钟\"");
    }

    @Test
    @DisplayName("正好整小时：分钟写 0")
    void wholeHours() {
        assertEquals("6 小时 0 分钟", Solution.batteryLife(2000, 333.3),
                "batteryLife(2000, 333.3) 应该返回 \"6 小时 0 分钟\"（约 360.04 分钟）");
    }

    @Test
    @DisplayName("容量为 0")
    void zeroCapacity() {
        assertEquals("0 小时 0 分钟", Solution.batteryLife(0, 120.0),
                "batteryLife(0, 120.0) 应该返回 \"0 小时 0 分钟\"");
    }

    @Test
    @DisplayName("不到 1 分钟：1 mAh，10000.0 mA")
    void underOneMinute() {
        assertEquals("0 小时 0 分钟", Solution.batteryLife(1, 10000.0),
                "batteryLife(1, 10000.0) 应该返回 \"0 小时 0 分钟\"（只有 0.006 分钟）");
    }

    @Test
    @DisplayName("最大容量 100000 mAh，最小电流 1.5 mA")
    void maximum() {
        assertEquals("66666 小时 40 分钟", Solution.batteryLife(100000, 1.5),
                "batteryLife(100000, 1.5) 应该返回 \"66666 小时 40 分钟\"（4000000 分钟）");
    }
}
