package com.github.khronosdevs.nbt.tag.impl;

import com.github.khronosdevs.nbt.stream.NBTInputStream;
import com.github.khronosdevs.nbt.stream.NBTOutputStream;
import com.github.khronosdevs.nbt.tag.Tag;
import lombok.NonNull;

import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class ListTag<T extends Tag> extends Tag {

    private List<T> list = new ArrayList<>();

    public byte type;

    public ListTag() {
        super("");
    }

    public ListTag(String name) {
        super(name);
    }

    @Override
    public void write(NBTOutputStream dos) throws IOException {
        if (!this.list.isEmpty()) {
            this.type = this.list.getFirst().getId();
        } else {
            this.type = 1;
        }

        dos.writeByte(this.type);
        dos.writeInt(this.list.size());
        for (T aList : this.list) {
            aList.write(dos);
        }
    }

    @Override
    public void load(@NonNull NBTInputStream dis) throws IOException {
        type = dis.readByte();
        int size = dis.readInt();

        list = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            Tag tag = Tag.newTag(type, null);
            tag.load(dis);
            list.add(safeCast(tag));
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends Tag> T safeCast(Tag tag) {
        return (T) tag;
    }

    @Override
    public byte getId() {
        return TAG_List;
    }

    @Override
    public String toString() {
        return "ListTag " + this.getName() + " [" + list.size() + " entries of type " + Tag.getTagName(type) + "]";
    }

    public void print(String prefix, @NonNull PrintStream out) {
        super.print(prefix, out);

        out.println(prefix + "{");
        String orgPrefix = prefix;
        prefix += "   ";
        for (T aList : list) {
            aList.print(prefix, out);
        }
        out.println(orgPrefix + "}");
    }

    public ListTag<T> add(@NonNull T tag) {
        type = tag.getId();
        list.add(tag);
        return this;
    }

    public ListTag<T> add(int index, @NonNull T tag) {
        type = tag.getId();

        if (index >= list.size()) {
            list.add(index, tag);
        } else {
            list.set(index, tag);
        }
        return this;
    }

    public T get(int index) {
        return list.get(index);
    }

    public @NonNull List<T> getAll() {
        return new ArrayList<>(list);
    }

    public void setAll(List<T> tags) {
        this.list = new ArrayList<>(tags);
    }

    public void remove(T tag) {
        list.remove(tag);
    }

    public void remove(int index) {
        list.remove(index);
    }

    public void removeAll(Collection<T> tags) {
        list.removeAll(tags);
    }

    public int size() {
        return list.size();
    }

    @Override
    public @NonNull Tag copy() {
        ListTag<T> res = new ListTag<>(getName());
        res.type = type;
        for (T t : list) {
            T copy = safeCast(t.copy());
            res.list.add(copy);
        }
        return res;
    }

    @Override
    public boolean equals(Object obj) {
        if (super.equals(obj)) {
            ListTag<?> o = (ListTag<?>) obj;
            if (type == o.type) {
                return list.equals(o.list);
            }
        }
        return false;
    }
}
