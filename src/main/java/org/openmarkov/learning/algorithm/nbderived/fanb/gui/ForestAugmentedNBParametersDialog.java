package org.openmarkov.learning.algorithm.nbderived.fanb.gui;

import org.openmarkov.core.exception.UnreachableException;
import org.openmarkov.core.io.database.CaseDatabase;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.learning.algorithm.nbderived.fanb.ForestAugmentedNBAlgorithm;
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
 * Dialog showing the options and parameters of the Forest Augmented Naive Bayes (FAN) algorithm.
 *
 * @author Manuel Arias
 */
@SuppressWarnings("serial")
@AlgorithmConfiguration(algorithm = ForestAugmentedNBAlgorithm.class)
public class ForestAugmentedNBParametersDialog extends AlgorithmParametersDialog {

    private final String unconditionedMetric = "MutualInformation";
    private final String conditionedMetric = "ConditionalMutualInformation";
    private final MetricManager metricManager;

    public ForestAugmentedNBParametersDialog(JFrame parent, boolean modal) {
        super(parent, modal);
        metricManager = new MetricManager();
        initStandardLayout("Learning.FANB.Title");
    }

    @Override
    public String getDescription() {
        return stringDatabase.getString("Learning.FANB.Metrics") + ": "
                + getStringFromCamelCaseExpression(unconditionedMetric) + ", "
                + getStringFromCamelCaseExpression(conditionedMetric) + System.lineSeparator()
                + stringDatabase.getString("Learning.Alpha") + ": " + alphaParameter;
    }

    @Override
    public LearningAlgorithm getInstance(ProbNet probNet, CaseDatabase database) {
        return new ForestAugmentedNBAlgorithm(probNet, database,
                getMetricByName(conditionedMetric),
                getMetricByName(unconditionedMetric),
                Double.parseDouble(alphaParameter));
    }

    private Metric getMetricByName(String metricName) {
        try {
            return (Metric) Arrays.stream(metricManager.getMetricByName(metricName).getConstructors())
                                  .iterator()
                                  .next()
                                  .newInstance();
        } catch (InstantiationException | IllegalAccessException | IllegalArgumentException |
                 InvocationTargetException e) {
            throw new UnreachableException(e);
        }
    }

    public String getMetric() {
        return unconditionedMetric;
    }
}
