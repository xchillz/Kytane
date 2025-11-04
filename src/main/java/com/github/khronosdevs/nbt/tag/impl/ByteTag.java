package com.github.khronosdevs.nbt.tag.impl;

import com.github.khronosdevs.nbt.stream.NBTInputStream;
import com.github.khronosdevs.nbt.stream.NBTOutputStream;
import com.github.khronosdevs.nbt.tag.NumberTag;
import com.github.khronosdevs.nbt.tag.Tag;
import lombok.NonNull;

import java.io.IOException;

public final class ByteTag extends NumberTag<Byte> {

    public byte data;

    @Override
    public void setData(Byte data) {
        this.data = data == null ? 0 : data;
    }

    @Override
    public Byte getData() {
        return this.data;
    }

    public ByteTag(String name) {
        super(name);
    }

    public ByteTag(String name, byte data) {
        super(name);
        this.data = data;
    }

    @Override
    public void write(@NonNull NBTOutputStream dos) throws IOException {
        dos.writeByte(data);
    }

    @Override
    public void load(@NonNull NBTInputStream dis) throws IOException {
        data = dis.readByte();
    }

    @Override
    public byte getId() {
        return TAG_Byte;
    }

    @Override
    public String toString() {
        String hex = Integer.toHexString(this.data);
        if (hex.length() < 2) {
            hex = "0" + hex;
        }
        return "ByteTag " + this.getName() + " (data: 0x" + hex + ")";
    }

    @Override
    public boolean equals(Object obj) {
        if (super.equals(obj)) {
            ByteTag byteTag = (ByteTag) obj;
            return data == byteTag.data;
        }
        return false;
    }

    @Override
    public @NonNull Tag copy() {
        return new ByteTag(getName(), data);
    }
}
