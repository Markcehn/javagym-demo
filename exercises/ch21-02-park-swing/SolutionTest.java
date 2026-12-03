import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("示例：小米、豆豆、阿福，每轮 2 下")
    void example() {
        List<String> result = Solution.homeOrder(new String[] {"小米", "豆豆", "阿福"}, new int[] {5, 2, 4}, 2);
        assertEquals(Arrays.asList("豆豆", "阿福", "小米"), result,
                "homeOrder({小米, 豆豆, 阿福}, {5, 2, 4}, 2) 应该返回 [豆豆, 阿福, 小米]");
    }

    @Test
    @DisplayName("每人一轮就荡够：按排队顺序回家")
    void sliceLargeEnough() {
        assertEquals(Arrays.asList("小米", "豆豆"),
                Solution.homeOrder(new String[] {"小米", "豆豆"}, new int[] {3, 1}, 10),
                "slice = 10 时每人一轮荡够，应该返回 [小米, 豆豆]");
        assertEquals(Arrays.asList("Ann", "Bo", "Cy"),
                Solution.homeOrder(new String[] {"Ann", "Bo", "Cy"}, new int[] {4, 4, 4}, 4),
                "正好荡够（还剩 0 下）就回家，不能再排回队尾，应该返回 [Ann, Bo, Cy]");
    }

    @Test
    @DisplayName("没有小朋友 / 只有一个小朋友")
    void emptyAndSingle() {
        List<String> empty = Solution.homeOrder(new String[] {}, new int[] {}, 2);
        assertNotNull(empty, "没有小朋友时应该返回空的 List，而不是 null");
        assertTrue(empty.isEmpty(), "没有小朋友时应该返回 []");
        assertEquals(Arrays.asList("阿福"), Solution.homeOrder(new String[] {"阿福"}, new int[] {7}, 3),
                "只有阿福一个人时，他排回队尾还是自己，最后返回 [阿福]");
    }

    @Test
    @DisplayName("每轮只荡 1 下（示例外的数据）")
    void sliceOne() {
        List<String> result = Solution.homeOrder(
                new String[] {"Lena", "Kai", "Tom", "Ivy"}, new int[] {3, 1, 2, 3}, 1);
        assertEquals(Arrays.asList("Kai", "Tom", "Lena", "Ivy"), result,
                "homeOrder({Lena, Kai, Tom, Ivy}, {3, 1, 2, 3}, 1) 应该返回 [Kai, Tom, Lena, Ivy]");
    }

    @Test
    @DisplayName("次数不整除时的最后一轮（示例外的数据）")
    void unevenLastRound() {
        List<String> result = Solution.homeOrder(
                new String[] {"一一", "二二", "三三", "四四", "五五"}, new int[] {10, 3, 7, 1, 6}, 3);
        assertEquals(Arrays.asList("二二", "四四", "五五", "三三", "一一"), result,
                "homeOrder({一一, 二二, 三三, 四四, 五五}, {10, 3, 7, 1, 6}, 3) 应该返回 [二二, 四四, 五五, 三三, 一一]");
    }

    @Test
    @DisplayName("不修改传进来的数组")
    void inputsUnchanged() {
        String[] kids = {"小米", "豆豆", "阿福"};
        int[] pushes = {5, 2, 4};
        List<String> result = Solution.homeOrder(kids, pushes, 2);
        assertEquals(Arrays.asList("豆豆", "阿福", "小米"), result, "调用后应该返回 [豆豆, 阿福, 小米]");
        assertArrayEquals(new int[] {5, 2, 4}, pushes, "pushes 数组不应该被修改，应该还是 {5, 2, 4}");
        assertArrayEquals(new String[] {"小米", "豆豆", "阿福"}, kids, "kids 数组不应该被修改");
    }
}
