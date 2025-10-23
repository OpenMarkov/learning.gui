/*
 * Copyright (c) CISIAD, UNED, Spain,  2019. Licensed under the GPLv3 licence
 * Unless required by applicable law or agreed to in writing,
 * this code is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OF ANY KIND.
 */

/*
 * LearningGUI.java
 *
 * Created on 5 de junio de 2008, 19:59
 */

package org.openmarkov.learning.gui;

import org.apache.commons.io.FilenameUtils;
import org.openmarkov.core.exception.*;
import org.openmarkov.core.io.database.CaseDatabase;
import org.openmarkov.core.io.database.CaseDatabaseReader;
import org.openmarkov.core.io.database.CaseDatabaseWriter;
import org.openmarkov.core.io.database.plugin.CaseDatabaseManager;
import org.openmarkov.core.io.exception.NoReaderForExtension;
import org.openmarkov.core.io.exception.NoWriterForExtensionException;
import org.openmarkov.core.io.format.annotation.NoReaderForFileException;
import org.openmarkov.core.localize.StringDatabase;
import org.openmarkov.core.model.network.Node;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.Variable;
import org.openmarkov.core.model.network.VariableType;
import org.openmarkov.gui.dialog.io.DBReaderFileChooser;
import org.openmarkov.gui.dialog.io.DBWriterFileChooser;
import org.openmarkov.gui.dialog.io.NetsIO;
import org.openmarkov.gui.dialog.io.NetworkFileChooser;
import org.openmarkov.gui.exception.CorruptNetworkFile;
import org.openmarkov.gui.exception.NotEnoughtMemoryException;
import org.openmarkov.gui.loader.element.OpenMarkovLogoIcon;
import org.openmarkov.gui.window.MainPanel;
import org.openmarkov.gui.window.edition.NetworkPanel;
import org.openmarkov.gui.window.mdi.MDI;
import org.openmarkov.learning.core.LearningManager;
import org.openmarkov.learning.core.algorithm.LearningAlgorithm;
import org.openmarkov.learning.core.exception.EmptyModelNetException;
import org.openmarkov.learning.core.exception.UnobservedVariablesException;
import org.openmarkov.learning.core.preprocess.Discretization;
import org.openmarkov.learning.core.preprocess.FilterDatabase;
import org.openmarkov.learning.core.preprocess.MissingValues;
import org.openmarkov.learning.core.util.ModelNetUse;
import org.openmarkov.learning.exception.FormatNotSupportedException;
import org.openmarkov.learning.exception.LearningException;
import org.openmarkov.learning.gui.interactive.InteractiveLearningDialog;
import org.xml.sax.SAXException;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.geom.Point2D;
import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * GUI to the learning option
 *
 * @author joliva
 * @author manuel
 * @author fjdiez
 * @author ibermejo
 * @version 1.1
 * @since OpenMarkov 1.0
 */
@SuppressWarnings("serial") public class LearningDialog extends JDialog {
    
    private static String databasePath = null;
    private static String databaseName = null;
    private static JCheckBox addLinkModelNet;
    private static JRadioButton allVariablesRadioButton;
    private static JButton cancelButton;
    private static JFileChooser databaseFileChooser;
    private static JTextPane caseFileTextPane;
    private static JCheckBox deleteLinksModelNet;
    private static JComboBox<String> discretizeComboBox;
    private static JComboBox<String> variableListCombobox;
    private static JPanel discretizePanel;
    private static JRadioButton fromFileRadioButton;
    private static JRadioButton fromOpenMarkovRadioButton;
    private static JCheckBox invertLinksModelNet;
    private static JLabel jLabel10;
    private static JButton learnButton;
    private static JButton loadModelNetButton;
    private static JComboBox<String> missingValuesComboBox;
    private static JPanel missingValuesPanel;
    private static NetworkFileChooser modelNetFileChooser;
    private static JTextPane modelNetTextPane;
    private static JRadioButton modelNetVariablesRadioButton;
    private static JRadioButton noModelNetRadioButton;
    private static JCheckBox numIntervalsCheckBox;
    private static JPanel numIntervalsPanel;
    private static JSpinner numIntervalsSpinner;
    private static JButton resetButton;
    private static JButton savePreprocessButton;
    private static JFileChooser savePreprocessFileChooser;
    private static JCheckBox selectDeselectCheckBox;
    private static JRadioButton selectedVariablesRadioButton;
    private static JPanel varSelectionPanel;
    /**
     * String database
     */
    protected StringDatabase stringDatabase = StringDatabase.getUniqueInstance();
    private CaseDatabase database;
    private ProbNet modelNet;
    private boolean[] isNumeric;
    private JFrame parent;
    private AlgorithmConfigurationManager algorithmConfigurationManager;
    private CaseDatabaseManager caseDbManager;
    private AlgorithmParametersDialog optionsGUI;
    private String selectedAlgorithm;
    private String selectedClassVariable;
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JLabel AlgorithmLabel;
    private JLabel classVariableLabel;
    private JRadioButton InteractiveLearningRadioButton;
    private ButtonGroup LearningTypeButtonGroup;
    private JComboBox<String> algorithmComboBox;
    private JRadioButton automaticLearningRadioButton;
    private ButtonGroup algorithmTypeGroup;
    private JRadioButton generativeAlgorithmType;
    private JRadioButton discriminativeAlgorithmType;
    private JPanel generalPanel;
    private JTabbedPane generalTabbedPane;
    private JLabel jLabel1;
    private JLabel jLabel2;
    private JLabel jLabel3;
    private JLabel jLabel4;
    private JLabel jLabel5;
    private JLabel jLabel6;
    private JLabel jLabel8;
    private JLabel jLabel9;
    private JPanel jPanel1;
    private JPanel jPanel2;
    private JPanel jPanel3;
    private JPanel jPanel4;
    private JPanel jPanel5;
    private JPanel jPanel6;
    private JPanel jPanel7;
    private JScrollPane jScrollPane1;
    private JScrollPane jScrollPane2;
    private JScrollPane jScrollPane3;
    private JScrollPane jScrollPane4;
    private JCheckBox useNodePositionsCheckBox;
    private JButton loadCaseFileButton;
    private ButtonGroup modelNetButtonGroup;
    private JPanel modelNetPanel;
    private JPanel discriminativeNetPanel;
    private JButton optionsButton;
    private JTextArea optionsTextArea;
    private JPanel showVariablesPanel;
    private JCheckBox startFromModelNetCheckBox;
    private ButtonGroup variablesButtonGroup;
    private JPanel variablesPanel;
    
    /**
     * Constructor for LearningGUI.
     *
     * @param parent
     */
    public LearningDialog(JFrame parent) {
        super(parent, true);
        this.parent = parent;
        algorithmConfigurationManager = new AlgorithmConfigurationManager(parent);
        caseDbManager = new CaseDatabaseManager();
        initComponents();
        setIconImage(OpenMarkovLogoIcon.getUniqueInstance().getOpenMarkovLogoIconImage16());
        varSelectionPanel.setLayout(new GridLayout(0, 1, 0, 20));
        missingValuesPanel.setLayout(new GridLayout(0, 1, 0, 20));
        discretizePanel.setLayout(new GridLayout(0, 1, 0, 20));
        numIntervalsPanel.setLayout(new GridLayout(0, 1, 0, 20));
        setDefaultCloseOperation(HIDE_ON_CLOSE);
        setLocationRelativeTo(null);
        modelNetButtonGroup = new ButtonGroup();
        modelNetButtonGroup.add(fromFileRadioButton);
        modelNetButtonGroup.add(fromOpenMarkovRadioButton);
        modelNetButtonGroup.add(noModelNetRadioButton);
        variablesButtonGroup = new ButtonGroup();
        variablesButtonGroup.add(allVariablesRadioButton);
        variablesButtonGroup.add(selectedVariablesRadioButton);
        variablesButtonGroup.add(modelNetVariablesRadioButton);
        fromOpenMarkovRadioButton.setEnabled(MainPanel.getUniqueInstance().
                                                      getMainPanelListenerAssistant().
                                                      getCurrentNetworkPanel() != null);
        modelNetVariablesRadioButton.setEnabled(modelNet != null);
        resetCaseDatabaseFile();
        /*
        if (databasePath != null) {
            try {
                caseFileTextPane.setText(databaseName);
                loadCaseFile(databasePath);
            } catch (IOException | EmptyDatabaseException | ParsingSourceException | NoWriterForExtensionException |
                     RuntimeException e) {
                //Ignored on purpose.
                //If you were to throw this exception, then the Learning tool wouldn't be able to load at all if
                //a previous corrupted database was open.
            }
        }
        */
    }
    
    
    private static final List<String> ALLOWED_NET_FORMATS = List.of("pgmx", "xml", "elv");
    
    /**
     * @param path
     *
     * @return whether a file format is supported or not
     */
    private static boolean isSupportedNetFormat(String path) {
        var fileExtension = FilenameUtils.getExtension(path);
        return ALLOWED_NET_FORMATS.contains(fileExtension);
    }
    
    /**
     * This function returns a {@code String} that represents the given
     * elapsed time in the format: minutes' seconds'' milliseconds ms.
     *
     * @param elapsedTimeMillis long with the elapsed time.
     *
     * @return {@code String} that represents the given time.
     */
    private static String calculateTime(long elapsedTimeMillis) {
        
        StringBuilder timeString = new StringBuilder();
        
        int minutes = (int) (elapsedTimeMillis / 60000);
        elapsedTimeMillis -= minutes * 60000L;
        int seconds = (int) (elapsedTimeMillis / 1000);
        elapsedTimeMillis -= seconds * 1000L;
        
        timeString.append(minutes + "' " + seconds + "\" " + elapsedTimeMillis + " ms.");
        
        return timeString.toString();
    }
    
    //TODO: These FileChoosers can replace those in the initComponents method to improve perfomance,
    // but first, it is needed to study if they won't alter the current behaviour.
    static final DBReaderFileChooser COMMON_DB_READER_CHOOSER = new DBReaderFileChooser(true);
    static final DBWriterFileChooser COMMON_DB_WRITER_CHOOSER = new DBWriterFileChooser();
    static final NetworkFileChooser COMMON_NETWORK_FILE_CHOOSER = new NetworkFileChooser();
    
    /**
     * This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    // <editor-fold defaultstate="collapsed" desc="Generated Code">
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    @SuppressWarnings({"unchecked", "rawtypes"}) private void initComponents() {
        
        var now = Instant.now();
        databaseFileChooser = new DBReaderFileChooser(true); // COMMON_DB_READER_CHOOSER;
        modelNetFileChooser = new NetworkFileChooser(); // COMMON_NETWORK_FILE_CHOOSER;
        savePreprocessFileChooser = new DBWriterFileChooser(); // COMMON_DB_WRITER_CHOOSER;
        System.out.println(Duration.between(now, Instant.now()));
        modelNetButtonGroup = new ButtonGroup();
        variablesButtonGroup = new ButtonGroup();
        LearningTypeButtonGroup = new ButtonGroup();
        generalTabbedPane = new JTabbedPane();
        generalPanel = new JPanel();
        jPanel1 = new JPanel();
        jScrollPane2 = new JScrollPane();
        caseFileTextPane = new JTextPane();
        loadCaseFileButton = new JButton();
        jLabel1 = new JLabel();
        jPanel3 = new JPanel();
        AlgorithmLabel = new JLabel();
        classVariableLabel = new JLabel();
        algorithmComboBox = new JComboBox<String>();
        variableListCombobox = new JComboBox<String>();
        algorithmComboBox = new JComboBox<String>();
        jPanel6 = new JPanel();
        jScrollPane1 = new JScrollPane();
        optionsTextArea = new JTextArea();
        optionsButton = new JButton();
        jPanel7 = new JPanel();
        InteractiveLearningRadioButton = new JRadioButton();
        automaticLearningRadioButton = new JRadioButton();
        modelNetPanel = new JPanel();
        algorithmTypeGroup = new ButtonGroup();
        generativeAlgorithmType = new JRadioButton();
        discriminativeAlgorithmType = new JRadioButton();
        modelNetPanel = new JPanel();
        discriminativeNetPanel = new JPanel();
        jPanel2 = new JPanel();
        noModelNetRadioButton = new JRadioButton();
        fromFileRadioButton = new JRadioButton();
        fromOpenMarkovRadioButton = new JRadioButton();
        jScrollPane3 = new JScrollPane();
        modelNetTextPane = new JTextPane();
        jLabel2 = new JLabel();
        loadModelNetButton = new JButton();
        jPanel4 = new JPanel();
        addLinkModelNet = new JCheckBox();
        deleteLinksModelNet = new JCheckBox();
        invertLinksModelNet = new JCheckBox();
        useNodePositionsCheckBox = new JCheckBox();
        startFromModelNetCheckBox = new JCheckBox();
        variablesPanel = new JPanel();
        jScrollPane4 = new JScrollPane();
        showVariablesPanel = new JPanel();
        missingValuesPanel = new JPanel();
        discretizePanel = new JPanel();
        numIntervalsPanel = new JPanel();
        varSelectionPanel = new JPanel();
        missingValuesComboBox = new JComboBox<String>();
        jLabel6 = new JLabel();
        jLabel8 = new JLabel();
        discretizeComboBox = new JComboBox<String>();
        jLabel3 = new JLabel();
        jLabel4 = new JLabel();
        jLabel5 = new JLabel();
        jLabel9 = new JLabel();
        numIntervalsSpinner = new JSpinner(new SpinnerNumberModel(2, 2, 20, 1));
        jLabel10 = new JLabel();
        numIntervalsCheckBox = new JCheckBox();
        allVariablesRadioButton = new JRadioButton();
        selectedVariablesRadioButton = new JRadioButton();
        modelNetVariablesRadioButton = new JRadioButton();
        selectDeselectCheckBox = new JCheckBox();
        jPanel5 = new JPanel();
        learnButton = new JButton();
        cancelButton = new JButton();
        savePreprocessButton = new JButton();
        resetButton = new JButton();
        
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setTitle(stringDatabase.getString("Learning.Title"));
        jPanel1.setBorder(BorderFactory.createTitledBorder(stringDatabase.getString("Learning.CaseFile")));
        caseFileTextPane.setEditable(false);
        caseFileTextPane.setEnabled(false);
        jScrollPane2.setViewportView(caseFileTextPane);
        loadCaseFileButton.setText(stringDatabase.getString("Learning.Open"));
        loadCaseFileButton.addActionListener(evt -> {
            databaseFileChooser.setDialogTitle(stringDatabase.getString("Learning.OpenDatabase"));
            if (databaseFileChooser.showOpenDialog(LearningDialog.this) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            databasePath = databaseFileChooser.getSelectedFile().getAbsolutePath();
            databaseName = databaseFileChooser.getSelectedFile().getName();
            caseFileTextPane.setText(databaseName);
            try {
                loadCaseFile(databasePath);
            } catch (ParsingSourceException | NoWriterForExtensionException | IOException | EmptyDatabaseException e) {
                throw new UnrecoverableException(e);
            } finally {
                updateVariableListCombobox();
            }
        });
        
        jLabel1.setText(stringDatabase.getString("Learning.CaseFile"));
        
        org.jdesktop.layout.GroupLayout jPanel1Layout = new org.jdesktop.layout.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        
        jPanel1Layout.setHorizontalGroup(jPanel1Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                                      .add(jPanel1Layout.createSequentialGroup()
                                                                        .addContainerGap()
                                                                        .add(jLabel1, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE,
                                                                             org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                                        .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                                                                        .add(jScrollPane2, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 400,
                                                                             org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                                        .add(25, 25, 25)
                                                                        .add(loadCaseFileButton, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 90,
                                                                             org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                                        .addContainerGap(org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));
        jPanel1Layout.setVerticalGroup(jPanel1Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                                    .add(jPanel1Layout.createSequentialGroup().addContainerGap()
                                                                      .add(jPanel1Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                                                                        .add(jLabel1)
                                                                                        .add(jScrollPane2, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 22,
                                                                                             org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                                                        .add(25, 25, 25)
                                                                                        .add(loadCaseFileButton))
                                                                      .addContainerGap(org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));
        
        buildAlgorithmSelectionPanel();
        buildLearningTypePanel();
        
        
        jPanel2.setBorder(
                BorderFactory.createTitledBorder(stringDatabase.getString("Learning.ChooseModelNet")));
        
        noModelNetRadioButton.setSelected(true);
        noModelNetRadioButton.setText(stringDatabase.getString("Learning.DontUseModelNet"));
        noModelNetRadioButton.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent evt) {
                noModelNetRadioButtonActionPerformed(evt);
            }
        });
        
        fromFileRadioButton.setText(stringDatabase.getString("Learning.LoadModelNetFromFile"));
        fromFileRadioButton.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent evt) {
                fromFileRadioButtonActionPerformed(evt);
            }
        });
        
        fromOpenMarkovRadioButton.setText(stringDatabase.getString("Learning.TakeOpenModelNet"));
        fromOpenMarkovRadioButton.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent evt) {
                fromOpenMarkovRadioButtonActionPerformed(evt);
            }
        });
        
        modelNetTextPane.setEditable(false);
        modelNetTextPane.setEnabled(false);
        jScrollPane3.setViewportView(modelNetTextPane);
        
        jLabel2.setText(stringDatabase.getString("Learning.ModelNet") + ":");
        
        loadModelNetButton.setText(stringDatabase.getString("Learning.Open"));
        loadModelNetButton.setEnabled(false);
        loadModelNetButton.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent evt) {
                try {
                    loadModelNetButtonActionPerformed(evt);
                } catch (ParserException | IOException | SAXException | NoReaderForFileException |
                         CorruptNetworkFile e) {
                    throw new UnrecoverableException(e);
                }
            }
        });
        
        org.jdesktop.layout.GroupLayout jPanel2Layout = new org.jdesktop.layout.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(jPanel2Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                                      .add(jPanel2Layout.createSequentialGroup().addContainerGap()
                                                                        .add(jPanel2Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                                                                          .add(jPanel2Layout.createSequentialGroup()
                                                                                                            .add(jLabel2)
                                                                                                            .addPreferredGap(org.jdesktop.layout.LayoutStyle.UNRELATED)
                                                                                                            .add(jScrollPane3)
                                                                                                            .add(22, 22, 22))
                                                                                          .add(jPanel2Layout.createSequentialGroup()
                                                                                                            .add(jPanel2Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                                                                                                              .add(jPanel2Layout.createSequentialGroup()
                                                                                                                                                .add(fromFileRadioButton)
                                                                                                                                                .add(50, 50, 50)
                                                                                                                                                .add(loadModelNetButton,
                                                                                                                                                     org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 88,
                                                                                                                                                     org.jdesktop.layout.GroupLayout.PREFERRED_SIZE))
                                                                                                                              .add(noModelNetRadioButton)
                                                                                                                              .add(fromOpenMarkovRadioButton))
                                                                                                            .addContainerGap(org.jdesktop.layout.GroupLayout.DEFAULT_SIZE,
                                                                                                                             Short.MAX_VALUE)))));
        jPanel2Layout.setVerticalGroup(jPanel2Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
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
                                                                                        .add(jScrollPane3, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 22,
                                                                                             org.jdesktop.layout.GroupLayout.PREFERRED_SIZE))
                                                                      .addContainerGap(org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));
        
        jPanel4.setBorder(
                BorderFactory.createTitledBorder(stringDatabase.getString("Learning.ModelNetUse")));
        
        addLinkModelNet.setText(stringDatabase.getString("Learning.AllowLinkAddition"));
        addLinkModelNet.setEnabled(false);
        
        deleteLinksModelNet.setText(stringDatabase.getString("Learning.AllowLinkRemoval"));
        deleteLinksModelNet.setEnabled(false);
        
        invertLinksModelNet.setText(stringDatabase.getString("Learning.AllowLinkInversion"));
        invertLinksModelNet.setEnabled(false);
        
        useNodePositionsCheckBox.setText(stringDatabase.getString("Learning.ModelNetUseOnlyPositions"));
        useNodePositionsCheckBox.setEnabled(false);
        
        startFromModelNetCheckBox.setText(stringDatabase.getString("Learning.StartFromModelNet"));
        startFromModelNetCheckBox.setEnabled(false);
        startFromModelNetCheckBox.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent evt) {
                startFromModelNetCheckBoxActionPerformed(evt);
            }
        });
        
        org.jdesktop.layout.GroupLayout jPanel4Layout = new org.jdesktop.layout.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(jPanel4Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                                      .add(jPanel4Layout.createSequentialGroup()
                                                                        .add(jPanel4Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                                                                          .add(jPanel4Layout.createSequentialGroup()
                                                                                                            .add(19, 19, 19)
                                                                                                            .add(jPanel4Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                                                                                                              .add(useNodePositionsCheckBox)
                                                                                                                              .add(startFromModelNetCheckBox,
                                                                                                                                   org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 244,
                                                                                                                                   org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)))
                                                                                          .add(jPanel4Layout.createSequentialGroup()
                                                                                                            .add(59, 59, 59)
                                                                                                            .add(jPanel4Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                                                                                                              .add(deleteLinksModelNet)
                                                                                                                              .add(invertLinksModelNet)
                                                                                                                              .add(addLinkModelNet))))
                                                                        .addContainerGap(org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));
        jPanel4Layout.setVerticalGroup(jPanel4Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                                    .add(jPanel4Layout.createSequentialGroup()
                                                                      .add(useNodePositionsCheckBox)
                                                                      .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                                                                      .add(startFromModelNetCheckBox)
                                                                      .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                                                                      .add(addLinkModelNet)
                                                                      .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                                                                      .add(deleteLinksModelNet)
                                                                      .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                                                                      .add(invertLinksModelNet)
                                                                      .addContainerGap(17, Short.MAX_VALUE)));
        
        deleteLinksModelNet.getAccessibleContext().setAccessibleName("deleteCheckBox");
        
        org.jdesktop.layout.GroupLayout modelNetPanelLayout = new org.jdesktop.layout.GroupLayout(modelNetPanel);
        modelNetPanel.setLayout(modelNetPanelLayout);
        modelNetPanelLayout.setHorizontalGroup(
                modelNetPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                   .add(modelNetPanelLayout.createSequentialGroup().addContainerGap()
                                                           .add(modelNetPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                                                                   .add(jPanel2, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE,
                                                                                        org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                                                   .add(jPanel4, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE,
                                                                                        org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                                           .addContainerGap()));
        modelNetPanelLayout.setVerticalGroup(
                modelNetPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                   .add(modelNetPanelLayout.createSequentialGroup().addContainerGap()
                                                           .add(jPanel2, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE,
                                                                org.jdesktop.layout.GroupLayout.DEFAULT_SIZE,
                                                                org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                           .addPreferredGap(org.jdesktop.layout.LayoutStyle.UNRELATED)
                                                           .add(jPanel4, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE,
                                                                org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                           .add(16, 16, 16)));
        
        generalTabbedPane.addTab(stringDatabase.getString("Learning.ModelNet"), modelNetPanel);
        
        jScrollPane4.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        
        showVariablesPanel.setLayout(new GridBagLayout());
        
        org.jdesktop.layout.GroupLayout missingValuesPanelLayout = new org.jdesktop.layout.GroupLayout(
                missingValuesPanel);
        missingValuesPanel.setLayout(missingValuesPanelLayout);
        missingValuesPanelLayout.setHorizontalGroup(
                missingValuesPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                        .add(0, 200, Short.MAX_VALUE));
        missingValuesPanelLayout.setVerticalGroup(
                missingValuesPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                        .add(0, 232, Short.MAX_VALUE));
        
        GridBagConstraints gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = GridBagConstraints.BOTH;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new Insets(4, 0, 4, 8);
        showVariablesPanel.add(missingValuesPanel, gridBagConstraints);
        
        org.jdesktop.layout.GroupLayout discretizePanelLayout = new org.jdesktop.layout.GroupLayout(discretizePanel);
        discretizePanel.setLayout(discretizePanelLayout);
        discretizePanelLayout.setHorizontalGroup(
                discretizePanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                     .add(0, 150, Short.MAX_VALUE));
        discretizePanelLayout.setVerticalGroup(
                discretizePanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                     .add(0, 232, Short.MAX_VALUE));
        
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = GridBagConstraints.BOTH;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new Insets(4, 0, 4, 8);
        showVariablesPanel.add(discretizePanel, gridBagConstraints);
        
        org.jdesktop.layout.GroupLayout numIntervalsPanelLayout = new org.jdesktop.layout.GroupLayout(
                numIntervalsPanel);
        numIntervalsPanel.setLayout(numIntervalsPanelLayout);
        numIntervalsPanelLayout.setHorizontalGroup(
                numIntervalsPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                       .add(0, 50, Short.MAX_VALUE));
        numIntervalsPanelLayout.setVerticalGroup(
                numIntervalsPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                       .add(0, 232, Short.MAX_VALUE));
        
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = GridBagConstraints.BOTH;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new Insets(4, 0, 4, 0);
        showVariablesPanel.add(numIntervalsPanel, gridBagConstraints);
        
        org.jdesktop.layout.GroupLayout varSelectionPanelLayout = new org.jdesktop.layout.GroupLayout(
                varSelectionPanel);
        varSelectionPanel.setLayout(varSelectionPanelLayout);
        varSelectionPanelLayout.setHorizontalGroup(
                varSelectionPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                       .add(0, 150, Short.MAX_VALUE));
        varSelectionPanelLayout.setVerticalGroup(
                varSelectionPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                       .add(0, 232, Short.MAX_VALUE));
        
        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = GridBagConstraints.BOTH;
        gridBagConstraints.insets = new Insets(4, 0, 4, 8);
        showVariablesPanel.add(varSelectionPanel, gridBagConstraints);
        
        jScrollPane4.setViewportView(showVariablesPanel);
        
        //ausentValuesComboBox.setModel(new javax.swing.DefaultComboBoxModel(AbsentValues.getOptions()));
        missingValuesComboBox.addItem(stringDatabase.getString("Learning.DefaultOption"));
        missingValuesComboBox.addItem(stringDatabase.getString("Learning.MissingValues.KeepMissing"));
        missingValuesComboBox.addItem(stringDatabase.getString("Learning.MissingValues.Eliminate"));
        //ausentValuesComboBox.insertItemAt(AbsentValues.defaultOption, 0);
        missingValuesComboBox.setSelectedItem(0);
        missingValuesComboBox.setPreferredSize(new Dimension(27, 20));
        missingValuesComboBox.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent evt) {
                missingValuesComboBoxActionPerformed(evt);
            }
        });
        
        jLabel6.setText(stringDatabase.getString("Learning.TreatAbsentValues"));
        
        jLabel8.setText(stringDatabase.getString("Learning.Discretize"));
        
        //discretizeComboBox.setModel(new javax.swing.DefaultComboBoxModel(Discretization.getOptions()));
        discretizeComboBox.addItem(stringDatabase.getString("Learning.DefaultOption"));
        discretizeComboBox.addItem(stringDatabase.getString("Learning.Discretize.NoDiscretize"));
        discretizeComboBox.addItem(stringDatabase.getString("Learning.Discretize.SameFreq"));
        discretizeComboBox.addItem(stringDatabase.getString("Learning.Discretize.SameWidth"));
        discretizeComboBox.setPreferredSize(new Dimension(27, 20));
        discretizeComboBox.setSelectedItem(0);
        discretizeComboBox.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent evt) {
                discretizeComboBoxActionPerformed(evt);
            }
        });
        
        jLabel3.setText(stringDatabase.getString("Learning.Preprocessing"));
        
        jLabel4.setText(stringDatabase.getString("Learning.AbsentValues"));
        jLabel4.setHorizontalAlignment(SwingConstants.CENTER);
        
        jLabel5.setText(stringDatabase.getString("Learning.Discretization"));
        jLabel5.setHorizontalAlignment(SwingConstants.CENTER);
        
        jLabel9.setText(stringDatabase.getString("Learning.IntervalCount"));
        jLabel9.setHorizontalAlignment(SwingConstants.CENTER);
        
        numIntervalsSpinner.setEnabled(false);
        numIntervalsSpinner.addChangeListener(new ChangeListener() {
            @Override public void stateChanged(ChangeEvent evt) {
                numIntervalsSpinnerStateChanged(evt);
            }
        });
        
        jLabel10.setText(stringDatabase.getString("Learning.Intervals"));
        
        numIntervalsCheckBox.setText(stringDatabase.getString("Learning.SameIntervalNumber"));
        numIntervalsCheckBox.setContentAreaFilled(false);
        numIntervalsCheckBox.setMargin(new Insets(2, 2, 2, 0));
        numIntervalsCheckBox.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent evt) {
                numIntervalsCheckBoxActionPerformed(evt);
            }
        });
        
        allVariablesRadioButton.setSelected(true);
        allVariablesRadioButton.setText(stringDatabase.getString("Learning.UseAllVariables"));
        allVariablesRadioButton.setEnabled(false);
        allVariablesRadioButton.setPreferredSize(new Dimension(93, 20));
        allVariablesRadioButton.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent evt) {
                allVariablesRadioButtonActionPerformed(evt);
            }
        });
        
        selectedVariablesRadioButton.setText(stringDatabase.getString("Learning.UseSelectedVariables"));
        selectedVariablesRadioButton.setEnabled(false);
        selectedVariablesRadioButton.setPreferredSize(new Dimension(93, 20));
        selectedVariablesRadioButton.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent evt) {
                selectedVariablesRadioButtonActionPerformed(evt);
            }
        });
        
        modelNetVariablesRadioButton.setText(stringDatabase.getString("Learning.UseModelNetVariables"));
        modelNetVariablesRadioButton.setEnabled(false);
        modelNetVariablesRadioButton.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent evt) {
                modelNetVariablesRadioButtonActionPerformed(evt);
            }
        });
        
        selectDeselectCheckBox.setText(stringDatabase.getString("Learning.SelectAllVariables"));
        selectDeselectCheckBox.setEnabled(false);
        selectDeselectCheckBox.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent evt) {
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
                                                                                                               .add(variablesPanelLayout
                                                                                                                            .createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                                                                                                            .add(allVariablesRadioButton,
                                                                                                                                 org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 140,
                                                                                                                                 org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                                                                                            .add(variablesPanelLayout.createSequentialGroup()
                                                                                                                                                     .add(selectedVariablesRadioButton,
                                                                                                                                                          org.jdesktop.layout.GroupLayout.PREFERRED_SIZE,
                                                                                                                                                          192,
                                                                                                                                                          org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                                                                                                                     .add(28, 28, 28)
                                                                                                                                                     .add(selectDeselectCheckBox,
                                                                                                                                                          org.jdesktop.layout.GroupLayout.PREFERRED_SIZE,
                                                                                                                                                          251,
                                                                                                                                                          org.jdesktop.layout.GroupLayout.PREFERRED_SIZE))
                                                                                                                            .add(variablesPanelLayout.createParallelGroup(
                                                                                                                                                             org.jdesktop.layout.GroupLayout.LEADING)
                                                                                                                                                     .add(variablesPanelLayout.createSequentialGroup()
                                                                                                                                                                              .add(variablesPanelLayout.createParallelGroup(
                                                                                                                                                                                                               org.jdesktop.layout.GroupLayout.LEADING)
                                                                                                                                                                                                       .add(jLabel8)
                                                                                                                                                                                                       .add(jLabel6))
                                                                                                                                                                              .add(20, 20, 20)
                                                                                                                                                                              .add(variablesPanelLayout
                                                                                                                                                                                           .createParallelGroup(
                                                                                                                                                                                                   org.jdesktop.layout.GroupLayout.LEADING)
                                                                                                                                                                                           .add(discretizeComboBox,
                                                                                                                                                                                                org.jdesktop.layout.GroupLayout.PREFERRED_SIZE,
                                                                                                                                                                                                278,
                                                                                                                                                                                                org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                                                                                                                                                           .add(missingValuesComboBox,
                                                                                                                                                                                                org.jdesktop.layout.GroupLayout.PREFERRED_SIZE,
                                                                                                                                                                                                278,
                                                                                                                                                                                                org.jdesktop.layout.GroupLayout.PREFERRED_SIZE))
                                                                                                                                                                              .add(50, 50, 50)
                                                                                                                                                                              .add(variablesPanelLayout
                                                                                                                                                                                           .createParallelGroup(
                                                                                                                                                                                                   org.jdesktop.layout.GroupLayout.LEADING,
                                                                                                                                                                                                   false)
                                                                                                                                                                                           .add(numIntervalsCheckBox)
                                                                                                                                                                                           .add(variablesPanelLayout
                                                                                                                                                                                                        .createSequentialGroup()
                                                                                                                                                                                                        .add(5, 5, 5)
                                                                                                                                                                                                        .add(jLabel10)
                                                                                                                                                                                                        .add(10, 10, 10)
                                                                                                                                                                                                        .add(numIntervalsSpinner,
                                                                                                                                                                                                             org.jdesktop.layout.GroupLayout.PREFERRED_SIZE,
                                                                                                                                                                                                             48,
                                                                                                                                                                                                             org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)))))
                                                                                                                            .add(variablesPanelLayout.createSequentialGroup()
                                                                                                                                                     .add(21, 21, 21)
                                                                                                                                                     .add(jLabel3,
                                                                                                                                                          org.jdesktop.layout.GroupLayout.PREFERRED_SIZE,
                                                                                                                                                          102,
                                                                                                                                                          org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                                                                                                                     .add(120, 120, 120)
                                                                                                                                                     .add(jLabel4,
                                                                                                                                                          org.jdesktop.layout.GroupLayout.PREFERRED_SIZE,
                                                                                                                                                          90,
                                                                                                                                                          org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                                                                                                                     .add(120, 120, 120)
                                                                                                                                                     .add(jLabel5,
                                                                                                                                                          org.jdesktop.layout.GroupLayout.PREFERRED_SIZE,
                                                                                                                                                          99,
                                                                                                                                                          org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                                                                                                                     .add(30, 30, 30)
                                                                                                                                                     .add(jLabel9,
                                                                                                                                                          org.jdesktop.layout.GroupLayout.PREFERRED_SIZE,
                                                                                                                                                          121,
                                                                                                                                                          org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                                                                                                                     .add(21, 21, 21))
                                                                                                                            .add(22, 22, 22)))
                                                                                      .add(org.jdesktop.layout.GroupLayout.TRAILING,
                                                                                           variablesPanelLayout.createSequentialGroup()
                                                                                                               .add(10, 10, 10)
                                                                                                               .add(modelNetVariablesRadioButton,
                                                                                                                    org.jdesktop.layout.GroupLayout.DEFAULT_SIZE,
                                                                                                                    org.jdesktop.layout.GroupLayout.DEFAULT_SIZE,
                                                                                                                    Short.MAX_VALUE))
                                                                                      .add(variablesPanelLayout.createSequentialGroup()
                                                                                                               .add(jScrollPane4, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 700,
                                                                                                                    org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                                                                               .add(0, 0, Short.MAX_VALUE)))
                                                             .addContainerGap()));
        variablesPanelLayout.setVerticalGroup(
                variablesPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                    .add(org.jdesktop.layout.GroupLayout.TRAILING, variablesPanelLayout.createSequentialGroup()
                                                                                                       .addContainerGap(org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                                                                       .add(variablesPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                                                                                                                .add(org.jdesktop.layout.GroupLayout.TRAILING,
                                                                                                                                     variablesPanelLayout.createSequentialGroup()
                                                                                                                                                         .add(variablesPanelLayout
                                                                                                                                                                      .createParallelGroup(org.jdesktop.layout.GroupLayout.BASELINE)
                                                                                                                                                                      .add(discretizeComboBox,
                                                                                                                                                                           org.jdesktop.layout.GroupLayout.PREFERRED_SIZE,
                                                                                                                                                                           org.jdesktop.layout.GroupLayout.DEFAULT_SIZE,
                                                                                                                                                                           org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                                                                                                                                      .add(jLabel8))
                                                                                                                                                         .add(4, 4, 4)
                                                                                                                                                         .add(variablesPanelLayout
                                                                                                                                                                      .createParallelGroup(org.jdesktop.layout.GroupLayout.BASELINE)
                                                                                                                                                                      .add(jLabel6)
                                                                                                                                                                      .add(missingValuesComboBox,
                                                                                                                                                                           org.jdesktop.layout.GroupLayout.PREFERRED_SIZE,
                                                                                                                                                                           org.jdesktop.layout.GroupLayout.DEFAULT_SIZE,
                                                                                                                                                                           org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                                                                                                                                      .add(numIntervalsSpinner,
                                                                                                                                                                           org.jdesktop.layout.GroupLayout.PREFERRED_SIZE,
                                                                                                                                                                           org.jdesktop.layout.GroupLayout.DEFAULT_SIZE,
                                                                                                                                                                           org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)))
                                                                                                                                .add(org.jdesktop.layout.GroupLayout.TRAILING,
                                                                                                                                     variablesPanelLayout.createSequentialGroup()
                                                                                                                                                         .add(numIntervalsCheckBox)
                                                                                                                                                         .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                                                                                                                                                         .add(jLabel10)))
                                                                                                       .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                                                                                                       .add(allVariablesRadioButton, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE,
                                                                                                            org.jdesktop.layout.GroupLayout.DEFAULT_SIZE,
                                                                                                            org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                                                                       .addPreferredGap(org.jdesktop.layout.LayoutStyle.UNRELATED)
                                                                                                       .add(modelNetVariablesRadioButton)
                                                                                                       .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                                                                                                       .add(variablesPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.BASELINE)
                                                                                                                                .add(selectedVariablesRadioButton,
                                                                                                                                     org.jdesktop.layout.GroupLayout.PREFERRED_SIZE,
                                                                                                                                     org.jdesktop.layout.GroupLayout.DEFAULT_SIZE,
                                                                                                                                     org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                                                                                                .add(selectDeselectCheckBox))
                                                                                                       .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                                                                                                       .add(variablesPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.BASELINE)
                                                                                                                                .add(jLabel4)
                                                                                                                                .add(jLabel3)
                                                                                                                                .add(jLabel9)
                                                                                                                                .add(jLabel5))
                                                                                                       .add(5, 5, 5)
                                                                                                       .add(jScrollPane4, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 180,
                                                                                                            org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                                                                       .add(52, 52, 52)));
        
        generalTabbedPane.addTab("   " + stringDatabase.getString("Learning.Preprocessing") + "   ", variablesPanel);
        
        learnButton.setText(stringDatabase.getString("Learning.LearnNet"));
        learnButton.setEnabled(false);
        learnButton.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent evt) {
                try {
                    learnButtonActionPerformed(evt);
                } catch (LearningException.NoDatabasePresent | LearningException.NoChosenVariables |
                         IncompatibleEvidenceException.EvidenceIsIncompatibleWithOther |
                         NonProjectablePotentialException | NotEvaluableNetworkException.NotApplicableNetwork |
                         NotEvaluableNetworkException.UnsatisfiedContraints | ConstraintViolatedException e) {
                    throw new UnrecoverableException(e);
                }
            }
        });
        
        cancelButton.setText(stringDatabase.getString("Learning.Cancel"));
        cancelButton.setPreferredSize(new Dimension(99, 23));
        cancelButton.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent evt) {
                cancelButtonActionPerformed(evt);
            }
        });
        
        savePreprocessButton.setText(stringDatabase.getString("Learning.SaveDatabase"));
        savePreprocessButton.setEnabled(false);
        savePreprocessButton.addActionListener(evt -> {
            // GEN-FIRST:event_savePreprocessButtonActionPerformed
            savePreprocessFileChooser.setDialogTitle(stringDatabase.getString("Learning.SaveDatabase"));
            if (savePreprocessFileChooser.showSaveDialog(LearningDialog.this) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            String path = savePreprocessFileChooser.getSelectedFile().getAbsolutePath();
            try {
                CaseDatabaseWriter writer = caseDbManager.getWriter(FilenameUtils.getExtension(path));
                CaseDatabase preprocessedDb = MissingValues
                        .process(database, getSelectedMissingValuesOptions());
                
                CaseDatabase discretizedDB = Discretization
                        .process(preprocessedDb, getSelectedDiscretizeOptions(), getSelectedNumIntervals(),
                                 modelNet);
                writer.save(path, discretizedDB);
            } catch (IOException | NoReaderForExtension e) {
                throw new UnrecoverableException(e);
            }
        });
        
        resetButton.setText(stringDatabase.getString("Learning.InitialValues"));
        resetButton.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent evt) {
                resetButtonActionPerformed(evt);
            }
        });
        
        org.jdesktop.layout.GroupLayout jPanel5Layout = new org.jdesktop.layout.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(jPanel5Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                                      .add(jPanel5Layout.createSequentialGroup()
                                                                        .addContainerGap()
                                                                        .add(learnButton)
                                                                        .add(14, 14, 14)
                                                                        .add(savePreprocessButton)
                                                                        .addPreferredGap(org.jdesktop.layout.LayoutStyle.UNRELATED)
                                                                        .add(resetButton)
                                                                        .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED, 12, Short.MAX_VALUE)
                                                                        .add(cancelButton, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 90,
                                                                             org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                                        .addContainerGap()));
        jPanel5Layout.setVerticalGroup(jPanel5Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                                    .add(org.jdesktop.layout.GroupLayout.TRAILING, jPanel5Layout.createSequentialGroup()
                                                                                                                .addContainerGap(org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                                                                                .add(jPanel5Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.BASELINE)
                                                                                                                                  .add(learnButton)
                                                                                                                                  .add(cancelButton, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE,
                                                                                                                                       org.jdesktop.layout.GroupLayout.DEFAULT_SIZE,
                                                                                                                                       org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                                                                                                  .add(resetButton)
                                                                                                                                  .add(savePreprocessButton))
                                                                                                                .addContainerGap()));
        
        org.jdesktop.layout.GroupLayout layout = new org.jdesktop.layout.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                        .add(layout.createSequentialGroup().addContainerGap()
                                                   .add(generalTabbedPane, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, 600, Short.MAX_VALUE))
                                        .add(layout.createSequentialGroup()
                                                   .add(170, 170, 170)
                                                   .add(jPanel5, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE,
                                                        org.jdesktop.layout.GroupLayout.DEFAULT_SIZE,
                                                        org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                   .add(0, 0, Short.MAX_VALUE)));
        layout.setVerticalGroup(layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                      .add(layout.createSequentialGroup()
                                                 .add(generalTabbedPane, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 400,
                                                      org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                 .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                                                 .add(jPanel5, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE,
                                                      org.jdesktop.layout.GroupLayout.DEFAULT_SIZE,
                                                      org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                 .addContainerGap()));
        
        pack();
    }// </editor-fold>//GEN-END:initComponents
    
    /**
     * This method is aimed to build the Algorithm Selection sub-panel at the General Tab
     */
    private void buildAlgorithmSelectionPanel() {
        
        jPanel3.setBorder(BorderFactory.createTitledBorder(stringDatabase.getString("Learning.Algorithm")));
        
        generativeAlgorithmType.setText(stringDatabase.getString("Learning.Algorithm.Type.Generative"));
        discriminativeAlgorithmType.setText(stringDatabase.getString("Learning.Algorithm.Type.Discriminative"));
        generativeAlgorithmType.setSelected(true);
        algorithmTypeGroup.add(generativeAlgorithmType);
        algorithmTypeGroup.add(discriminativeAlgorithmType);
        
        generativeAlgorithmType.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent evt) {
                setAlgorithmDefaults();
            }
        });
        
        discriminativeAlgorithmType.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent evt) {
                setAlgorithmDefaults();
            }
        });
        
        
        setAlgorithmDefaults();
        algorithmComboBox.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent evt) {
                algorithmComboBoxActionPerformed(evt);
            }
        });
        
        selectedAlgorithm = (String) algorithmComboBox.getSelectedItem();
        optionsGUI = algorithmConfigurationManager.getByName(selectedAlgorithm);
        optionsButton.setEnabled(optionsGUI != null);
        optionsTextArea.setText((optionsGUI != null) ? optionsGUI.getDescription() : "");
        
        org.jdesktop.layout.GroupLayout jPanel6Layout = new org.jdesktop.layout.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
                jPanel6Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING).add(0, 0, Short.MAX_VALUE));
        jPanel6Layout.setVerticalGroup(
                jPanel6Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING).add(0, 0, Short.MAX_VALUE));
        
        optionsTextArea.setColumns(20);
        optionsTextArea.setRows(3);
        jScrollPane1.setViewportView(optionsTextArea);
        
        optionsButton.setText(stringDatabase.getString("Learning.Options"));
        optionsButton.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent evt) {
                optionsButtonActionPerformed(evt);
            }
        });
        
        org.jdesktop.layout.GroupLayout jPanel3Layout = new org.jdesktop.layout.GroupLayout(jPanel3);
        
        variableListCombobox.setVisible(false);
        classVariableLabel.setText(stringDatabase.getString("Learning.Variable.Class"));
        classVariableLabel.setHorizontalTextPosition(SwingConstants.RIGHT);
        jPanel3Layout.setHorizontalGroup(
                jPanel3Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                             .add(jPanel3Layout.createSequentialGroup().addContainerGap()
                                               .add(jPanel6, GroupLayout.PREFERRED_SIZE,
                                                    GroupLayout.PREFERRED_SIZE, Short.MAX_VALUE))
                             
                             .add(jPanel3Layout.createSequentialGroup().add(33, 33, 33)
                                               .add(jPanel3Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                                                 .add(jPanel3Layout.createSequentialGroup()
                                                                                   .add(generativeAlgorithmType)
                                                                                   .add(discriminativeAlgorithmType)
                                                                                   .add(40, 40, 40)
                                                                                   
                                                                                   .add(0, 0, Short.MAX_VALUE))
                                                                 .add(jScrollPane1)).add(18, 18, 18)
                                               .add(optionsButton)
                                               .addContainerGap(org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                             )
                             .add(jPanel3Layout.createSequentialGroup().add(33, 33, 33)
                                               .add(algorithmComboBox, GroupLayout.PREFERRED_SIZE, 200, GroupLayout.PREFERRED_SIZE)
                                               .addPreferredGap(org.jdesktop.layout.LayoutStyle.UNRELATED)
                             )
                             .add(jPanel3Layout.createSequentialGroup().add(33, 33, 33)
                                               .add(jPanel3Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                                                 .add(jPanel3Layout.createSequentialGroup()
                                                                                   .add(classVariableLabel)
                                                                                   .add(40, 40, 40)
                                                                                   .add(variableListCombobox, GroupLayout.PREFERRED_SIZE, 200, GroupLayout.PREFERRED_SIZE)
                                                                                   .add(0, 0, Short.MAX_VALUE))))
        );
        
        
        jPanel3Layout.setVerticalGroup(jPanel3Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                                    .add(jPanel3Layout.createSequentialGroup()
                                                                      .add(jPanel3Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.BASELINE)
                                                                                        .add(generativeAlgorithmType)
                                                                                        .add(discriminativeAlgorithmType)
                                                                      )
                                                                      .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                                                                      .add(algorithmComboBox, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE,
                                                                           org.jdesktop.layout.GroupLayout.DEFAULT_SIZE,
                                                                           org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                                      .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                                                                      .add(jPanel3Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.BASELINE)
                                                                                        .add(classVariableLabel)
                                                                                        .add(variableListCombobox, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE,
                                                                                             org.jdesktop.layout.GroupLayout.DEFAULT_SIZE,
                                                                                             org.jdesktop.layout.GroupLayout.PREFERRED_SIZE))
                                                                      .addPreferredGap(org.jdesktop.layout.LayoutStyle.UNRELATED)
                                                                      .add(jPanel3Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                                                                        .add(optionsButton)
                                                                                        .add(jScrollPane1, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE,
                                                                                             org.jdesktop.layout.GroupLayout.DEFAULT_SIZE,
                                                                                             org.jdesktop.layout.GroupLayout.PREFERRED_SIZE))
                                                                      .add(22, 22, 22)
                                                                      .add(jPanel6, GroupLayout.PREFERRED_SIZE,
                                                                           org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, Short.MAX_VALUE)
                                                                      .addContainerGap()
                                                    ));
        
        jPanel3.setLayout(jPanel3Layout);
        generalTabbedPane.addTab(stringDatabase.getString("Learning.General"), generalPanel);
    }
    
    /**
     * This method is aimed to build the Learning Type Selection (Automated vs Interactive) menu at the
     * bottom of the General Tab
     */
    private void buildLearningTypePanel() {
        
        jPanel7.setBorder(
                BorderFactory.createTitledBorder(stringDatabase.getString("Learning.LearningType")));
        
        LearningTypeButtonGroup.add(InteractiveLearningRadioButton);
        InteractiveLearningRadioButton.setText(stringDatabase.getString("Learning.Interactive"));
        
        LearningTypeButtonGroup.add(automaticLearningRadioButton);
        automaticLearningRadioButton.setText(stringDatabase.getString("Learning.Automatic"));
        InteractiveLearningRadioButton.setSelected(true);
        
        org.jdesktop.layout.GroupLayout jPanel7Layout = new org.jdesktop.layout.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(jPanel7Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                                      .add(jPanel7Layout.createSequentialGroup().add(33, 33, 33)
                                                                        .add(jPanel7Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                                                                          .add(automaticLearningRadioButton)
                                                                                          .add(InteractiveLearningRadioButton))
                                                                        .addContainerGap(org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));
        jPanel7Layout.setVerticalGroup(jPanel7Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                                    .add(jPanel7Layout.createSequentialGroup()
                                                                      .add(InteractiveLearningRadioButton)
                                                                      .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                                                                      .add(automaticLearningRadioButton)
                                                                      .addContainerGap(org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));
        
        org.jdesktop.layout.GroupLayout generalPanelLayout = new org.jdesktop.layout.GroupLayout(generalPanel);
        generalPanel.setLayout(generalPanelLayout);
        generalPanelLayout.setHorizontalGroup(
                generalPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                  .add(generalPanelLayout.createSequentialGroup()
                                                         .addContainerGap()
                                                         .add(generalPanelLayout
                                                                      .createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                                                      .add(jPanel3, GroupLayout.PREFERRED_SIZE,
                                                                           org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                                      .add(jPanel1, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE,
                                                                           org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                                      .add(jPanel7, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE,
                                                                           org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                                         .addContainerGap()));
        generalPanelLayout.setVerticalGroup(
                generalPanelLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                                  .add(generalPanelLayout.createSequentialGroup()
                                                         .addContainerGap()
                                                         .add(jPanel1, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE,
                                                              org.jdesktop.layout.GroupLayout.DEFAULT_SIZE,
                                                              org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                         .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                                                         .add(jPanel3, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE,
                                                              org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                         .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                                                         .add(jPanel7, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE,
                                                              org.jdesktop.layout.GroupLayout.DEFAULT_SIZE,
                                                              org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                                                         .add(50, 50, 50)));
    }
    
    
    /**
     * Depending on the algorithm this method enables/disables the variable combobox
     * that is consumed by the bayesian derived models
     */
    private void updateVariableListCombobox() {
        List<String> variableList = getSelectedVariables().stream()
                                                          .map(Variable::getName)
                                                          .toList();
        //database!= null && database.getVariables()!=null && !database.getVariables().isEmpty()?
        boolean discriminativeAlgorithm = LearningManager.getDiscriminativeAlgorithmNames()
                                                         .contains(algorithmComboBox.getSelectedItem());
        //jScrollPane1.setVisible(!discriminativeAlgorithm);
        //optionsButton.setVisible(!discriminativeAlgorithm);
        variableListCombobox.setEnabled(discriminativeAlgorithm);
        variableListCombobox.setVisible(discriminativeAlgorithm);
        variableListCombobox.setModel(new DefaultComboBoxModel(getSelectedVariables().toArray()));
        variableListCombobox.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent evt) {
                
                //algorithmComboBoxActionPerformed(evt);
            }
        });
        jPanel3.revalidate();
        variableListCombobox.revalidate();
    }
    
    
    @SuppressWarnings("unchecked")
    private static void missingValuesComboBoxActionPerformed(ActionEvent evt) {
        //GEN-FIRST:event_ausentValuesComboBoxActionPerformed
        String selected = (String) missingValuesComboBox.getSelectedItem();
        
        for (Component component : missingValuesPanel.getComponents()) {
            if (missingValuesComboBox.getSelectedIndex() == 0)
                component.setEnabled(true);
            else {
                ((JComboBox<String>) component).setSelectedItem(selected);
                component.setEnabled(false);
            }
        }
    }//GEN-LAST:event_ausentValuesComboBoxActionPerformed
    
    //GEN-LAST:event_loadCaseFileButtonActionPerformed
    
    private void loadCaseFile(String path) throws ParsingSourceException, IOException, NoWriterForExtensionException, EmptyDatabaseException {
        if (path == null || path.isEmpty()) {
            learnButton.setEnabled(false);
            return;
        }
        if (databasePath == null) {
            return;
        }
        try {
            // Load the database
            CaseDatabaseReader reader = caseDbManager.getReader(FilenameUtils.getExtension(path));
            database = reader.load(databasePath);
            updateVariableSelectionPanel();
            learnButton.setEnabled(true);
            savePreprocessButton.setEnabled(true);
            numIntervalsCheckBox.setSelected(false);
            numIntervalsSpinner.setEnabled(false);
            modelNetVariablesRadioButton.setEnabled(modelNet != null);
            if (modelNet == null) {
                allVariablesRadioButton.setSelected(true);
            }
        } catch (NoWriterForExtensionException | IOException | ParsingSourceException | EmptyDatabaseException |
                 RuntimeException e) {
            resetCaseDatabaseFile();
            throw e;
        }
    }
    
    private static void resetCaseDatabaseFile() {
        databaseFileChooser.setSelectedFile(null);
        caseFileTextPane.setText(null);
        learnButton.setEnabled(false);
        allVariablesRadioButton.setEnabled(false);
        selectedVariablesRadioButton.setEnabled(false);
        modelNetVariablesRadioButton.setEnabled(false);
        selectDeselectCheckBox.setEnabled(false);
    }
    
    private void loadModelNetButtonActionPerformed(ActionEvent evt) throws ParserException, IOException, SAXException, NoReaderForFileException, CorruptNetworkFile {
        //GEN-FIRST:event_loadModelNetButtonActionPerformed
        if (!fromFileRadioButton.isSelected()) {
            return;
        }
        File modelNetFilePath = requestNetworkFileToOpen();
        if (modelNetFilePath == null) {
            return;
        }
        var filePath = modelNetFileChooser.getSelectedFile().getAbsolutePath();
        var fileName = modelNetFileChooser.getSelectedFile().getName();
        if (!LearningDialog.isSupportedNetFormat(fileName)) {
            throw new UnrecoverableException(new FormatNotSupportedException(FilenameUtils.getExtension(filePath), ALLOWED_NET_FORMATS));
        }
        modelNetTextPane.setText(fileName);
        modelNet = NetsIO.openNetworkFile(filePath).getProbNet();
        modelNetSelected();
    }//GEN-LAST:event_loadModelNetButtonActionPerformed
    
    /**
     * It asks the user to choose a file by means of a open-file dialog box.
     *
     * @return complete path of the file, or null if the user selects cancel.
     */
    private File requestNetworkFileToOpen() {
        modelNetFileChooser.setDialogTitle(stringDatabase.getString("OpenNetwork.Title.Label"));
        if (modelNetFileChooser.showOpenDialog(this.parent) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        return modelNetFileChooser.getSelectedFile();
    }
    
    @SuppressWarnings("unchecked") private void discretizeComboBoxActionPerformed(ActionEvent evt) {
        //GEN-FIRST:event_discretizeComboBoxActionPerformed
        String selected = (String) discretizeComboBox.getSelectedItem();
        
        int i = 0;
        for (Component component : discretizePanel.getComponents()) {
            JComboBox<String> variableDiscretizeComboBox = ((JComboBox<String>) component);
            variableDiscretizeComboBox.setEnabled(discretizeComboBox.getSelectedIndex() == 0);
            if (discretizeComboBox.getSelectedIndex() >= 0) {
                variableDiscretizeComboBox.setSelectedItem((isNumeric[i]) ? selected : 0);
                variableDiscretizeComboBox.setEnabled(isNumeric[i] && discretizeComboBox.getSelectedIndex() == 0);
            }
            ++i;
        }
    }//GEN-LAST:event_discretizeComboBoxActionPerformed
    
    // GEN-LAST:event_savePreprocessButtonActionPerformed
    
    private static Map<String, Integer> getSelectedNumIntervals() {
        Map<String, Integer> selectedNumIntervals = new HashMap<>();
        
        for (int i = 0; i < varSelectionPanel.getComponents().length; ++i) {
            Component comp = varSelectionPanel.getComponents()[i];
            if (((JCheckBox) comp).isSelected()) {
                String variableName = ((JCheckBox) comp).getText();
                int numIntervals = (Integer) ((JSpinner) numIntervalsPanel.getComponents()[i]).getValue();
                selectedNumIntervals.put(variableName, numIntervals);
            }
        }
        return selectedNumIntervals;
    }
    
    private static Map<String, Discretization.Option> getSelectedDiscretizeOptions() {
        Map<String, Discretization.Option> selectedDiscretizeOptions = new HashMap<>();
        
        for (int i = 0; i < varSelectionPanel.getComponents().length; ++i) {
            Component comp = varSelectionPanel.getComponents()[i];
            if (((JCheckBox) comp).isSelected()) {
                String variableName = ((JCheckBox) comp).getText();
                @SuppressWarnings("unchecked") int selectedIndex = (
                        (JComboBox<String>) discretizePanel.getComponents()[i]
                ).getSelectedIndex();
                Discretization.Option discretizationOption = Discretization.Option.values()[selectedIndex];
                selectedDiscretizeOptions.put(variableName, discretizationOption);
            }
        }
        return selectedDiscretizeOptions;
    }
    
    private static Map<String, MissingValues.Option> getSelectedMissingValuesOptions() {
        Map<String, MissingValues.Option> selectedPreprocessOptions = new HashMap<>();
        
        for (int i = 0; i < varSelectionPanel.getComponents().length; ++i) {
            Component comp = varSelectionPanel.getComponents()[i];
            if (((JCheckBox) comp).isSelected()) {
                String variableName = ((JCheckBox) comp).getText();
                @SuppressWarnings("unchecked") int selectedIndex = (
                        (JComboBox<String>) missingValuesPanel.getComponents()[i]
                ).getSelectedIndex();
                MissingValues.Option missingValuesOption = MissingValues.Option.values()[selectedIndex];
                
                selectedPreprocessOptions.put(variableName, missingValuesOption);
            }
        }
        return selectedPreprocessOptions;
    }
    
    private void cancelButtonActionPerformed(
            ActionEvent evt) {//GEN-FIRST:event_cancelButtonActionPerformed
        this.setVisible(false);
    }//GEN-LAST:event_cancelButtonActionPerformed
    
    @SuppressWarnings("ThrowInsideCatchBlockWhichIgnoresCaughtException")
    private void learnButtonActionPerformed(
            ActionEvent evt) throws LearningException.NoDatabasePresent, LearningException.NoChosenVariables, IncompatibleEvidenceException.EvidenceIsIncompatibleWithOther, NonProjectablePotentialException, NotEvaluableNetworkException.NotApplicableNetwork, NotEvaluableNetworkException.UnsatisfiedContraints, ConstraintViolatedException {// GEN-FIRST:event_learnButtonActionPerformed
        ModelNetUse modelNetUse = null;
        if ((databasePath == null) || (databasePath.isEmpty())) {
            throw new LearningException.NoDatabasePresent();
        }
        List<Variable> selectedVariables = getSelectedVariables();
        if (selectedVariables.isEmpty()) {
            throw new LearningException.NoChosenVariables();
        }
        CaseDatabase preprocessedDatabase;
        preprocessedDatabase = FilterDatabase.filter(database, selectedVariables);
        preprocessedDatabase = MissingValues.process(preprocessedDatabase, getSelectedMissingValuesOptions());
        CaseDatabase discretizedDB = Discretization
                .process(preprocessedDatabase, getSelectedDiscretizeOptions(), getSelectedNumIntervals(), modelNet);
        if (modelNet != null) {
            modelNetUse = new ModelNetUse(true, useNodePositionsCheckBox.isSelected(),
                                          startFromModelNetCheckBox.isSelected(), addLinkModelNet.isSelected(),
                                          deleteLinksModelNet.isSelected(), invertLinksModelNet.isSelected());
        }
        try {
            // Initialize learningManager
            LearningManager learningManager = new LearningManager(discretizedDB,
                                                                  algorithmComboBox.getSelectedItem()
                                                                                   .toString(), modelNet, modelNetUse);
            LearningAlgorithm learningAlgorithm;
            if (optionsGUI != null) {
                learningAlgorithm = optionsGUI.getInstance(learningManager.getLearnedNet(), discretizedDB);
                setClassVariable(learningAlgorithm);
            } else {
                learningAlgorithm = learningManager
                        .getAlgorithmInstance(algorithmComboBox.getSelectedItem().toString());
            }
            
            /* Get current time */
            long start = System.currentTimeMillis();
            
            learningManager.init(learningAlgorithm);
            
            if (automaticLearningRadioButton.isSelected()) {
                learningManager.learn();
                /* Get elapsed time in milliseconds */
                long elapsedTimeMillis = System.currentTimeMillis() - start;
                System.out.print(stringDatabase.getString("Learning.LearningFinished") + calculateTime(
                        elapsedTimeMillis) + "\n");
                if (modelNetUse == null || !modelNetUse.isUseModelNet()) {
                    // Place nodes in a sensible way
                    placeNodesInCircle(learningManager.getLearnedNet());
                }
            } else {
                // INTERACTIVE LEARNING
                InteractiveLearningDialog interactiveLearningGUI = new InteractiveLearningDialog(this.parent, false,
                                                                                                 learningManager);
                if ((modelNetUse == null) || (!modelNetUse.isUseNodePositions())) {
                    placeNodesInCircle(learningManager.getLearnedNet());
                }
                interactiveLearningGUI.setVisible(true);
            }
            ProbNet probNet = learningManager.getLearnedNet();
            setProperName(probNet);
            NetworkPanel networkPanel = MainPanel.getUniqueInstance().getMainPanelListenerAssistant()
                                                 .createNewFrame(probNet);
            networkPanel.setModified(true);
            networkPanel.getMainPanel().getMainPanelMenuAssistant().updateOptionsNetworkModified(false, false);
            probNet.getPNESupport().addListener(networkPanel);
            this.setVisible(false);
        } catch (OutOfMemoryError e1) {
            throw new UnreacheableException(new NotEnoughtMemoryException(e1));
        } catch (CannotNormalizePotentialException | UnobservedVariablesException | EmptyModelNetException e) {
            throw new UnreacheableException(e);
        }
    }// GEN-LAST:event_learnButtonActionPerformed
    
    /* This function gives a proper name to the learned net.
     * It avoids repeating names of other opened networks in OpenMarkov.
     */
    private void setProperName(ProbNet probNet) {
        int index = 1;
        String name = databasePath.substring(databasePath.lastIndexOf('\\') + 1, databasePath.lastIndexOf('.'))
                + stringDatabase.getString("Learning.NetSuffix");
        
        /* If a network with the same name is already open, try with "_1",
         * "_2"... suffixes.
         */
        MDI mdi = MainPanel.getUniqueInstance().getMdi();
        if (mdi.getFrameByTitle(name) != null || mdi.getFrameByTitle("*" + name) != null) {
            name += "_" + index;
            while (mdi.getFrameByTitle(name) != null || mdi.getFrameByTitle("*" + name) != null) {
                index++;
                name = name.substring(0, name.length() - 1) + index;
            }
        }
        probNet.setName(name);
    }
    
    private void numIntervalsCheckBoxActionPerformed(
            ActionEvent evt) {//GEN-FIRST:event_numIntervalsCheckBoxActionPerformed
        int i = 0;
        
        if (numIntervalsCheckBox.isSelected()) {
            numIntervalsSpinner.setEnabled(true);
            Integer selected = (Integer) numIntervalsSpinner.getValue();
            
            for (Component component : numIntervalsPanel.getComponents()) {
                ((JSpinner) component).setValue(selected);
                component.setEnabled(false);
            }
        } else {
            numIntervalsSpinner.setEnabled(false);
            for (Component component : numIntervalsPanel.getComponents()) {
                if (isNumeric[i])
                    component.setEnabled(true);
                i++;
            }
        }
    }//GEN-LAST:event_numIntervalsCheckBoxActionPerformed
    
    private void startFromModelNetCheckBoxActionPerformed(ActionEvent evt) {
        if (startFromModelNetCheckBox.isSelected()) {
            addLinkModelNet.setEnabled(true);
            addLinkModelNet.setSelected(true);
            deleteLinksModelNet.setEnabled(true);
            invertLinksModelNet.setEnabled(true);
        } else {
            addLinkModelNet.setEnabled(false);
            addLinkModelNet.setSelected(false);
            deleteLinksModelNet.setEnabled(false);
            invertLinksModelNet.setEnabled(false);
        }
    }
    
    private static void numIntervalsSpinnerStateChanged(
            ChangeEvent evt) {//GEN-FIRST:event_numIntervalsSpinnerStateChanged
        Integer selected = (Integer) numIntervalsSpinner.getValue();
        
        for (Component component : numIntervalsPanel.getComponents()) {
            ((JSpinner) component).setValue(selected);
        }
    }//GEN-LAST:event_numIntervalsSpinnerStateChanged
    
    private void resetButtonActionPerformed(
            ActionEvent evt) {//GEN-FIRST:event_resetButtonActionPerformed
        databasePath = null;
        databaseName = null;
        modelNet = null;
        caseFileTextPane.setText(null);
        modelNetTextPane.setText(null);
        noModelNetRadioButton.setEnabled(true);
        resetVariablePanel();
    }//GEN-LAST:event_resetButtonActionPerformed
    
    private void noModelNetRadioButtonActionPerformed(
            ActionEvent evt) {//GEN-FIRST:event_noModelNetRadioButtonActionPerformed
        modelNet = null;
        modelNetTextPane.setText(null);
        loadModelNetButton.setEnabled(false);
        useNodePositionsCheckBox.setSelected(false);
        useNodePositionsCheckBox.setEnabled(false);
        startFromModelNetCheckBox.setEnabled(false);
        startFromModelNetCheckBox.setSelected(false);
        addLinkModelNet.setSelected(false);
        deleteLinksModelNet.setSelected(false);
        invertLinksModelNet.setSelected(false);
        addLinkModelNet.setEnabled(false);
        deleteLinksModelNet.setEnabled(false);
        invertLinksModelNet.setEnabled(false);
        allVariablesRadioButton.setSelected(true);
    }//GEN-LAST:event_noModelNetRadioButtonActionPerformed
    
    private void fromOpenMarkovRadioButtonActionPerformed(
            ActionEvent evt) {//GEN-FIRST:event_fromOpenMarkovRadioButtonActionPerformed
        modelNet = MainPanel.getUniqueInstance().
                            getMainPanelListenerAssistant().
                            getCurrentNetworkPanel().getProbNet();
        modelNetTextPane.setText(null);
        loadModelNetButton.setEnabled(false);
        modelNetSelected();
        
        
    }//GEN-LAST:event_fromOpenMarkovRadioButtonActionPerformed
    
    private void modelNetSelected() {
        modelNetVariablesRadioButton.setSelected(true);
        useNodePositionsCheckBox.setEnabled(true);
        useNodePositionsCheckBox.setSelected(true);
        startFromModelNetCheckBox.setEnabled(true);
        
        updateVariableSelectionPanel();
        
        discretizeComboBox.addItem(stringDatabase.getString("Learning.Discretize.ModelNet"));
        discretizeComboBox.setSelectedItem(stringDatabase.getString("Learning.Discretize.ModelNet"));
    }
    
    private static void fromFileRadioButtonActionPerformed(
            ActionEvent evt) {//GEN-FIRST:event_fromFileRadioButtonActionPerformed
        loadModelNetButton.setEnabled(true);
    }//GEN-LAST:event_fromFileRadioButtonActionPerformed
    
    private static void allVariablesRadioButtonActionPerformed(
            ActionEvent evt) {//GEN-FIRST:event_allVariablesRadioButtonActionPerformed
        selectDeselectCheckBox.setSelected(false);
        selectDeselectCheckBox.setEnabled(false);
        for (Component comp : varSelectionPanel.getComponents()) {
            ((JCheckBox) comp).setSelected(true);
            comp.setEnabled(false);
        }
    }//GEN-LAST:event_allVariablesRadioButtonActionPerformed
    
    private static void selectedVariablesRadioButtonActionPerformed(
            ActionEvent evt) {//GEN-FIRST:event_selectedVariablesRadioButtonActionPerformed
        selectDeselectCheckBox.setEnabled(true);
        for (Component comp : varSelectionPanel.getComponents()) {
            comp.setEnabled(true);
        }
    }//GEN-LAST:event_selectedVariablesRadioButtonActionPerformed
    
    private void modelNetVariablesRadioButtonActionPerformed(
            ActionEvent evt) {//GEN-FIRST:event_modelNetVariablesRadioButtonActionPerformed
        selectDeselectCheckBox.setSelected(false);
        selectDeselectCheckBox.setEnabled(false);
        updateVariableSelectionPanel();
    }//GEN-LAST:event_modelNetVariablesRadioButtonActionPerformed
    
    private static void selectDeselectCheckBoxActionPerformed(
            ActionEvent evt) {//GEN-FIRST:event_selectDeselectCheckBoxActionPerformed
        boolean value = selectDeselectCheckBox.isSelected();
        for (Component comp : varSelectionPanel.getComponents()) {
            ((JCheckBox) comp).setSelected(value);
        }
        
    }//GEN-LAST:event_selectDeselectCheckBoxActionPerformed
    
    private void optionsButtonActionPerformed(
            ActionEvent evt) {//GEN-FIRST:event_optionsButtonActionPerformed
        optionsGUI.setVisible(true);
        optionsTextArea.setText(optionsGUI.getDescription());
    }//GEN-LAST:event_optionsButtonActionPerformed
    
    private void algorithmComboBoxActionPerformed(
            ActionEvent evt) {//GEN-FIRST:event_algorithmComboBoxActionPerformed
        String selectedAlgorithm = (String) algorithmComboBox.getSelectedItem();
        optionsGUI = algorithmConfigurationManager.getByName(selectedAlgorithm);
        optionsButton.setEnabled(optionsGUI != null);
        optionsTextArea.setText((optionsGUI != null) ? optionsGUI.getDescription() : "");
        updateVariableListCombobox();
    }//GEN-LAST:event_algorithmComboBoxActionPerformed
    
    
    private void algorithmTypeRadioButtonActionPerformed(ActionEvent evt) {
        setAlgorithmDefaults();
    }
    
    private void setAlgorithmDefaults() {
        setDefaultAlgorithmConfiguration(discriminativeAlgorithmType.isSelected());
        jPanel3.revalidate();
    }
    
    
    private void setDefaultAlgorithmConfiguration(boolean discriminative) {
        
        variableListCombobox.setEnabled(discriminative);
        variableListCombobox.setVisible(discriminative);
        classVariableLabel.setVisible(discriminative);
        algorithmComboBox.setModel(new DefaultComboBoxModel(
                (discriminative ? LearningManager.getDiscriminativeAlgorithmNames() : LearningManager.getGenerativeAlgorithmNames()).toArray()));
        variableListCombobox.setModel(new DefaultComboBoxModel(getSelectedVariables().toArray()));
        if (!discriminative) {
            variableListCombobox.setSelectedItem(null);
        }
        selectedAlgorithm = (String) algorithmComboBox.getSelectedItem();
        optionsGUI = algorithmConfigurationManager.getByName(selectedAlgorithm);
        optionsButton.setEnabled(optionsGUI != null);
        optionsTextArea.setText((optionsGUI != null) ? optionsGUI.getDescription() : "");
    }
    
    
    private static void resetVariablePanel() {
        discretizeComboBox.setSelectedIndex(0);
        missingValuesComboBox.setSelectedIndex(0);
        numIntervalsCheckBox.setSelected(false);
        allVariablesRadioButton.setSelected(true);
        numIntervalsSpinner.setValue(2);
        numIntervalsSpinner.setEnabled(false);
        varSelectionPanel.removeAll();
        missingValuesPanel.removeAll();
        discretizePanel.removeAll();
        numIntervalsPanel.removeAll();
    }
    
    private void updateVariableSelectionPanel() {
        if (database == null) {
            return;
        }
        varSelectionPanel.removeAll();
        missingValuesPanel.removeAll();
        discretizePanel.removeAll();
        numIntervalsPanel.removeAll();
        
        allVariablesRadioButton.setEnabled(true);
        selectedVariablesRadioButton.setEnabled(true);
        
        isNumeric = new boolean[database.getVariables().size()];
        
        int variableIndex = 0;
        for (Variable variable : database.getVariables()) {
            /*JComboBox preprocessOptions = new JComboBox(new javax.swing.
                    DefaultComboBoxModel(AbsentValues.getOptions()));*/
            JComboBox<String> preprocessOptions = new JComboBox<String>();
            preprocessOptions.addItem(stringDatabase.getString("Learning.MissingValues.KeepMissing"));
            preprocessOptions.addItem(stringDatabase.getString("Learning.MissingValues.Eliminate"));
            preprocessOptions.setSelectedItem(0);
            preprocessOptions.setPreferredSize(new Dimension(225, 18));
            JCheckBox varSelect = new JCheckBox(variable.getName());
            varSelect.setPreferredSize(new Dimension(175, 18));
            varSelect.setEnabled(false);
            boolean select = true;
            if (modelNetVariablesRadioButton.isSelected()) {
                select = modelNet.containsVariable(variable.getName());
            }
            varSelect.setSelected(select);
            /*JComboBox discretizeOptions = new JComboBox(new javax.swing.
                    DefaultComboBoxModel(Discretization.getOptions()));*/
            JComboBox<String> discretizeOptions = new JComboBox<String>(
                    new DefaultComboBoxModel<String>());
            discretizeOptions.addItem(stringDatabase.getString("Learning.Discretize.NoDiscretize"));
            discretizeOptions.addItem(stringDatabase.getString("Learning.Discretize.SameFreq"));
            discretizeOptions.addItem(stringDatabase.getString("Learning.Discretize.SameWidth"));
            if (modelNet != null) {
                discretizeOptions.addItem(stringDatabase.getString("Learning.Discretize.ModelNet"));
            }
            discretizeOptions.setSelectedItem(0);
            discretizeOptions.setPreferredSize(new Dimension(175, 18));
            discretizeOptions.addItemListener(new ItemListener() {
                @SuppressWarnings("unchecked") @Override public void itemStateChanged(ItemEvent arg0) {
                    int i = 0;
                    for (Component comboBox : discretizePanel.getComponents()) {
                        if (comboBox.equals(arg0.getSource())) {
                            numIntervalsPanel.getComponent(i).setEnabled(
                                    isNumeric[i] && ((JComboBox<String>) comboBox).getSelectedIndex() > 0
                                            && !numIntervalsCheckBox.isSelected());
                        }
                        ++i;
                    }
                }
            });
            JSpinner numIntervals = new JSpinner(new SpinnerNumberModel(2, 2, 20, 1));
            numIntervals.setPreferredSize(new Dimension(50, 18));
            isNumeric[variableIndex] = Discretization.isNumeric(variable);
            discretizeOptions.setEnabled(isNumeric[variableIndex] && discretizeComboBox.getSelectedIndex() == 0);
            /* If there is a model net and the variable is in the model net
             * and is discretized, then the default option should be 'As in model'*/
            if (modelNet != null) {
                VariableType variableTypeInModel = modelNet.getNode(variable.getName()).getVariable()
                                                           .getVariableType();
                if (variableTypeInModel == VariableType.DISCRETIZED) {
                    discretizeOptions.setSelectedItem(stringDatabase.getString("Learning.Discretize.ModelNet"));
                }
            }
            numIntervals.setEnabled(isNumeric[variableIndex] && discretizeOptions.getSelectedIndex() > 1);
            
            varSelectionPanel.add(varSelect);
            missingValuesPanel.add(preprocessOptions);
            discretizePanel.add(discretizeOptions);
            numIntervalsPanel.add(numIntervals);
            variableIndex++;
        }
        
        varSelectionPanel.revalidate();
        missingValuesPanel.revalidate();
        discretizePanel.revalidate();
        numIntervalsPanel.revalidate();
    }
    
    private List<Variable> getSelectedVariables() {
        List<Variable> variables = new ArrayList<Variable>();
        
        for (Component comp : varSelectionPanel.getComponents()) {
            if (((JCheckBox) comp).isSelected()) {
                variables.add(database.getVariable(((JCheckBox) comp).getText()));
            }
        }
        return variables;
    }
    
    /**
     * Places the nodes in a sensible way instead of putting them all in the same point
     *
     * @param learnedNet
     */
    private static void placeNodesInLearnedNet(ProbNet learnedNet) {
        double top = 0.0;
        double bottom = 500.0;
        double left = 100.0;
        double right = 800.0;
        
        ProbNet graph = learnedNet.copy();
        List<List<Node>> nodesInLevels = new ArrayList<List<Node>>();
        while (!graph.getNodes().isEmpty()) {
            // Look for the leaves
            List<Node> leaves = new ArrayList<>();
            for (Node node : graph.getNodes()) {
                if (node.getChildren().isEmpty()) {
                    leaves.add(node);
                }
            }
            for (Node leave : leaves) {
                graph.removeNode(leave);
            }
            nodesInLevels.add(leaves);
        }
        
        double verticalStep = (bottom - top) / nodesInLevels.size();
        double currentY = bottom;
        for (List<Node> nodes : nodesInLevels) {
            double currentX = left;
            double horizontalStep = (right - left) / nodes.size();
            for (Node node : nodes) {
                Node realNode = learnedNet.getNode(node.getName());
                realNode.setCoordinateX(currentX);
                realNode.setCoordinateY(currentY);
                currentX += horizontalStep;
            }
            currentY -= verticalStep;
        }
        
    }
    
    private void placeNodesInCircle(ProbNet probNet) {
        List<Node> nodes = new ArrayList<Node>();
        if (selectedClassVariable != null && !selectedClassVariable.isEmpty()) {
            nodes.add(probNet.getNode(selectedClassVariable));
        }
        nodes.addAll(probNet.getNodes()
                            .stream()
                            .filter(n -> n.getName() != selectedClassVariable)
                            .toList());
        
        double radius = 250 + nodes.size() * 2;
        double margin = 100;
        Point2D center = new Point2D.Double(radius + margin, radius + margin);
        for (int i = 0; i < nodes.size(); ++i) {
            double rad = 2 * Math.PI * i / nodes.size();
            Node node = nodes.get(i);
            if (node != null) {
                node.setCoordinateX(center.getX() + Math.sin(rad) * radius);
                node.setCoordinateY(center.getY() - Math.cos(rad) * radius);
            }
        }
    }
    // End of variables declaration//GEN-END:variables
    
    
    private void setClassVariable(LearningAlgorithm learningAlgorithm) {
        selectedClassVariable = variableListCombobox.getSelectedItem()
                                                    .toString() != null && !variableListCombobox.getSelectedItem()
                                                                                                .toString()
                                                                                                .isEmpty() ?
                variableListCombobox.getSelectedItem().toString() : "";
        learningAlgorithm.setClassVariableName(selectedClassVariable);
    }
    
}

