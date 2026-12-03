public class Solution {

    public static void main(String[] args) {
        // 在这里试用你的类，点「运行」就能看到输出
        Thermostat t = new Thermostat("客厅", 22);
        System.out.println(t.status()); // 应该输出 客厅：18/22 加热中
    }
}

class Thermostat {
    // 第 1 步：照着类图写三个 private 属性，注意 Java 是「类型 名字」

    public Thermostat(String room, int target) {
        // 第 2 步：用 this 保存两个参数；当前温度不在参数里，按题目要求单独赋初始值
    }

    public String getRoom() {
        // 第 3 步：三个 getter 都是返回对应的属性
        return "";
    }

    public int getTarget() {
        return 0;
    }

    public int getCurrent() {
        return 0;
    }

    public void setCurrent(int value) {
        // 第 4 步：把参数存进当前温度属性
    }

    public void raiseTarget(int step) {
        // 第 5 步：先把目标温度加上 step，再用 if 检查是否超过上限，超过就改成上限
    }

    public boolean needsHeating() {
        // 第 6 步：比较当前温度和目标温度，想清楚「相等」时应该返回什么
        return false;
    }

    public String status() {
        // 第 7 步：调用 needsHeating() 决定状态文字，再用 + 把房间名、温度和状态拼起来
        return "";
    }
}
