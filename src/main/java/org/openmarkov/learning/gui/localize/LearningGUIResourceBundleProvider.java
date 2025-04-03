package org.openmarkov.learning.gui.localize;

import org.jetbrains.annotations.NotNull;
import org.openmarkov.gui.localize.spi.LocalizeResourcesProvider;

import java.util.Arrays;

public class LearningGUIResourceBundleProvider implements LocalizeResourcesProvider {
    
    @Override
    public @NotNull String getRootOfResources() {
        return "/learning/gui";
    }
    
    @Override public @NotNull StackTraceElement getModuleName() {
        return Arrays.stream(Thread.currentThread().getStackTrace())
                     .skip(1)
                     .findFirst()
                     .get();
    }
    
}
