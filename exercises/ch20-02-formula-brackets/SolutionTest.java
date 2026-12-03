import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("示例：配得上的公式")
    void balancedExamples() {
        assertTrue(Solution.isBalanced("3*(2+[4-1])"), "\"3*(2+[4-1])\" 的括号配得上，应该返回 true");
        assertTrue(Solution.isBalanced("{1+(2*3)}-[5]"), "\"{1+(2*3)}-[5]\" 的括号配得上，应该返回 true");
        assertTrue(Solution.isBalanced("(a + b) * (c - d)"), "\"(a + b) * (c - d)\" 两组并排的括号，应该返回 true");
        assertTrue(Solution.isBalanced("()"), "\"()\" 应该返回 true");
    }

    @Test
    @DisplayName("多层嵌套（示例外的数据）")
    void deepNesting() {
        assertTrue(Solution.isBalanced("{[(({[9]}))]}"), "\"{[(({[9]}))]}\" 一层套一层，全部配得上，应该返回 true");
        String deep = "";
        for (int i = 0; i < 300; i++) {
            deep = "(" + deep + ")";
        }
        assertTrue(Solution.isBalanced(deep), "300 层圆括号嵌套应该返回 true");
        assertFalse(Solution.isBalanced(deep + "("), "300 层嵌套后面再多一个 \"(\" 应该返回 false");
    }

    @Test
    @DisplayName("种类不同或配对交叉")
    void wrongKindOrCrossed() {
        assertFalse(Solution.isBalanced("(8+2]"), "\"(8+2]\" 左右括号种类不同，应该返回 false");
        assertFalse(Solution.isBalanced("([)]"), "\"([)]\" 配对交叉了，应该返回 false");
        assertFalse(Solution.isBalanced("{6}[1}"), "\"{6}[1}\" 第二组种类不同，应该返回 false");
        assertFalse(Solution.isBalanced("[(])"), "\"[(])\" 配对交叉了，应该返回 false");
    }

    @Test
    @DisplayName("多出右括号或剩下左括号")
    void extraClosingOrOpening() {
        assertFalse(Solution.isBalanced("(7+1))"), "\"(7+1))\" 多了一个右括号，应该返回 false");
        assertFalse(Solution.isBalanced("((5)"), "\"((5)\" 剩下一个左括号，应该返回 false");
        assertFalse(Solution.isBalanced(")("), "\")(\" 一上来就是右括号，应该返回 false，不能抛出异常");
        assertFalse(Solution.isBalanced("]"), "只有一个 \"]\" 应该返回 false");
        assertFalse(Solution.isBalanced("{"), "只有一个 \"{\" 应该返回 false");
    }

    @Test
    @DisplayName("空公式和没有括号的公式")
    void noBrackets() {
        assertTrue(Solution.isBalanced(""), "空字符串没有括号，应该返回 true");
        assertTrue(Solution.isBalanced("12+34"), "\"12+34\" 没有括号，应该返回 true");
        assertTrue(Solution.isBalanced("x = 5 / 2"), "\"x = 5 / 2\" 没有括号，应该返回 true");
    }
}
