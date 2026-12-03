package com.j3d.gen.graph.plot;

import com.j3d.engine.scene.SceneObject;

import java.util.HashSet;

public record PlotFilter(HashSet<Class<? extends SceneObject>> exclusions) {

    public static class Builder {
        HashSet<Class<? extends SceneObject>> exclusions = new HashSet<>();
        public Builder addExclusion(Class<? extends SceneObject> exclusion) {
            exclusions.add(exclusion);
            return this;
        }
        public PlotFilter build() {
            return new PlotFilter(exclusions);
        }
    }

}
