package com.github.khronosdevs.entity.data.impl;

import com.github.khronosdevs.entity.Entity;
import com.github.khronosdevs.entity.data.EntityData;
import com.github.khronosdevs.item.Item;
import com.github.khronosdevs.item.ItemFactory;

public final class SlotEntityData extends EntityData<Item> {

    public int itemId;
    public int meta;
    public int count;

    public SlotEntityData(int id, int itemId, int meta, int count) {
        super(id);
        this.itemId = itemId;
        this.meta = meta;
        this.count = count;
    }

    public SlotEntityData(int id, Item item) {
        this(id, item.getId(), (byte) (item.hasMeta() ? item.getMeta() : 0), item.getCount());
    }

    @Override
    public Item getData() {
        return ItemFactory.createItem(this.itemId, this.meta, this.count);
    }

    @Override
    public void setData(Item data) {
        this.itemId = data.getId();
        this.meta = data.getMeta();
        this.count = data.getCount();
    }

    @Override
    public int getType() {
        return Entity.DATA_TYPE_SLOT;
    }
}
