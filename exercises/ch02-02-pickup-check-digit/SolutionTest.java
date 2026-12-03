import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：取件码 2741")
    void example() {
        assertEquals(2, Solution.checkDigit(2741),
                "checkDigit(2741) 应该返回 2（2 + 14 + 12 + 4 = 32）");
    }

    @Test
    @DisplayName("取件码 8361（示例之外的数据）")
    void otherCode() {
        assertEquals(6, Solution.checkDigit(8361),
                "checkDigit(8361) 应该返回 6（8 + 6 + 18 + 4 = 36）");
    }

    @Test
    @DisplayName("取件码 3694：四位数字各不相同，每个权重都要用对")
    void allDigitsMatter() {
        assertEquals(8, Solution.checkDigit(3694),
                "checkDigit(3694) 应该返回 8（3 + 12 + 27 + 16 = 58）");
    }

    @Test
    @DisplayName("前面有 0 的取件码 0058")
    void leadingZeros() {
        assertEquals(7, Solution.checkDigit(58),
                "checkDigit(58) 应该返回 7（0 + 0 + 15 + 32 = 47）");
    }

    @Test
    @DisplayName("取件码 0607：百位和个位不为 0")
    void innerZeros() {
        assertEquals(0, Solution.checkDigit(607),
                "checkDigit(607) 应该返回 0（0 + 12 + 0 + 28 = 40）");
    }

    @Test
    @DisplayName("取件码 0000")
    void zero() {
        assertEquals(0, Solution.checkDigit(0), "checkDigit(0) 应该返回 0");
    }

    @Test
    @DisplayName("最大取件码 9999")
    void maximum() {
        assertEquals(0, Solution.checkDigit(9999),
                "checkDigit(9999) 应该返回 0（加权和 90）");
    }
}
