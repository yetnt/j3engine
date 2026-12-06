package com.j3d.ui.engine.floating;

import com.j3d.engine.math.Dim;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class DrawablePanel extends JPanel {

    Consumer<Graphics2D> consumer = (g) -> {
    };

    public DrawablePanel() {
        super();
    }

    public void setConsumer(Consumer<Graphics2D> consumer) {
        this.consumer = consumer;
    }

    public Dim sizeDim() {
        return new Dim(
                this.getSize().width,
                this.getSize().height
        );
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        ((Graphics2D)g).setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        consumer.accept((Graphics2D) g);
    }
}
