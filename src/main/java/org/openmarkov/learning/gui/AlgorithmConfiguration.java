package org.openmarkov.learning.gui;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.openmarkov.core.learning.algorithm.LearningAlgorithm;

@Retention(RetentionPolicy.RUNTIME)
@Target (ElementType.TYPE)
public @interface AlgorithmConfiguration {
    Class<? extends LearningAlgorithm> algorithm();
}
