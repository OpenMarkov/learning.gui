/*
* Copyright 2011 CISIAD, UNED, Spain
*
* Licensed under the European Union Public Licence, version 1.1 (EUPL)
*
* Unless required by applicable law, this code is distributed
* on an "AS IS" basis, WITHOUT WARRANTIES OF ANY KIND.
*/

/*
 * LearningGUI.java
 *
 * Created on 5 de junio de 2008, 19:59
 */

package org.openmarkov.learning.gui;


import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

import org.apache.commons.io.FilenameUtils;
import org.openmarkov.core.exception.ConstraintViolationException;
import org.openmarkov.core.exception.InvalidStateException;
import org.openmarkov.core.exception.ProbNodeNotFoundException;
import org.openmarkov.core.gui.configuration.OpenMarkovPreferences;
import org.openmarkov.core.gui.dialog.io.FileChooser;
import org.openmarkov.core.gui.dialog.io.FileFilterPGMX;
import org.openmarkov.core.gui.dialog.io.NetsIO;
import org.openmarkov.core.gui.loader.element.OpenMarkovLogoIcon;
import org.openmarkov.core.gui.localize.StringResource;
import org.openmarkov.core.gui.localize.StringResourceLoader;
import org.openmarkov.core.gui.plugin.ToolPlugin;
import org.openmarkov.core.gui.window.MainPanel;
import org.openmarkov.core.gui.window.edition.NetworkPanel;
import org.openmarkov.core.learning.LearningManager;
import org.openmarkov.core.learning.io.CaseDatabase;
import org.openmarkov.core.learning.io.CaseDatabaseReader;
import org.openmarkov.core.learning.io.CaseDatabaseWriter;
import org.openmarkov.core.learning.preprocess.AbsentValues;
import org.openmarkov.core.learning.preprocess.Discretization;
import org.openmarkov.core.learning.util.ModelNetUse;
import org.openmarkov.core.model.network.NodeType;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.Variable;
import org.openmarkov.core.model.network.VariableType;
import org.openmarkov.core.model.network.type.BayesianNetworkType;
import org.openmarkov.learning.gui.interactivelearning.InteractiveLearningGUI;
import org.openmarkov.learning.gui.io.FileFilterArff;
import org.openmarkov.learning.gui.io.FileFilterDbc;
import org.openmarkov.learning.gui.io.FileFilterElv;
import org.openmarkov.learning.gui.io.FileFilterXls;
import org.openmarkov.learning.gui.io.FileFilterXml;
import org.openmarkov.learning.io.DatabaseReaderFactory;
import org.openmarkov.learning.io.DatabaseWriterFactory;

/** GUI to the learning option
 * @author joliva
 * @author manuel      
 * @author fjdiez          
 * @version 1.0
 * @since OpenMarkov 1.0 */
@SuppressWarnings("serial")
@ToolPlugin( name="Learning", command="Tools.Learning")
public class LearningGUI extends javax.swing.JDialog {
    
    private ProbNet probNet;
    private ProbNet oldProbNet;
    
    private ProbNet modelNet;
    
    private int[][] cases = null;
    
    private boolean[] isNumeric;
    
    private String sourcePath = null;
    private String filePath = null;
    private String fileName = null;
    
    /**
     * Directory where the dialog box searches the files.
     */
    private static String directoryPath = System.getProperty("user.home"); 
    
    /**
     * Messages string resource.
     */
    private StringResource stringResource;
    private StringResource learningStringResource;
    
    private JFrame parent;
    
    private final ArrayList<String> prepOptions = new ArrayList<String>();
    private final ArrayList<String> discretOptions = new ArrayList<String>();
    private ArrayList<Integer> selectedPreprocessOptions = 
            new ArrayList<Integer>();
    private ArrayList<Integer> selectedDiscretizeOptions = 
            new ArrayList<Integer>();
    private ArrayList<Integer> selectedNumIntervals = new ArrayList<Integer>();
    private AlgorithmConfigurationManager algorithmConfigurationManager;
    
    private AlgorithmOptionsGUI optionsGUI;
    
    /**
	 * singleton for LearningGUI
	 * 
	 * @param parent the parent for the LearningGUI frame
	 * @return anAboutBox dialog
	 */
//	public static LearningGUI getUniqueInstance(JFrame parent) {
//		
//		if (aLearningGUI == null) { // singleton
//			aLearningGUI = new LearningGUI(parent);
//		}
//		/* The dialog is already created but not visible. We have to
//		 * reload the data and model network because they could have 
//		 * been changed.
//		 */
//		else { 
//			if (caseFileChooser.getSelectedFile() != null){
//				if (caseFileChooser.getSelectedFile().isFile()){
//					loadCaseFile();
//				}
//				else {
//					caseFileChooser.setSelectedFile(null);
//					caseFileTextPane.setText("");
//					JOptionPane.showMessageDialog(
//							null, "No se ha podido encontrar " +
//									"el archivo abierto anteriormente: " +
//									caseFileChooser.getSelectedFile().getName(),
//							stringResource.getString("ErrorWindow.Title.Label"),
//							JOptionPane.ERROR_MESSAGE);
//				}
//			}
//			if (((fromArchiveRadioButton.isSelected()) && 
//					(modelNetFileChooser.getSelectedFile() != null)) ||
//					(fromCarmenRadioButton.isSelected()))
//					loadModelNet();
//			aLearningGUI.setVisible(true);
//		}
//		return aLearningGUI;
//	}
    
    
    /** Creates new form NewLearningGUI */
    public LearningGUI(JFrame parent) {
    	
    	super(parent,true);
    	this.parent = parent;
    	
    	stringResource = 
    		StringResourceLoader.getUniqueInstance().getBundleMessages();
    	learningStringResource = StringResourceLoader.getUniqueInstance().getBundle("Learning");
    	
    	algorithmConfigurationManager = new AlgorithmConfigurationManager (parent);
    	
    	try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            initComponents();
            setIconImage(OpenMarkovLogoIcon.getUniqueInstance().
            		getOpenMarkovLogoIconImage16());
            varSelectionPanel.setLayout(new GridLayout(0,1,0,20));
            ausentValuesPanel.setLayout(new GridLayout(0,1,0,20));
            discretizePanel.setLayout(new GridLayout(0,1,0,20));     
            numIntervalsPanel.setLayout(new GridLayout(0,1,0,20));     
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(LearningGUI.class.getName())
            	.log(Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            Logger.getLogger(LearningGUI.class.getName())
            	.log(Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            Logger.getLogger(LearningGUI.class.getName())
            	.log(Level.SEVERE, null, ex);
        } catch (UnsupportedLookAndFeelException ex) {
            Logger.getLogger(LearningGUI.class.getName())
            	.log(Level.SEVERE, null, ex);
        }

        for(int i =0; i < AbsentValues.getOptions().length; i++)
            prepOptions.add(AbsentValues.getOptions()[i]);
        for(int i =0; i < Discretization.getOptions().length; i++)
            discretOptions.add(Discretization.getOptions()[i]);
        setDefaultCloseOperation(HIDE_ON_CLOSE);
        setLocationRelativeTo(null);
        modelNetButtonGroup = new ButtonGroup();
        modelNetButtonGroup.add( fromFileRadioButton );
        modelNetButtonGroup.add( fromOpenMarkovRadioButton );
        modelNetButtonGroup.add( noModelNetRadioButton );
        variablesButtonGroup = new ButtonGroup();
        variablesButtonGroup.add(allVariablesRadioButton);
        variablesButtonGroup.add(selectedVariablesRadioButton);
        variablesButtonGroup.add(modelNetVariablesRadioButton);
        setVisible(true);
    }
    
    private void loadModelNet(){
    	if(fromFileRadioButton.isSelected()){
            if ((filePath != null) && (!filePath.equals(""))){ 
                modelNetTextPane.setText(fileName);
                if(!isGoodNetFormat(fileName)){
                    JOptionPane.showMessageDialog (null,
                                                   learningStringResource.getString("Learning.IncorrectFileFormat"), 
                                                   stringResource.getString ("ErrorWindow.Title.Label"), 
                                                   JOptionPane.ERROR_MESSAGE);
                    modelNetFileChooser.setSelectedFile(null);
                    modelNetTextPane.setText(null);
                    useNodesModelNet.setEnabled(false);
                    addLinkModelNet.setEnabled(false);
                    deleteLinksModelNet.setEnabled(false);
                    invertLinksModelNet.setEnabled(false);
                    useNodesModelNet.setSelected(false);
                    addLinkModelNet.setSelected(false);
                    deleteLinksModelNet.setSelected(false);
                    invertLinksModelNet.setSelected(false);
                    modelNetVariablesRadioButton.setEnabled(false);
                    allVariablesRadioButton.setSelected(true);
                    noModelNetRadioButton.setSelected(true);
                    modelNet = null;
                }
                else{
                	try{
                        directoryPath = modelNetFileChooser.getSelectedFile ().getParent ();
                        useNodesModelNet.setEnabled(true);
                        addLinkModelNet.setEnabled(true);
                        deleteLinksModelNet.setEnabled(true);
                        invertLinksModelNet.setEnabled(true);
                        modelNetVariablesRadioButton.setEnabled(true);
                        modelNetVariablesRadioButton.setSelected(true);
                        modelNet = NetsIO.openNetworkFile(fileName);
                        for (Component comp : varSelectionPanel.
                                getComponents()){
                            if (modelNet.getProbNode(((JCheckBox) comp).
                                    getText()) != null)
                                ((JCheckBox) comp).setSelected(true);
                            else
                                ((JCheckBox) comp).setSelected(false);
                            ((JCheckBox) comp).setEnabled(false);
                        }
                	} catch (Exception e){
                        JOptionPane.showMessageDialog (null,
                                                       learningStringResource.getString ("Learning.UnableToLoadModelNet"),
                                                       stringResource.getString ("ErrorWindow.Title.Label"),
                                                       JOptionPane.ERROR_MESSAGE);
                		e.printStackTrace();
                		modelNetFileChooser.setSelectedFile(null);
                        modelNetTextPane.setText(null);
                        useNodesModelNet.setEnabled(false);
                        addLinkModelNet.setEnabled(false);
                        deleteLinksModelNet.setEnabled(false);
                        invertLinksModelNet.setEnabled(false);
                        useNodesModelNet.setSelected(false);
                        addLinkModelNet.setSelected(false);
                        deleteLinksModelNet.setSelected(false);
                        invertLinksModelNet.setSelected(false);
                        modelNetVariablesRadioButton.setEnabled(false);
                        allVariablesRadioButton.setSelected(true);
                        modelNet = null;
                	}
                }  
            }
        }
    	else if (fromOpenMarkovRadioButton.isSelected()){
    		try{
                NetworkPanel networkPanel = MainPanel.getUniqueInstance().
                        getMainPanelListenerAssistant().
                        getCurrentNetworkPanel();
                    //changed by mpalacios                     
                    //modelNet = networkPanel.getNetwork().getProbNet().copy();
                    modelNet = networkPanel.getProbNet();
            } catch (Exception e){
                noModelNetRadioButton.setSelected(true);
                JOptionPane.showMessageDialog (null,
                                               learningStringResource.getString ("Learning.NoOpenNet"),
                                               stringResource.getString ("ErrorWindow.Title.Label"),
                                               JOptionPane.ERROR_MESSAGE);
                modelNetFileChooser.setSelectedFile(null);
                modelNetTextPane.setText(null);
                useNodesModelNet.setEnabled(false);
                addLinkModelNet.setEnabled(false);
                deleteLinksModelNet.setEnabled(false);
                invertLinksModelNet.setEnabled(false);
                modelNetVariablesRadioButton.setEnabled(false);
                allVariablesRadioButton.setSelected(true);
                modelNet = null;
                return;
            }
            modelNetVariablesRadioButton.setSelected(true);
            modelNetVariablesRadioButton.setEnabled(true);
            modelNetTextPane.setText(null);
            loadModelNetButton.setEnabled(false);
            useNodesModelNet.setEnabled(true);
            addLinkModelNet.setEnabled(true);
            deleteLinksModelNet.setEnabled(true);
            invertLinksModelNet.setEnabled(true);
            
            for (Component comp : varSelectionPanel.getComponents()){
                try {
					modelNet.getProbNode(((JCheckBox) comp).getText());
					((JCheckBox) comp).setSelected(true);
				} catch (ProbNodeNotFoundException e) {
				    ((JCheckBox) comp).setSelected(false);
				}
                ((JCheckBox) comp).setEnabled(false);
            }
    	}
    }
    
    /** This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    // <editor-fold defaultstate="collapsed" desc="Generated Code">
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        caseFileChooser = new javax.swing.JFileChooser();
        modelNetFileChooser = new javax.swing.JFileChooser();
        savePreprocessFileChooser = new javax.swing.JFileChooser();
        modelNetButtonGroup = new javax.swing.ButtonGroup();
        variablesButtonGroup = new javax.swing.ButtonGroup();
        LearningTypeButtonGroup = new javax.swing.ButtonGroup();
        generalTabbedPane = new javax.swing.JTabbedPane();
        generalPanel = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        caseFileTextPane = new javax.swing.JTextPane();
        loadCaseFileButton = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        AlgorithmLabel = new javax.swing.JLabel();
        algorithmComboBox = new javax.swing.JComboBox<Object>();
        jPanel6 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        optionsTextArea = new javax.swing.JTextArea();
        optionsButton = new javax.swing.JButton();
        jPanel7 = new javax.swing.JPanel();
        InteractiveLearningRadioButton = new javax.swing.JRadioButton();
        automaticLearningRadioButton = new javax.swing.JRadioButton();
        modelNetPanel = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        noModelNetRadioButton = new javax.swing.JRadioButton();
        fromFileRadioButton = new javax.swing.JRadioButton();
        fromOpenMarkovRadioButton = new javax.swing.JRadioButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        modelNetTextPane = new javax.swing.JTextPane();
        jLabel2 = new javax.swing.JLabel();
        loadModelNetButton = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        useNodesModelNet = new javax.swing.JCheckBox();
        addLinkModelNet = new javax.swing.JCheckBox();
        deleteLinksModelNet = new javax.swing.JCheckBox();
        invertLinksModelNet = new javax.swing.JCheckBox();
        variablesPanel = new javax.swing.JPanel();
        jScrollPane4 = new javax.swing.JScrollPane();
        showVariablesPanel = new javax.swing.JPanel();
        ausentValuesPanel = new javax.swing.JPanel();
        discretizePanel = new javax.swing.JPanel();
        numIntervalsPanel = new javax.swing.JPanel();
        varSelectionPanel = new javax.swing.JPanel();
        ausentValuesComboBox = new javax.swing.JComboBox<Object>();
        jLabel6 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        discretizeComboBox = new javax.swing.JComboBox<Object>();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        numIntervalsSpinner = new JSpinner(new SpinnerNumberModel(2,
            2,20,1));
        jLabel10 = new javax.swing.JLabel ();
        numIntervalsCheckBox = new javax.swing.JCheckBox ();
        allVariablesRadioButton = new javax.swing.JRadioButton ();
        selectedVariablesRadioButton = new javax.swing.JRadioButton ();
        modelNetVariablesRadioButton = new javax.swing.JRadioButton ();
        selectDeselectCheckBox = new javax.swing.JCheckBox ();
        jPanel5 = new javax.swing.JPanel ();
        learnButton = new javax.swing.JButton ();
        cancelButton = new javax.swing.JButton ();
        savePreprocessButton = new javax.swing.JButton ();
        resetButton = new javax.swing.JButton ();
        caseFileChooser.addChoosableFileFilter (new FileFilterArff ());
        caseFileChooser.addChoosableFileFilter (new FileFilterDbc ());
        caseFileChooser.addChoosableFileFilter (new FileFilterXls ());
        caseFileChooser.setFileFilter (caseFileChooser.getAcceptAllFileFilter ());
        caseFileChooser.setCurrentDirectory (new File (directoryPath));
        modelNetFileChooser.addChoosableFileFilter (new FileFilterElv ());
        modelNetFileChooser.addChoosableFileFilter (new FileFilterXml ());
        modelNetFileChooser.setFileFilter (modelNetFileChooser.getAcceptAllFileFilter ());
        modelNetFileChooser.setCurrentDirectory (new File (directoryPath));
        savePreprocessFileChooser.addChoosableFileFilter (new FileFilterArff ());
        savePreprocessFileChooser.addChoosableFileFilter (new FileFilterDbc ());
        savePreprocessFileChooser.addChoosableFileFilter (new FileFilterXls ());
        savePreprocessFileChooser.setFileFilter (savePreprocessFileChooser.getAcceptAllFileFilter ());
        savePreprocessFileChooser.setCurrentDirectory (new File (directoryPath));

        setDefaultCloseOperation (javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle (learningStringResource.getString ("Learning.Title"));
        jPanel1.setBorder (javax.swing.BorderFactory.createTitledBorder (learningStringResource.getString ("Learning.CaseFile")));
        caseFileTextPane.setEditable (false);
        caseFileTextPane.setEnabled (false);
        jScrollPane2.setViewportView (caseFileTextPane);
        loadCaseFileButton.setText (learningStringResource.getString ("Learning.Open"));
        loadCaseFileButton.addActionListener (new java.awt.event.ActionListener ()
            {
                public void actionPerformed (java.awt.event.ActionEvent evt)
                {
                    loadCaseFileButtonActionPerformed (evt);
                }
            });

    jLabel1.setText("Archivo de casos:"); 

    org.jdesktop.layout.GroupLayout jPanel1Layout = new org.jdesktop.layout.GroupLayout(jPanel1);
    jPanel1.setLayout(jPanel1Layout);
    jPanel1Layout.setHorizontalGroup(
        jPanel1Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(jPanel1Layout.createSequentialGroup()
            .addContainerGap()
            .add(jLabel1, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, 108, Short.MAX_VALUE)
            .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
            .add(jPanel1Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                .add(loadCaseFileButton, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 90, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                .add(jScrollPane2, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, 328, Short.MAX_VALUE))
            .addContainerGap())
    );
    jPanel1Layout.setVerticalGroup(
        jPanel1Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(jPanel1Layout.createSequentialGroup()
            .addContainerGap()
            .add(jPanel1Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                .add(jLabel1)
                .add(jPanel1Layout.createSequentialGroup()
                    .add(jScrollPane2, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 22, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                    .add(6, 6, 6)
                    .add(loadCaseFileButton)))
            .addContainerGap(org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
    );

    jPanel3.setBorder(javax.swing.BorderFactory.createTitledBorder(learningStringResource.getString("Learning.Algorithm"))); 
    jPanel3.setPreferredSize(new java.awt.Dimension(460, 203));

    AlgorithmLabel.setText("Algoritmo:"); 

    algorithmComboBox.setModel(new javax.swing.DefaultComboBoxModel<Object>(LearningManager.getAlgorithmNames().toArray ()));
    algorithmComboBox.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            algorithmComboBoxActionPerformed(evt);
        }
    });
    
    String selectedAlgorithm = (String) algorithmComboBox.getSelectedItem ();
    optionsGUI = algorithmConfigurationManager.getByName (selectedAlgorithm);
    optionsTextArea.setText (optionsGUI.getDescription ());
    

    org.jdesktop.layout.GroupLayout jPanel6Layout = new org.jdesktop.layout.GroupLayout(jPanel6);
    jPanel6.setLayout(jPanel6Layout);
    jPanel6Layout.setHorizontalGroup(
        jPanel6Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(0, 450, Short.MAX_VALUE)
    );
    jPanel6Layout.setVerticalGroup(
        jPanel6Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(0, 0, Short.MAX_VALUE)
    );

    optionsTextArea.setColumns(20);
    optionsTextArea.setRows(3);
    //TODO: Set default
    //optionsTextArea.setText(HillClimbingOptionsGUI.getUniqueInstance(parent).getDescription());
    jScrollPane1.setViewportView(optionsTextArea);

    optionsButton.setText(learningStringResource.getString("Learning.Options")); 
    optionsButton.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            optionsButtonActionPerformed(evt);
        }
    });

    org.jdesktop.layout.GroupLayout jPanel3Layout = new org.jdesktop.layout.GroupLayout(jPanel3);
    jPanel3.setLayout(jPanel3Layout);
    jPanel3Layout.setHorizontalGroup(
        jPanel3Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(jPanel3Layout.createSequentialGroup()
            .addContainerGap()
            .add(jPanel6, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        .add(jPanel3Layout.createSequentialGroup()
            .add(33, 33, 33)
            .add(jPanel3Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                .add(jPanel3Layout.createSequentialGroup()
                    .add(AlgorithmLabel)
                    .add(40, 40, 40)
                    .add(algorithmComboBox, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 193, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE))
                .add(jScrollPane1, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, 282, Short.MAX_VALUE))
            .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED, 36, Short.MAX_VALUE)
            .add(optionsButton)
            .add(32, 32, 32))
    );
    jPanel3Layout.setVerticalGroup(
        jPanel3Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(jPanel3Layout.createSequentialGroup()
            .add(jPanel3Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.BASELINE)
                .add(AlgorithmLabel)
                .add(algorithmComboBox, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE))
            .addPreferredGap(org.jdesktop.layout.LayoutStyle.UNRELATED)
            .add(jPanel3Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                .add(optionsButton)
                .add(jScrollPane1, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE))
            .add(22, 22, 22)
            .add(jPanel6, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addContainerGap())
    );

    jPanel7.setBorder(javax.swing.BorderFactory.createTitledBorder(learningStringResource.getString("Learning.LearningType"))); 

    LearningTypeButtonGroup.add(InteractiveLearningRadioButton);
    InteractiveLearningRadioButton.setSelected(true);
    InteractiveLearningRadioButton.setText(learningStringResource.getString("Learning.Interactive")); 

    LearningTypeButtonGroup.add(automaticLearningRadioButton);
    automaticLearningRadioButton.setText(learningStringResource.getString("Learning.Automatic")); 

    org.jdesktop.layout.GroupLayout jPanel7Layout = new org.jdesktop.layout.GroupLayout(jPanel7);
    jPanel7.setLayout(jPanel7Layout);
    jPanel7Layout.setHorizontalGroup(
        jPanel7Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(jPanel7Layout.createSequentialGroup()
            .add(33, 33, 33)
            .add(jPanel7Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                .add(automaticLearningRadioButton)
                .add(InteractiveLearningRadioButton))
            .addContainerGap(288, Short.MAX_VALUE))
    );
    jPanel7Layout.setVerticalGroup(
        jPanel7Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(jPanel7Layout.createSequentialGroup()
            .add(InteractiveLearningRadioButton)
            .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
            .add(automaticLearningRadioButton)
            .addContainerGap(org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
    );

    org.jdesktop.layout.GroupLayout generalPanelLayout = new org.jdesktop.layout.GroupLayout(generalPanel);
    generalPanel.setLayout(generalPanelLayout);
    generalPanelLayout.setHorizontalGroup(
        generalPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(org.jdesktop.layout.GroupLayout.TRAILING, generalPanelLayout.createSequentialGroup()
            .addContainerGap()
            .add(generalPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.TRAILING)
                .add(org.jdesktop.layout.GroupLayout.LEADING, jPanel7, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .add(org.jdesktop.layout.GroupLayout.LEADING, jPanel1, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .add(org.jdesktop.layout.GroupLayout.LEADING, jPanel3, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, 472, Short.MAX_VALUE))
            .addContainerGap())
    );
    generalPanelLayout.setVerticalGroup(
        generalPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(generalPanelLayout.createSequentialGroup()
            .addContainerGap()
            .add(jPanel1, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
            .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
            .add(jPanel3, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 121, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
            .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .add(jPanel7, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
            .add(50, 50, 50))
    );

    generalTabbedPane.addTab(learningStringResource.getString("Learning.General"), generalPanel); 

    jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder(learningStringResource.getString("Learning.ChooseModelNet"))); 

    noModelNetRadioButton.setSelected(true);
    noModelNetRadioButton.setText(learningStringResource.getString("Learning.DontUseModelNet")); 
    noModelNetRadioButton.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            noModelNetRadioButtonActionPerformed(evt);
        }
    });

    fromFileRadioButton.setText(learningStringResource.getString("Learning.LoadModelNetFromFile")); 
    fromFileRadioButton.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            fromFileRadioButtonActionPerformed(evt);
        }
    });

    fromOpenMarkovRadioButton.setText(learningStringResource.getString("Learning.TakeOpenModelNet")); 
    fromOpenMarkovRadioButton.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            fromOpenMarkovRadioButtonActionPerformed(evt);
        }
    });

    modelNetTextPane.setEditable(false);
    modelNetTextPane.setEnabled(false);
    jScrollPane3.setViewportView(modelNetTextPane);

    jLabel2.setText(learningStringResource.getString("Learning.ModelNet")); 

    loadModelNetButton.setText("Abrir"); 
    loadModelNetButton.setEnabled(false);
    loadModelNetButton.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            loadModelNetButtonActionPerformed(evt);
        }
    });

    org.jdesktop.layout.GroupLayout jPanel2Layout = new org.jdesktop.layout.GroupLayout(jPanel2);
    jPanel2.setLayout(jPanel2Layout);
    jPanel2Layout.setHorizontalGroup(
        jPanel2Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(jPanel2Layout.createSequentialGroup()
            .addContainerGap()
            .add(jPanel2Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                .add(jPanel2Layout.createSequentialGroup()
                    .add(jPanel2Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                        .add(jPanel2Layout.createSequentialGroup()
                            .add(fromFileRadioButton)
                            .add(50, 50, 50)
                            .add(loadModelNetButton, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 88, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE))
                        .add(noModelNetRadioButton))
                    .add(143, 143, 143))
                .add(jPanel2Layout.createSequentialGroup()
                    .add(fromOpenMarkovRadioButton)
                    .addContainerGap(255, Short.MAX_VALUE))
                .add(jPanel2Layout.createSequentialGroup()
                    .add(jLabel2)
                    .addPreferredGap(org.jdesktop.layout.LayoutStyle.UNRELATED)
                    .add(jScrollPane3, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, 364, Short.MAX_VALUE)
                    .add(22, 22, 22))))
    );
    jPanel2Layout.setVerticalGroup(
        jPanel2Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(jPanel2Layout.createSequentialGroup()
            .add(jPanel2Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.TRAILING)
                .add(jPanel2Layout.createSequentialGroup()
                    .add(noModelNetRadioButton)
                    .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                    .add(fromOpenMarkovRadioButton)
                    .add(2, 2, 2)
                    .add(fromFileRadioButton))
                .add(loadModelNetButton))
            .addPreferredGap(org.jdesktop.layout.LayoutStyle.UNRELATED)
            .add(jPanel2Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.TRAILING)
                .add(jLabel2)
                .add(jScrollPane3, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 22, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE))
            .addContainerGap(org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
    );

    jPanel4.setBorder(javax.swing.BorderFactory.createTitledBorder(learningStringResource.getString("Learning.ModelNetUse"))); 

    useNodesModelNet.setText(learningStringResource.getString("Learning.ModelNetUseOnlyPositions")); 
    useNodesModelNet.setEnabled(false);
    useNodesModelNet.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            useNodesModelNetActionPerformed(evt);
        }
    });

    addLinkModelNet.setText(learningStringResource.getString("Learning.AllowLinkAddition")); 
    addLinkModelNet.setEnabled(false);

    deleteLinksModelNet.setText(learningStringResource.getString("Learning.AllowLinkRemoval")); 
    deleteLinksModelNet.setEnabled(false);

    invertLinksModelNet.setText(learningStringResource.getString("Learning.AllowLinkInversion")); 
    invertLinksModelNet.setEnabled(false);

    org.jdesktop.layout.GroupLayout jPanel4Layout = new org.jdesktop.layout.GroupLayout(jPanel4);
    jPanel4.setLayout(jPanel4Layout);
    jPanel4Layout.setHorizontalGroup(
        jPanel4Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(jPanel4Layout.createSequentialGroup()
            .add(19, 19, 19)
            .add(jPanel4Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                .add(addLinkModelNet)
                .add(useNodesModelNet)
                .add(deleteLinksModelNet)
                .add(invertLinksModelNet))
            .addContainerGap(246, Short.MAX_VALUE))
    );
    jPanel4Layout.setVerticalGroup(
        jPanel4Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(jPanel4Layout.createSequentialGroup()
            .addContainerGap()
            .add(useNodesModelNet)
            .addPreferredGap(org.jdesktop.layout.LayoutStyle.UNRELATED)
            .add(addLinkModelNet)
            .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
            .add(deleteLinksModelNet)
            .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
            .add(invertLinksModelNet)
            .addContainerGap(22, Short.MAX_VALUE))
    );

    deleteLinksModelNet.getAccessibleContext().setAccessibleName("deleteCheckBox"); 

    org.jdesktop.layout.GroupLayout modelNetPanelLayout = new org.jdesktop.layout.GroupLayout(modelNetPanel);
    modelNetPanel.setLayout(modelNetPanelLayout);
    modelNetPanelLayout.setHorizontalGroup(
        modelNetPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(modelNetPanelLayout.createSequentialGroup()
            .addContainerGap()
            .add(modelNetPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                .add(jPanel4, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                .add(jPanel2, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addContainerGap())
    );
    modelNetPanelLayout.setVerticalGroup(
        modelNetPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(modelNetPanelLayout.createSequentialGroup()
            .addContainerGap()
            .add(jPanel2, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
            .addPreferredGap(org.jdesktop.layout.LayoutStyle.UNRELATED)
            .add(jPanel4, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .add(16, 16, 16))
    );

    generalTabbedPane.addTab("Red modelo", modelNetPanel); 

    jScrollPane4.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);

    showVariablesPanel.setLayout(new java.awt.GridBagLayout());

    org.jdesktop.layout.GroupLayout ausentValuesPanelLayout = new org.jdesktop.layout.GroupLayout(ausentValuesPanel);
    ausentValuesPanel.setLayout(ausentValuesPanelLayout);
    ausentValuesPanelLayout.setHorizontalGroup(
        ausentValuesPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(0, 100, Short.MAX_VALUE)
    );
    ausentValuesPanelLayout.setVerticalGroup(
        ausentValuesPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(0, 232, Short.MAX_VALUE)
    );

    gridBagConstraints = new java.awt.GridBagConstraints();
    gridBagConstraints.gridx = 1;
    gridBagConstraints.gridy = 0;
    gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
    gridBagConstraints.weighty = 1.0;
    gridBagConstraints.insets = new java.awt.Insets(4, 0, 4, 8);
    showVariablesPanel.add(ausentValuesPanel, gridBagConstraints);

    org.jdesktop.layout.GroupLayout discretizePanelLayout = new org.jdesktop.layout.GroupLayout(discretizePanel);
    discretizePanel.setLayout(discretizePanelLayout);
    discretizePanelLayout.setHorizontalGroup(
        discretizePanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(0, 100, Short.MAX_VALUE)
    );
    discretizePanelLayout.setVerticalGroup(
        discretizePanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(0, 232, Short.MAX_VALUE)
    );

    gridBagConstraints = new java.awt.GridBagConstraints();
    gridBagConstraints.gridx = 2;
    gridBagConstraints.gridy = 0;
    gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
    gridBagConstraints.weighty = 1.0;
    gridBagConstraints.insets = new java.awt.Insets(4, 0, 4, 8);
    showVariablesPanel.add(discretizePanel, gridBagConstraints);

    org.jdesktop.layout.GroupLayout numIntervalsPanelLayout = new org.jdesktop.layout.GroupLayout(numIntervalsPanel);
    numIntervalsPanel.setLayout(numIntervalsPanelLayout);
    numIntervalsPanelLayout.setHorizontalGroup(
        numIntervalsPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(0, 100, Short.MAX_VALUE)
    );
    numIntervalsPanelLayout.setVerticalGroup(
        numIntervalsPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(0, 232, Short.MAX_VALUE)
    );

    gridBagConstraints = new java.awt.GridBagConstraints();
    gridBagConstraints.gridx = 3;
    gridBagConstraints.gridy = 0;
    gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
    gridBagConstraints.weighty = 1.0;
    gridBagConstraints.insets = new java.awt.Insets(4, 0, 4, 0);
    showVariablesPanel.add(numIntervalsPanel, gridBagConstraints);

    org.jdesktop.layout.GroupLayout varSelectionPanelLayout = new org.jdesktop.layout.GroupLayout(varSelectionPanel);
    varSelectionPanel.setLayout(varSelectionPanelLayout);
    varSelectionPanelLayout.setHorizontalGroup(
        varSelectionPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(0, 100, Short.MAX_VALUE)
    );
    varSelectionPanelLayout.setVerticalGroup(
        varSelectionPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(0, 232, Short.MAX_VALUE)
    );

    gridBagConstraints = new java.awt.GridBagConstraints();
    gridBagConstraints.gridx = 0;
    gridBagConstraints.gridy = 0;
    gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
    gridBagConstraints.insets = new java.awt.Insets(4, 0, 4, 8);
    showVariablesPanel.add(varSelectionPanel, gridBagConstraints);

    jScrollPane4.setViewportView(showVariablesPanel);

    ausentValuesComboBox.setModel(new javax.swing.DefaultComboBoxModel<Object>(AbsentValues.getOptions()));
    ausentValuesComboBox.insertItemAt(AbsentValues.defaultOption, 0);
    ausentValuesComboBox.setSelectedItem(AbsentValues.defaultOption);
    ausentValuesComboBox.setPreferredSize(new java.awt.Dimension(27, 20));
    ausentValuesComboBox.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            ausentValuesComboBoxActionPerformed(evt);
        }
    });

    jLabel6.setText(learningStringResource.getString("Learning.TreatAbsentValues")); 

    jLabel8.setText(learningStringResource.getString("Learning.Discretize")); 

    discretizeComboBox.setModel(new javax.swing.DefaultComboBoxModel(Discretization.getOptions()));
    discretizeComboBox.setPreferredSize(new java.awt.Dimension(27, 20));
    discretizeComboBox.insertItemAt(Discretization.defaultOption, 0);
    discretizeComboBox.setSelectedItem(Discretization.defaultOption);
    discretizeComboBox.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            discretizeComboBoxActionPerformed(evt);
        }
    });

    jLabel3.setText(learningStringResource.getString("Learning.Variables")); 

    jLabel4.setText(learningStringResource.getString("Learning.AbsentValues")); 

    jLabel5.setText(learningStringResource.getString("Learning.Discretization")); 

    jLabel9.setText(learningStringResource.getString("Learning.IntervalCount")); 

    numIntervalsSpinner.setEnabled(false);
    numIntervalsSpinner.addChangeListener(new javax.swing.event.ChangeListener() {
        public void stateChanged(javax.swing.event.ChangeEvent evt) {
            numIntervalsSpinnerStateChanged(evt);
        }
    });

    jLabel10.setText(learningStringResource.getString("Learning.Intervals")); 

    numIntervalsCheckBox.setText(learningStringResource.getString("Learning.SameIntervalCount")); 
    numIntervalsCheckBox.setContentAreaFilled(false);
    numIntervalsCheckBox.setMargin(new java.awt.Insets(2, 2, 2, 0));
    numIntervalsCheckBox.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            numIntervalsCheckBoxActionPerformed(evt);
        }
    });

    allVariablesRadioButton.setSelected(true);
    allVariablesRadioButton.setText(learningStringResource.getString("Learning.UseAllVariables")); 
    allVariablesRadioButton.setEnabled(false);
    allVariablesRadioButton.setPreferredSize(new java.awt.Dimension(93, 20));
    allVariablesRadioButton.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            allVariablesRadioButtonActionPerformed(evt);
        }
    });

    selectedVariablesRadioButton.setText(learningStringResource.getString("Learning.UseSelectedVariables")); 
    selectedVariablesRadioButton.setEnabled(false);
    selectedVariablesRadioButton.setPreferredSize(new java.awt.Dimension(93, 20));
    selectedVariablesRadioButton.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            selectedVariablesRadioButtonActionPerformed(evt);
        }
    });

    modelNetVariablesRadioButton.setText(learningStringResource.getString("Learning.UseModelNetVariables")); 
    modelNetVariablesRadioButton.setEnabled(false);
    modelNetVariablesRadioButton.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            modelNetVariablesRadioButtonActionPerformed(evt);
        }
    });

    selectDeselectCheckBox.setText(learningStringResource.getString("Learning.SelectAllVariables")); 
    selectDeselectCheckBox.setEnabled(false);
    selectDeselectCheckBox.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            selectDeselectCheckBoxActionPerformed(evt);
        }
    });

    org.jdesktop.layout.GroupLayout variablesPanelLayout = new org.jdesktop.layout.GroupLayout(variablesPanel);
    variablesPanel.setLayout(variablesPanelLayout);
    variablesPanelLayout.setHorizontalGroup(
        variablesPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(variablesPanelLayout.createSequentialGroup()
            .add(variablesPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                .add(variablesPanelLayout.createSequentialGroup()
                    .addContainerGap()
                    .add(variablesPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                        .add(variablesPanelLayout.createSequentialGroup()
                            .add(variablesPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                .add(jLabel8)
                                .add(jLabel6)
                                .add(variablesPanelLayout.createSequentialGroup()
                                    .add(31, 31, 31)
                                    .add(jLabel3)))
                            .add(6, 6, 6)
                            .add(variablesPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                .add(org.jdesktop.layout.GroupLayout.TRAILING, variablesPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.TRAILING, false)
                                    .add(discretizeComboBox, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 203, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                    .add(org.jdesktop.layout.GroupLayout.LEADING, variablesPanelLayout.createSequentialGroup()
                                        .add(jLabel4)
                                        .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .add(jLabel5)
                                        .add(13, 13, 13)))
                                .add(ausentValuesComboBox, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 203, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE))
                            .add(variablesPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                .add(variablesPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                    .add(variablesPanelLayout.createSequentialGroup()
                                        .add(12, 12, 12)
                                        .add(jLabel10)
                                        .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                                        .add(numIntervalsSpinner, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 48, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE))
                                    .add(org.jdesktop.layout.GroupLayout.TRAILING, variablesPanelLayout.createSequentialGroup()
                                        .addPreferredGap(org.jdesktop.layout.LayoutStyle.UNRELATED)
                                        .add(numIntervalsCheckBox)))
                                .add(variablesPanelLayout.createSequentialGroup()
                                    .add(18, 18, 18)
                                    .add(jLabel9))))
                        .add(allVariablesRadioButton, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 140, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                        .add(variablesPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.TRAILING, false)
                            .add(org.jdesktop.layout.GroupLayout.LEADING, variablesPanelLayout.createSequentialGroup()
                                .add(selectedVariablesRadioButton, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 192, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                .add(28, 28, 28)
                                .add(selectDeselectCheckBox, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .add(org.jdesktop.layout.GroupLayout.LEADING, jScrollPane4, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 471, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE))))
                .add(org.jdesktop.layout.GroupLayout.TRAILING, variablesPanelLayout.createSequentialGroup()
                    .add(10, 10, 10)
                    .add(modelNetVariablesRadioButton, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, 476, Short.MAX_VALUE)))
            .addContainerGap())
    );
    variablesPanelLayout.setVerticalGroup(
        variablesPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(org.jdesktop.layout.GroupLayout.TRAILING, variablesPanelLayout.createSequentialGroup()
            .addContainerGap(org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .add(variablesPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.BASELINE)
                .add(discretizeComboBox, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                .add(jLabel8)
                .add(numIntervalsCheckBox))
            .add(4, 4, 4)
            .add(variablesPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.BASELINE)
                .add(jLabel6)
                .add(ausentValuesComboBox, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                .add(numIntervalsSpinner, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                .add(jLabel10))
            .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
            .add(allVariablesRadioButton, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
            .addPreferredGap(org.jdesktop.layout.LayoutStyle.UNRELATED)
            .add(modelNetVariablesRadioButton)
            .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
            .add(variablesPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.BASELINE)
                .add(selectedVariablesRadioButton, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                .add(selectDeselectCheckBox))
            .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
            .add(variablesPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.BASELINE)
                .add(jLabel4)
                .add(jLabel3)
                .add(jLabel9)
                .add(jLabel5))
            .add(5, 5, 5)
            .add(jScrollPane4, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 180, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
            .add(52, 52, 52))
    );

    generalTabbedPane.addTab("   "+learningStringResource.getString("Learning.Variables")+ "   ", variablesPanel); 

    learnButton.setText(learningStringResource.getString("Learning.LearnNet")); 
    learnButton.setEnabled(false);
    learnButton.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            learnButtonActionPerformed(evt);
        }
    });

    cancelButton.setText(learningStringResource.getString("Learning.Cancel")); 
    cancelButton.setPreferredSize(new java.awt.Dimension(99, 23));
    cancelButton.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            cancelButtonActionPerformed(evt);
        }
    });

    savePreprocessButton.setText(learningStringResource.getString("Learning.SaveDatabase")); 
    savePreprocessButton.setEnabled(false);
    savePreprocessButton.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            savePreprocessButtonActionPerformed(evt);
        }
    });

    resetButton.setText(learningStringResource.getString("Learning.InitialValues")); 
    resetButton.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            resetButtonActionPerformed(evt);
        }
    });

    org.jdesktop.layout.GroupLayout jPanel5Layout = new org.jdesktop.layout.GroupLayout(jPanel5);
    jPanel5.setLayout(jPanel5Layout);
    jPanel5Layout.setHorizontalGroup(
        jPanel5Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(jPanel5Layout.createSequentialGroup()
            .addContainerGap()
            .add(learnButton)
            .add(14, 14, 14)
            .add(savePreprocessButton)
            .addPreferredGap(org.jdesktop.layout.LayoutStyle.UNRELATED)
            .add(resetButton)
            .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED, 12, Short.MAX_VALUE)
            .add(cancelButton, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 90, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
            .addContainerGap())
    );
    jPanel5Layout.setVerticalGroup(
        jPanel5Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(org.jdesktop.layout.GroupLayout.TRAILING, jPanel5Layout.createSequentialGroup()
            .addContainerGap(org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .add(jPanel5Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.BASELINE)
                .add(learnButton)
                .add(cancelButton, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                .add(resetButton)
                .add(savePreprocessButton))
            .addContainerGap())
    );

    org.jdesktop.layout.GroupLayout layout = new org.jdesktop.layout.GroupLayout(getContentPane());
    getContentPane().setLayout(layout);
    layout.setHorizontalGroup(
        layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(layout.createSequentialGroup()
            .addContainerGap()
            .add(layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                .add(generalTabbedPane, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, 497, Short.MAX_VALUE)
                .add(jPanel5, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE))
            .addContainerGap())
    );
    layout.setVerticalGroup(
        layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
        .add(layout.createSequentialGroup()
            .add(generalTabbedPane, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 359, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
            .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
            .add(jPanel5, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
            .addContainerGap())
    );

    pack();
    }// </editor-fold>//GEN-END:initComponents

    private void ausentValuesComboBoxActionPerformed(
    		java.awt.event.ActionEvent evt) {
    	//GEN-FIRST:event_ausentValuesComboBoxActionPerformed
        String selected = (String) ausentValuesComboBox.getSelectedItem();
        
        for( Component component : ausentValuesPanel.getComponents() ){
            if (selected.equals(AbsentValues.defaultOption))
                ((JComboBox) component).setEnabled(true);
            else{
                ((JComboBox) component).setSelectedItem(selected);
                ((JComboBox) component).setEnabled(false);
            }
        }
    }//GEN-LAST:event_ausentValuesComboBoxActionPerformed

    private void loadCaseFileButtonActionPerformed(
    		java.awt.event.ActionEvent evt) {
    	//GEN-FIRST:event_loadCaseFileButtonActionPerformed
        
        if(caseFileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION){
            caseFileTextPane.setText(caseFileChooser.getSelectedFile()
                    .getName());
            loadCaseFile();
        }
    }//GEN-LAST:event_loadCaseFileButtonActionPerformed
    
    private void loadCaseFile(){
    	String path = caseFileChooser.getSelectedFile().getAbsolutePath();
        if ((path != null) && (!path.equals(""))){ 
            CaseDatabaseReader reader = DatabaseReaderFactory.getReader (FilenameUtils.getExtension (path)); 
            if(reader == null){
            	JOptionPane.showMessageDialog(
    					null, learningStringResource.getString("Learning.IncorrectCaseDatabaseFileFormat"),  
    					stringResource.getString("ErrorWindow.Title.Label"), 
    					JOptionPane.ERROR_MESSAGE);
                caseFileChooser.setSelectedFile(null);
                caseFileTextPane.setText(null);
                learnButton.setEnabled(false);
                allVariablesRadioButton.setEnabled(false);
                selectedVariablesRadioButton.setEnabled(false);
                modelNetVariablesRadioButton.setEnabled(false);
                selectDeselectCheckBox.setEnabled(false);
            }
            else{
                directoryPath = caseFileChooser.getSelectedFile().
                        getParent();
                sourcePath = caseFileChooser.getSelectedFile().
                        getAbsolutePath();
                try {
                    //Load the database
                    if (sourcePath != null) {
                        CaseDatabase database = reader.load(sourcePath);
                        cases = database.getCases ();
                        probNet = database.getProbNet ();
                        oldProbNet = probNet.copy();
                        oldProbNet.additionalProperties = probNet.additionalProperties;
                        setVariables();
                        learnButton.setEnabled(true);
                        savePreprocessButton.setEnabled(true);
                        if (modelNet == null)
                        	allVariablesRadioButton.setSelected(true);
                        for (Component comp : varSelectionPanel.getComponents()){
                            ((JCheckBox) comp).setSelected(true);
                            ((JCheckBox) comp).setEnabled(false);
                        }
                        numIntervalsCheckBox.setSelected(false);
                        numIntervalsSpinner.setEnabled(false);
                        discretizeComboBox.setSelectedIndex(0);
                        ausentValuesComboBox.setSelectedIndex(0);
                        modelNetFileChooser.setSelectedFile(null);
                        modelNetTextPane.setText(null);
                        useNodesModelNet.setEnabled(false);
                        addLinkModelNet.setEnabled(false);
                        deleteLinksModelNet.setEnabled(false);
                        invertLinksModelNet.setEnabled(false);
                        useNodesModelNet.setSelected(false);
                        addLinkModelNet.setSelected(false);
                        deleteLinksModelNet.setSelected(false);
                        invertLinksModelNet.setSelected(false);
                        modelNetVariablesRadioButton.setEnabled(false);
                        allVariablesRadioButton.setSelected(true);
                        noModelNetRadioButton.setSelected(true);
                        modelNet = null;
                    }
                } catch (InvalidStateException ex) {
                    Logger.getLogger(LearningGUI.class.getName()).log
                            (Level.SEVERE, null, ex);
                } catch (IOException ex) {
                    Logger.getLogger(LearningGUI.class.getName()).log
                            (Level.SEVERE, null, ex);
                }                 
            }
        }
        else
            learnButton.setEnabled(false);
    }

    private void loadModelNetButtonActionPerformed(
    		java.awt.event.ActionEvent evt){
    	//GEN-FIRST:event_loadModelNetButtonActionPerformed
        if(fromFileRadioButton.isSelected()){
        	
        	requestNetworkFileToOpen();
        	
            if(fileName != null){
                if(!isGoodNetFormat(fileName)){
                	JOptionPane.showMessageDialog(
        					null, learningStringResource.getString("Learning.IncorrectFileFormat"), 
        					stringResource.getString("ErrorWindow.Title.Label"), 
        					JOptionPane.ERROR_MESSAGE);
                    modelNetFileChooser.setSelectedFile(null);
                    modelNetTextPane.setText(null);
                    useNodesModelNet.setEnabled(false);
                    addLinkModelNet.setEnabled(false);
                    deleteLinksModelNet.setEnabled(false);
                    invertLinksModelNet.setEnabled(false);
                    modelNet = null;
                }
                else{
                	try{
                		modelNetTextPane.setText(fileName);
                		modelNet = NetsIO.openNetworkFile(filePath);
                        useNodesModelNet.setEnabled(true);
                        addLinkModelNet.setEnabled(true);
                        deleteLinksModelNet.setEnabled(true);
                        invertLinksModelNet.setEnabled(true);
                        modelNetVariablesRadioButton.setEnabled(true);
                        modelNetVariablesRadioButton.setSelected(true);
                        for (Component comp : varSelectionPanel.
                                getComponents()){
                            if (modelNet.getProbNode(((JCheckBox) comp).
                                    getText()) != null)
                                ((JCheckBox) comp).setSelected(true);
                            else
                                ((JCheckBox) comp).setSelected(false);
                            ((JCheckBox) comp).setEnabled(false);
                        }
                	} catch (Exception e){
                		JOptionPane.showMessageDialog(
    							null, learningStringResource.getString("Learning.UnableToLoadModelNet"), 
    							stringResource.
    								getString("ErrorWindow.Title.Label"), 
    							JOptionPane.ERROR_MESSAGE);
                		e.printStackTrace();
                	}
                }  
            }
        }
    }//GEN-LAST:event_loadModelNetButtonActionPerformed
    
    /**
	 * It asks the user to choose a file by means of a open-file dialog box.
	 * 
	 * @return complete path of the file, or null if the user selects cancel.
	 */
	private String requestNetworkFileToOpen() {

		FileChooser fileChooser = new FileChooser();

		fileChooser.setDialogTitle( stringResource
			.getString( "OpenNetwork.Title.Label" ) ); 
		File currentDirectory =
			new File( OpenMarkovPreferences.get(
				OpenMarkovPreferences.LAST_OPEN_DIRECTORY,
				OpenMarkovPreferences.OPENMARKOV_DIRECTORIES, "." ) ); 
		fileChooser.setCurrentDirectory( currentDirectory );
		fileChooser.setFileFilter(new FileFilterPGMX());
		filePath =
			(fileChooser.showOpenDialog(this.parent) == JFileChooser.APPROVE_OPTION)
				? fileChooser.getSelectedFile().getAbsolutePath() : null;
				
		directoryPath = fileChooser.getSelectedFile().getParent();
		fileName = fileChooser.getSelectedFile().getName();

		return filePath;

	}

    private void discretizeComboBoxActionPerformed(
    		java.awt.event.ActionEvent evt) {
    	//GEN-FIRST:event_discretizeComboBoxActionPerformed
        int i = 0;
        String selected = (String) discretizeComboBox.getSelectedItem();
        
        for( Component component : discretizePanel.getComponents() ){
            if (Discretization.isNumeric[i]){
                if (selected.equals(Discretization.defaultOption))
                    ((JComboBox) component).setEnabled(true);
                else{
                    ((JComboBox) component).setSelectedItem(selected);
                    ((JComboBox) component).setEnabled(false);
                }
            }
            i++;
        }
    }//GEN-LAST:event_discretizeComboBoxActionPerformed

    private void savePreprocessButtonActionPerformed(
    		java.awt.event.ActionEvent evt) {
    	//GEN-FIRST:event_savePreprocessButtonActionPerformed
        if(savePreprocessFileChooser.showSaveDialog(this) ==
                JFileChooser.APPROVE_OPTION){
        
            String path = savePreprocessFileChooser.getSelectedFile().
                    getAbsolutePath();
            if ((path != null) && (!path.equals(""))){ 
                CaseDatabaseWriter writer = DatabaseWriterFactory.getWriter (FilenameUtils.getExtension (path));
                if(writer == null){
                	JOptionPane.showMessageDialog(
        					null, learningStringResource.getString("Learning.IncorrectCaseDatabaseFileFormat"),  
        					stringResource.getString("ErrorWindow.Title.Label"), 
        					JOptionPane.ERROR_MESSAGE);
                }
                else{
                    directoryPath = savePreprocessFileChooser.getSelectedFile().
                            getParent();
                    try {
                        probNet = oldProbNet.copy();
                        probNet.additionalProperties = oldProbNet.additionalProperties;
                        probNet = AbsentValues.preprocess(getSelectedVariables()
                                , selectedPreprocessOptions, probNet,
                                cases);
                        if (probNet == null) {
                        	JOptionPane.showMessageDialog(
                					null, learningStringResource.getString("Learning.MustChooseVariables"), 
                					stringResource.getString(
                							"ErrorWindow.Title.Label"), 
                					JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                        cases = AbsentValues.getNewCases();

                        probNet = Discretization.discretize(
                                getSelectedVariables(),
                                selectedDiscretizeOptions,
                                selectedPreprocessOptions, selectedNumIntervals,
                                probNet, cases, modelNet);

                        cases = Discretization.getCases();
                        
                        writer.save(path, new CaseDatabase(probNet, cases));
                    } catch (Exception ex) {
                        Logger.getLogger(LearningGUI.class.getName()).log(
                                Level.SEVERE, null, ex);
                    }
                }  
            }
        }
        }//GEN-LAST:event_savePreprocessButtonActionPerformed

        private void cancelButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cancelButtonActionPerformed
            this.setVisible(false);
        }//GEN-LAST:event_cancelButtonActionPerformed

        private void learnButtonActionPerformed(java.awt.event.ActionEvent evt){//GEN-FIRST:event_learnButtonActionPerformed
            ModelNetUse modelNetUse = new ModelNetUse();
            
            try {
                if ((sourcePath == null) || (sourcePath.equals ("")))
                {
                    JOptionPane.showMessageDialog (null,
                                                   learningStringResource.getString ("Learning.MustLoadACaseDatabase"),
                                                   stringResource.getString ("ErrorWindow.Title.Label"),
                                                   JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                probNet = oldProbNet.copy();
                
                probNet.additionalProperties = oldProbNet.additionalProperties;
                try{
	                probNet = AbsentValues.preprocess(getSelectedVariables(),
	                        selectedPreprocessOptions, probNet, cases);
                    if (probNet == null)
                    {
                        JOptionPane.showMessageDialog (null,
                                                       learningStringResource.getString ("Learning.MustChooseVariables"),
                                                       stringResource.getString ("ErrorWindow.Title.Label"),
                                                       JOptionPane.ERROR_MESSAGE);
                        return;
                    }
	                cases = AbsentValues.getNewCases();
	                
	                probNet = Discretization.discretize(getSelectedVariables(),
	                        selectedDiscretizeOptions, selectedPreprocessOptions,
	                        selectedNumIntervals, probNet, cases, modelNet);
	                
	                cases = Discretization.getCases();
                } catch (Exception e){
                	JOptionPane.showMessageDialog(
							null, learningStringResource.getString("Learning.ErrorPreprocessing"), 
							stringResource.
								getString("ErrorWindow.Title.Label"), 
							JOptionPane.ERROR_MESSAGE);
            		e.printStackTrace();
            	}
                
                if(useNodesModelNet.isEnabled() == true){
                    modelNetUse = new ModelNetUse( true,
                                                   useNodesModelNet.isSelected(),
                                                   addLinkModelNet.isSelected(),
                                                   deleteLinksModelNet.isSelected(),
                                                   invertLinksModelNet.isSelected());
                }
                
                /* force BNConstraint */
                try
                {
                    probNet.setNetworkType (BayesianNetworkType.getUniqueInstance ());
                }
                catch (ConstraintViolationException ex)
                {
                }
                //TODO Make this dynamic
                probNet.copyNodePositionsFromModelNet(modelNet);
                //Initialize learningManager
                LearningManager learningManager = new LearningManager (
                                                                   probNet,
                                                                   cases,
                                                                   (String) algorithmComboBox.getSelectedItem (),
                                                                   optionsGUI.getParameters(),
                                                                   modelNet,
                                                                   modelNetUse);                
                if (automaticLearningRadioButton.isSelected()){
                    /* Get current time */
                    long start = System.currentTimeMillis();
                    learningManager.learn();
                    /* Get elapsed time in milliseconds */
                    long elapsedTimeMillis = System.currentTimeMillis() - start;
                            
                    System.out.print(learningStringResource.getString("Learning.LearningFinished")  
                           + calculateTime(elapsedTimeMillis) + "\n"); 
                }
                else{
                    // INTERACTIVE LEARNING
                	InteractiveLearningGUI interactiveLearningGUI = new InteractiveLearningGUI(this.parent, false, learningManager);
                	interactiveLearningGUI.setVisible(true);
                }
                setProperName();

                //Changed by mpalacios
        		//ProbNet gNetwork = new Network(probNet);
                NetworkPanel networkPanel =  MainPanel.getUniqueInstance()
                    .getMainPanelListenerAssistant().createNewFrame2(probNet);
                probNet.getPNESupport().addUndoableEditListener(networkPanel);
                this.setVisible(false);
            } catch (Exception e) {
            	JOptionPane.showMessageDialog(
						null, learningStringResource.getString("Learning.Error") + e.getLocalizedMessage (), 
						stringResource.
							getString("ErrorWindow.Title.Label"), 
						JOptionPane.ERROR_MESSAGE);
				e.printStackTrace();
			} 
        }//GEN-LAST:event_learnButtonActionPerformed
        
        /* This function gives a proper name to the learned net.
         * It avoids repeating names of other opened networks in OpenMarkov.
         */
        private void setProperName(){
        	String name = sourcePath.substring(sourcePath.lastIndexOf('\\') + 1,
                    sourcePath.lastIndexOf('.')) + learningStringResource.getString("Learning.NetSuffix"); 
        	probNet.setName(name);
        }
        
        private void numIntervalsCheckBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_numIntervalsCheckBoxActionPerformed
            int i = 0;
            
            if (numIntervalsCheckBox.isSelected()){
                numIntervalsSpinner.setEnabled(true);
                Integer selected = (Integer) numIntervalsSpinner.getValue();

                for( Component component : numIntervalsPanel.getComponents() ){
                    ((JSpinner) component).setValue(selected);
                    ((JSpinner) component).setEnabled(false);
                }
            }
            else{
                numIntervalsSpinner.setEnabled(false);
                for( Component component : numIntervalsPanel.getComponents() ){
                    if(isNumeric[i])
                        ((JSpinner) component).setEnabled(true);
                    i++;
                }
            }
}//GEN-LAST:event_numIntervalsCheckBoxActionPerformed

        private void numIntervalsSpinnerStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_numIntervalsSpinnerStateChanged
            Integer selected = (Integer) numIntervalsSpinner.getValue();

            for( Component component : numIntervalsPanel.getComponents() ){
                ((JSpinner) component).setValue(selected);
            }
        }//GEN-LAST:event_numIntervalsSpinnerStateChanged

        private void resetButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_resetButtonActionPerformed
            sourcePath = null;
            probNet = null;
            modelNet = null;
            caseFileTextPane.setText(null);
            modelNetTextPane.setText(null);
            noModelNetRadioButton.setEnabled(true);
            resetVariablePanel();
        }//GEN-LAST:event_resetButtonActionPerformed

        private void noModelNetRadioButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_noModelNetRadioButtonActionPerformed
            modelNet = null;
            modelNetTextPane.setText(null);
            loadModelNetButton.setEnabled(false);
            useNodesModelNet.setEnabled(false);
            addLinkModelNet.setEnabled(false);
            deleteLinksModelNet.setEnabled(false);
            invertLinksModelNet.setEnabled(false); 
            allVariablesRadioButton.setSelected(true);
        }//GEN-LAST:event_noModelNetRadioButtonActionPerformed

        private void fromOpenMarkovRadioButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_fromOpenMarkovRadioButtonActionPerformed
            try{
                NetworkPanel networkPanel = MainPanel.getUniqueInstance().
                        getMainPanelListenerAssistant().
                        getCurrentNetworkPanel();
                    //changed by mpalacios                     
                    //modelNet = networkPanel.getNetwork().getProbNet().copy();
                    modelNet = networkPanel.getProbNet();
            } catch (Exception e){
                noModelNetRadioButton.setSelected(true);
                JOptionPane.showMessageDialog(
    					null, learningStringResource.getString("Learning.NoOpenNet"), 
    					stringResource.getString("ErrorWindow.Title.Label"), 
    					JOptionPane.ERROR_MESSAGE);
                return;
            }
            modelNetVariablesRadioButton.setSelected(true);
            modelNetTextPane.setText(null);
            loadModelNetButton.setEnabled(false);
            useNodesModelNet.setEnabled(true);
            addLinkModelNet.setEnabled(true);
            deleteLinksModelNet.setEnabled(true);
            invertLinksModelNet.setEnabled(true);
            
            for (Component comp : varSelectionPanel.getComponents()){
                try {
					modelNet.getProbNode(((JCheckBox) comp).getText());
					((JCheckBox) comp).setSelected(true);
				} catch (ProbNodeNotFoundException e) {
				    ((JCheckBox) comp).setSelected(false);
				}
                ((JCheckBox) comp).setEnabled(false);
            }
        }//GEN-LAST:event_fromOpenMarkovRadioButtonActionPerformed

        private void fromFileRadioButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_fromFileRadioButtonActionPerformed
            loadModelNetButton.setEnabled(true);
        }//GEN-LAST:event_fromFileRadioButtonActionPerformed

        private void allVariablesRadioButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_allVariablesRadioButtonActionPerformed
            selectDeselectCheckBox.setSelected(false);
            selectDeselectCheckBox.setEnabled(false);
            for (Component comp : varSelectionPanel.getComponents()){
                ((JCheckBox) comp).setSelected(true);
                ((JCheckBox) comp).setEnabled(false);
            }
        }//GEN-LAST:event_allVariablesRadioButtonActionPerformed

        private void selectedVariablesRadioButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_selectedVariablesRadioButtonActionPerformed
            selectDeselectCheckBox.setEnabled(true);
            for (Component comp : varSelectionPanel.getComponents()){
                ((JCheckBox) comp).setSelected(false);
                ((JCheckBox) comp).setEnabled(true);
            }
        }//GEN-LAST:event_selectedVariablesRadioButtonActionPerformed

        private void modelNetVariablesRadioButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_modelNetVariablesRadioButtonActionPerformed
            if (modelNet == null){
            	JOptionPane.showMessageDialog(
						null, learningStringResource.getString("Learning.NoModelNet"), 
						stringResource.
							getString("ErrorWindow.Title.Label"), 
						JOptionPane.ERROR_MESSAGE);
                allVariablesRadioButton.setSelected(true);
                return;
            }

            selectDeselectCheckBox.setSelected(false);
            selectDeselectCheckBox.setEnabled(false);

            for (Component comp : varSelectionPanel.getComponents()) {
                try {
                    modelNet.getProbNode(((JCheckBox) comp).getText());
                        ((JCheckBox) comp).setSelected(true);
                } catch (ProbNodeNotFoundException e) {
                    ((JCheckBox) comp).setSelected(false);
                }
                ((JCheckBox) comp).setEnabled(false);
            }
        }//GEN-LAST:event_modelNetVariablesRadioButtonActionPerformed

        private void useNodesModelNetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_useNodesModelNetActionPerformed
            if (useNodesModelNet.isSelected()){
                addLinkModelNet.setEnabled(false);
                deleteLinksModelNet.setEnabled(false);
                invertLinksModelNet.setEnabled(false);
            }
            else {
                addLinkModelNet.setEnabled(true);
                deleteLinksModelNet.setEnabled(true);
                invertLinksModelNet.setEnabled(true);
            }
        }//GEN-LAST:event_useNodesModelNetActionPerformed

        private void selectDeselectCheckBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_selectDeselectCheckBoxActionPerformed
            boolean value = selectDeselectCheckBox.isSelected();
            for (Component comp : varSelectionPanel.getComponents()){
                ((JCheckBox) comp).setSelected(value);
            }

        }//GEN-LAST:event_selectDeselectCheckBoxActionPerformed

private void optionsButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_optionsButtonActionPerformed
        String selectedAlgorithm = (String) algorithmComboBox.getSelectedItem ();
        optionsGUI = algorithmConfigurationManager.getByName (selectedAlgorithm);
        optionsGUI.setVisible (true);
        optionsTextArea.setText (optionsGUI.getDescription ());
    }//GEN-LAST:event_optionsButtonActionPerformed

private void algorithmComboBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_algorithmComboBoxActionPerformed
    String selectedAlgorithm = (String) algorithmComboBox.getSelectedItem();
    optionsGUI = algorithmConfigurationManager.getByName (selectedAlgorithm);
    optionsTextArea.setText (optionsGUI.getDescription ());
//    TODO: Make Dynamic
//    if (selectedAlgorithm.equals(LearningManager.algorithms[0])){
//        optionsTextArea.setText(HillClimbingOptionsGUI.
//                    getUniqueInstance(parent).getDescription());
//    }
//    else if (selectedAlgorithm.equals(LearningManager.algorithms[1])){
//        optionsTextArea.setText(PCOptionsGUI.getUniqueInstance(parent).
//                    getDescription());
//    }
}//GEN-LAST:event_algorithmComboBoxActionPerformed
    
    private void resetVariablePanel(){
        discretizeComboBox.setSelectedIndex(0);
        ausentValuesComboBox.setSelectedIndex(0);
        numIntervalsCheckBox.setSelected(false);
        allVariablesRadioButton.setSelected(true);
        numIntervalsSpinner.setValue(new Integer(2));
        numIntervalsSpinner.setEnabled(false);
        varSelectionPanel.removeAll();
        ausentValuesPanel.removeAll();
        discretizePanel.removeAll();
        numIntervalsPanel.removeAll();
    }
    
    private void setVariables(){
        varSelectionPanel.removeAll();
        ausentValuesPanel.removeAll();
        discretizePanel.removeAll();
        numIntervalsPanel.removeAll();
        int i = 0;
        
        allVariablesRadioButton.setEnabled(true);
        selectedVariablesRadioButton.setEnabled(true);
        
        for (Component comp : varSelectionPanel.getComponents()){
                try {
					modelNet.getProbNode(((JCheckBox) comp).getText());
				    ((JCheckBox) comp).setSelected(true);
				} catch (ProbNodeNotFoundException e) {
				    ((JCheckBox) comp).setSelected(false);
				}
                ((JCheckBox) comp).setEnabled(false);
            }
        
        isNumeric = Discretization.numericAttributes(probNet);
        for(Variable var : probNet.getVariables(NodeType.CHANCE)){
            JComboBox opcionesPreprocesado = new JComboBox(new javax.swing.
                    DefaultComboBoxModel(AbsentValues.getOptions()));
            JCheckBox varSelect = new JCheckBox(var.getName());
            varSelect.setPreferredSize(new Dimension(100,16));
            JComboBox discretizeOptions = new JComboBox(new javax.swing.
                    DefaultComboBoxModel(Discretization.getOptions()));
            JSpinner numIntervals = new JSpinner(new SpinnerNumberModel(2,
                    2,20,1)); 
            numIntervals.setPreferredSize(new Dimension(100,16));
            if(isNumeric[i] == false){
                discretizeOptions.setEnabled(false);
                numIntervals.setEnabled(false);
            }
            /* If there is a model net and the variable is in the model net
             * and is discretized, then the default option should be 'As in model'*/
           if (modelNet != null) {
            	try {
					VariableType variableTypeInModel = modelNet.getProbNode(
							var.getName()).getVariable().getVariableType();
					if (variableTypeInModel == VariableType.DISCRETIZED) {
						discretizeOptions
							.setSelectedIndex(Discretization.MODELNET);
					}
				} catch (ProbNodeNotFoundException e) {
				}
            }
            
            varSelectionPanel.add(varSelect);
            ausentValuesPanel.add(opcionesPreprocesado);
            discretizePanel.add(discretizeOptions); 
            numIntervalsPanel.add(numIntervals);
            i++;
        }
        varSelectionPanel.revalidate();
        ausentValuesPanel.revalidate();
        discretizePanel.revalidate();
        numIntervalsPanel.revalidate();
    }
    
    private ArrayList<Variable> getSelectedVariables() {
        ArrayList<Variable> variables = new ArrayList<Variable>();
        int i=0;
        selectedPreprocessOptions.clear();
        selectedDiscretizeOptions.clear();
        selectedNumIntervals.clear();
        
        for (Component comp : varSelectionPanel.getComponents()) {
            if (((JCheckBox) comp).isSelected()) {
                try {
					variables.add(probNet.getProbNode(((JCheckBox) comp)
					        .getText()).getVariable());
				} catch (ProbNodeNotFoundException e) {
					e.printStackTrace();
				}
                selectedPreprocessOptions.add(prepOptions.indexOf(
                        ((JComboBox)ausentValuesPanel.getComponents()[i]).
                        getSelectedItem()));
                selectedDiscretizeOptions.add(discretOptions.indexOf(
                        ((JComboBox)discretizePanel.getComponents()[i]).
                        getSelectedItem()));
                selectedNumIntervals.add((Integer)(((JSpinner) 
                        numIntervalsPanel.getComponents()[i]).getValue()));
            }
            i++;
        }
        return variables;
    }
    
    private static boolean isGoodNetFormat(String path){
        if (isELV(path) || isXML(path) || isPGMX(path))
            return true;
        return false;
    }
    
    private static boolean isELV(String path){
        String extension = ""; 
        int i = path.lastIndexOf('.');

        if ((i > 0) && (i < (path.length() - 1))) {
            extension = path.substring(i + 1).toLowerCase();
        }
        
        if (extension.equals("elv")) 
            return true;
        return false;
    }
     
    private static boolean isXML(String path){
        String extension = ""; 
        int i = path.lastIndexOf('.');

        if ((i > 0) && (i < (path.length() - 1))) {
            extension = path.substring(i + 1).toLowerCase();
        }
        
        if (extension.equals("xml")) 
            return true;
        return false;
    }
    
    private static boolean isPGMX(String path){
        String extension = ""; 
        int i = path.lastIndexOf('.');

        if ((i > 0) && (i < (path.length() - 1))) {
            extension = path.substring(i + 1).toLowerCase();
        }
        
        if (extension.equals("pgmx")) 
            return true;
        return false;
    }
    
    /**This function returns a <code>String</code> that represents the given 
     * elapsed time in the format: minutes' seconds'' milliseconds ms.
     * 
     * @param elapsedTimeMillis long with the elapsed time.
     * @return <code>String</code> that represents the given time.
     */
    private static String calculateTime(long elapsedTimeMillis){
        
        StringBuffer timeString = new StringBuffer();
        int minutes, seconds;
        
        minutes = (int) (elapsedTimeMillis / 60000);
        elapsedTimeMillis -= minutes * 60000;
        seconds = (int) (elapsedTimeMillis / 1000);
        elapsedTimeMillis -= seconds * 1000;
        
        timeString.append(minutes + "' " + seconds + "\" " + elapsedTimeMillis   
                + " ms."); 
        
        return timeString.toString();
    }    
    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel AlgorithmLabel;
    private javax.swing.JRadioButton InteractiveLearningRadioButton;
    private javax.swing.ButtonGroup LearningTypeButtonGroup;
    private javax.swing.JCheckBox addLinkModelNet;
    private javax.swing.JComboBox algorithmComboBox;
    private javax.swing.JRadioButton allVariablesRadioButton;
    private javax.swing.JComboBox ausentValuesComboBox;
    private javax.swing.JPanel ausentValuesPanel;
    private javax.swing.JRadioButton automaticLearningRadioButton;
    private javax.swing.JButton cancelButton;
    private javax.swing.JFileChooser caseFileChooser;
    private javax.swing.JTextPane caseFileTextPane;
    private javax.swing.JCheckBox deleteLinksModelNet;
    private javax.swing.JComboBox discretizeComboBox;
    private javax.swing.JPanel discretizePanel;
    private javax.swing.JRadioButton fromFileRadioButton;
    private javax.swing.JRadioButton fromOpenMarkovRadioButton;
    private javax.swing.JPanel generalPanel;
    private javax.swing.JTabbedPane generalTabbedPane;
    private javax.swing.JCheckBox invertLinksModelNet;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JButton learnButton;
    private javax.swing.JButton loadCaseFileButton;
    private javax.swing.JButton loadModelNetButton;
    private javax.swing.ButtonGroup modelNetButtonGroup;
    private javax.swing.JFileChooser modelNetFileChooser;
    private javax.swing.JPanel modelNetPanel;
    private javax.swing.JTextPane modelNetTextPane;
    private javax.swing.JRadioButton modelNetVariablesRadioButton;
    private javax.swing.JRadioButton noModelNetRadioButton;
    private javax.swing.JCheckBox numIntervalsCheckBox;
    private javax.swing.JPanel numIntervalsPanel;
    private javax.swing.JSpinner numIntervalsSpinner;
    private javax.swing.JButton optionsButton;
    private javax.swing.JTextArea optionsTextArea;
    private javax.swing.JButton resetButton;
    private javax.swing.JButton savePreprocessButton;
    private javax.swing.JFileChooser savePreprocessFileChooser;
    private javax.swing.JCheckBox selectDeselectCheckBox;
    private javax.swing.JRadioButton selectedVariablesRadioButton;
    private javax.swing.JPanel showVariablesPanel;
    private javax.swing.JCheckBox useNodesModelNet;
    private javax.swing.JPanel varSelectionPanel;
    private javax.swing.ButtonGroup variablesButtonGroup;
    private javax.swing.JPanel variablesPanel;
    // End of variables declaration//GEN-END:variables
    
}
