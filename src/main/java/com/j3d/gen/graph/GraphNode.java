package com.j3d.gen.graph;

import com.j3d.engine.scene.SceneObject;

public record GraphNode<T extends SceneObject>(T sceneObject) {

}
