package com.github.khronosdevs.entity.data.impl;

import com.github.khronosdevs.entity.Entity;
import com.github.khronosdevs.entity.data.EntityData;

public final class LongEntityData extends EntityData<Long> {

    public long data;

    public LongEntityData(int id, long data) {
        super(id);
        this.data = data;
    }

    @Override
    public int getType() {
        return Entity.DATA_TYPE_LONG;
    }

    @Override
    public void setData(Long data) {
        if (data == null) {
            this.data = 0L;
            return;
        }
        this.data = data;
    }

    @Override
    public Long getData() {
        return this.data;
    }
}
