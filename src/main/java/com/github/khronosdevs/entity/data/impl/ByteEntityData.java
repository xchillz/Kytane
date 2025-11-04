package com.github.khronosdevs.entity.data.impl;

import com.github.khronosdevs.entity.Entity;
import com.github.khronosdevs.entity.data.EntityData;

public final class ByteEntityData extends EntityData<Byte> {

    public byte data;

    public ByteEntityData(int id, byte data) {
        super(id);
        this.data = data;
    }

    @Override
    public int getType() {
        return Entity.DATA_TYPE_BYTE;
    }

    @Override
    public void setData(Byte data) {
        if (data == null) {
            this.data = 0;
            return;
        }
        this.data = data;
    }

    @Override
    public Byte getData() {
        return this.data;
    }
}
