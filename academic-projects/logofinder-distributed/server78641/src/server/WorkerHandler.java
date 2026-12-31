package server;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import communicationTools.Message;
import communicationTools.SearchResult;
import communicationTools.Task;


/**
 * LogoFinderApp PCD 2019/2020
 * @author Elsa Teixeira, N.78641, LEI
 */
public class WorkerHandler extends Handler {

	private Task task;
	private String searchType;

	/*
	 * Constructor
	 */
	public WorkerHandler(Server server, Socket socket, String searchType, ObjectInputStream in,
			ObjectOutputStream out) {
		super(server, socket, in, out);
		this.searchType = searchType;
	}

	
	@Override
	public void run() {
		try {
			while (!getSocket().isClosed()) {
				receive();
			}
		} catch (IOException e) {
			System.out.println("WORKERHANDLER: Bye Bye worker type " + searchType);
			getServer().removeWorkerConnections(this);
			this.interrupt();
			System.out.println("WORKERHANDLER : This worker is no longer available . New workers list: "
					+ getServer().getWorkerConnections());
		}

	}

	/*
	 * Receives one object from worker 
	 */
	@Override
	public void receive() throws IOException {
		try {
//			detectEndSocket();  //TODO Erro na versão entregue

			Object object = getIn().readObject();

			Thread auxiliarHandler = new Thread(new Runnable() { // TODO new
				@Override
				public void run() {
					dealWithWorker(object);
				}
			});
			auxiliarHandler.start();
		} catch (ClassNotFoundException e) {
			System.out.println("WORKERHANDLER: one or more classes not recognized");
			;
		}
	}


	
	
	private void dealWithWorker(Object object) {

		try {
			if (object != null) {

				if (object instanceof Message) { // Task Request
					send();
				} else if (object instanceof SearchResult) {
					SearchResult result = (SearchResult) object;
					getServer().getClientConnections().get(result.getClientID()).getBarrier().addResult(result);
					System.out.println(
							"WORKERHANDLER type " + searchType + " - I received a result from my worker on time.");
				} else if (object instanceof Task) { // if timeOut occurs
					Task task = (Task) object;
					getServer().getTasksToDo().put(task);
					System.out
							.println("WORKERHANDLER type " + getSearchType() + ": task not solved, added to BQ again");
				}
			}
		} catch (InterruptedException e) {
			try {
				getServer().getTasksToDo().put(task);
			} catch (InterruptedException e1) {
				e1.printStackTrace();
			}
		}
	}

	
	/*
	 * Sends tasks from bloquingQueue to one worker with the same type.
	 */
	@Override
	public void send() throws InterruptedException {

		task = getServer().getTasksToDo().take(searchType); // only if the search type match with current worker

		if (task != null) {
			try {
				getOut().writeObject(task);
				getOut().flush();

			} catch (IOException e) {
				getServer().getTasksToDo().put(task); // Tasks back to BQ
			}
			System.out.println("WORKERHANDLER type " + searchType + " - I've sent a task to my worker.");
		}
	}
	
	
	public String getSearchType() {
		return searchType;
	}

	
	/*
	 * listens to the worker and throws an exception if he doesn't respond
	 */
//	protected void detectEndSocket() {
//		Thread workerListener = new Thread(new Runnable() {
//			@Override
//			public void run() {
//				try {
//					while (true) {
//						getIn().readObject();
//					}
//				} catch (ClassNotFoundException | IOException e) {
//					System.out.println("WORKERHANDLER: Bye Bye worker type " + searchType);
//					getServer().removeWorkerConnections(WorkerHandler.this);
//					System.out.println("WORKERHANDLER : This worker is no longer available . New workers list: "
//							+ getServer().getWorkerConnections());
//					WorkerHandler.this.interrupt();
//				}
//			}
//		});
//		workerListener.start();
//	}

}
