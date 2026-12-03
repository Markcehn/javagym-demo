import java.util.*;

public class Solution {

    public static int rejectedScans(int[] scans) {
        // 第 1 步：新建一个空的 Set<Integer>，记录已经放行过的票号
        // 第 2 步：准备一个计数变量，从 0 开始
        // 第 3 步：用 for-each 依次处理每个票号，把它放进集合；想一想 add 的返回值什么时候是 false
        // 第 4 步：放不进去（说明以前扫过）时计数加 1，循环结束后返回计数
        return 0;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        int[] scans = {1024, 2048, 1024, 4096};
        System.out.println(rejectedScans(scans)); // 应该输出 1
    }
}
