public class Solution {

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        Trip a = new Trip("东站", "机场", 35);
        Trip b = new Trip("东站", "机场", 35);
        Trip d = new Trip("图书馆", "体育馆", null);
        System.out.println(a);           // 应该输出 东站 -> 机场，35 分钟
        System.out.println(d);           // 应该输出 图书馆 -> 体育馆，时长未知
        System.out.println(a.equals(b)); // 应该输出 true
        System.out.println(a.equals(d)); // 应该输出 false
    }
}

class Trip {
    String from;
    String to;
    Integer minutes;

    Trip(String from, String to, Integer minutes) {
        this.from = from;
        this.to = to;
        this.minutes = minutes;
    }

    public String toString() {
        // 第 1 步：先判断 minutes 是不是 null
        // 第 2 步：不是 null 时，按「起点 -> 终点，分钟数 分钟」的格式拼出字符串
        // 第 3 步：是 null 时，把后半段换成「时长未知」（注意空格和全角逗号要和题目完全一样）
        return "";
    }

    public boolean equals(Object o) {
        // 下面两行已经写好：o 不是 Trip（或者是 null）就不相等；否则把它当成 Trip 来用
        if (!(o instanceof Trip)) {
            return false;
        }
        Trip other = (Trip) o;
        // 第 1 步：比较起点和终点的内容，有一个不同就返回 false（字符串比内容用什么方法？）
        // 第 2 步：比较时长：两边都是 null 算相同；只有一边是 null 算不同
        // 第 3 步：两边都不是 null 时，比较两个 Integer 的值（不能用 ==），据此返回结果
        return false;
    }
}
