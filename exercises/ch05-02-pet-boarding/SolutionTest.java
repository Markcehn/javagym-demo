import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    private static Kennel kennelWith(Pet pet) {
        Kennel k = new Kennel();
        k.guest = pet;
        return k;
    }

    @Test
    @DisplayName("笼位里有带名字的宠物")
    void normalGuest() {
        assertEquals("豆包", Solution.guestName(kennelWith(new Pet("豆包", 3))),
                "宠物名字是 \"豆包\" 时应该返回 \"豆包\"");
        assertEquals("芝麻糊", Solution.guestName(kennelWith(new Pet("芝麻糊", 11))),
                "宠物名字是 \"芝麻糊\" 时应该返回 \"芝麻糊\"");
    }

    @Test
    @DisplayName("名字是空字符串时原样返回")
    void emptyStringName() {
        assertEquals("", Solution.guestName(kennelWith(new Pet("", 2))),
                "名字是 \"\" 不算 null，应该返回 \"\"");
    }

    @Test
    @DisplayName("笼位是 null")
    void noKennel() {
        assertEquals("没有这个笼位", Solution.guestName(null),
                "guestName(null) 应该返回 \"没有这个笼位\"，不能抛出异常");
    }

    @Test
    @DisplayName("笼位存在但没有宠物入住")
    void emptyKennel() {
        assertEquals("空笼位", Solution.guestName(new Kennel()),
                "guest 是 null 时应该返回 \"空笼位\"，不能抛出异常");
    }

    @Test
    @DisplayName("宠物还没有名字")
    void namelessPet() {
        assertEquals("无名宠物", Solution.guestName(kennelWith(new Pet(null, 1))),
                "宠物名字是 null 时应该返回 \"无名宠物\"");
    }

    @Test
    @DisplayName("两只宠物的年龄之和")
    void totalBoth() {
        assertEquals(8, Solution.totalAge(new Pet("豆包", 3), new Pet("可乐", 5)),
                "3 岁和 5 岁的宠物，总年龄应该是 8");
        assertEquals(30, Solution.totalAge(new Pet("老黄", 30), new Pet("小不点", 0)),
                "30 岁和 0 岁的宠物，总年龄应该是 30");
    }

    @Test
    @DisplayName("其中一只是 null，按 0 岁计算")
    void totalWithNull() {
        assertEquals(3, Solution.totalAge(new Pet("豆包", 3), null),
                "totalAge(3 岁的宠物, null) 应该返回 3");
        assertEquals(12, Solution.totalAge(null, new Pet(null, 12)),
                "totalAge(null, 12 岁的宠物) 应该返回 12");
    }

    @Test
    @DisplayName("两只都是 null")
    void totalBothNull() {
        assertEquals(0, Solution.totalAge(null, null), "totalAge(null, null) 应该返回 0");
    }
}
