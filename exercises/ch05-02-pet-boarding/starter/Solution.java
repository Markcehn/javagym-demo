public class Solution {

    public static String guestName(Kennel k) {
        // 第 1 步：先检查笼位 k 本身是不是 null，是的话直接返回对应提示
        // 第 2 步：确认 k 不是 null 之后，才能访问 k.guest；再检查它是不是 null
        // 第 3 步：确认有宠物之后，再检查宠物的名字是不是 null
        // 第 4 步：都不是 null，返回宠物的名字
        return "";
    }

    public static int totalAge(Pet a, Pet b) {
        // 第 1 步：准备一个变量存总年龄，初始为 0
        // 第 2 步：a 不是 null 时，才把 a 的年龄加进去；b 也一样
        // 第 3 步：返回总年龄
        return 0;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        Kennel k = new Kennel();
        System.out.println(guestName(k));          // 应该输出 空笼位
        k.guest = new Pet("豆包", 3);
        System.out.println(guestName(k));          // 应该输出 豆包
        System.out.println(totalAge(k.guest, null)); // 应该输出 3
    }
}

class Pet {
    String name;
    int age;

    Pet(String name, int age) {
        this.name = name;
        this.age = age;
    }
}

class Kennel {
    Pet guest;
}
