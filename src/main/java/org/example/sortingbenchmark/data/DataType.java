package org.example.sortingbenchmark.data;

public enum DataType {
    RANDOM("Random"),
    SORTED("Sorted"),
    REVERSED("Reversed"),
    NEARLY_SORTED("Nearly Sorted"),
    FEW_UNIQUE("Few Unique");

    private final String displayName;

    DataType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}