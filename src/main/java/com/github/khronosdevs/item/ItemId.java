package com.github.khronosdevs.item;

import lombok.Getter;

@Getter
public enum ItemId {

    AIR(0);

    private final int id;

    ItemId(int id) {
        this.id = id;
    }
}