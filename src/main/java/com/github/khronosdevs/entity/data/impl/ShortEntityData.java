package com.github.khronosdevs.entity.data.impl;

import com.github.khronosdevs.entity.Entity;
import com.github.khronosdevs.entity.data.EntityData;

public final class ShortEntityData extends EntityData<Short> {

    public short data;

    public ShortEntityData(int id, short data) {
        super(id);
        this.data = data;
    }

    @Override
    public int getType() {
        return Entity.DATA_TYPE_SHORT;
    }

    @Override
    public void setData(Short data) {
        if (data == null) {
            this.data = 0;
            return;
        }
        this.data = data;
    }

    @Override
    public Short getData() {
        return this.data;
    }
}
