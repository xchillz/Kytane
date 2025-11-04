package com.github.khronosdevs.nbt.tag;

public abstract class NumberTag<T extends Number> extends Tag {

    protected NumberTag(String name) {
        super(name);
    }

    public abstract void setData(T data);

    public abstract T getData();
}
