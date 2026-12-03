public class Solution {

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        Ferry f = new Ferry(3, 500);
        System.out.println(f.board(new Passenger(60))); // 应该输出 true
        System.out.println(f.board(new Passenger(80))); // 应该输出 true
        System.out.println(f.board(new Passenger(70))); // 应该输出 true
        System.out.println(f.board(new Passenger(50))); // 应该输出 false（座位满了）
        System.out.println(f.totalWeight());            // 应该输出 210
        System.out.println(f.heaviestWeight());         // 应该输出 80
    }
}

class Passenger {
    int weight;

    Passenger(int weight) {
        this.weight = weight;
    }
}

class Ferry {
    Passenger[] seats;
    int count = 0;
    int maxLoad;

    Ferry(int capacity, int maxLoad) {
        seats = new Passenger[capacity];
        this.maxLoad = maxLoad;
    }

    boolean board(Passenger p) {
        // 第 1 步：p 是 null 时直接拒绝
        // 第 2 步：比较已上船人数和座位数，满了就拒绝
        // 第 3 步：算一算加上这位乘客后的总体重，超过最大载重就拒绝（可以利用 totalWeight 方法）
        // 第 4 步：都通过了，把乘客放进下一个空座位，人数加一，返回 true
        return false;
    }

    int totalWeight() {
        // 第 1 步：准备一个变量累加体重
        // 第 2 步：只遍历已经坐了人的座位（想一想循环条件该用 count 还是 seats.length）
        // 第 3 步：返回总和
        return 0;
    }

    int heaviestWeight() {
        // 第 1 步：准备一个变量记录目前见过的最大体重，船上没人时它就是答案
        // 第 2 步：同样只遍历已经坐了人的座位，遇到更重的就更新
        // 第 3 步：返回最大体重
        return 0;
    }
}
