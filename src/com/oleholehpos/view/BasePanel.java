package com.oleholehpos.view;

import javax.swing.JPanel;
import java.awt.Color;

public abstract class BasePanel extends JPanel {
    public BasePanel() {
        setBackground(Color.WHITE);
    }

    public abstract void refreshData();
}