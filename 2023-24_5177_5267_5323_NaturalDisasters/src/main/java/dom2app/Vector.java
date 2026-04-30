package dom2app;

import java.util.List;

import org.apache.commons.math3.stat.descriptive.DescriptiveStatistics;
import org.apache.commons.math3.stat.regression.SimpleRegression;
import org.apache.commons.math3.util.Pair;

public class Vector implements IMeasurementVector  {
	
	private String countryName;
	private String indicatorString;
	private List<Pair<Integer, Integer>> measurements;
	
	public Vector(String countryName,String indicatorString,List<Pair<Integer, Integer>> measurements) {
		this.countryName = countryName;
		this.indicatorString = indicatorString;
		this.measurements = measurements;
	}
	/**
	 * Returns the name of the country
	 * @return a String with the name of the country
	 */
	public String getCountryName(){
		
		return countryName;
	}

	/**
	 * Returns the name of the disaster type
	 * @return a String with the name of the disaster type
	 */
	public String getIndicatorString() {
		
		return indicatorString;
	}

	/**
	 * Returns the data of the combination <country, indicator> 
	 * @return a List of Pairs of <year, value> recording the number of incidents of each year for the combination <country, indicator>
	 */
	public List<Pair<Integer, Integer>> getMeasurements(){
		
		return measurements;
	}
		
		
	/**
	 * Returns a string with the descriptive stats for a measurement vector
	 * @return a String with the descriptive stats for a measurement vector
	 */
	public String getDescriptiveStatsAsString() {
		
		if(measurements==null || measurements.isEmpty()) {
			return "Not measurements available";
		}
		DescriptiveStatistics stats = new DescriptiveStatistics();
		for(Pair<Integer, Integer> xyPair: measurements) {
			int value = xyPair.getSecond();
			stats.addValue(value);
			
		}

		long count = stats.getN();
		double minD = stats.getMin();
		double gMean = stats.getGeometricMean();
		double mean = stats.getMean();
		double medianD = stats.getPercentile(50);
		double maxD = stats.getMax();
		double kurtosis = stats.getKurtosis();
		double stdev = stats.getStandardDeviation();
		double sumD = stats.getSum();
		
		
	    return "\nThe DescriptiveStats : \nmin = " + minD + "\nmax = " + maxD + "\nmean = " + mean + "\nmedian = " + medianD + 
	    		"\ncount: "+ count+"\ngMean: "+ gMean+ "\nkurtosis: " + kurtosis+"\nstdev: " + stdev + "sumD: " + sumD ;
	    
		
	}
	public String getLabel(double slope) {
		if (Double.isNaN(slope)) {
			return "Tendency Undefined";
		}	
		else if(slope > 0.1) {
			return "Increased Tendency";
		}	
		else if(slope < -0.1) {
			return "Decreased Tendency";
			
		}return "Tendency stable";
		}

	/**
	 * a string with the regression results for a measurement vector
	 * @return a String with the regression results for a measurement vector
	 */
	public String getRegressionResultAsString() {
		if(measurements==null || measurements.isEmpty()) {
			return "Not measurements here available";
		}
		double intercept;
		double slope;
		SimpleRegression reg = new SimpleRegression();
		for(Pair<Integer, Integer> measure : measurements) {
			reg.addData(measure.getKey(),measure.getValue());
		}
		double slopeError;
		slopeError = reg.getSlopeStdErr();
		
		intercept=reg.getIntercept();
		slope = reg.getSlope();
		String mySlope = slope+" ";
		String myIntercept = intercept+" ";
		String mySlopeError = slopeError+" ";
		
		return "\nThe results of the Reggression are: \nintercept: "+ myIntercept +  " \nslope:  " + mySlope+ "\nmySlopeError: "+ mySlopeError+ "\n" + getLabel(slope)+ " ";
	}

		
}
