package communicationTools;

import java.util.Iterator;
import java.util.LinkedList;

/*
* LogoFinderApp
* PCD 2019/2020
* @author Elsa Teixeira, N.78641, LEI
* 
*/
public class BlockingQueue<T> {

	private LinkedList<Task> queue; // LinkedLisk - insert/remove is faster than ArrayList

	/*
	 * Constructor
	 */
	public BlockingQueue() {
		queue = new LinkedList<Task>();
	}

	/*
	 * Adds the object given as argument at the end of the queue.
	 */
	public synchronized void put(Task object) throws InterruptedException {
		queue.add(object);
		System.out.println("BLOQueue: new task added - image id : " + object.getBigimgID());
		notifyAll();
	}

	/*
	 * Removes and returns the first element that belongs to the same arguments type
	 */
	public synchronized Task take(String searchType) {
		try {
			while (queue.isEmpty() || !existTypeTask(searchType)) {
				wait();
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
		Task first = getSpecificElement(searchType);
		System.out.println("BLOQueue: one task removed - type: " + searchType);
		notifyAll(); // unlimited queue, but it is needed to wake-up another search type thread
		return first;
	}

	private Task getSpecificElement(String searchType) {
		Task specificTask = null;
		Iterator<Task> iterator = queue.iterator();

		while (iterator.hasNext()) {
			Task currentTask = iterator.next();
			if (currentTask.getSearchType().equals(searchType)) {
				int index = queue.indexOf(currentTask);
				return queue.remove(index);
			}
		}
		return specificTask;
	}

	
	private boolean existTypeTask(String searchType) {
		for (Task t : queue) {
			if (t.getSearchType().equals(searchType)) {
				return true;
			}
		}
		return false;
	}
	

	/*
	 * Returns true if the queue is empty
	 */
	public boolean isEmpty() {
		return queue.size() == 0;
	}

	/*
	 * Returns the number of elements of the queue
	 */
	public int size() {
		return queue.size();
	}

	/*
	 * Empties the queue
	 */
	public void clear() {
		queue.clear();
	}

	public LinkedList<Task> getElements() {
		return queue;
	}

}
