package javax.microedition.lcdui;

import java.util.ArrayList;

public class Form extends Displayable {
    private final ArrayList<Item> items = new ArrayList<Item>();

    public Form(String title) {
        setTitle(title);
    }

    public int append(Item item) {
        items.add(item);
        return items.size() - 1;
    }

    public int append(String text) {
        return append(new StringItem(null, text));
    }

    public Item get(int index) {
        return items.get(index);
    }

    public void delete(int index) {
        items.remove(index);
    }

    public void deleteAll() {
        items.clear();
    }

    public int size() {
        return items.size();
    }

    public void setItemStateListener(ItemStateListener listener) {
    }
}
