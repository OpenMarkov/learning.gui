module org.openmarkov.learning.gui {
	requires org.openmarkov.core;
	requires org.openmarkov.gui;
	requires org.openmarkov.learning.core;
	requires org.apache.commons.io;
	requires swing.layout;
	requires java.logging;
	requires org.openmarkov.plugin;
	
	exports org.openmarkov.learning.gui;
	exports org.openmarkov.learning.gui.localize;
	
	provides org.openmarkov.gui.localize.spi.LocalizeResourcesProvider with org.openmarkov.learning.gui.localize.LearningGUIResourceBundleProvider;
}
