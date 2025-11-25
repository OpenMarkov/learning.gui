/*
 * Copyright (c) CISIAD, UNED, Spain,  2019. Licensed under the GPLv3 licence
 * Unless required by applicable law or agreed to in writing,
 * this code is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OF ANY KIND.
 */

/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package org.openmarkov.learning.gui;

import org.openmarkov.core.developmentStaticAnalysis.requirements.ImplementationRequirements;
import org.openmarkov.core.developmentStaticAnalysis.requirements.RequiredConstructor;
import org.openmarkov.core.io.database.CaseDatabase;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.localize.StringDatabase;
import org.openmarkov.learning.core.algorithm.LearningAlgorithm;

import javax.swing.*;
import java.util.ArrayList;

/**
 * This abstract class represents the dialog that shows the user the options
 * and parameters of each learning algorithm.
 *
 * @author joliva
 * @author ibermejo
 */
@ImplementationRequirements(requiresOneOfTheseConstructors = @RequiredConstructor({JFrame.class, boolean.class}))
@SuppressWarnings("serial") public abstract class AlgorithmParametersDialog extends javax.swing.JDialog {

	/**
	 * String database
	 */
	protected StringDatabase stringDatabase = StringDatabase.getUniqueInstance();

	/**
	 * Dialog that shows the user the options and parameters of each learning
	 * algorithm.
	 *
	 * @param parent
	 * @param modal
	 */
	public AlgorithmParametersDialog(java.awt.Frame parent, boolean modal) {
		super(parent, modal);
	}

	public abstract String getDescription();

	public abstract LearningAlgorithm getInstance(ProbNet probNet, CaseDatabase database);
	
	public abstract ArrayList<Object> getOptions();
	
}
