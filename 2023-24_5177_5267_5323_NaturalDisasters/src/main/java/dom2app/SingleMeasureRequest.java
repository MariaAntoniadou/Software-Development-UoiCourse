package dom2app;

public class SingleMeasureRequest implements ISingleMeasureRequest {
	
	private String requestName;
	private IMeasurementVector vector;
	public SingleMeasureRequest(String requestName ,IMeasurementVector vector ) {
		this.requestName=requestName;
		this.vector = vector;
	}
	/**
	 * A string with the request name
	 * 
	 * @return a string with the request name
	 */
	public String getRequestName() {
		
		return requestName;
	}

	/**
	 * A string with the request's characteristics
	 * 
	 * @return a string with the concatenation of the country name and the requested indicator
	 */
	public String getRequestFilter() {
		
		return " " + requestName;
	}

	/**
	 * A flag on whether there is an IMeasurementVector result computed for the object
	 * 
	 * @return true if there is a an IMeasurementVector result for the object; false otherwise 
	 */
	
	public boolean isAnsweredFlag() {
		
		if(!(vector == null)) {
			return true;
		}
		
		return false;
		
	}

	/**
	 * The measurement vector for the request
	 * @return an IMeasurementVector with the <year,value> pairs of the request
	 */
	public IMeasurementVector getAnswer() {
		
		return  vector;
	}

	/**
	 * A String with the details of the descriptive stats for the request
	 * 
	 * 
	 * A possible result
	 * DescriptiveStatsResult [count=43, min=0, gMean=0.0, mean=1.3488372093023255, median=1, max=5, kurtosis=1.2166134525756198, stdev=1.3071911167558325, sum=58]
	 * @return A String with the details of the descriptive stats for the request
	 */
	public String getDescriptiveStatsString() {
		
		return vector.getDescriptiveStatsAsString();
	}
	
	/**
	 * A String with the details of the regression details for the request
	 * 
	 * A possible result:
	 * RegressionResult [intercept=-30.68166717003926, slope=0.0160072485653881, slopeError=0.016065033273452895, Tendency stable]
	 * @return A String with the details of the regression details for the request
	 */
	public String getRegressionResultString() {
		
		return vector.getRegressionResultAsString();
	}


}
