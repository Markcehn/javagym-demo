public class Solution {

    public static String cupLabel(int ml, boolean hot) {
        // 第 1 步：先处理两种特殊情况（容量无效、热饮没有大杯），各自直接返回
        // 第 2 步：用 if / else if / else 根据 ml 选出杯型，存进一个 String 变量；注意 350 和 500 属于哪一档
        // 第 3 步：用三元运算符根据 hot 选出冷热文字
        // 第 4 步：把杯型、间隔号和冷热拼起来返回
        return "";
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        System.out.println(cupLabel(400, false)); // 应该输出 中杯·冰
    }
}
