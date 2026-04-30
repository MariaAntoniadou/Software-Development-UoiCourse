package engine;

import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Set;

import org.apache.commons.math3.util.Pair;

import java.util.ArrayList;
import java.util.HashSet;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.util.Scanner;

import dom2app.IMeasurementVector;
import dom2app.ISingleMeasureRequest;
import dom2app.SingleMeasureRequest;
import dom2app.Vector;

public class MainController implements IMainController {
	
	
	private ISingleMeasureRequest SMRequest;
	private IMeasurementVector vector;
	private List<IMeasurementVector> listOfVectors;
	private String fileName;
	private String delimiter;
	private String countryName;
	private String indicatorString;
	private String requestName;
	private int startYear;
	private int endYear;
	public MainController() {
	
		
	}
	/**
	 * Takes a structured text file as input and converts its contents to a List<MeasurementVector>  
	 * 
	 * @param fileName a String with the path of the file to load
	 * @param delimiter a String that denotes the delimiter of the fields inside each  line (e.g., "\t" or ",", or "|")
	 * @return a List<IMeasurementVector> with each line of the file represented as a MeasurementVector object
	 * @throws FileNotFoundException when a fileName specified is not present as a file
	 * @throws IOException if sth goes wrong during the reading of the input file
	 * @see dom2app.IMeasurementVector
	 */
	public List<IMeasurementVector> load(String fileName, String delimiter) throws FileNotFoundException, IOException{
		
		this.fileName=fileName;
		this.delimiter = delimiter;
		listOfVectors = new ArrayList<>();
		//IMeasurementVector vector;
		FileInputStream inputStream = new FileInputStream(fileName); 
		try (Scanner inputReader = new Scanner(inputStream)) {
			String line = inputReader.nextLine();
			String[] firstLineSplited= line.split(delimiter);
			String[] lineSplited;
			String[] lineSplited2;
			
			
			while(inputReader.hasNextLine()) {
				line = inputReader.nextLine();
				lineSplited=line.split("\"");
				List<Pair<Integer,Integer>> pairsYV = new ArrayList<>();
				int j=5;
				
				if(lineSplited.length==1) {
					lineSplited=line.split(delimiter);
					for(int i=5; i<lineSplited.length; i++) {
						if(lineSplited[i].isEmpty()||lineSplited[i]==null) {
							
							pairsYV.add(new Pair<>(Integer.parseInt(firstLineSplited[j]),0));
							j++;
						}else {
							
							pairsYV.add(new Pair<>(Integer.parseInt(firstLineSplited[j]),Integer.parseInt(lineSplited[i])));
							j++;
						}
					 vector = new Vector(lineSplited[1],lineSplited[4],pairsYV);
					 listOfVectors.add(vector);
					}
				}else {
					lineSplited2= lineSplited[2].split(delimiter);
					for(int i=3; i<lineSplited2.length; i++) {
						if(lineSplited2[i].isEmpty()||lineSplited2[i]==null) {
							
							pairsYV.add(new Pair<>(Integer.parseInt(firstLineSplited[j]),0));
							j++;
						}else {
						
							pairsYV.add(new Pair<>(Integer.parseInt(firstLineSplited[j]),Integer.parseInt(lineSplited2[i])));
							j++;
						}
					
					}
				vector = new Vector(lineSplited[1],lineSplited2[2],pairsYV);
				listOfVectors.add(vector);
				

				}
			}
			inputReader.close();

		} catch (NumberFormatException e) {
			
			System.exit(0);
		}
		

		return listOfVectors;
		
	}
	
	
	public List<IMeasurementVector>  getListOfVectors() {
		
		return listOfVectors;
	}

	/**
	 * A request to the server that selects a specific country and a specific indicator 
	 * 
	 * @param requestName a String with the name that the request will take
	 * @param countryName a String with the name of the country
	 * @param indicatorString a String with the name of the indicator
	 * @return a new ISingleMeasureRequest with the result of the request 
	 * @throws IllegalArgumentException if any of the arguments is an empty string
	 * @see dom2app.ISingleMeasureRequest
	 */
	public ISingleMeasureRequest findSingleCountryIndicator(String requestName, String countryName, String indicatorString)
			throws IllegalArgumentException{
		this.requestName = requestName;
		this.countryName = countryName;
		this.indicatorString = indicatorString;
		List<IMeasurementVector> lst;
		try {
			lst = load(fileName,delimiter);
			for(IMeasurementVector v: lst) {
				if(v.getCountryName().equals(countryName)) {
					if(v.getIndicatorString().equals(indicatorString)) {
						vector = new Vector(countryName,indicatorString,v.getMeasurements());
					}
				}
			}
		} catch (FileNotFoundException e) {
			System.exit(0);
		} catch (IOException e) {
			System.exit(0);
		}
		
		SMRequest = new SingleMeasureRequest(requestName,vector);
		return SMRequest;
		
		
	}

	/**
	 * A request to the server that selects a specific country and a specific indicator for a time range
	 * 
	 * The semantics of the time range are closed [startYear,endYear]
	 * 
	 * @param requestName a String with the name that the request will take
	 * @param countryName a String with the name of the country
	 * @param indicatorString a String with the name of the indicator
	 * @param startYear an Integer with the first year of the range that interests us (included) 
	 * @param endYear an Integer with the last year of the range that interests us (included) 
	 * @return a new ISingleMeasureRequest with the result of the request 
	 * @throws IllegalArgumentException if any of the arguments is an empty string, or, end < start year
	 * @see dom2app.ISingleMeasureRequest
	 */
	public ISingleMeasureRequest findSingleCountryIndicatorYearRange(String requestName, String countryName,
			String indicatorString, int startYear, int endYear) throws IllegalArgumentException{
		this.requestName = requestName;
		this.countryName = countryName;
		this.startYear = startYear;
		this.endYear = endYear;
		this.indicatorString = indicatorString;
		List<IMeasurementVector> lst;
		try {
			lst = load(fileName,delimiter);
			for(IMeasurementVector v: lst) {
				if(v.getCountryName().equals(countryName)) {
					if(v.getIndicatorString().equals(indicatorString)) {
						List<Pair<Integer,Integer>> measure = new ArrayList<>();
						for(Pair<Integer,Integer> p : v.getMeasurements()) {
							if(startYear<=p.getKey() && p.getKey()<=endYear) {
								measure.add(p);
							}
						}
						
						
						
						vector = new Vector(countryName,indicatorString,measure);
					}
				}
			}
		} catch (FileNotFoundException e) {
			System.exit(0);
			
		} catch (IOException e) {
			System.exit(0);
		}
		
		
		SMRequest = new SingleMeasureRequest(requestName,vector);
		return SMRequest;
		
		
		
	}

	/**
	 * A set of strings with all the request names made so far to the server
	 * 
	 * We use the term find* requests to refer to all the requests that dig up ISingleMeasureRequest from the loaded collection.
	 * The server is obliged to keep track of every find* request, and be able to return the names of these requests
	 * 
	 * @return A set of strings with all the request names made so far to the server
	 */
	public Set<String> getAllRequestNames(){
		
		Set<String> server = new HashSet<>();
		server.add((findSingleCountryIndicator(requestName,countryName,indicatorString)).getRequestName());   
		server.add((findSingleCountryIndicatorYearRange(requestName,countryName,indicatorString, startYear, endYear)).getRequestName());   
		
		return server;
		
		
	}

	/**
	 * Asks the server to find a specific request and return it as an ISingleMeasureRequest
	 * @param requestName A String with the request name
	 * @return an ISingleMeasureRequest object with the retrieved request's data; or null if the request does not exist
	 * @see dom2app.ISingleMeasureRequest
	 */
	public ISingleMeasureRequest getRequestByName(String requestName) {
		
		Set<String> server2 = new HashSet<>();
		server2 = getAllRequestNames();
		for(String s: server2) {
			if(s.equals(requestName)){
				ISingleMeasureRequest request = findSingleCountryIndicator(requestName, countryName, indicatorString);

				if (request != null){

					return request;

				}

				request = findSingleCountryIndicatorYearRange(requestName, countryName, indicatorString, startYear, endYear);

	            if (request != null){

	                return request;

	            }
			}
		}
		return null;
		
	}

	/**
	 * Computes the regression for the data of the request and returns an updated ISingleMeasureRequest
	 * 
	 * @param requestName A String with the name of the request
	 * @return an updated ISingleMeasureRequest with regression data, if the respective request exists and has an IMeasurementVector with data; null otherwise
	 * @see dom2app.ISingleMeasureRequest
	 */
	public ISingleMeasureRequest getRegression(String requestName) {
		SMRequest = new SingleMeasureRequest(requestName,vector);
		if(!(SMRequest==null)) {
			SMRequest.getRegressionResultString();
			return SMRequest;
		}
		return null;
	}

	/**
	 * Computes the descriptive stats for the data of the request and returns an updated ISingleMeasureRequest
	 * 
	 * @param requestName A String with the name of the request
	 * @return an updated ISingleMeasureRequest with descriptive stats, if the respective request exists and has an IMeasurementVector with data; null otherwise
	 * @see dom2app.ISingleMeasureRequest
	 */
	public ISingleMeasureRequest getDescriptiveStats(String requestName) {
		SMRequest = new SingleMeasureRequest(requestName,vector);
		if(!(SMRequest==null)) {
			SMRequest.getDescriptiveStatsString();
			return SMRequest;
		}
		return null;
		
	}

	/**
	 * Outputs the contents of an existing request in a report file.
	 * 
	 * The user needs to specify the path and the type of the report.
	 * The report type can be either text, or markdown, or html.
	 * 
	 * @param outputFilePath A String with the path of the output file
	 * @param requestName A String with the name of the request to be reported
	 * @param reportType A String that is either "text" for text, "md" for markdown, "html" for html
	 * @return an integer with the number of lines written; -1 if sth goes wrong
	 * @throws IOException if sth goes wrong during the writing of the output file
	 */
	public int reportToFile(String outputFilePath, String requestName, String reportType) throws IOException{
		
		ISingleMeasureRequest request = getRequestByName(requestName);
		String report = null;
		switch(reportType.toLowerCase()) {
		
			case "text":
				report = request.getRequestName() + "\n";
				report +="Country: " +(request.getAnswer()).getCountryName() + "\n";
				report +="Indicator: "+(request.getAnswer()).getIndicatorString() + "\n";
				report += "Year Value\n";
				for(Pair<Integer,Integer> pair :(request.getAnswer()).getMeasurements()) {
					report+=pair.getKey() + " " + pair.getValue() + "\n";
				}
				
				report +=request.getDescriptiveStatsString() + "\n";
				report +=request.getRegressionResultString() + "\n";
				try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFilePath))) {
		             writer.write(report);
		         } 
				break;
			case "md":
			    report= "#" + request.getRequestName() + "\n\n";
			    report += "*Country:* " + (request.getAnswer()).getCountryName() + "\n";
			    report += "*Indicator:* " + (request.getAnswer()).getIndicatorString() + "\n\n";
			    report += "| Year | Value |\n";
			    report += "|------|-------|\n";
			    for (Pair<Integer, Integer> pair : (request.getAnswer()).getMeasurements()) {
			    	report += "| " + pair.getKey() + " | " + pair.getValue() + " |\n";
			    }
			    report += "\n" + request.getDescriptiveStatsString() + "\n";
			    report += request.getRegressionResultString();

			    try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFilePath))) {
			        writer.write(report);
			    }
			    break;		
				case "html":
					report ="<!DOCTYPE html>\n" +
		                    "<html>\n" +
		                    "<head>\n" +
					"<title> Natural Disaster </title>\n"+
					 "<h5>" +request.getRequestName() + " </h5>\n"+
					 "<p><i>Country: " +(request.getAnswer()).getCountryName() + " "+
					 "Indicator: "+(request.getAnswer()).getIndicatorString()+ " </i></p>\n"+
					 "<p>Year Value  </p>\n";
					for(Pair<Integer,Integer> pair :(request.getAnswer()).getMeasurements()) {
						report+=  "<p>"+pair.getKey() + " " + pair.getValue() +  "</p>";
					}
					
					report += "<p>"+request.getDescriptiveStatsString() + " </p>\n" +
					"<p>"+request.getRegressionResultString() + " </p>\n"+
					"</body>\n" +"</html>";
					 
					try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFilePath))) {
			             writer.write(report);
			         } 
					break;		
		}
		FileInputStream inputStream = new FileInputStream(outputFilePath); 
		String line;
		try (Scanner inputReader = new Scanner(inputStream)) {
			line = inputReader.nextLine();
			int count = 1;
			while(inputReader.hasNextLine()) {
				count++;
				line = inputReader.nextLine();
			}
			return count;
		}
		catch (NumberFormatException e) {
			
			System.exit(-1);
		}
		 
		return -1;
		 
		
	}

}


