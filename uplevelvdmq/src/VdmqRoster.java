/** Thứ tự nhân vật cho uplevelvdmq: level cao nhất trước (server có thể đổi thứ tự danh sách giữa các lần đăng nhập). */
public final class VdmqRoster {
    private VdmqRoster() {
    }

    /** Bản sao names xếp theo level giảm dần; cùng level giữ thứ tự server. */
    public static String[] byLevelDesc(String[] names, int[] levels) {
        String[] out = new String[names.length];
        int[] lv = new int[names.length];
        for (int i = 0; i < names.length; ++i) {
            int level = levels != null && i < levels.length ? levels[i] : 0;
            int j = i;
            while (j > 0 && lv[j - 1] < level) {
                out[j] = out[j - 1];
                lv[j] = lv[j - 1];
                --j;
            }
            out[j] = names[i];
            lv[j] = level;
        }
        return out;
    }

    public static void main(String[] args) {
        String[] r = byLevelDesc(new String[] {"a", "b", "c", "d"}, new int[] {1, 70, 1, 30});
        if (!"b,d,a,c".equals(String.join(",", r))) {
            throw new AssertionError(String.join(",", r));
        }
        System.out.println("VdmqRoster OK");
    }
}
