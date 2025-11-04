package com.github.khronosdevs.entity.data.impl;

import com.github.khronosdevs.entity.Entity;
import com.github.khronosdevs.entity.data.EntityData;
import com.github.khronosdevs.math.Vector3;
import lombok.NonNull;

public final class PositionEntityData extends EntityData<Vector3> {

    public int x;
    public int y;
    public int z;

    public PositionEntityData(int id, int x, int y, int z) {
        super(id);
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public PositionEntityData(int id, @NonNull Vector3 pos) {
        this(id, (int) pos.x, (int) pos.y, (int) pos.z);
    }

    @Override
    public @NonNull Vector3 getData() {
        return new Vector3(x, y, z);
    }

    @Override
    public void setData(Vector3 data) {
        if (data != null) {
            this.x = (int) data.x;
            this.y = (int) data.y;
            this.z = (int) data.z;
        }
    }

    @Override
    public int getType() {
        return Entity.DATA_TYPE_POS;
    }
}
