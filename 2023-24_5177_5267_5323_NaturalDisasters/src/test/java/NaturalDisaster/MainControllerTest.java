package NaturalDisaster;

import engine.MainController;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.IOException;
import java.util.List;
import java.util.Set;

import org.junit.Before;
import org.junit.Test;

import dom2app.IMeasurementVector;
import dom2app.ISingleMeasureRequest;

public class MainControllerTest {

	
	private MainController mainController;

    @Before
    public void setUp() {
        mainController = new MainController();
        // Additional setup if needed
    }
    @Test
    public void testLoadHappy() {
        // Test the load method
        try {
            List<IMeasurementVector> vectors = mainController.load("src/test/resources/input/_ClimateRelatedDisastersFull.tsv", "\t");
            assertNotNull("List of Vectors should not be null",vectors);
            assertFalse("List of Vectors should not be empty",vectors.isEmpty());
            // Add more assertions based on expected behavior
        } catch (IOException e) {
            fail("Exception thrown while loading file: " + e.getMessage());
        }
    }
    @Test
    
    public void testFindSingleCountryIndicatorRainy() {
       
    	testLoadHappy();
    	
    
       try {
    	   
        ISingleMeasureRequest request= mainController.findSingleCountryIndicator("GR-TOT", "Athina", "tottt");
        assertNotNull(request);
        assertEquals("Athina", (request.getAnswer()).getCountryName());
        assertEquals("tottt", (request.getAnswer()).getIndicatorString());
       
       }catch(IllegalArgumentException e ) {
    	   fail("Exception thrown file while finding single country indicator: " + e.getMessage());
       }
    
    }
    @Test
    public void testFindSingleCountryIndicatorYearRangeHappy() {
        
    	testLoadHappy();
   
       
    	try {
	        ISingleMeasureRequest request = mainController.findSingleCountryIndicatorYearRange("GR-TOT", "Greece", "TOTAL", 1980, 2000);
	        assertNotNull(request);
	        assertEquals("GR-TOT", request.getRequestName());
	        assertEquals("Greece", (request.getAnswer()).getCountryName());
	        assertEquals("TOTAL", (request.getAnswer()).getIndicatorString());
	     
    	}catch(IllegalArgumentException e ) {
     	   fail("Exception thrown file while finding single country indicator startYear endYear: " + e.getMessage());
        }    
    }
    
    @Test
    public void testGetAllRequestNamesHappy() {
        testLoadHappy();
    	Set<String> requestNames = mainController.getAllRequestNames();
        assertNotNull("Should not be null",requestNames);
        
        
    }

    @Test
    public void testGetRequestByNameHappy() {
       
    	testFindSingleCountryIndicatorYearRangeHappy();
        ISingleMeasureRequest request = mainController.getRequestByName("GR-TOT");
        assertNotNull("Should not be null",request); 
    }

    @Test
    public void testGetRegressionHappy() {
        testLoadHappy();
        ISingleMeasureRequest request = mainController.getRegression("GR-TOT");
        assertNotNull("Should not be null",request); 
        
    }

    @Test
    public void testGetDescriptiveStatsHappy() {
    	testLoadHappy();
        ISingleMeasureRequest request = mainController.getDescriptiveStats("GR-TOT");
        assertNotNull("Should not be null",request); 
    }

    @Test
    public void testReportToFileHappy() {
        
    	testFindSingleCountryIndicatorYearRangeHappy();
        try {
        	
            int lines = mainController.reportToFile("src/test/resources/analysisTests.xlsx", "GR-TOT", "txt");
            assertTrue(lines > 0);
        } catch (IOException e) {
            fail("Exception thrown: " + e.getMessage());
        }
    }
    @Test
    public void testLoadRainy() {
        
    	// Test the load method
        try {
            List<IMeasurementVector> vectors = mainController.load("src/test/resources/_ClimateRelatedDisastersFull.tsv", "\t");
            assertNotNull("List of Vectors should not be null",vectors);
            assertFalse("List of Vectors should not be empty",vectors.isEmpty());
            // Add more assertions based on expected behavior
        } catch (IOException e) {
            fail("Exception thrown while loading file: " + e.getMessage());
        }
    }
 
}

