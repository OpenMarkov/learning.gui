package org.openmarkov.learning.gui;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.openmarkov.gui.localize.Nls;
import org.openmarkov.gui.toolplugin.ToolPlugin;

import javax.swing.*;

public final class LearningPlugin implements ToolPlugin {
    
    @Override public @NotNull String menuOptionText() {
        return Nls.Menus.Tools.Learning.Label.stringify();
    }
    
    @Override public @Nullable Character mnemonic() {
        var mnemonic = Nls.Menus.Tools.Learning.Mnemonic.stringify();
        if (mnemonic == null || mnemonic.isEmpty()) return null;
        return mnemonic.charAt(0);
    }
    
    @Override public void showDialog(@Nullable JFrame parent) {
        new LearningDialog(parent).setVisible(true);
    }
}
