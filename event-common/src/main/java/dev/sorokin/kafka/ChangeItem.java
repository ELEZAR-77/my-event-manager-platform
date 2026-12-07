package dev.sorokin.kafka;


public class ChangeItem {
    private String field;
    private Object oldValue;
    private Object newValue;

    public String getField() {
        return field;
    }

    public Object getOldValue() {
        return oldValue;
    }

    public Object getNewValue() {
        return newValue;
    }

    public ChangeItem(String field, Object oldValue, Object newValue) {
        this.field = field;
        this.oldValue = oldValue;
        this.newValue = newValue;
    }
}
