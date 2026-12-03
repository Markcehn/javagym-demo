import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    // Renders the queue as "Name/urgency" entries, e.g. "[Mimi/5, Kiki/3, null]".
    private static String show(Pet[] queue) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < queue.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(queue[i] == null ? "null" : queue[i].name + "/" + queue[i].urgency);
        }
        return sb.append("]").toString();
    }

    @Test
    @DisplayName("题目示例：紧急程度高的在前")
    void example() {
        Pet[] queue = {new Pet("Bobo", 2), new Pet("Mimi", 5), new Pet("Kiki", 3), null, null};
        Solution.sortQueue(queue, 3);
        assertEquals("[Mimi/5, Kiki/3, Bobo/2, null, null]", show(queue),
                "{Bobo/2, Mimi/5, Kiki/3, null, null}，count = 3 排序后不对");

        Pet[] second = {new Pet("Toto", 4), new Pet("Lulu", 1), new Pet("Coco", 4), new Pet("Fifi", 4)};
        Solution.sortQueue(second, 4);
        assertEquals("[Coco/4, Fifi/4, Toto/4, Lulu/1]", show(second),
                "{Toto/4, Lulu/1, Coco/4, Fifi/4}，count = 4 排序后不对");
    }

    @Test
    @DisplayName("另一天的候诊表（示例之外的数据）")
    void otherDay() {
        Pet[] queue = {new Pet("Rex", 1), new Pet("Nala", 3), new Pet("Oskar", 5),
                new Pet("Pip", 2), new Pet("Sunny", 4)};
        Solution.sortQueue(queue, 5);
        assertEquals("[Oskar/5, Sunny/4, Nala/3, Pip/2, Rex/1]", show(queue),
                "完全倒过来的紧急程度应该排成 5、4、3、2、1");
    }

    @Test
    @DisplayName("紧急程度相同时按名字排")
    void tieByName() {
        Pet[] queue = {new Pet("Zora", 3), new Pet("Max", 5), new Pet("Anton", 3),
                new Pet("Bella", 5), new Pet("Milo", 3), new Pet("Abby", 1)};
        Solution.sortQueue(queue, 6);
        assertEquals("[Bella/5, Max/5, Anton/3, Milo/3, Zora/3, Abby/1]", show(queue),
                "先按紧急程度从高到低，相同时按名字字母顺序；Abby 名字最靠前但紧急程度最低，应该在最后");

        Pet[] pair = {new Pet("Momo", 2), new Pet("Mila", 2)};
        Solution.sortQueue(pair, 2);
        assertEquals("[Mila/2, Momo/2]", show(pair), "紧急程度都是 2 时，Mila 应该排在 Momo 前面");
    }

    @Test
    @DisplayName("只排前 count 个，后面的空位不动")
    void partiallyFilled() {
        Pet[] queue = new Pet[8];
        queue[0] = new Pet("Hugo", 1);
        queue[1] = new Pet("Ella", 4);
        queue[2] = new Pet("Dino", 4);
        queue[3] = new Pet("Gina", 2);
        Solution.sortQueue(queue, 4);
        assertEquals("[Dino/4, Ella/4, Gina/2, Hugo/1, null, null, null, null]", show(queue),
                "8 个位置只登记了 4 只，排序后前 4 个应该是 Dino/4, Ella/4, Gina/2, Hugo/1，后面仍是 null");
        for (int i = 4; i < queue.length; i++) {
            assertNull(queue[i], "下标 " + i + " 原来是空位，排序后仍应是 null");
        }
    }

    @Test
    @DisplayName("count 为 0、1，以及已经排好")
    void smallAndSorted() {
        Pet[] empty = new Pet[3];
        Solution.sortQueue(empty, 0);
        assertEquals("[null, null, null]", show(empty), "count = 0 时什么都不用做，不能抛出异常");

        Pet[] none = {};
        Solution.sortQueue(none, 0);
        assertEquals("[]", show(none), "长度为 0 的数组不能抛出异常");

        Pet[] one = {new Pet("Kira", 3), null};
        Solution.sortQueue(one, 1);
        assertEquals("[Kira/3, null]", show(one), "只有一只宠物时应该保持不变");

        Pet[] sorted = {new Pet("Ares", 5), new Pet("Bodo", 5), new Pet("Cleo", 2), null};
        Solution.sortQueue(sorted, 3);
        assertEquals("[Ares/5, Bodo/5, Cleo/2, null]", show(sorted), "已经排好的候诊表应该保持不变");
    }

    @Test
    @DisplayName("排序后还是原来那些对象")
    void sameObjects() {
        Pet lotte = new Pet("Lotte", 1);
        Pet ben = new Pet("Ben", 3);
        Pet ivy = new Pet("Ivy", 3);
        Pet[] queue = {lotte, ivy, ben, null};
        Solution.sortQueue(queue, 3);
        assertSame(ben, queue[0], "queue[0] 应该是原来的 Ben 对象（交换引用，不要新建对象）");
        assertSame(ivy, queue[1], "queue[1] 应该是原来的 Ivy 对象");
        assertSame(lotte, queue[2], "queue[2] 应该是原来的 Lotte 对象");
        assertNull(queue[3], "queue[3] 应该仍是 null");
    }
}
