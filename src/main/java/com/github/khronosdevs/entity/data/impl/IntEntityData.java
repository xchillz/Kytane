package com.github.khronosdevs.entity.data.impl;

import com.github.khronosdevs.entity.Entity;
import com.github.khronosdevs.entity.data.EntityData;

public final class IntEntityData extends EntityData<Integer> {

    public int data;

    public IntEntityData(int id, int data) {
        super(id);
        this.data = data;
    }

    @Override
    public int getType() {
        return Entity.DATA_TYPE_INT;
    }

    @Override
    public void setData(Integer data) {
        if (data == null) {
            this.data = 0;
            return;
        }
        this.data = data;
    }

    @Override
    public Integer getData() {
        return this.data;
    }
}
