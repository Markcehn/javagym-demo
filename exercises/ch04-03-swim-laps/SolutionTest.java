import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("新会员：姓名正确，趟数和距离都是 0")
    void newSwimmer() {
        Swimmer s = new Swimmer("陈静", 25);
        assertEquals("陈静", s.getName(), "getName() 应该返回 \"陈静\"（构造方法里用 this 了吗？）");
        assertEquals(0, s.getLaps(), "新会员的趟数应该是 0");
        assertEquals(0, s.getDistance(), "新会员的距离应该是 0 米");
        assertEquals(0.0, s.getDistanceKm(), 1e-9, "新会员的距离应该是 0.0 公里");
    }

    @Test
    @DisplayName("题目示例：25 米池游 20 + 6 趟")
    void swimExample() {
        Swimmer s = new Swimmer("陈静", 25);
        s.swim(20);
        s.swim(6);
        assertEquals(26, s.getLaps(), "游 20 趟和 6 趟后 getLaps() 应该返回 26");
        assertEquals(650, s.getDistance(), "25 米池游 26 趟应该是 650 米（泳池长度存进属性了吗？）");
        assertEquals(0.65, s.getDistanceKm(), 1e-9, "650 米应该是 0.65 公里");
    }

    @Test
    @DisplayName("50 米池，swim(0) 不改变趟数（示例之外的数据）")
    void otherPool() {
        Swimmer s = new Swimmer("Tom", 50);
        s.swim(0);
        s.swim(37);
        s.swim(0);
        assertEquals(37, s.getLaps(), "游 0、37、0 趟后 getLaps() 应该返回 37");
        assertEquals(1850, s.getDistance(), "50 米池游 37 趟应该是 1850 米");
        assertEquals(1.85, s.getDistanceKm(), 1e-9, "1850 米应该是 1.85 公里");
    }

    @Test
    @DisplayName("静态方法 lapsFor：舍去不完整的一趟")
    void lapsForStatic() {
        assertEquals(20, Swimmer.lapsFor(1000, 50), "Swimmer.lapsFor(1000, 50) 应该返回 20");
        assertEquals(4, Swimmer.lapsFor(110, 25), "Swimmer.lapsFor(110, 25) 应该返回 4");
        assertEquals(33, Swimmer.lapsFor(1000, 30), "Swimmer.lapsFor(1000, 30) 应该返回 33");
        assertEquals(0, Swimmer.lapsFor(0, 25), "Swimmer.lapsFor(0, 25) 应该返回 0");
        assertEquals(100000, Swimmer.lapsFor(100000, 1), "Swimmer.lapsFor(100000, 1) 应该返回 100000");
    }

    @Test
    @DisplayName("静态方法 metersToKm：保留小数")
    void metersToKmStatic() {
        assertEquals(1.25, Swimmer.metersToKm(1250), 1e-9, "Swimmer.metersToKm(1250) 应该返回 1.25");
        assertEquals(0.4, Swimmer.metersToKm(400), 1e-9, "Swimmer.metersToKm(400) 应该返回 0.4（整数除法会得到 0）");
        assertEquals(0.0, Swimmer.metersToKm(0), 1e-9, "Swimmer.metersToKm(0) 应该返回 0.0");
        assertEquals(100.0, Swimmer.metersToKm(100000), 1e-9, "Swimmer.metersToKm(100000) 应该返回 100.0");
    }

    @Test
    @DisplayName("几位会员各算各的")
    void separateSwimmers() {
        Swimmer a = new Swimmer("甲", 25);
        Swimmer b = new Swimmer("乙", 50);
        a.swim(8);
        b.swim(3);
        a.swim(2);
        assertEquals("甲", a.getName(), "第一位会员的姓名应该仍是 \"甲\"");
        assertEquals(10, a.getLaps(), "第一位会员应该游了 10 趟（属性是不是写成了 static？）");
        assertEquals(250, a.getDistance(), "第一位会员在 25 米池游 10 趟应该是 250 米");
        assertEquals(3, b.getLaps(), "第二位会员应该游了 3 趟");
        assertEquals(150, b.getDistance(), "第二位会员在 50 米池游 3 趟应该是 150 米");
    }
}
