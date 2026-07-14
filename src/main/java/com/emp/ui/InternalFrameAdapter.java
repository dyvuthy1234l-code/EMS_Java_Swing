package com.emp.ui;

import javax.swing.*;
import java.awt.*;

public final class InternalFrameAdapter {
    private InternalFrameAdapter() {
    }

    public static JInternalFrame wrap(JFrame frame) {
        JInternalFrame internalFrame = new JInternalFrame(frame.getTitle(), true, true, true, true);
        internalFrame.setFrameIcon(frame.getIconImage() != null ? new ImageIcon(frame.getIconImage()) : null);
        internalFrame.setContentPane(frame.getContentPane());
        internalFrame.setSize(frame.getSize());
        internalFrame.setPreferredSize(frame.getSize());
        internalFrame.setVisible(true);
        frame.dispose();
        return internalFrame;
    }
}