import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：41 个鸡蛋")
    void example() {
        assertEquals("3 盒，剩 5 个", Solution.packEggs(41),
                "packEggs(41) 应该返回 \"3 盒，剩 5 个\"");
    }

    @Test
    @DisplayName("1000 个鸡蛋（示例之外的数据）")
    void thousand() {
        assertEquals("83 盒，剩 4 个", Solution.packEggs(1000),
                "packEggs(1000) 应该返回 \"83 盒，剩 4 个\"（1000 = 12 × 83 + 4）");
    }

    @Test
    @DisplayName("23 个鸡蛋：差 1 个满 2 盒，不能四舍五入")
    void almostTwo() {
        assertEquals("1 盒，剩 11 个", Solution.packEggs(23),
                "packEggs(23) 应该返回 \"1 盒，剩 11 个\"，整数除法会丢掉小数部分");
    }

    @Test
    @DisplayName("正好装满：剩 0 个")
    void exactFit() {
        assertEquals("2 盒，剩 0 个", Solution.packEggs(24),
                "packEggs(24) 应该返回 \"2 盒，剩 0 个\"");
    }

    @Test
    @DisplayName("不到一盒")
    void lessThanOneBox() {
        assertEquals("0 盒，剩 7 个", Solution.packEggs(7),
                "packEggs(7) 应该返回 \"0 盒，剩 7 个\"");
    }

    @Test
    @DisplayName("没有鸡蛋")
    void zero() {
        assertEquals("0 盒，剩 0 个", Solution.packEggs(0),
                "packEggs(0) 应该返回 \"0 盒，剩 0 个\"");
    }

    @Test
    @DisplayName("最大输入 1000000 个")
    void maximum() {
        assertEquals("83333 盒，剩 4 个", Solution.packEggs(1000000),
                "packEggs(1000000) 应该返回 \"83333 盒，剩 4 个\"");
    }
}
