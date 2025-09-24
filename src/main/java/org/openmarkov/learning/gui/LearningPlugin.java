package org.openmarkov.learning.gui;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.openmarkov.core.exception.EmptyDatabaseException;
import org.openmarkov.core.exception.ParsingSourceException;
import org.openmarkov.core.io.exception.NoWriterForExtensionException;
import org.openmarkov.core.localize.StringDatabase;
import org.openmarkov.gui.toolplugin.ToolPlugin;

import javax.swing.*;
import java.io.IOException;

public final class LearningPlugin implements ToolPlugin {
    
    @Override public @NotNull String menuOptionText() {
        return StringDatabase.getUniqueInstance().getString("Menus", "Tools.Learning.Label");
    }
    
    @Override public @Nullable Character mnemonic() {
        var mnemonic = StringDatabase.getUniqueInstance().getString("Menus", "Tools.Learning.Mnemonic");
        if (mnemonic == null || mnemonic.isEmpty()) return null;
        return mnemonic.charAt(0);
    }
    
    @Override public @NotNull ToolPluginGroup pluginGroup() {
        return ToolPluginGroup.PROCESSING;
    }
    
    @Override public int priorityInGroup() {
        return 2;
    }
    
    @Override public void showDialog(@Nullable JFrame parent) throws ParsingSourceException,
            NoWriterForExtensionException, IOException, EmptyDatabaseException {
        new LearningDialog(parent).setVisible(true);
    }
}
