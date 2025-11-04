package com.github.khronosdevs.world;

import com.github.khronosdevs.block.Block;
import com.github.khronosdevs.exception.MethodNotSupportedException;
import com.github.khronosdevs.math.Vector3;
import lombok.Data;

@Data
public final class World {

    private final String name;

    public Block getBlock(Vector3 vector3) {
        throw new MethodNotSupportedException();
    }
}
