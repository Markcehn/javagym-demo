public class Solution {

    public static int findHook(String[] hooks, String guest) {
        if (guest == null) {
            return -1;
        }
        for (int i = 0; i < hooks.length; i++) {
            // Skip empty hooks before calling a method on the entry.
            if (hooks[i] != null && hooks[i].equalsIgnoreCase(guest)) {
                return i;
            }
        }
        return -1;
    }

    public static void main(String[] args) {
        String[] hooks = {"Mila", null, "Jonas", "Ida"};
        System.out.println(findHook(hooks, "Jonas"));
    }
}
