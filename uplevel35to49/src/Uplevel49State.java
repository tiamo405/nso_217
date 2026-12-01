import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

/**
 * Trạng thái cục bộ của nhân vật, giữ qua restart/đổi JVM:
 *   ${user.home}/uplevel49-state/<tài khoản>__<nhân vật>.properties
 *
 * Tiến độ nhiệm vụ (ctaskId, index, count) luôn đọc lại từ server; file này chỉ nhớ những thứ server
 * không cho biết: đã thử Lệnh bài hoàn thành chưa, ngày hết lượt NVHN/Tà Thú, lời gợi ý Địa đồ/thác nước.
 */
final class Uplevel49State {
    private static String loadedKey;
    private static Properties props = new Properties();

    private Uplevel49State() {
    }

    private static String key() {
        String account = AccountAutoManager.getCurrentUsername();
        String name = Char.getMyChar() == null ? "-" : Char.getMyChar().cName;
        return (account + "__" + name).replaceAll("[^A-Za-z0-9._-]", "_");
    }

    private static File file(String key) {
        File dir = new File(System.getProperty("user.home", "."), "uplevel49-state");
        return new File(dir, key + ".properties");
    }

    private static synchronized Properties current() {
        String key = key();
        if (!key.equals(loadedKey)) {
            loadedKey = key;
            props = new Properties();
            File f = file(key);
            if (f.isFile()) {
                FileInputStream in = null;
                try {
                    in = new FileInputStream(f);
                    props.load(in);
                } catch (Exception ex) {
                    Uplevel35to49.log("STATE không đọc được " + f + ": " + ex);
                } finally {
                    try {
                        if (in != null) {
                            in.close();
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        return props;
    }

    static synchronized String get(String name) {
        return current().getProperty(name);
    }

    static synchronized void put(String name, String value) {
        Properties p = current();
        if (value == null) {
            p.remove(name);
        } else {
            p.setProperty(name, value);
        }
        File f = file(loadedKey);
        File tmp = new File(f.getParentFile(), f.getName() + ".tmp");
        FileOutputStream out = null;
        try {
            f.getParentFile().mkdirs();
            out = new FileOutputStream(tmp);
            p.store(out, "uplevel35to49");
            out.close();
            out = null;
            if (!tmp.renameTo(f)) {
                f.delete();
                tmp.renameTo(f);
            }
        } catch (Exception ex) {
            Uplevel35to49.log("STATE không ghi được " + f + ": " + ex);
        } finally {
            try {
                if (out != null) {
                    out.close();
                }
            } catch (Exception ignored) {
            }
        }
    }

    static boolean isToday(String name) {
        return Uplevel49Kit.today().equals(get(name));
    }
}
