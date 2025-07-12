package org.openmarkov.learning.gui;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.openmarkov.core.localize.StringDatabase;
import org.openmarkov.gui.toolplugin.ToolPlugin;

import javax.swing.*;

public final class LearningPlugin implements ToolPlugin {
    
    @Override public @NotNull String menuOptionText() {
        return StringDatabase.getUniqueInstance().getString("Menus", "Tools.Learning.Label");
    }
    
    @Override public @Nullable Character mnemonic() {
        var mnemonic = StringDatabase.getUniqueInstance().getString("Menus", "Tools.Learning.Mnemonic");
        if (mnemonic == null || mnemonic.isEmpty()) return null;
        return mnemonic.charAt(0);
    }
    
    @Override public void showDialog(@Nullable JFrame parent) {
        new LearningDialog(parent).setVisible(true);
    }
}
