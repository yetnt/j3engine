/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.j3d.ui.settings.panels;

import com.j3d.engine.react.pubsub.Subscriber;

/**
 * An interface which represents a single setting panel.
 * @author ACER
 */
public interface SettingPanel extends Subscriber {
    void calculate();
}
