import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：构造方法保存收件人")
    void receiverStored() {
        Parcel p = new Parcel("王芳", 1200);
        assertEquals("王芳", p.getReceiver(),
                "new Parcel(\"王芳\", 1200).getReceiver() 应该返回 \"王芳\"（构造方法里用 this 了吗？）");
    }

    @Test
    @DisplayName("题目示例：构造方法保存重量")
    void weightStored() {
        Parcel p = new Parcel("王芳", 1200);
        assertEquals(1200, p.getWeight(),
                "new Parcel(\"王芳\", 1200).getWeight() 应该返回 1200（构造方法里用 this 了吗？）");
    }

    @Test
    @DisplayName("题目示例：标签格式")
    void labelExample() {
        Parcel p = new Parcel("王芳", 1200);
        assertEquals("王芳:1200g", p.getLabel(),
                "new Parcel(\"王芳\", 1200).getLabel() 应该返回 \"王芳:1200g\"");
    }

    @Test
    @DisplayName("示例之外的包裹")
    void labelOther() {
        Parcel p = new Parcel("Leo", 875);
        assertEquals("Leo", p.getReceiver(), "getReceiver() 应该返回 \"Leo\"");
        assertEquals(875, p.getWeight(), "getWeight() 应该返回 875");
        assertEquals("Leo:875g", p.getLabel(), "getLabel() 应该返回 \"Leo:875g\"");
    }

    @Test
    @DisplayName("重量为 0 和最大值 30000")
    void weightEndpoints() {
        Parcel empty = new Parcel("赵敏", 0);
        Parcel heavy = new Parcel("钱多多", 30000);
        assertEquals("赵敏:0g", empty.getLabel(), "重量为 0 时标签应该是 \"赵敏:0g\"");
        assertEquals("钱多多:30000g", heavy.getLabel(), "重量为 30000 时标签应该是 \"钱多多:30000g\"");
    }

    @Test
    @DisplayName("几个包裹各自记住自己的信息")
    void separateObjects() {
        Parcel a = new Parcel("孙悦", 450);
        Parcel b = new Parcel("周航", 2300);
        Parcel c = new Parcel("吴迪", 60);
        assertEquals("孙悦:450g", a.getLabel(), "创建了别的包裹后，第一个包裹的标签不应改变");
        assertEquals("周航:2300g", b.getLabel(), "第二个包裹的标签应该是 \"周航:2300g\"");
        assertEquals("吴迪", c.getReceiver(), "第三个包裹的收件人应该是 \"吴迪\"");
        assertEquals(450, a.getWeight(), "第一个包裹的重量应该仍是 450（属性是不是写成了 static？）");
    }
}
