package net.vekn.vtes.enums;

public enum DisciplineLevel {
    NONE, INFERIOR, SUPERIOR;

    public DisciplineLevel addLevel() {
        return switch (this) {
            case NONE -> INFERIOR;
            case INFERIOR -> SUPERIOR;
            case SUPERIOR -> this;
        };
    }

    public DisciplineLevel removeLevel() {
        return switch (this) {
            case NONE -> this;
            case INFERIOR -> NONE;
            case SUPERIOR -> INFERIOR;
        };
    }
}
