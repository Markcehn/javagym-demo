import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("上船成功：按顺序坐进下一个空座位")
    void boardInOrder() {
        Ferry f = new Ferry(4, 1000);
        Passenger a = new Passenger(65);
        Passenger b = new Passenger(42);
        assertTrue(f.board(a), "空船上第一位乘客（65 千克）应该返回 true");
        assertTrue(f.board(b), "第二位乘客（42 千克）应该返回 true");
        assertEquals(2, f.count, "上船两人后 count 应该是 2");
        assertSame(a, f.seats[0], "第一位乘客应该坐在 seats[0]");
        assertSame(b, f.seats[1], "第二位乘客应该坐在 seats[1]");
        assertNull(f.seats[2], "seats[2] 还没人坐，应该仍是 null");
    }

    @Test
    @DisplayName("座位满了：拒绝上船")
    void refuseWhenFull() {
        Ferry f = new Ferry(3, 500);
        assertTrue(f.board(new Passenger(60)), "第 1 位应该能上船");
        assertTrue(f.board(new Passenger(80)), "第 2 位应该能上船");
        assertTrue(f.board(new Passenger(70)), "第 3 位应该能上船");
        assertFalse(f.board(new Passenger(50)), "3 个座位坐满后，第 4 位应该被拒绝");
        assertEquals(3, f.count, "被拒绝后 count 应该仍是 3");
        assertEquals(3, f.seats.length, "座位数（seats.length）不应该改变");
        Ferry none = new Ferry(0, 500);
        assertFalse(none.board(new Passenger(10)), "座位数为 0 的船谁也上不去");
        assertEquals(0, none.count, "座位数为 0 的船 count 应该是 0");
    }

    @Test
    @DisplayName("超重：拒绝上船，但更轻的人还能上")
    void refuseOverweight() {
        Ferry g = new Ferry(5, 150);
        assertTrue(g.board(new Passenger(70)), "70 千克应该能上船");
        assertTrue(g.board(new Passenger(80)), "总重正好等于 150 时应该能上船");
        assertFalse(g.board(new Passenger(1)), "总重会变成 151，应该被拒绝");
        assertEquals(2, g.count, "被拒绝后 count 应该仍是 2");

        Ferry h = new Ferry(4, 200);
        assertTrue(h.board(new Passenger(120)), "120 千克应该能上船");
        assertFalse(h.board(new Passenger(90)), "总重会变成 210，应该被拒绝");
        Passenger light = new Passenger(55);
        assertTrue(h.board(light), "被拒绝的人不影响后面：55 千克应该能上船");
        assertSame(light, h.seats[1], "55 千克的乘客应该坐在 seats[1]（被拒绝的人不占座位）");
        assertEquals(175, h.totalWeight(), "船上应该是 120 + 55 = 175 千克");
    }

    @Test
    @DisplayName("乘客为 null：拒绝上船")
    void refuseNull() {
        Ferry f = new Ferry(2, 300);
        assertFalse(f.board(null), "board(null) 应该返回 false");
        assertEquals(0, f.count, "board(null) 之后 count 应该仍是 0");
        assertNull(f.seats[0], "board(null) 之后 seats[0] 应该仍是 null");
        assertTrue(f.board(new Passenger(90)), "之后正常乘客应该能上船");
    }

    @Test
    @DisplayName("总体重：题目示例")
    void totalWeight() {
        Ferry f = new Ferry(3, 500);
        f.board(new Passenger(60));
        f.board(new Passenger(80));
        f.board(new Passenger(70));
        f.board(new Passenger(50));
        assertEquals(210, f.totalWeight(), "60 + 80 + 70 = 210（50 千克的人没上船）");
    }

    @Test
    @DisplayName("船没坐满：查询不能碰到后面的空座位")
    void partlyFilled() {
        Ferry f = new Ferry(8, 2000);
        f.board(new Passenger(33));
        f.board(new Passenger(147));
        f.board(new Passenger(88));
        assertEquals(268, f.totalWeight(), "8 个座位只坐了 3 人，总体重应该是 33 + 147 + 88 = 268");
        assertEquals(147, f.heaviestWeight(), "8 个座位只坐了 3 人，最重的是 147");
    }

    @Test
    @DisplayName("最重的乘客")
    void heaviest() {
        Ferry f = new Ferry(3, 500);
        f.board(new Passenger(60));
        f.board(new Passenger(80));
        f.board(new Passenger(70));
        assertEquals(80, f.heaviestWeight(), "60、80、70 中最重的是 80");

        Ferry g = new Ferry(4, 900);
        g.board(new Passenger(200));
        g.board(new Passenger(15));
        g.board(new Passenger(199));
        assertEquals(200, g.heaviestWeight(), "最重的在第一个座位时也要找到：200");

        Ferry h = new Ferry(1, 100);
        h.board(new Passenger(1));
        assertEquals(1, h.heaviestWeight(), "只有一位 1 千克的乘客时，最重的是 1");
    }

    @Test
    @DisplayName("空船：查询都返回 0")
    void emptyFerry() {
        Ferry f = new Ferry(5, 400);
        assertEquals(0, f.totalWeight(), "空船的 totalWeight() 应该是 0");
        assertEquals(0, f.heaviestWeight(), "空船的 heaviestWeight() 应该是 0");
        Ferry none = new Ferry(0, 0);
        assertEquals(0, none.totalWeight(), "座位数为 0 的船 totalWeight() 应该是 0");
        assertEquals(0, none.heaviestWeight(), "座位数为 0 的船 heaviestWeight() 应该是 0");
    }
}
