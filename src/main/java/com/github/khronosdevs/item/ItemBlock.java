package com.github.khronosdevs.item;

import com.github.khronosdevs.block.Block;

public abstract class ItemBlock extends Item {

    private final Block block;

    public ItemBlock(Block block, int id, String name) {
        super(id, name);
        this.block = block;
    }

    @Override
    public void setMeta(int meta) {
        if (meta != -1) {
            super.setMeta(meta & 0xffff);
        } else {
            super.setMeta(0);
        }
        this.block.setMeta(meta);
    }
}
