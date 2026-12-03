import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：花生和芝麻")
    void example() {
        List<String> result = Solution.dangerousIngredients(
                new String[]{"米饭", "花生", "鸡肉", "芝麻"}, new String[]{"芝麻", "虾", "花生"});
        assertEquals(List.of("花生", "芝麻"), result,
                "配料 {米饭, 花生, 鸡肉, 芝麻}、过敏 {芝麻, 虾, 花生} 应该返回 [花生, 芝麻]");
    }

    @Test
    @DisplayName("示例之外：顺序跟随配料卡，而不是过敏清单")
    void orderFollowsIngredients() {
        String[] ingredients = {"egg", "flour", "milk", "sugar", "almond", "butter"};
        String[] allergies = {"almond", "kiwi", "egg", "butter"};
        assertEquals(List.of("egg", "almond", "butter"), Solution.dangerousIngredients(ingredients, allergies),
                "配料 {egg, flour, milk, sugar, almond, butter}、过敏 {almond, kiwi, egg, butter} 应该返回 [egg, almond, butter]");
    }

    @Test
    @DisplayName("配料卡和过敏清单里都有重复：每种只报一次")
    void duplicates() {
        assertEquals(List.of("虾"), Solution.dangerousIngredients(new String[]{"虾", "豆腐", "虾"}, new String[]{"虾"}),
                "配料 {虾, 豆腐, 虾}、过敏 {虾} 应该返回 [虾]");
        String[] ingredients = {"芒果", "牛奶", "芒果", "椰子", "牛奶", "芒果"};
        String[] allergies = {"牛奶", "芒果", "牛奶"};
        assertEquals(List.of("芒果", "牛奶"), Solution.dangerousIngredients(ingredients, allergies),
                "配料 {芒果, 牛奶, 芒果, 椰子, 牛奶, 芒果}、过敏 {牛奶, 芒果, 牛奶} 应该返回 [芒果, 牛奶]");
    }

    @Test
    @DisplayName("名字完全相同才算同一种：区分大小写")
    void caseSensitive() {
        assertEquals(List.of("milk"),
                Solution.dangerousIngredients(new String[]{"Milk", "milk", "MILK"}, new String[]{"milk"}),
                "过敏清单只有 \"milk\"，配料 {Milk, milk, MILK} 应该只返回 [milk]");
    }

    @Test
    @DisplayName("没有交集：返回空列表")
    void noOverlap() {
        List<String> result = Solution.dangerousIngredients(
                new String[]{"土豆", "牛肉", "洋葱"}, new String[]{"花生", "虾"});
        assertNotNull(result, "没有危险配料时应该返回空列表，不能返回 null");
        assertTrue(result.isEmpty(), "配料 {土豆, 牛肉, 洋葱}、过敏 {花生, 虾} 应该返回 []");
    }

    @Test
    @DisplayName("配料或过敏清单是空数组：返回空列表")
    void emptyArrays() {
        List<String> noAllergies = Solution.dangerousIngredients(new String[]{"米饭", "青菜"}, new String[]{});
        assertNotNull(noAllergies, "过敏清单为空时应该返回空列表，不能返回 null");
        assertTrue(noAllergies.isEmpty(), "过敏清单为空，应该返回 []");
        List<String> noIngredients = Solution.dangerousIngredients(new String[]{}, new String[]{"花生"});
        assertNotNull(noIngredients, "配料为空时应该返回空列表，不能返回 null");
        assertTrue(noIngredients.isEmpty(), "配料为空，应该返回 []");
    }
}
