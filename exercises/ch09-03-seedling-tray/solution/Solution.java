public class Solution {

    public static String trayMap(int rows, int cols, int seeds) {
        String map = "";
        for (int r = 0; r < rows; r++) {
            // Stop as soon as a row would contain no seed at all.
            if (r * cols + 1 > seeds) {
                break;
            }
            for (int c = 0; c < cols; c++) {
                int cell = r * cols + c + 1;
                if (cell <= seeds) {
                    map += "o";
                } else {
                    map += ".";
                }
            }
            map += "\n";
        }
        return map;
    }

    public static void main(String[] args) {
        System.out.print(trayMap(3, 4, 6));
    }
}
