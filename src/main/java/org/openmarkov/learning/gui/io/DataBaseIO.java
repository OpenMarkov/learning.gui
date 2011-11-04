
package org.openmarkov.learning.gui.io;

import java.io.IOException;

import org.openmarkov.core.exception.InvalidStateException;
import org.openmarkov.core.exception.NotEnoughMemoryException;
import org.openmarkov.core.exception.ProbNodeNotFoundException;
import org.openmarkov.core.model.network.ProbNet;


/** This class contains some routines to load and save database files.
 * 
 * @author joliva
 * @author manuel      
 * @author fjdiez          
 * @version 1.0
 * @since OpenMarkov 1.0 */
public class DataBaseIO {

    /* Accepted file formats */
    public static final int XLS = 1;
    public static final int DBC = 2;
    public static final int ARFF = 3;
    public static final int CSV = 4;
    
    /** ProbNet structure loaded from the database file */
    static ProbNet probNet=null;
    
    /** Cases read from the database */
    static int[][] cases = null;
    
    /**This method gets the cases from wich the algorithm have to learn and
     * loads the information of the nodes of the net.
     * 
     * @param casesFile <code>String</code> path to the file containing the 
     * cases.
     * @return <code>Probnet</code> Probnet with the nodes read.
     * @throws openmarkov.exceptions.NotEnoughMemoryException
     */
    public static ProbNet openDataBaseFile(String casesFile) 
            throws NotEnoughMemoryException{
        
        try{
            switch (getFileType(casesFile)){
                case XLS:
                    cases = ExcelDataBaseIO.openDBFile(casesFile);
                    probNet = ExcelDataBaseIO.getProbNet();
                    break;
                case DBC:
                    cases = ElviraDataBaseIO.openDBFile(casesFile);
                    probNet = ElviraDataBaseIO.getProbNet();
                    break;
                case ARFF:
                    cases = ArffDataBaseIO.openDBFile(casesFile);
                    probNet = ArffDataBaseIO.getProbNet();
                    break;
                case CSV:
                	cases = CSVDataBaseIO.openDBFile(casesFile);
                    probNet = CSVDataBaseIO.getProbNet();
                    break;
                default:
                    break;
            }
        }
        catch (Exception e){
            e.printStackTrace();
            return null;
        }
        
        return probNet;
    }
    
    /**
     * Saves a database in a file. This method is normally used to convert
     * files from a format to a different format.
     * 
     * @param sourceFileName <code>String</code>
     * @param destinationFileName <code>String</code>
     * @throws IOException if an I/O error has occurred.
     * @throws InvalidStateException 
     * @throws ProbNodeNotFoundException 
     */
    public static void saveDataBaseFile(String sourceFileName, 
    		String destinationFileName) throws IOException, 
    		InvalidStateException, ProbNodeNotFoundException {
        
        int sourceFileType = getFileType(sourceFileName);
        int destinationFileType = getFileType(destinationFileName);
  
        if((sourceFileType != -1) && (destinationFileType != -1)) {
            switch(sourceFileType){
                case (XLS):
                    cases = ExcelDataBaseIO.openDBFile(sourceFileName);
                    if (destinationFileType == DBC){
                        ElviraDataBaseIO.writeElviraDbc(destinationFileName,
                            ExcelDataBaseIO.getProbNet(), cases);
                    }
                    if (destinationFileType == ARFF){
                        ArffDataBaseIO.writeArffDataBase(destinationFileName,
                            ExcelDataBaseIO.getProbNet(), cases);
                    }
                    if (destinationFileType == CSV){
                        CSVDataBaseIO.writeCSVDataBase(destinationFileName,
                            ExcelDataBaseIO.getProbNet(), cases);
                    }
                    break;
                case (DBC):
                    cases = ElviraDataBaseIO.openDBFile(sourceFileName);
                    if (destinationFileType == ARFF){
                        ArffDataBaseIO.writeArffDataBase(destinationFileName,
                            ElviraDataBaseIO.getProbNet(), cases);
                    }
                    if (destinationFileType == XLS){
                        ExcelDataBaseIO.writeExcelDataBase(destinationFileName,
                            ElviraDataBaseIO.getProbNet(), cases);
                    }
                    if (destinationFileType == CSV){
                        CSVDataBaseIO.writeCSVDataBase(destinationFileName,
                            ElviraDataBaseIO.getProbNet(), cases);
                    }
                    break;
                case (ARFF):
                    cases = ArffDataBaseIO.openDBFile(sourceFileName);
                    if (destinationFileType == DBC){
                        ElviraDataBaseIO.writeElviraDbc(destinationFileName,
                            ArffDataBaseIO.getProbNet(), cases);
                    }
                    if (destinationFileType == XLS){
                        ExcelDataBaseIO.writeExcelDataBase(destinationFileName,
                            ArffDataBaseIO.getProbNet(), cases);
                    }
                    if (destinationFileType == CSV){
                        CSVDataBaseIO.writeCSVDataBase(destinationFileName,
                            ArffDataBaseIO.getProbNet(), cases);
                    }
                    break;
                case (CSV):
                	cases = CSVDataBaseIO.openDBFile(sourceFileName);
                    if (destinationFileType == DBC){
                        ElviraDataBaseIO.writeElviraDbc(destinationFileName,
                            ElviraDataBaseIO.getProbNet(), cases);
                    }
                    if (destinationFileType == XLS){
                        ExcelDataBaseIO.writeExcelDataBase(destinationFileName,
                            ElviraDataBaseIO.getProbNet(), cases);
                    }
                    if (destinationFileType == ARFF){
                        ArffDataBaseIO.writeArffDataBase(destinationFileName,
                            ElviraDataBaseIO.getProbNet(), cases);
                    }
                    break;
                default:
                    break;
            }
        } else {
        	throw new IOException("Wrong file format: " + sourceFileName 
        			+ " or " + destinationFileName + ".");
        }
    }

    /**
     * Method to obtain the format of a file.
     *
     * @param name Name of the file.
     * @return
     */
    public static int getFileType(String name){
        String extension = "";
        int i = name.lastIndexOf('.');
        int type = -1;

        if ((i > 0) && (i < (name.length() - 1))) {
            extension = name.substring(i + 1).toLowerCase();
        }
        
        if (extension.equals("xls")) {
            type = XLS;
        } else if (extension.equals("dbc")) {
            type = DBC;
        } else if (extension.equals("arff")) {
            type = ARFF;
        } else if (extension.equals("csv")) {
        	type = CSV;
        }
        return type;
    }
        
    public static ProbNet getProbNet(){
        return probNet;
    }
    
    public static int[][] getCases(){
        return cases;
    }
}
