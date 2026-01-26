/*
 * Copyright (c) CISIAD, UNED, Spain,  2019. Licensed under the GPLv3 licence
 * Unless required by applicable law or agreed to in writing,
 * this code is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OF ANY KIND.
 */

package org.openmarkov.learning.gui;

import org.jetbrains.annotations.NotNull;
import org.openmarkov.core.exception.UnreacheableException;
import org.openmarkov.learning.core.algorithm.LearningAlgorithmType;
import org.openmarkov.plugin.PluginSearch;

import javax.swing.*;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.stream.Stream;

public class AlgorithmConfigurationManager {
    private HashMap<String, Class<? extends AlgorithmParametersDialog>> algorithmConfigurations;
    private JFrame parent;
    
    /**
     * Constructor for AlgorithmConfigurationManager.
     */
    @SuppressWarnings("unchecked") public AlgorithmConfigurationManager(JFrame parent) {
        this.parent = parent;
        algorithmConfigurations = new HashMap<>();
        AlgorithmConfigurationManager.findAllAlgorithmsConfigurations().forEach(plugin -> {
            AlgorithmConfiguration lAnnotation = plugin.getAnnotation(AlgorithmConfiguration.class);
            LearningAlgorithmType learningAlgorithmType = lAnnotation.algorithm()
                                                                     .getAnnotation(LearningAlgorithmType.class);
            this.algorithmConfigurations.put(learningAlgorithmType.name(), plugin);
        });

    }
    
    /**
     * Returns a learning algorithm by name.
     *
     * @param algorithmName the algorithm name.
     * @return a learning algorithm.
     */
    public final AlgorithmParametersDialog getByName(String algorithmName) {
        AlgorithmParametersDialog instance = null;
        try {
            Class<? extends AlgorithmParametersDialog> algorithmOptionsGUIClass = algorithmConfigurations
                    .get(algorithmName);
            if (algorithmOptionsGUIClass != null) {
                instance = algorithmOptionsGUIClass.getConstructor(JFrame.class, boolean.class)
                                                   .newInstance(parent, true);
            }
        } catch (IllegalAccessException | NoSuchMethodException | InstantiationException | InvocationTargetException e) {
            throw new UnreacheableException(e);
        }
        return instance;
    }
    
    /**
     * Finds all learning algorithms.
     *
     * @return a list of learning algorithms.
     */
    private static @NotNull Stream<Class<? extends AlgorithmParametersDialog>> findAllAlgorithmsConfigurations() {
        return PluginSearch.init()
                           .annotatedWith(AlgorithmConfiguration.class)
                           .childrenOf(AlgorithmParametersDialog.class)
                           .stream();
    }
    
}
