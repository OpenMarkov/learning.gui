package org.openmarkov.learning.algorithm.nbderived.treeaugmentednb.gui;

import org.openmarkov.core.exception.UnreachableException;
import org.openmarkov.core.io.database.CaseDatabase;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.learning.metric.Metric;
import org.openmarkov.learning.metric.annotation.MetricManager;
import org.openmarkov.learning.algorithm.nbderived.treeaugmentednb.TreeAugmentedNBAlgorithm;
import org.openmarkov.learning.core.algorithm.LearningAlgorithm;
import org.openmarkov.learning.gui.AlgorithmConfiguration;
import org.openmarkov.learning.gui.AlgorithmParametersDialog;

import javax.swing.*;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;

import static org.openmarkov.learning.algorithm.nbderived.common.util.CommonUtils.getStringFromCamelCaseExpression;

/**
 * Dialog showing the options and parameters of the Tree Augmented Naive Bayes (TAN) algorithm.
 *
 * @author Manuel Arias
 */
@SuppressWarnings("serial")
@AlgorithmConfiguration(algorithm = TreeAugmentedNBAlgorithm.class)
public class TreeAugmentedNBParametersDialog extends AlgorithmParametersDialog {

    private final String metric = "ConditionalMutualInformation";
    private final MetricManager metricManager;

    public TreeAugmentedNBParametersDialog(JFrame parent, boolean modal) {
        super(parent, modal);
        metricManager = new MetricManager();
        initStandardLayout("Learning.TreeAugmentedNaiveBayes.Title");
    }

    @Override
    public String getDescription() {
        return stringDatabase.getString("Learning.TreeAugmentedNaiveBayes.Metric") + ": "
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
            return new TreeAugmentedNBAlgorithm(probNet, database, metricInstance,
                                                Double.parseDouble(alphaParameter));
        } catch (InstantiationException | IllegalAccessException | IllegalArgumentException |
                 InvocationTargetException e) {
            throw new UnreachableException(e);
        }
    }

    public String getMetric() {
        return metric;
    }
}
