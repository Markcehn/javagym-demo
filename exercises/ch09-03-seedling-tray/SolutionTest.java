import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：3 行 4 列，种 6 粒")
    void example() {
        assertEquals("oooo\noo..\n", Solution.trayMap(3, 4, 6),
                "trayMap(3, 4, 6) 应该返回 \"oooo\\noo..\\n\"（第 3 行没有种子，不画）");
    }

    @Test
    @DisplayName("其他育苗盘（示例之外的数据）")
    void otherTray() {
        assertEquals("ooooo\nooooo\no....\n", Solution.trayMap(4, 5, 11),
                "trayMap(4, 5, 11) 应该返回 \"ooooo\\nooooo\\no....\\n\"");
        assertEquals("o..\n", Solution.trayMap(5, 3, 1),
                "trayMap(5, 3, 1) 应该返回 \"o..\\n\"（只种一粒）");
        assertEquals("o\no\n", Solution.trayMap(4, 1, 2),
                "trayMap(4, 1, 2) 应该返回 \"o\\no\\n\"（每行只有一格）");
    }

    @Test
    @DisplayName("种子正好种满整行，不多画空行")
    void exactRows() {
        assertEquals("oooo\noooo\n", Solution.trayMap(3, 4, 8),
                "trayMap(3, 4, 8) 应该返回 \"oooo\\noooo\\n\"，不能多出一行 \"....\"");
        assertEquals("ooo\n", Solution.trayMap(2, 3, 3),
                "trayMap(2, 3, 3) 应该返回 \"ooo\\n\"");
    }

    @Test
    @DisplayName("种子比格子多，只画满整个盘子")
    void moreSeedsThanCells() {
        assertEquals("ooo\nooo\n", Solution.trayMap(2, 3, 10),
                "trayMap(2, 3, 10) 应该返回 \"ooo\\nooo\\n\"");
        assertEquals("oo\noo\noo\n", Solution.trayMap(3, 2, 6),
                "trayMap(3, 2, 6) 应该返回 \"oo\\noo\\noo\\n\"（正好种满，行数不能多也不能少）");
    }

    @Test
    @DisplayName("没有种子或没有行：返回空字符串")
    void emptyResults() {
        assertEquals("", Solution.trayMap(3, 4, 0), "trayMap(3, 4, 0) 应该返回空字符串 \"\"");
        assertEquals("", Solution.trayMap(0, 5, 7), "trayMap(0, 5, 7) 应该返回空字符串 \"\"");
    }
}
