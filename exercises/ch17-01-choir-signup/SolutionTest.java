import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：Lena 写了两遍")
    void example() {
        List<String> result = Solution.uniqueSignups(new String[]{"Lena", "Tom", "Lena", "Ada"});
        assertEquals(List.of("Lena", "Tom", "Ada"), result,
                "uniqueSignups({\"Lena\", \"Tom\", \"Lena\", \"Ada\"}) 应该返回 [Lena, Tom, Ada]");
    }

    @Test
    @DisplayName("示例之外的名单：多人重复，顺序按第一次出现")
    void otherNames() {
        String[] names = {"Kofi", "Yuki", "Pablo", "Yuki", "Kofi", "Ines", "Pablo", "Yuki"};
        assertEquals(List.of("Kofi", "Yuki", "Pablo", "Ines"), Solution.uniqueSignups(names),
                "{Kofi, Yuki, Pablo, Yuki, Kofi, Ines, Pablo, Yuki} 应该整理成 [Kofi, Yuki, Pablo, Ines]");
        assertEquals(List.of("Ola"), Solution.uniqueSignups(new String[]{"Ola"}),
                "只有一个人报名 {\"Ola\"}，应该返回 [Ola]");
    }

    @Test
    @DisplayName("区分大小写，跳过空字符串")
    void caseAndEmpty() {
        assertEquals(List.of("Ben"), Solution.uniqueSignups(new String[]{"Ben", "", "Ben"}),
                "uniqueSignups({\"Ben\", \"\", \"Ben\"}) 应该返回 [Ben]，空字符串不算");
        assertEquals(List.of("Mia", "mia", "MIA"),
                Solution.uniqueSignups(new String[]{"", "Mia", "mia", "", "MIA", "Mia"}),
                "\"Mia\"、\"mia\"、\"MIA\" 大小写不同，算三个人，应该返回 [Mia, mia, MIA]");
    }

    @Test
    @DisplayName("所有人写的是同一个名字")
    void allSame() {
        String[] names = {"Rosa", "Rosa", "Rosa", "Rosa", "Rosa"};
        assertEquals(List.of("Rosa"), Solution.uniqueSignups(names),
                "五个 \"Rosa\" 应该只保留一个，返回 [Rosa]");
    }

    @Test
    @DisplayName("没有人报名或全是空白格：返回空列表")
    void emptyArray() {
        List<String> none = Solution.uniqueSignups(new String[]{});
        assertNotNull(none, "空数组应该返回空列表，不能返回 null");
        assertTrue(none.isEmpty(), "uniqueSignups({}) 应该返回 []");
        List<String> blanks = Solution.uniqueSignups(new String[]{"", "", ""});
        assertNotNull(blanks, "全是空字符串时应该返回空列表，不能返回 null");
        assertTrue(blanks.isEmpty(), "uniqueSignups({\"\", \"\", \"\"}) 应该返回 []");
    }
}
