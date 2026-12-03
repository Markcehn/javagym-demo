import java.util.*;

public class Solution {

    public static List<String> dangerousIngredients(String[] ingredients, String[] allergies) {
        Set<String> allergySet = new HashSet<>();
        for (String a : allergies) {
            allergySet.add(a);
        }
        List<String> result = new ArrayList<>();
        Set<String> reported = new HashSet<>();
        for (String item : ingredients) {
            // Keep input order; reported.add filters repeats on the card.
            if (allergySet.contains(item) && reported.add(item)) {
                result.add(item);
            }
        }
        return result;
    }

    public static void main(String[] args) {
        String[] ingredients = {"米饭", "花生", "鸡肉", "芝麻"};
        String[] allergies = {"芝麻", "虾", "花生"};
        System.out.println(dangerousIngredients(ingredients, allergies));
    }
}
