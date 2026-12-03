import java.util.*;

public class Solution {

    public static List<String> uniqueSignups(String[] names) {
        List<String> result = new ArrayList<>();
        for (String name : names) {
            // Skip blank cells and names already on the list.
            if (name.isEmpty() || result.contains(name)) {
                continue;
            }
            result.add(name);
        }
        return result;
    }

    public static void main(String[] args) {
        String[] names = {"Lena", "Tom", "Lena", "Ada"};
        System.out.println(uniqueSignups(names));
    }
}
