package client;

/*
* LogoFinderApp
* PCD 2019/2020
* @author Elsa Teixeira, N.78641, LEI
* 
*/
public class ContentGuiUpdater extends Thread {

	private Client client;
	
	public ContentGuiUpdater(Client client) {
		this.client = client;
	}

	
	@Override
	public void run() {
		System.out.println("GUI_UPDATER : i started. I'll be getting updates to interface. ");
		try {
			while (!isInterrupted()) {
				client.receiveFromServer();
				sleep(2000);
			}
			System.out.println("GUI_UPDATER: i was interrupted.");
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			System.out.println("GUI_UPDATER: i was interrupted.");
		}
	}

}
