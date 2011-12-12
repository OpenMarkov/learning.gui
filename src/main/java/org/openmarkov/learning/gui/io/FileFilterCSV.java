/*
* Copyright 2011 CISIAD, UNED, Spain
*
* Licensed under the European Union Public Licence, version 1.1 (EUPL)
*
* Unless required by applicable law, this code is distributed
* on an "AS IS" basis, WITHOUT WARRANTIES OF ANY KIND.
*/

package org.openmarkov.learning.gui.io;

import java.io.File;

import org.openmarkov.core.gui.localize.StringResource;
import org.openmarkov.core.gui.localize.StringResourceLoader;


public class FileFilterCSV extends FileFilterBasic {

    /**
     * String resource.
     */
    private StringResource stringResource;

    /**
     * Extension of the files that match this filter.
     */
    private String filterExtension = "csv";


    /**
     * Create a new instance and create a new string resource.
     */
    public FileFilterCSV() {
        super();
        stringResource =
            StringResourceLoader.getUniqueInstance().getBundleDialogs();
    }


    /**
     * Accepts all the directories and file whose extension is 'csv'.
     */
    @Override
    public boolean accept(File file) {
        boolean result = super.accept(file);
        String fileExtension;

        if (! result) {
            fileExtension = getExtension(file);
            return (fileExtension.equals(filterExtension));
        }
        return true;
    }


    /**
     * Returns the description of the CSV files
     * 
     * @return a string representing the description of the files type
     */
    @Override
    public String getDescription() {
        return stringResource.getString("CarmenFileExtension.Description")
            + " (*." + filterExtension + ")";
    }


    /**
     * Returns the extension of the files that match this filter.
     * 
     * @return accepted extension by the filter.
     */
    @Override
    protected String getFilterExtension() {
        return filterExtension;
    }

}
