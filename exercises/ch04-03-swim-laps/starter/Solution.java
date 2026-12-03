public class Solution {

    public static void main(String[] args) {
        // 在这里试用你的类，点「运行」就能看到输出
        Swimmer s = new Swimmer("陈静", 25);
        s.swim(20);
        s.swim(6);
        System.out.println(s.getDistance());           // 应该输出 650
        System.out.println(Swimmer.lapsFor(1000, 50)); // 静态方法用类名调用，应该输出 20
    }
}

class Swimmer {

    // 第 1 步：声明 private 属性：姓名、泳池长度、一共游了几趟

    Swimmer(String name, int poolLength) {
        // 第 2 步：用 this 把参数存进属性；趟数一开始是 0
    }

    public String getName() {
        // 第 3 步：返回姓名
        return "";
    }

    public void swim(int laps) {
        // 第 4 步：把这次游的趟数累加到这个会员的总趟数上
    }

    public int getLaps() {
        // 第 5 步：返回总趟数
        return 0;
    }

    public int getDistance() {
        // 第 6 步：用总趟数和这个会员自己的泳池长度算出米数
        return 0;
    }

    public static int lapsFor(int meters, int poolLength) {
        // 第 7 步：静态方法不能用属性，只能用参数；想一想哪种除法会舍去不完整的一趟
        return 0;
    }

    public static double metersToKm(int meters) {
        // 第 8 步：1 公里 = 1000 米；注意两个 int 相除会丢掉小数
        return 0.0;
    }

    public double getDistanceKm() {
        // 第 9 步：先得到总米数，再交给 metersToKm 换算
        return 0.0;
    }
}
