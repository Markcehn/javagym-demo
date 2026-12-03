import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：742 号排在第 2 张")
    void example() {
        int[] tickets = {305, 118, 742, 560};
        assertEquals(2, Solution.findWinner(tickets, 742),
                "findWinner({305, 118, 742, 560}, 742) 应该返回 2");
    }

    @Test
    @DisplayName("其他抽奖券（示例之外的数据）")
    void otherTickets() {
        int[] tickets = {12, 4071, 88, 9999, 1, 630};
        assertEquals(3, Solution.findWinner(tickets, 9999), "9999 在下标 3，应该返回 3");
        assertEquals(4, Solution.findWinner(tickets, 1), "1 在下标 4，应该返回 4");
        assertEquals(2, Solution.findWinner(tickets, 88), "88 在下标 2，应该返回 2");
    }

    @Test
    @DisplayName("中奖券在第一张或最后一张")
    void firstAndLast() {
        int[] tickets = {2024, 515, 777, 31};
        assertEquals(0, Solution.findWinner(tickets, 2024),
                "2024 是第 0 张，应该返回 0（判断找到时别漏了下标 0）");
        assertEquals(3, Solution.findWinner(tickets, 31),
                "31 是最后一张，应该返回 3（循环要一直查到最后一个元素）");
        assertEquals(0, Solution.findWinner(new int[]{46}, 46),
                "只有一张券且正好中奖，应该返回 0");
    }

    @Test
    @DisplayName("重复号码：返回最靠前的位置")
    void duplicates() {
        int[] tickets = {90, 333, 41, 333, 333};
        assertEquals(1, Solution.findWinner(tickets, 333),
                "333 第一次出现在下标 1，应该返回 1，而不是后面的 3 或 4");
        int[] same = {8, 8, 8};
        assertEquals(0, Solution.findWinner(same, 8), "全是 8，应该返回 0");
    }

    @Test
    @DisplayName("没有中奖券、空数组")
    void notFound() {
        int[] tickets = {305, 118, 742, 560};
        assertEquals(-1, Solution.findWinner(tickets, 999), "999 不在券里，应该返回 -1");
        assertEquals(-1, Solution.findWinner(tickets, 7420), "7420 不在券里，应该返回 -1");
        assertEquals(-1, Solution.findWinner(new int[0], 5), "空数组应该返回 -1");
        assertEquals(-1, Solution.findWinner(new int[]{46}, 64), "唯一一张不是 64，应该返回 -1");
    }
}
