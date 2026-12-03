public class Solution {

    public static SeedPacket copyOf(SeedPacket p) {
        // 第 1 步：想一想 b = a 为什么不算复制：它只复制了「纸条」（地址）
        // 第 2 步：用 new 造一个新的 SeedPacket，把 p 的植物名和种子数交给构造方法
        // 第 3 步：返回这个新袋子
        return null;
    }

    public static boolean isSamePacket(SeedPacket a, SeedPacket b) {
        // 第 1 步：题目问的是「是不是同一个袋子」，不是「内容一不一样」
        // 第 2 步：回忆本章：哪个运算符对引用比较的是地址？null 也可以直接用它比较
        return false;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        SeedPacket p = new SeedPacket("向日葵", 40);
        SeedPacket q = p;
        System.out.println(isSamePacket(p, q));         // 应该输出 true
        System.out.println(isSamePacket(p, copyOf(p))); // 应该输出 false
    }
}

class SeedPacket {
    String plant;
    int seeds;

    SeedPacket(String plant, int seeds) {
        this.plant = plant;
        this.seeds = seeds;
    }
}
