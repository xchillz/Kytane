package com.github.khronosdevs.nbt.tag.impl;

import com.github.khronosdevs.nbt.stream.NBTInputStream;
import com.github.khronosdevs.nbt.stream.NBTOutputStream;
import com.github.khronosdevs.nbt.tag.Tag;
import lombok.NonNull;

import java.io.IOException;

public final class EndTag extends Tag {

    public EndTag() {
        super(null);
    }

    @Override
    public void write(@NonNull NBTOutputStream dos) throws IOException {}

    @Override
    public void load(NBTInputStream dis) throws IOException {}

    @Override
    public byte getId() {
        return TAG_End;
    }

    @Override
    public String toString() {
        return "EndTag";
    }

    @Override
    public @NonNull Tag copy() {
        return new EndTag();
    }

    @Override
    public boolean equals(Object obj) {
        return super.equals(obj);
    }
}
