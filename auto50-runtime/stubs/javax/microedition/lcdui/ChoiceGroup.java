package javax.microedition.lcdui;

import java.util.ArrayList;

public class ChoiceGroup extends Item {
    public static final int EXCLUSIVE = 1;
    public static final int MULTIPLE = 2;
    public static final int POPUP = 4;
    private final int type;
    private final ArrayList<String> items = new ArrayList<String>();
    private final ArrayList<Boolean> selected = new ArrayList<Boolean>();

    public ChoiceGroup(String label, int type) {
        super(label);
        this.type = type;
    }

    public ChoiceGroup(String label, int type, String[] strings, Image[] images) {
        this(label, type);
        if (strings != null) {
            for (String s : strings) {
                append(s, null);
            }
        }
    }

    public int append(String s, Image image) {
        items.add(s);
        selected.add(type != MULTIPLE && items.size() == 1);
        return items.size() - 1;
    }

    public void delete(int index) {
        items.remove(index);
        selected.remove(index);
    }

    public void deleteAll() {
        items.clear();
        selected.clear();
    }

    public int size() {
        return items.size();
    }

    public String getString(int index) {
        return items.get(index);
    }

    public boolean isSelected(int index) {
        return selected.get(index);
    }

    public int getSelectedIndex() {
        if (type == MULTIPLE) {
            return -1;
        }
        return selected.indexOf(Boolean.TRUE);
    }

    public void setSelectedIndex(int index, boolean value) {
        if (index < 0 || index >= items.size()) {
            return;
        }
        if (type != MULTIPLE && value) {
            for (int i = 0; i < selected.size(); i++) {
                selected.set(i, false);
            }
        }
        selected.set(index, value);
    }
}
