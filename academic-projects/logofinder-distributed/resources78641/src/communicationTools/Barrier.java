package communicationTools;

import java.util.ArrayList;
import java.util.List;


/*
* LogoFinderApp
* PCD 2019/2020
* @author Elsa Teixeira, N.78641, LEI
* 
*/
public class Barrier<T> {

	private List<SearchResult> list;
	private int totalRequiredResults;
	private int currentResults;

	/*
	 * Constructor
	 */
	public Barrier(int totalRequiredResults) {
		list = new ArrayList<SearchResult>();
		currentResults = 0;
		this.totalRequiredResults = totalRequiredResults;

	}

	/*
	 * Adds search result to the list; If the number of current
	 * results equals the total required, thread that gets total results will be
	 * notified.
	 */
	public synchronized void addResult(SearchResult result) {
		list.add(result);
		System.out.println("BARRIER: result added. Points in this result: " + result.getMatchPoint());
		currentResults++;
		if (currentResults == totalRequiredResults)
			notify();   
	}

	/*
	 * Returns a list with the whole search results of a client
	 */
	public synchronized List<SearchResult> getResults() {
		try {
			while (currentResults < totalRequiredResults) {
				wait();
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
		System.out.println("BARRIER: result removed from Barrier. ");
		currentResults = 0;
		List<SearchResult> result = list;
		list = new ArrayList<>();
		return result;
	}
	
	
}
