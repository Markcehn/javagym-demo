public class Solution {

    public static int baggageAllowance(String fareClass, boolean member) {
        // 第 1 步：用箭头写法的 switch 表达式，根据 fareClass 算出基础额度，存进一个 int 变量（别忘了结尾的分号）
        // 第 2 步：额度相同的几个代码写在同一个 case 里，用逗号隔开；不认识的代码让 default 给出一个特殊值
        // 第 3 步：如果是不认识的代码，直接返回 -1
        // 第 4 步：否则，是会员就加 10，再返回结果
        return 0;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        System.out.println(baggageAllowance("premium", true)); // 应该输出 38
    }
}
