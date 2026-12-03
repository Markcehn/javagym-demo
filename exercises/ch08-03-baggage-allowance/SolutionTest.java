import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("非会员：saver 和 economy 都是 23 公斤")
    void economyGroup() {
        assertEquals(23, Solution.baggageAllowance("economy", false),
                "baggageAllowance(\"economy\", false) 应该返回 23");
        assertEquals(23, Solution.baggageAllowance("saver", false),
                "baggageAllowance(\"saver\", false) 应该返回 23");
    }

    @Test
    @DisplayName("非会员：basic、premium、business、first")
    void otherClasses() {
        assertEquals(0, Solution.baggageAllowance("basic", false),
                "baggageAllowance(\"basic\", false) 应该返回 0");
        assertEquals(28, Solution.baggageAllowance("premium", false),
                "baggageAllowance(\"premium\", false) 应该返回 28");
        assertEquals(32, Solution.baggageAllowance("business", false),
                "baggageAllowance(\"business\", false) 应该返回 32");
        assertEquals(32, Solution.baggageAllowance("first", false),
                "baggageAllowance(\"first\", false) 应该返回 32");
    }

    @Test
    @DisplayName("会员每个舱位都多 10 公斤")
    void memberBonus() {
        assertEquals(10, Solution.baggageAllowance("basic", true),
                "baggageAllowance(\"basic\", true) 应该返回 10");
        assertEquals(33, Solution.baggageAllowance("saver", true),
                "baggageAllowance(\"saver\", true) 应该返回 33");
        assertEquals(33, Solution.baggageAllowance("economy", true),
                "baggageAllowance(\"economy\", true) 应该返回 33");
        assertEquals(38, Solution.baggageAllowance("premium", true),
                "baggageAllowance(\"premium\", true) 应该返回 38");
        assertEquals(42, Solution.baggageAllowance("first", true),
                "baggageAllowance(\"first\", true) 应该返回 42");
    }

    @Test
    @DisplayName("大小写不同的代码不认识")
    void caseSensitive() {
        assertEquals(-1, Solution.baggageAllowance("Economy", false),
                "baggageAllowance(\"Economy\", false) 应该返回 -1");
        assertEquals(-1, Solution.baggageAllowance("FIRST", true),
                "baggageAllowance(\"FIRST\", true) 应该返回 -1");
        assertEquals(-1, Solution.baggageAllowance("Business", false),
                "baggageAllowance(\"Business\", false) 应该返回 -1");
    }

    @Test
    @DisplayName("不认识的代码和空字符串，会员也返回 -1")
    void unknownClass() {
        assertEquals(-1, Solution.baggageAllowance("cargo", true),
                "baggageAllowance(\"cargo\", true) 应该返回 -1");
        assertEquals(-1, Solution.baggageAllowance("", false),
                "baggageAllowance(\"\", false) 应该返回 -1");
        assertEquals(-1, Solution.baggageAllowance("", true),
                "baggageAllowance(\"\", true) 应该返回 -1");
        assertEquals(-1, Solution.baggageAllowance(" economy", true),
                "baggageAllowance(\" economy\", true) 应该返回 -1（前面多了空格）");
    }
}
