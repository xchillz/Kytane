package com.github.khronosdevs.nbt.tag.impl;

import com.github.khronosdevs.nbt.stream.NBTInputStream;
import com.github.khronosdevs.nbt.stream.NBTOutputStream;
import com.github.khronosdevs.nbt.tag.NumberTag;
import com.github.khronosdevs.nbt.tag.Tag;
import lombok.NonNull;

import java.io.IOException;

public final class FloatTag extends NumberTag<Float> {

    public float data;

    @Override
    public void setData(Float data) {
        this.data = data == null ? 0 : data;
    }

    @Override
    public Float getData() {
        return data;
    }

    public FloatTag(String name) {
        super(name);
    }

    public FloatTag(String name, float data) {
        super(name);
        this.data = data;
    }

    @Override
    public void write(@NonNull NBTOutputStream dos) throws IOException {
        dos.writeFloat(data);
    }

    @Override
    public void load(@NonNull NBTInputStream dis) throws IOException {
        data = dis.readFloat();
    }

    @Override
    public byte getId() {
        return TAG_Float;
    }

    @Override
    public String toString() {
        return "FloatTag " + this.getName() + " (data: " + data + ")";
    }

    @Override
    public @NonNull Tag copy() {
        return new FloatTag(getName(), data);
    }

    @Override
    public boolean equals(Object obj) {
        if (super.equals(obj)) {
            FloatTag o = (FloatTag) obj;
            return data == o.data;
        }
        return false;
    }
}
