import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：B 区 7 号货架 c 层")
    void example() {
        assertEquals("B-7-c", Solution.shelfCode('B', 7, 'c'),
                "shelfCode('B', 7, 'c') 应该返回 \"B-7-c\"");
    }

    @Test
    @DisplayName("K 区 305 号货架 a 层（示例之外的数据）")
    void otherShelf() {
        assertEquals("K-305-a", Solution.shelfCode('K', 305, 'a'),
                "shelfCode('K', 305, 'a') 应该返回 \"K-305-a\"");
    }

    @Test
    @DisplayName("货架号为 0")
    void shelfZero() {
        assertEquals("A-0-a", Solution.shelfCode('A', 0, 'a'),
                "shelfCode('A', 0, 'a') 应该返回 \"A-0-a\"");
    }

    @Test
    @DisplayName("区号和层号是数字字符")
    void digitChars() {
        assertEquals("9-15-1", Solution.shelfCode('9', 15, '1'),
                "shelfCode('9', 15, '1') 应该返回 \"9-15-1\"，字符 '9' 要原样出现，而不是变成数字");
    }

    @Test
    @DisplayName("货架号为 int 最大值")
    void maxShelf() {
        assertEquals("Z-2147483647-z", Solution.shelfCode('Z', Integer.MAX_VALUE, 'z'),
                "shelfCode('Z', 2147483647, 'z') 应该返回 \"Z-2147483647-z\"");
    }
}
