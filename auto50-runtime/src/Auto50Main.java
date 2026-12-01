import nso.GameMidlet;
import nso.app.GameCanvas;
import nso.auto.Code;
import nso.screen.GameScr;

/** Chạy AUTO50_X1 không giao diện: đăng nhập theo acc.txt (classpath), vào game thì bật Auto 50. */
public final class Auto50Main {
    private Auto50Main() {
    }

    public static void main(String[] args) throws Exception {
        if (System.getProperty("microedition.platform") == null) {
            System.setProperty("microedition.platform", "NSOAuto50Headless");
        }
        GameMidlet midlet = new GameMidlet();
        java.lang.reflect.Method start = GameMidlet.class.getDeclaredMethod("startApp");
        start.setAccessible(true);
        start.invoke(midlet);
        int speed = Integer.getInteger("auto50.speedGame", 0);
        while (true) {
            Thread.sleep(5000L);
            if (speed > 0) {
                Code.speedGame = speed;
            }
            // shortcut: gọi từ thread ngoài vòng game (như lệnh chat as50), đủ cho đo đạc.
            if (GameScr.instance != null && GameCanvas.currentScreen == GameScr.instance
                    && !Code.isAuto50Active()) {
                System.out.println("[AUTO50MAIN] vao game -> bat Auto 50");
                Code.startAuto50();
            }
        }
    }
}
