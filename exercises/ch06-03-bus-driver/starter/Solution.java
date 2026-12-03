public class Solution {

    public static void main(String[] args) {
        // 在这里试用你的类，点「运行」就能看到输出
        Driver wang = new Driver("王芳", true);
        Bus bus = new Bus("37");
        bus.assignDriver(wang);
        System.out.println(bus.describe()); // 应该输出 37 路：王芳
    }
}

class Bus {
    // 第 1 步：写属性 line；再根据连线另一端的 0..1，加一个类型是 Driver 的属性，名字用角色名

    public Bus(String line) {
        // 第 2 步：只保存线路名；司机属性不用赋值，引用类型的默认值就是 null
    }

    public String getLine() {
        return "";
    }

    public Driver getDriver() {
        return null;
    }

    public void assignDriver(Driver d) {
        // 第 3 步：把参数存进司机属性（存的是引用，不要 new）
    }

    public boolean canDepart() {
        // 第 4 步：先判断司机属性是不是 null，不是 null 时再问司机有没有驾照
        return false;
    }

    public String describe() {
        // 第 5 步：根据有没有司机，拼出两种不同的字符串；司机名通过 Driver 的 getter 拿
        return "";
    }
}

class Driver {
    // 第 6 步：照着右边的类图写两个 private 属性

    public Driver(String name, boolean licensed) {
        // 第 7 步：用 this 保存两个参数
    }

    public String getName() {
        return "";
    }

    public boolean hasLicense() {
        return false;
    }
}
