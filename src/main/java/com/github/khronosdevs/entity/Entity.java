package com.github.khronosdevs.entity;

public abstract class Entity {

    public static final int DATA_TYPE_BYTE = 0;
    public static final int DATA_TYPE_SHORT = 1;
    public static final int DATA_TYPE_INT = 2;
    public static final int DATA_TYPE_FLOAT = 3;
    public static final int DATA_TYPE_STRING = 4;
    public static final int DATA_TYPE_SLOT = 5;
    public static final int DATA_TYPE_POS = 6;
    public static final int DATA_TYPE_LONG = 7;

    public static final int DATA_FLAGS = 0;
    public static final int DATA_AIR = 1;
    public static final int DATA_NAMETAG = 2;
    public static final int DATA_SHOW_NAMETAG = 3;
    public static final int DATA_SILENT = 4;
    public static final int DATA_POTION_COLOR = 7;
    public static final int DATA_POTION_AMBIENT = 8;
    public static final int DATA_NO_AI = 15;

    public static final int DATA_FLAG_ONFIRE = 0;
    public static final int DATA_FLAG_SNEAKING = 1;
    public static final int DATA_FLAG_RIDING = 2;
    public static final int DATA_FLAG_SPRINTING = 3;
    public static final int DATA_FLAG_ACTION = 4;
    public static final int DATA_FLAG_INVISIBLE = 5;

    public static final int DATA_LEAD_HOLDER = 23;
    public static final int DATA_LEAD = 24;
}
