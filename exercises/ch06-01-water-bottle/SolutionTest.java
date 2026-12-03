import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("构造方法保存容量，新水壶是空的")
    void constructorStoresCapacity() {
        WaterBottle b = new WaterBottle(750);
        assertEquals(750, b.getCapacity(), "new WaterBottle(750) 的 getCapacity() 应该是 750");
        assertEquals(0, b.getAmount(), "新水壶的 getAmount() 应该是 0");
    }

    @Test
    @DisplayName("题目示例：500 毫升水壶装满")
    void fillMakesFull() {
        WaterBottle b = new WaterBottle(500);
        b.fill();
        assertEquals(500, b.getAmount(), "500 毫升的水壶 fill() 之后水量应该是 500");
    }

    @Test
    @DisplayName("1200 毫升水壶装满（示例之外的数据）")
    void fillOtherCapacity() {
        WaterBottle b = new WaterBottle(1200);
        b.fill();
        assertEquals(1200, b.getAmount(), "1200 毫升的水壶 fill() 之后水量应该是 1200");
        assertEquals(1200, b.getCapacity(), "fill() 不应该改变容量");
    }

    @Test
    @DisplayName("连续喝两次，水量依次减少")
    void drinkReduces() {
        WaterBottle b = new WaterBottle(500);
        b.fill();
        b.drink(120);
        assertEquals(380, b.getAmount(), "装满 500 后喝 120，应该剩 380");
        b.drink(75);
        assertEquals(305, b.getAmount(), "再喝 75，应该剩 305");
    }

    @Test
    @DisplayName("drink(0) 不改变水量")
    void drinkZero() {
        WaterBottle b = new WaterBottle(330);
        b.fill();
        b.drink(0);
        assertEquals(330, b.getAmount(), "drink(0) 之后水量应该还是 330");
    }

    @Test
    @DisplayName("喝的比剩下的多，水量变成 0")
    void drinkTooMuch() {
        WaterBottle b = new WaterBottle(600);
        b.fill();
        b.drink(450);
        b.drink(200);
        assertEquals(0, b.getAmount(), "600 毫升喝掉 450 再喝 200，水量应该是 0，不能是负数");
        assertEquals(600, b.getCapacity(), "喝水不应该改变容量");
    }

    @Test
    @DisplayName("空水壶再喝也还是 0")
    void drinkFromEmpty() {
        WaterBottle b = new WaterBottle(400);
        b.drink(50);
        assertEquals(0, b.getAmount(), "空水壶 drink(50) 之后水量应该是 0");
        b.fill();
        assertEquals(400, b.getAmount(), "之后再 fill()，水量应该是 400");
    }
}
