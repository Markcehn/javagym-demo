import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：两辆车、两个空车位")
    void example() {
        Bike[] shed = {new Bike(305), null, new Bike(118), null};
        assertArrayEquals(new int[] {305, 118}, Solution.platesInShed(shed),
                "车棚 {305, 空, 118, 空} 应该返回 {305, 118}");
    }

    @Test
    @DisplayName("其他车棚（示例之外的数据）")
    void otherShed() {
        Bike[] a = {null, null, new Bike(7), new Bike(99999), null, new Bike(4210)};
        assertArrayEquals(new int[] {7, 99999, 4210}, Solution.platesInShed(a),
                "车棚 {空, 空, 7, 99999, 空, 4210} 应该返回 {7, 99999, 4210}");
        Bike[] b = {new Bike(61), new Bike(52), new Bike(83)};
        assertArrayEquals(new int[] {61, 52, 83}, Solution.platesInShed(b),
                "车位全停满 {61, 52, 83} 时应该原样返回 {61, 52, 83}");
        Bike[] c = {null, null, null, null, new Bike(1)};
        assertArrayEquals(new int[] {1}, Solution.platesInShed(c),
                "只有最后一个车位有车时应该返回 {1}");
    }

    @Test
    @DisplayName("返回数组的长度等于停着的车数，末尾没有多余的 0")
    void exactLength() {
        Bike[] shed = new Bike[10];
        shed[3] = new Bike(250);
        shed[8] = new Bike(36);
        int[] result = Solution.platesInShed(shed);
        assertNotNull(result, "不能返回 null");
        assertEquals(2, result.length, "10 个车位里停了 2 辆车，返回数组的长度应该是 2");
        assertArrayEquals(new int[] {250, 36}, result, "应该返回 {250, 36}");
    }

    @Test
    @DisplayName("车位全空：返回空数组")
    void allEmpty() {
        Bike[] shed = {null, null, null};
        int[] result = Solution.platesInShed(shed);
        assertNotNull(result, "全是空车位时不能返回 null，要返回长度为 0 的数组");
        assertEquals(0, result.length, "全是空车位时返回数组的长度应该是 0");
    }

    @Test
    @DisplayName("没有车位（长度为 0）：返回空数组")
    void noSlots() {
        int[] result = Solution.platesInShed(new Bike[0]);
        assertNotNull(result, "没有车位时不能返回 null，要返回长度为 0 的数组");
        assertEquals(0, result.length, "没有车位时返回数组的长度应该是 0");
    }
}
