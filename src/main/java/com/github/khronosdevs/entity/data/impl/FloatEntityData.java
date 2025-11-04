package com.github.khronosdevs.entity.data.impl;

import com.github.khronosdevs.entity.Entity;
import com.github.khronosdevs.entity.data.EntityData;

public final class FloatEntityData extends EntityData<Float> {

    public float data;

    public FloatEntityData(int id, float data) {
        super(id);
        this.data = data;
    }

    @Override
    public int getType() {
        return Entity.DATA_TYPE_FLOAT;
    }

    @Override
    public void setData(Float data) {
        if (data == null) {
            this.data = 0.0f;
            return;
        }
        this.data = data;
    }

    @Override
    public Float getData() {
        return this.data;
    }
}
