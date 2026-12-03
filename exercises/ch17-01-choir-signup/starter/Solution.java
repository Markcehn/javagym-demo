import java.util.*;

public class Solution {

    public static List<String> uniqueSignups(String[] names) {
        // 第 1 步：新建一个空的 List<String>，用来装整理好的名单
        // 第 2 步：用 for-each 按顺序走遍数组里的每个名字
        // 第 3 步：空字符串直接跳过；名单里已经有这个名字时（想想哪个方法能查「有没有」）也跳过
        // 第 4 步：其余的名字加到名单末尾，循环结束后返回名单
        return null;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        String[] names = {"Lena", "Tom", "Lena", "Ada"};
        System.out.println(uniqueSignups(names)); // 应该输出 [Lena, Tom, Ada]
    }
}
