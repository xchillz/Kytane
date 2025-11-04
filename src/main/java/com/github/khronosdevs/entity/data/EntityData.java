package com.github.khronosdevs.entity.data;

import lombok.Getter;

import java.util.Objects;

@Getter
public abstract class EntityData<T> {
    private int id;

    protected EntityData(int id) {
        this.id = id;
    }

    public abstract int getType();

    public abstract void setData(T data);

    public abstract T getData();

    public final EntityData<T> setId(int id) {
        this.id = id;
        return this;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof EntityData
                && ((EntityData<?>) obj).getId()
                == this.getId()
                && Objects.equals(((EntityData<?>) obj).getData(), this.getData());
    }
}
