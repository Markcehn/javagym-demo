public class Solution {

    public static void main(String[] args) {
        // 在这里试用你的类，点「运行」就能看到输出
        Parcel p = new Parcel("王芳", 1200);
        System.out.println(p.getLabel()); // 应该输出 王芳:1200g
    }
}

class Parcel {

    // 第 1 步：在这里声明两个 private 属性：收件人（String）和重量（int）

    Parcel(String receiver, int weight) {
        // 第 2 步：把参数 receiver 和 weight 存进这个对象自己的属性
        // 第 3 步：如果属性名和参数名一样，要用 this 指明哪个是属性
    }

    public String getReceiver() {
        // 第 4 步：返回收件人属性
        return "";
    }

    public int getWeight() {
        // 第 5 步：返回重量属性
        return 0;
    }

    public String getLabel() {
        // 第 6 步：用字符串拼接把收件人、冒号、重量和字母 g 连起来再返回
        return "";
    }
}
