public class Solution {

    public static int checkDigit(int code) {
        // 第 1 步：用 / 和 % 把 code 拆成千位、百位、十位、个位，分别存进 4 个 int 变量
        //         （想一想：个位是除以 10 的余数；十位要先去掉个位再取余）
        // 第 2 步：按权重 1、2、3、4 算出加权和
        // 第 3 步：对加权和取除以 10 的余数并返回，注意运算符优先级，必要时加括号
        return -1;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        System.out.println(checkDigit(2741)); // 应该输出 2
    }
}
