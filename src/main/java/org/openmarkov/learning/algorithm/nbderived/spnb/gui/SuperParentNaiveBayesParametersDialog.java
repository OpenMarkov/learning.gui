package org.openmarkov.learning.algorithm.nbderived.spnb.gui;

import org.openmarkov.core.exception.UnreachableException;
import org.openmarkov.core.io.database.CaseDatabase;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.learning.algorithm.nbderived.spnb.SuperParentNBAlgorithm;
import org.openmarkov.learning.metric.Metric;
import org.openmarkov.learning.metric.annotation.MetricManager;
import org.openmarkov.learning.core.algorithm.LearningAlgorithm;
import org.openmarkov.learning.gui.AlgorithmConfiguration;
import org.openmarkov.learning.gui.AlgorithmParametersDialog;

import javax.swing.*;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;

import static org.openmarkov.learning.algorithm.nbderived.common.util.CommonUtils.getStringFromCamelCaseExpression;

/**
 * Dialog showing the options and parameters of the Super Parent Naive Bayes (SPNB) algorithm.
 *
 * @author Manuel Arias
 */
@SuppressWarnings("serial")
@AlgorithmConfiguration(algorithm = SuperParentNBAlgorithm.class)
public class SuperParentNaiveBayesParametersDialog extends AlgorithmParametersDialog {

    private final String metric = "Accuracy";
    private final MetricManager metricManager;
    private final JCheckBox sameSPCheckbox;

    public SuperParentNaiveBayesParametersDialog(JFrame parent, boolean modal) {
        super(parent, modal);
        metricManager = new MetricManager();

        JLabel sameSPLabel = new JLabel(stringDatabase.getString("Learning.SuperParentNaiveBayes.SameSP") + ":");
        sameSPLabel.setToolTipText(stringDatabase.getString("Learning.SuperParentNaiveBayes.SameSP.Tooltip"));
        sameSPCheckbox = new JCheckBox();
        sameSPCheckbox.setSelected(true);

        initStandardLayout("Learning.SuperParentNaiveBayes.Title",
                new FieldRow(sameSPLabel, sameSPCheckbox));
    }

    @Override
    public String getDescription() {
        return stringDatabase.getString("Learning.SuperParentNaiveBayes.Metric") + ": "
                + getStringFromCamelCaseExpression(metric) + System.lineSeparator()
                + stringDatabase.getString("Learning.Alpha") + ": " + alphaParameter;
    }

    @Override
    public LearningAlgorithm getInstance(ProbNet probNet, CaseDatabase database) {
        try {
            Metric metricInstance = (Metric) Arrays.stream(metricManager.getMetricByName(metric).getConstructors())
                                                   .iterator()
                                                   .next()
                                                   .newInstance();
            return new SuperParentNBAlgorithm(probNet, database, metricInstance,
                                              Double.parseDouble(alphaParameter),
                                              sameSPCheckbox.isSelected());
        } catch (InstantiationException | IllegalAccessException | IllegalArgumentException |
                 InvocationTargetException e) {
            throw new UnreachableException(e);
        }
    }

    public String getMetric() {
        return metric;
    }
}
