import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：4 个打卡点，3 段路")
    void example() {
        assertArrayEquals(new int[]{60, -30, 0},
                Solution.segmentChanges(new int[]{120, 180, 150, 150}),
                "segmentChanges({120, 180, 150, 150}) 应该返回 {60, -30, 0}");
    }

    @Test
    @DisplayName("其他路线（示例之外的数据，含最后一段）")
    void otherHike() {
        assertArrayEquals(new int[]{350, 250, 100, -400, 25},
                Solution.segmentChanges(new int[]{1200, 1550, 1800, 1900, 1500, 1525}),
                "segmentChanges({1200, 1550, 1800, 1900, 1500, 1525}) 应该返回 {350, 250, 100, -400, 25}，最后一段 25 别漏掉");
    }

    @Test
    @DisplayName("一路下坡，到海平面以下")
    void downhill() {
        assertArrayEquals(new int[]{-90, -40, -380},
                Solution.segmentChanges(new int[]{10, -80, -120, -500}),
                "segmentChanges({10, -80, -120, -500}) 应该返回 {-90, -40, -380}");
        assertArrayEquals(new int[]{5500},
                Solution.segmentChanges(new int[]{-500, 5000}),
                "segmentChanges({-500, 5000}) 应该返回 {5500}");
    }

    @Test
    @DisplayName("只有两个打卡点")
    void twoPoints() {
        assertArrayEquals(new int[]{100}, Solution.segmentChanges(new int[]{900, 1000}),
                "segmentChanges({900, 1000}) 应该返回 {100}");
    }

    @Test
    @DisplayName("少于两个打卡点：返回空数组")
    void tooFewPoints() {
        assertArrayEquals(new int[]{}, Solution.segmentChanges(new int[]{430}),
                "segmentChanges({430}) 应该返回长度为 0 的数组");
        assertArrayEquals(new int[]{}, Solution.segmentChanges(new int[]{}),
                "segmentChanges({}) 应该返回长度为 0 的数组");
    }

    @Test
    @DisplayName("原来的海拔数组不被修改")
    void inputUnchanged() {
        int[] heights = {300, 260, 410};
        Solution.segmentChanges(heights);
        assertArrayEquals(new int[]{300, 260, 410}, heights,
                "调用 segmentChanges 之后，传进去的数组应该还是 {300, 260, 410}");
    }
}
