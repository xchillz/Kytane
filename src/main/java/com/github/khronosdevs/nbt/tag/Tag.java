package com.github.khronosdevs.nbt.tag;

import com.github.khronosdevs.nbt.stream.NBTInputStream;
import com.github.khronosdevs.nbt.stream.NBTOutputStream;
import com.github.khronosdevs.nbt.tag.impl.*;
import lombok.NonNull;

import java.io.IOException;
import java.io.PrintStream;
import java.util.Objects;

public abstract class Tag {

    public static final byte TAG_End = 0;
    public static final byte TAG_Byte = 1;
    public static final byte TAG_Short = 2;
    public static final byte TAG_Int = 3;
    public static final byte TAG_Long = 4;
    public static final byte TAG_Float = 5;
    public static final byte TAG_Double = 6;
    public static final byte TAG_Byte_Array = 7;
    public static final byte TAG_String = 8;
    public static final byte TAG_List = 9;
    public static final byte TAG_Compound = 10;
    public static final byte TAG_Int_Array = 11;

    private String name;

    public abstract void write(NBTOutputStream dos) throws IOException;

    public abstract void load(NBTInputStream dis) throws IOException;

    public abstract String toString();

    public abstract byte getId();

    protected Tag(String name) {
        this.name = Objects.requireNonNullElse(name, "");
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Tag o)) {
            return false;
        }

        return getId() == o.getId() && !(name == null && o.name != null || name != null && o.name == null) && !(name != null && !name.equals(o.name));
    }

    public void print(PrintStream out) {
        print("", out);
    }

    public void print(String prefix, @NonNull PrintStream out) {
        String name = getName();

        out.print(prefix);
        out.print(getTagName(getId()));
        if (!name.isEmpty()) {
            out.print("(\"" + name + "\")");
        }
        out.print(": ");
        out.println(this);
    }

    public Tag setName(String name) {
        this.name = Objects.requireNonNullElse(name, "");
        return this;
    }

    public String getName() {
        if (name == null) {
            return "";
        }
        return name;
    }

    public static @NonNull Tag readNamedTag(@NonNull NBTInputStream dis) throws IOException {
        byte type = dis.readByte();
        if (type == 0) {
            return new EndTag();
        }

        String name = dis.readUTF();

        Tag tag = newTag(type, name);

        tag.load(dis);
        return tag;
    }

    public static void writeNamedTag(@NonNull Tag tag, @NonNull NBTOutputStream dos) throws IOException {
        dos.writeByte(tag.getId());
        if (tag.getId() == Tag.TAG_End) {
            return;
        }
        dos.writeUTF(tag.getName());

        tag.write(dos);
    }

    public static @NonNull Tag newTag(byte type, String name) {
        return switch (type) {
            case TAG_Byte -> new ByteTag(name);
            case TAG_Short -> new ShortTag(name);
            case TAG_Int -> new IntTag(name);
            case TAG_Long -> new LongTag(name);
            case TAG_Float -> new FloatTag(name);
            case TAG_Double -> new DoubleTag(name);
            case TAG_Byte_Array -> new ByteArrayTag(name);
            case TAG_Int_Array -> new IntArrayTag(name);
            case TAG_String -> new StringTag(name);
            case TAG_List -> new ListTag<>(name);
            case TAG_Compound -> new CompoundTag(name);
            default -> new EndTag();
        };
    }

    public static @NonNull String getTagName(byte type) {
        return switch (type) {
            case TAG_End -> "TAG_End";
            case TAG_Byte -> "TAG_Byte";
            case TAG_Short -> "TAG_Short";
            case TAG_Int -> "TAG_Int";
            case TAG_Long -> "TAG_Long";
            case TAG_Float -> "TAG_Float";
            case TAG_Double -> "TAG_Double";
            case TAG_Byte_Array -> "TAG_Byte_Array";
            case TAG_Int_Array -> "TAG_Int_Array";
            case TAG_String -> "TAG_String";
            case TAG_List -> "TAG_List";
            case TAG_Compound -> "TAG_Compound";
            default -> "UNKNOWN";
        };
    }

    public abstract Tag copy();
}
