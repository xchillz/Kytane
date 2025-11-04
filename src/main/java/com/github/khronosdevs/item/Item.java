package com.github.khronosdevs.item;

import com.github.khronosdevs.nbt.NBTIO;
import com.github.khronosdevs.nbt.tag.impl.CompoundTag;
import com.github.khronosdevs.raknet.binary.Binary;
import lombok.Data;
import lombok.NonNull;

import java.io.IOException;
import java.nio.ByteOrder;
import java.util.Arrays;

@Data
public abstract class Item implements Cloneable {

    private final int id;
    private final String name;
    private int meta;
    private int count;
    private byte[] tags = null;
    private CompoundTag namedTag = null;

    private byte @NonNull [] writeCompoundTag(CompoundTag tag) {
        try {
            return NBTIO.write(tag, ByteOrder.LITTLE_ENDIAN);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean hasMeta() {
        return this.meta != 0;
    }

    public boolean hasCompoundTag() {
        return this.tags != null && this.tags.length > 0;
    }

    public void setCompoundTag(byte[] tags) {
        this.tags = tags;
        this.namedTag = null;
    }

    public void setCompoundTag(CompoundTag compoundTag) {
        this.setNamedTag(compoundTag);
    }

    public void setNamedTag(@NonNull CompoundTag compoundTag) {
        if (compoundTag.isEmpty()) {
            this.clearNamedTag();
            return;
        }

        this.namedTag = compoundTag;
        this.tags = this.writeCompoundTag(compoundTag);
    }

    public void clearNamedTag() {
        this.tags = null;
    }

    @Override
    public Item clone() {
        try {
            Item item = (Item) super.clone();
            item.tags = this.tags.clone();
            return item;
        } catch (CloneNotSupportedException e) {
            return null;
        }
    }

    @Override
    final public String toString() {
        return "Item " + this.name + " (" + this.id + ":" + (!this.hasMeta() ? "?" : this.meta) + ")x" + this.count + (this.hasCompoundTag() ? " tags:0x" + Binary.bytesToHexString(this.getTags()) : "");
    }

    @Override
    public final boolean equals(Object item) {
        return item instanceof Item && this.equals((Item) item, true);
    }

    public final boolean equals(Item item, boolean checkDamage) {
        return this.equals(item, checkDamage, true);
    }

    public final boolean equals(@NonNull Item item, boolean checkDamage, boolean checkCompound) {
        return this.getId() == item.getId() && (!checkDamage || this.getMeta() == item.getMeta()) && (!checkCompound || Arrays.equals(this.getTags(), item.getTags()));
    }

    public final boolean deepEquals(Item item) {
        return this.deepEquals(item, true);
    }

    public final boolean deepEquals(Item item, boolean checkDamage) {
        return this.deepEquals(item, checkDamage, true);
    }

    public final boolean deepEquals(Item item, boolean checkDamage, boolean checkCompound) {
        if (this.equals(item, checkDamage, checkCompound)) {
            return true;
        } else if (item.hasCompoundTag()) {
            return item.getNamedTag().equals(this.getNamedTag());
        } else if (this.hasCompoundTag()) {
            return this.getNamedTag().equals(item.getNamedTag());
        }

        return false;
    }
}
