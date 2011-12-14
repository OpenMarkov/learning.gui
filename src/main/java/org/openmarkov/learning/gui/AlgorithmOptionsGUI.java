/*
* Copyright 2011 CISIAD, UNED, Spain
*
* Licensed under the European Union Public Licence, version 1.1 (EUPL)
*
* Unless required by applicable law, this code is distributed
* on an "AS IS" basis, WITHOUT WARRANTIES OF ANY KIND.
*/

/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package org.openmarkov.learning.gui;

import java.util.List;

import org.openmarkov.core.gui.localize.StringResource;
import org.openmarkov.core.gui.localize.StringResourceLoader;


/**
 * This abstract class represents the dialog that shows the user the options
 * and parameters of each learning algorithm.
 * @author joliva
 * @author ibermejo
 */
@SuppressWarnings("serial")
public abstract class AlgorithmOptionsGUI extends javax.swing.JDialog{
    
	/**
     * Messages string resource.
     */
    static StringResource stringResource = 
    		StringResourceLoader.getUniqueInstance().getBundleMessages();
    static StringResource learningStringResource = 
            StringResourceLoader.getUniqueInstance().getBundle("Learning");
    
    /**
     * Dialog that shows the user the options and parameters of each learning 
     * algorithm.
     * @param parent
     * @param modal
     */
    public AlgorithmOptionsGUI(java.awt.Frame parent, boolean modal){
        super(parent, modal);
    }
    
    public abstract String getDescription();
    
    public abstract List<Object> getParameters();    
    
}
