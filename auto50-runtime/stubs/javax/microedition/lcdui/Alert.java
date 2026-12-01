package javax.microedition.lcdui;

public class Alert extends Displayable {
    public static final int FOREVER = -2;

    public Alert(String title, String text, Image image, AlertType type) {
        setTitle(title);
    }

    public void setTimeout(int time) {
    }
}
