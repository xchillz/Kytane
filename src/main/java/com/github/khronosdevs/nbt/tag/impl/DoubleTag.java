package com.github.khronosdevs.nbt.tag.impl;

import com.github.khronosdevs.nbt.stream.NBTInputStream;
import com.github.khronosdevs.nbt.stream.NBTOutputStream;
import com.github.khronosdevs.nbt.tag.NumberTag;
import com.github.khronosdevs.nbt.tag.Tag;
import lombok.NonNull;

import java.io.IOException;

public final class DoubleTag extends NumberTag<Double> {

    public double data;

    @Override
    public void setData(Double data) {
        this.data = data == null ? 0 : data;
    }

    @Override
    public Double getData() {
        return data;
    }

    public DoubleTag(String name) {
        super(name);
    }

    public DoubleTag(String name, double data) {
        super(name);
        this.data = data;
    }

    @Override
    public void write(@NonNull NBTOutputStream dos) throws IOException {
        dos.writeDouble(data);
    }

    @Override
    public void load(@NonNull NBTInputStream dis) throws IOException {
        data = dis.readDouble();
    }

    @Override
    public byte getId() {
        return TAG_Double;
    }

    @Override
    public String toString() {
        return "DoubleTag " + this.getName() + " (data: " + data + ")";
    }

    @Override
    public @NonNull Tag copy() {
        return new DoubleTag(getName(), data);
    }

    @Override
    public boolean equals(Object obj) {
        if (super.equals(obj)) {
            DoubleTag o = (DoubleTag) obj;
            return data == o.data;
        }
        return false;
    }
}
