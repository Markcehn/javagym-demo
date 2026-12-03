public class Solution {

    public static void sortQueue(Pet[] queue, int count) {
        // 第 1 步：用冒泡排序（或插入排序）的结构，但循环边界用 count，而不是 queue.length
        // 第 2 步：判断前面的宠物是否该排到后面去：先比紧急程度，紧急程度低的应该往后
        // 第 3 步：只有紧急程度相等时，才用 compareTo 比较名字，字母顺序靠后的应该往后
        // 第 4 步：需要交换时，用一个 Pet 类型的临时变量交换两个引用
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        Pet[] queue = {new Pet("Bobo", 2), new Pet("Mimi", 5), new Pet("Kiki", 3), null, null};
        sortQueue(queue, 3);
        for (int i = 0; i < 3; i++) {
            System.out.println(queue[i].name + " " + queue[i].urgency);
        }
        // 应该输出：
        // Mimi 5
        // Kiki 3
        // Bobo 2
    }
}

class Pet {
    String name;
    int urgency;

    Pet(String name, int urgency) {
        this.name = name;
        this.urgency = urgency;
    }
}
