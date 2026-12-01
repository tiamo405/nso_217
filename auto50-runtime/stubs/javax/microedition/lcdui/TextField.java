package javax.microedition.lcdui;

public class TextField extends Item {
    public static final int ANY = 0;
    public static final int NUMERIC = 2;
    public static final int PASSWORD = 0x10000;
    private String text;

    public TextField(String label, String text, int maxSize, int constraints) {
        super(label);
        this.text = text == null ? "" : text;
    }

    public String getString() {
        return text;
    }

    public void setString(String text) {
        this.text = text == null ? "" : text;
    }

    public int size() {
        return text.length();
    }
}
