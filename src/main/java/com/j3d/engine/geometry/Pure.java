package com.j3d.engine.geometry;

import com.j3d.engine.math.matrix.Vector3;
import com.j3d.engine.scene.SceneObjectTags;
import com.j3d.engine.scene.draw.RenderState;
import com.j3d.engine.scene.nodes.geometry.GObject;

import java.util.UUID;

public interface Pure<P extends Pure<P>> {
    default <T extends Pure<T>, R extends GObject> RenderState<T, R> toRenderState(R parent) {
        return new RenderState<>((T)this, parent);
    }

    Vector3 getPivot();

    UUID getId();

    P inherit(SceneObjectTags tags);

    SceneObjectTags getInherited();
}
