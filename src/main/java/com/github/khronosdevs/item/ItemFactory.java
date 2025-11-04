package com.github.khronosdevs.item;

import com.github.khronosdevs.item.impl.ItemAir;
import com.github.khronosdevs.nbt.NBTIO;
import com.github.khronosdevs.nbt.tag.impl.CompoundTag;
import lombok.NonNull;

import java.io.IOException;
import java.nio.ByteOrder;
import java.util.HashMap;
import java.util.Map;

public final class ItemFactory {

    private static final Map<Integer, Class<? extends Item>> itemsMap = new HashMap<>();

    public static void init() {
        itemsMap.put(ItemId.AIR.getId(), ItemAir.class);
    }

    public static @NonNull Item createItem(int id) {
        return createItem(id, 0, 1);
    }

    public static @NonNull Item createItem(int id, int meta) {
        return createItem(id, meta, 1);
    }

    public static @NonNull Item createItem(int id, int meta, int count) {
        Item item = createItem(id, meta, count, new CompoundTag());
        item.setCompoundTag(NBTIO.putItemHelper(item));
        return item;
    }

    public static @NonNull Item createItem(int id, int meta, int count, CompoundTag compoundTag) {
        Class<? extends Item> clazz = itemsMap.get(id);
        if (clazz == null) {
            throw new NullPointerException("No item with id " + id);
        }

        try {
            Item item = clazz.getConstructor().newInstance();
            item.setMeta(meta);
            item.setCount(count);
            item.setNamedTag(compoundTag);

            return item;
        } catch (Exception exception) {
            throw new IllegalArgumentException(exception);
        }
    }

    public static @NonNull Item createItem(int id, int meta, int count, byte @NonNull [] tags) {
        Class<? extends Item> clazz = itemsMap.get(id);
        if (clazz == null) {
            throw new NullPointerException("No item with id " + id);
        }

        try {
            Item item = clazz.getConstructor().newInstance();
            item.setMeta(meta);
            item.setCount(count);
            item.setNamedTag(parseCompoundTag(tags));

            return item;
        } catch (Exception exception) {
            throw new IllegalArgumentException(exception);
        }
    }

    private static @NonNull CompoundTag parseCompoundTag(byte[] tags) {
        try {
            return NBTIO.read(tags, ByteOrder.LITTLE_ENDIAN);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
