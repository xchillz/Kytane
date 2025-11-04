package com.github.khronosdevs.nbt.tag.impl;

import com.github.khronosdevs.nbt.stream.NBTInputStream;
import com.github.khronosdevs.nbt.stream.NBTOutputStream;
import com.github.khronosdevs.nbt.tag.NumberTag;
import com.github.khronosdevs.nbt.tag.Tag;
import lombok.NonNull;

import java.io.IOException;

public final class ShortTag extends NumberTag<Short> {

    public short data;

    public ShortTag(String name) {
        super(name);
    }

    public ShortTag(String name, short data) {
        super(name);
        this.data = data;
    }

    @Override
    public void setData(Short data) {
        this.data = data == null ? 0 : data;
    }

    @Override
    public Short getData() {
        return this.data;
    }

    @Override
    public void write(@NonNull NBTOutputStream dos) throws IOException {
        dos.writeShort(this.data);
    }

    @Override
    public void load(NBTInputStream dis) throws IOException {
        this.data = (short) dis.readUnsignedShort();
    }

    @Override
    public String toString() {
        return "" + data;
    }

    @Override
    public byte getId() {
        return TAG_Short;
    }

    @Override
    public @NonNull Tag copy() {
        return new ShortTag(this.getName(), this.data);
    }

    @Override
    public boolean equals(Object obj) {
        if (super.equals(obj)) {
            ShortTag o = (ShortTag) obj;
            return data == o.data;
        }
        return false;
    }
}
