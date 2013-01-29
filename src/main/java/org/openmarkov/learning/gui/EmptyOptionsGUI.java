package org.openmarkov.learning.gui;
/*
* Copyright 2011 CISIAD, UNED, Spain
*
* Licensed under the European Union Public Licence, version 1.1 (EUPL)
*
* Unless required by applicable law, this code is distributed
* on an "AS IS" basis, WITHOUT WARRANTIES OF ANY KIND.
*/

import javax.swing.JFrame;

import org.openmarkov.core.io.database.CaseDatabase;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.learning.core.algorithm.LearningAlgorithm;



@SuppressWarnings("serial")
public class EmptyOptionsGUI extends AlgorithmOptionsGUI
{

    public EmptyOptionsGUI (JFrame parent, boolean modal)
    {
        super (parent, modal);
    }

    @Override
    public String getDescription ()
    {
        return "";
    }

    @Override
    public LearningAlgorithm getInstance (ProbNet probNet, CaseDatabase database)
    {
        return null;
    }
}
