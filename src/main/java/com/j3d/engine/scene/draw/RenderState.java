package com.j3d.engine.scene.draw;

import com.j3d.engine.geometry.Drawable;
import com.j3d.engine.geometry.Pure;
import com.j3d.engine.math.matrix.Vector3;
import com.j3d.engine.scene.SceneManager;
import com.j3d.engine.scene.SceneObjectTags;
import com.j3d.engine.scene.nodes.CommonTags;
import com.j3d.engine.scene.nodes.geometry.GObject;
import io.github.yetnt.utils.collection.HashMultiMap;

import java.awt.*;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;


/**
 * Represents the rendering state for a graphics object, linking a pure geometric definition
 * with its graphics object representation. It manages drawing logic and selection state.
 *
 * @param <P> The type of the pure geometric object, extending {@link Pure}.
 * @param <G> The type of the graphics object, extending {@link GObject}.
 *
 * @author Lehlogonolo Poole
 */
public class RenderState<P extends Pure<P>, G extends GObject> implements Drawable {
    /**
     * The graphical object instance that this render state belongs to.
     */
    private final G parent;
    /**
     * The pure geometric definition associated with this render state.
     */
    private final P pure;
    private final UUID id;
    /**
     * Whether this render state is valid or not.
     */
    private boolean valid = true;

    private final SceneObjectTags inheritedTags;

    private Consumer<Graphics2D> onDraw = (g) -> {};
    private Consumer<Graphics2D> onDrawSelected = (g) -> {};

    public RenderState(P pureInstance, G parentInstance) {
        id = parentInstance.getId();
        this.pure = pureInstance;
        this.parent = parentInstance;
        this.inheritedTags = this.pure.getInherited();
    }

    /**
     * Marks this render state as invalid. An invalid render state
     * typically means it should no longer be used or rendered.
     */
    public void invalidate() {
        valid = false;
    }

    /**
     * Checks if this render state is currently valid. An invalid render state
     * typically means it should no longer be used or rendered.
     *
     * @return {@code true} if the render state is valid, {@code false} otherwise.
     */
    public boolean isValid() {
        return valid;
    }

    public G getParent() {
        return parent;
    }

    public P getPure() {
        return pure;
    }

    public UUID getId() {
        return id;
    }

    public void setConsumers(
        Consumer<Graphics2D> onDraw,
        Consumer<Graphics2D> onDrawSelected
    ) {
        this.onDraw = onDraw;
        this.onDrawSelected = onDrawSelected;
    }

    @Override
    public void draw(Graphics2D graphics2D) {
        Integer stroke = inheritedTags.get(CommonTags.RENDERER_STROKE_SIZE, SceneManager.class, Integer.class);
        Stroke stroke1 = graphics2D.getStroke();
        if (stroke != null)
            graphics2D.setStroke(new BasicStroke(stroke));
        onDraw.accept(graphics2D);
        graphics2D.setStroke(stroke1);

        Map<Class<?>, Object> postDraw = inheritedTags.getTagsOfKey(CommonTags.RENDERER_POST_DRAW);
        postDraw.forEach((key, value) -> {
            if (value instanceof Consumer<?> consumer)
                // pray they want a graphics and just give it to em.
                ((Consumer<Graphics2D>) consumer).accept(graphics2D);
        });
    }

    @Override
    public void drawSelected(Graphics2D graphics2D) {
        onDrawSelected.accept(graphics2D);
    }

    public Vector3 getPivot() {
        return getPure().getPivot();
    }
}
