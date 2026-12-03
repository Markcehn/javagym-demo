import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：1 号同学补测")
    void example() {
        int[] scores = {120, 95, 140};
        assertArrayEquals(new int[] {120, 130, 140}, Solution.afterRetake(scores, 1, 130),
                "afterRetake({120, 95, 140}, 1, 130) 应该返回 {120, 130, 140}");
    }

    @Test
    @DisplayName("其他成绩单（示例之外的数据）")
    void otherData() {
        int[] a = {88, 0, 205, 160, 73};
        assertArrayEquals(new int[] {150, 0, 205, 160, 73}, Solution.afterRetake(a, 0, 150),
                "改第一个（下标 0）应该返回 {150, 0, 205, 160, 73}");
        int[] b = {88, 0, 205, 160, 73};
        assertArrayEquals(new int[] {88, 0, 205, 160, 0}, Solution.afterRetake(b, 4, 0),
                "改最后一个（下标 4）为 0 应该返回 {88, 0, 205, 160, 0}");
        int[] c = {42};
        assertArrayEquals(new int[] {300}, Solution.afterRetake(c, 0, 300),
                "只有一位同学时 afterRetake({42}, 0, 300) 应该返回 {300}");
    }

    @Test
    @DisplayName("返回的是新数组，不是原数组本身")
    void notSameArray() {
        int[] scores = {120, 95, 140};
        int[] result = Solution.afterRetake(scores, 2, 99);
        assertNotSame(scores, result, "返回的数组不能是 scores 本身，要造一个新数组");
        int[] other = {61, 77};
        assertNotSame(other, Solution.afterRetake(other, 5, 10),
                "下标不合法时，也要返回新数组，而不是 scores 本身");
    }

    @Test
    @DisplayName("原成绩单不被修改，改返回值也不影响原成绩单")
    void originalUnchanged() {
        int[] scores = {110, 98, 133, 101};
        int[] result = Solution.afterRetake(scores, 1, 125);
        assertArrayEquals(new int[] {110, 98, 133, 101}, scores,
                "调用之后 scores 应该仍是 {110, 98, 133, 101}");
        result[0] = 1;
        result[3] = 2;
        assertArrayEquals(new int[] {110, 98, 133, 101}, scores,
                "修改返回的数组后，scores 应该仍是 {110, 98, 133, 101}");
    }

    @Test
    @DisplayName("下标不合法：返回内容相同的新数组")
    void indexOutOfRange() {
        int[] scores = {120, 95, 140};
        assertArrayEquals(new int[] {120, 95, 140}, Solution.afterRetake(scores, 3, 130),
                "下标 3 等于长度，不合法，应该返回 {120, 95, 140}");
        assertArrayEquals(new int[] {120, 95, 140}, Solution.afterRetake(scores, -1, 130),
                "下标 -1 不合法，应该返回 {120, 95, 140}");
        assertArrayEquals(new int[] {120, 95, 140}, scores,
                "下标不合法时 scores 也不能被修改");
    }

    @Test
    @DisplayName("空成绩单：返回新的空数组")
    void emptyArray() {
        int[] empty = {};
        int[] result = Solution.afterRetake(empty, 0, 100);
        assertArrayEquals(new int[] {}, result, "afterRetake({}, 0, 100) 应该返回空数组");
        assertNotSame(empty, result, "空数组也要返回一个新数组，而不是 scores 本身");
    }
}
