package com.github.khronosdevs.block;

import com.github.khronosdevs.world.position.Position;

public abstract class Block extends Position implements Cloneable {

    protected int meta;

    protected Block(Integer meta) {
        this.meta = (meta != null ? meta : 0);
    }

    public final void setMeta(Integer meta) {
        this.meta = (meta == null ? 0 : meta & 0x0f);
    }

    public final int getMeta() {
        return this.meta;
    }

    public Block clone() {
        return (Block) super.clone();
    }
}
