import java.util.*;

public class Solution {

    public static List<String> dangerousIngredients(String[] ingredients, String[] allergies) {
        // 第 1 步：把过敏清单 allergies 里的每一项放进一个 Set<String>，方便以后快速查「有没有」
        // 第 2 步：新建一个空的 List<String> 用来装结果；再准备一个 Set<String>，记录已经放进结果的配料
        // 第 3 步：用 for-each 按顺序走遍 ingredients，用集合的 contains 判断这种配料是否在过敏清单里
        // 第 4 步：在过敏清单里、并且还没放进结果的，才加到结果末尾；循环结束后返回结果
        return null;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        String[] ingredients = {"米饭", "花生", "鸡肉", "芝麻"};
        String[] allergies = {"芝麻", "虾", "花生"};
        System.out.println(dangerousIngredients(ingredients, allergies)); // 应该输出 [花生, 芝麻]
    }
}
