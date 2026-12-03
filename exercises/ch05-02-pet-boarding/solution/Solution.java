public class Solution {

    public static String guestName(Kennel k) {
        // Check each reference before following it, outermost first.
        if (k == null) {
            return "没有这个笼位";
        }
        if (k.guest == null) {
            return "空笼位";
        }
        if (k.guest.name == null) {
            return "无名宠物";
        }
        return k.guest.name;
    }

    public static int totalAge(Pet a, Pet b) {
        int total = 0;
        if (a != null) {
            total += a.age;
        }
        if (b != null) {
            total += b.age;
        }
        return total;
    }

    public static void main(String[] args) {
        Kennel k = new Kennel();
        System.out.println(guestName(k));
        k.guest = new Pet("豆包", 3);
        System.out.println(guestName(k));
        System.out.println(totalAge(k.guest, null));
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
