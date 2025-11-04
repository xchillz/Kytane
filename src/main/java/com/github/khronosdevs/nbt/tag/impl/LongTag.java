package com.github.khronosdevs.nbt.tag.impl;

import com.github.khronosdevs.nbt.stream.NBTInputStream;
import com.github.khronosdevs.nbt.stream.NBTOutputStream;
import com.github.khronosdevs.nbt.tag.NumberTag;
import com.github.khronosdevs.nbt.tag.Tag;
import lombok.NonNull;

import java.io.IOException;

public final class LongTag extends NumberTag<Long> {

    public long data;

    @Override
    public void setData(Long data) {
        this.data = data == null ? 0 : data;
    }

    @Override
    public Long getData() {
        return data;
    }

    public LongTag(String name) {
        super(name);
    }

    public LongTag(String name, long data) {
        super(name);
        this.data = data;
    }

    @Override
    public void write(@NonNull NBTOutputStream dos) throws IOException {
        dos.writeLong(data);
    }

    @Override
    public void load(@NonNull NBTInputStream dis) throws IOException {
        data = dis.readLong();
    }

    @Override
    public byte getId() {
        return TAG_Long;
    }

    @Override
    public String toString() {
        return "LongTag" + this.getName() + " (data:" + data + ")";
    }

    @Override
    public @NonNull Tag copy() {
        return new LongTag(getName(), data);
    }

    @Override
    public boolean equals(Object obj) {
        if (super.equals(obj)) {
            LongTag o = (LongTag) obj;
            return data == o.data;
        }
        return false;
    }
}
