import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：{500, 1200, 300, 800} 走一趟")
    void example() {
        int[] parcels = {500, 1200, 300, 800};
        int swaps = Solution.conveyorPass(parcels);
        assertArrayEquals(new int[]{500, 300, 800, 1200}, parcels,
                "{500, 1200, 300, 800} 走一趟后应该变成 {500, 300, 800, 1200}");
        assertEquals(2, swaps, "{500, 1200, 300, 800} 这一趟应该交换 2 次");

        int[] second = {900, 400, 700};
        assertEquals(2, Solution.conveyorPass(second), "{900, 400, 700} 这一趟应该交换 2 次");
        assertArrayEquals(new int[]{400, 700, 900}, second,
                "{900, 400, 700} 走一趟后应该变成 {400, 700, 900}");
    }

    @Test
    @DisplayName("另一条传送带（示例之外的数据）")
    void otherBelt() {
        int[] parcels = {3000, 50, 2500, 2600, 10, 4000};
        int swaps = Solution.conveyorPass(parcels);
        assertArrayEquals(new int[]{50, 2500, 2600, 10, 3000, 4000}, parcels,
                "{3000, 50, 2500, 2600, 10, 4000} 走一趟后应该变成 {50, 2500, 2600, 10, 3000, 4000}");
        assertEquals(4, swaps, "这一趟应该交换 4 次");

        int[] two = {800, 200};
        assertEquals(1, Solution.conveyorPass(two), "{800, 200} 应该交换 1 次");
        assertArrayEquals(new int[]{200, 800}, two, "{800, 200} 走一趟后应该变成 {200, 800}");
    }

    @Test
    @DisplayName("只走一趟：倒序的传送带不会一次排好")
    void onlyOnePass() {
        int[] parcels = {5000, 4000, 3000, 2000, 1000};
        int swaps = Solution.conveyorPass(parcels);
        assertArrayEquals(new int[]{4000, 3000, 2000, 1000, 5000}, parcels,
                "只走一趟时，只有最重的 5000 跑到末尾，应该是 {4000, 3000, 2000, 1000, 5000}（不要把整个数组排好）");
        assertEquals(4, swaps, "{5000, 4000, 3000, 2000, 1000} 这一趟应该交换 4 次");

        int[] mixed = {7, 1, 9, 2, 8};
        assertEquals(3, Solution.conveyorPass(mixed), "{7, 1, 9, 2, 8} 这一趟应该交换 3 次");
        assertArrayEquals(new int[]{1, 7, 2, 8, 9}, mixed,
                "{7, 1, 9, 2, 8} 走一趟后应该变成 {1, 7, 2, 8, 9}");
    }

    @Test
    @DisplayName("一样重的相邻包裹不交换")
    void equalNeighbours() {
        int[] parcels = {600, 600, 600};
        assertEquals(0, Solution.conveyorPass(parcels), "{600, 600, 600} 都一样重，应该交换 0 次");
        assertArrayEquals(new int[]{600, 600, 600}, parcels, "{600, 600, 600} 应该保持不变");

        int[] some = {700, 300, 700, 700, 100};
        assertEquals(2, Solution.conveyorPass(some),
                "{700, 300, 700, 700, 100} 中 700 和 700 相等不换，应该交换 2 次");
        assertArrayEquals(new int[]{300, 700, 700, 100, 700}, some,
                "{700, 300, 700, 700, 100} 走一趟后应该变成 {300, 700, 700, 100, 700}");
    }

    @Test
    @DisplayName("已经排好、空传送带、只有一个包裹")
    void sortedEmptySingle() {
        int[] sorted = {100, 200, 300};
        assertEquals(0, Solution.conveyorPass(sorted), "{100, 200, 300} 已经排好，应该交换 0 次");
        assertArrayEquals(new int[]{100, 200, 300}, sorted, "{100, 200, 300} 应该保持不变");

        int[] empty = {};
        assertEquals(0, Solution.conveyorPass(empty), "空数组应该返回 0");

        int[] single = {4200};
        assertEquals(0, Solution.conveyorPass(single), "只有一个包裹时应该返回 0");
        assertArrayEquals(new int[]{4200}, single, "只有一个包裹时数组应该保持不变");
    }
}
