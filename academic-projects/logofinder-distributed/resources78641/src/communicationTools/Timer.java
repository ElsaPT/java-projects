package communicationTools;

/*
* LogoFinderApp
* PCD 2019/2020
* @author Elsa Teixeira, N.78641, LEI
* 
*/
public class Timer extends Thread {

	private int untilTimeOut; // defines time out
	private int elapsedTime;
	private int timerCheckRate = 100;
	private boolean isTimeOut = false;

	
	
	
	public Timer(int untilTimeOut) {
		this.untilTimeOut = untilTimeOut;
		this.elapsedTime = 0;
	}

	
	
	
	@Override
	public void run() {
		while (!isInterrupted()) {
			try {
				Thread.sleep(timerCheckRate);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
			synchronized (this) { // to prevent conflicts
				elapsedTime += timerCheckRate; 
				if (elapsedTime >= untilTimeOut) { // time has been exceeded?
					isTimeOut = true;
					System.err.println("Timer: Worker unable to solve this task in time...");
				}
			}
		}
	}


	/*
	 * Returns true if timeOut is reached
	 */
	public boolean isTimeout() {
		return isTimeOut;
	}

}
