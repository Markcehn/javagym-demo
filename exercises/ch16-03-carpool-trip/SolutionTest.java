import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("toString：有时长的卡片，打印和拼接都用上它")
    void toStringWithMinutes() {
        Trip a = new Trip("东站", "机场", 35);
        assertEquals("东站 -> 机场，35 分钟", a.toString(),
                "new Trip(\"东站\", \"机场\", 35).toString() 应该返回 \"东站 -> 机场，35 分钟\"");
        assertEquals("拼车：东站 -> 机场，35 分钟", "拼车：" + a,
                "\"拼车：\" + a 应该自动调用 toString，得到 \"拼车：东站 -> 机场，35 分钟\"");
        Trip far = new Trip("南门", "高铁站", 150);
        assertEquals("南门 -> 高铁站，150 分钟", far.toString(),
                "new Trip(\"南门\", \"高铁站\", 150).toString() 应该返回 \"南门 -> 高铁站，150 分钟\"");
    }

    @Test
    @DisplayName("toString：时长是 null")
    void toStringUnknown() {
        Trip d = new Trip("图书馆", "体育馆", null);
        assertEquals("图书馆 -> 体育馆，时长未知", d.toString(),
                "new Trip(\"图书馆\", \"体育馆\", null).toString() 应该返回 \"图书馆 -> 体育馆，时长未知\"");
        Trip e = new Trip("北苑", "医院", null);
        assertEquals("北苑 -> 医院，时长未知", e.toString(),
                "new Trip(\"北苑\", \"医院\", null).toString() 应该返回 \"北苑 -> 医院，时长未知\"");
    }

    @Test
    @DisplayName("equals：内容相同的两张卡片相等（时长大于 127）")
    void equalsSameContent() {
        Trip a = new Trip("东站", "机场", 35);
        Trip b = new Trip("东站", "机场", 35);
        assertTrue(a.equals(b), "两张 (东站, 机场, 35) 的卡片 equals 应该返回 true");
        Trip p = new Trip(new String("南门"), new String("高铁站"), 150);
        Trip q = new Trip(new String("南门"), new String("高铁站"), 150);
        assertTrue(p.equals(q),
                "两张 (南门, 高铁站, 150) 的卡片应该相等：字符串要比内容，150 也要比值，不能用 ==");
        assertTrue(p.equals(p), "卡片和自己比较应该返回 true");
    }

    @Test
    @DisplayName("equals：起点、终点或时长不同")
    void equalsDifferent() {
        Trip a = new Trip("东站", "机场", 35);
        assertFalse(a.equals(new Trip("西站", "机场", 35)), "起点不同应该返回 false");
        assertFalse(a.equals(new Trip("东站", "码头", 35)), "终点不同应该返回 false");
        assertFalse(a.equals(new Trip("机场", "东站", 35)), "起点终点反过来应该返回 false");
        assertFalse(new Trip("南门", "高铁站", 150).equals(new Trip("南门", "高铁站", 151)),
                "时长 150 和 151 不同，应该返回 false");
    }

    @Test
    @DisplayName("equals：时长是 null 的情况")
    void equalsNullMinutes() {
        Trip known = new Trip("图书馆", "体育馆", 12);
        Trip unknown = new Trip("图书馆", "体育馆", null);
        Trip unknown2 = new Trip("图书馆", "体育馆", null);
        assertTrue(unknown.equals(unknown2), "两张卡片时长都是 null、其余相同，应该返回 true");
        assertFalse(known.equals(unknown), "known.equals(unknown)：一边时长是 null，应该返回 false");
        assertFalse(unknown.equals(known),
                "unknown.equals(known)：自己的时长是 null 时也应该返回 false，不能抛出 NullPointerException");
    }

    @Test
    @DisplayName("equals：和 null、其他类型比较")
    void equalsOtherTypes() {
        Trip a = new Trip("东站", "机场", 35);
        assertFalse(a.equals(null), "a.equals(null) 应该返回 false");
        assertFalse(a.equals("东站 -> 机场，35 分钟"), "卡片和一个 String 比较应该返回 false");
    }
}
