package worker;
import java.awt.Point;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;
import communicationTools.SearchResult;
import communicationTools.Task;
import communicationTools.Timer;
import communicationTools.WorkerInformation;
import utils.FindImage;


/**
* LogoFinderApp
* PCD 2019/2020
* @author Elsa Teixeira, N.78641, LEI
* 
*/
public class Worker implements Runnable {
	private ObjectOutputStream out;
	private ObjectInputStream in;
	private String searchType;
	private Socket socket;
	private String server_adress;
	private int port;
	private List<List<Point>> matchPoints;
	private FindImage findImg = new FindImage();
	private SearchResult result;
	private static final String ENTITY_TYPE = "WORKER";
	private static final String REQUEST_TYPE_ONE = "CONNECTION";
	private static final String REQUEST_TYPE_TWO = "TASK_REQUEST";
	private Task task;
	private Timer timer;
	private static final int UNTIL_TIME_OUT = 1500; // 500 to test timeout; 8000 base  - Time in which a task must be solved
//	private static final int WORKER_DELAY = 0; // TODO To simulate worker delay while solving a task   

	
	/*
	 * Constructor
	 */
	public Worker(String server_adress, int port, String searchType) {
		this.server_adress = server_adress;
		this.port = port;
		this.searchType = searchType;
	}

	@Override
	public void run() {
		workerInit();
		System.out.println("New worker - type: " + searchType + " connected.");
		try {
			out = new ObjectOutputStream(socket.getOutputStream());
			in = new ObjectInputStream(socket.getInputStream());
			out.writeObject(new WorkerInformation(REQUEST_TYPE_ONE, ENTITY_TYPE, searchType));

			while (!socket.isClosed()) {
				sendTaskRequest();
				solveTask();
			}
		} catch (IOException | InterruptedException e) {
			run(); // if connection fails, worker attempts to reconnect, ignoring the ongoing task
		}
	}

	private void workerInit() {
		boolean connectionON = false;
		while (!connectionON) {
			try {
				socket = new Socket(server_adress, port);
				connectionON = true;
			} catch (IOException e) {
				System.out.println(
						"WORKER: Connection failed. Worker skipped running task. He will try to connect again.");
				run();
				try {
					Thread.sleep(2000);
				} catch (InterruptedException e1) {
					Thread.currentThread().interrupt();
				}
			}
		}
	}

	private void sendTaskRequest() {
		try {
//			Thread.sleep(100);    //TODO Test worker removal - server will wait and socket close will be detected
								  //TODO ERRO na versão entregue
			out.writeObject(new WorkerInformation(REQUEST_TYPE_TWO, ENTITY_TYPE, searchType));
		} catch (IOException e) {
			System.out.println("Connection has been losted. Worker will try to connect again ");
			workerInit();
			sendTaskRequest();
		}
	}

	/*
	 * Worker receives task from client and timer starts counting. The worker will
	 * do a subimage search and send the result to the client if the timeout is not
	 * reached.
	 */
	private void solveTask() throws InterruptedException{
		try {

			System.out.println("WORKER type " + this.getSearchType() + ": I am waiting for one task of my type");
			task = (Task) in.readObject();

			if (task != null) {
				timer = new Timer(UNTIL_TIME_OUT); 
				timer.start();
//				Thread.sleep(WORKER_DELAY); // To simulate Worker delay/block       //TODO ERRO na versão entregue

				matchPoints = findImg.searchMatchPoints(task.getSearchType(), task.getSubImg(), task.getBiggerImg()); // search
																														// Algorithm
																														// call
				if (matchPoints != null)
					result = new SearchResult(task.getIdClient(), task.getBigimgID(), task.getBiggerImg(), matchPoints);

				dealWithWorkerDelay();
				timer.interrupt();
			}
		} catch (ClassNotFoundException | IOException e) {
			e.printStackTrace();
		}
	}

	/*
	 * If the timeout is reached, workers will send the unresolved task back to the
	 * client. Otherwise, will send the task result.
	 */
	private void dealWithWorkerDelay() throws IOException {
		if (!timer.isTimeout()) {
			out.writeObject(result);
			out.flush();
			System.out.println("WORKER: i've sent result to workerHandler");
		} else {
			out.writeObject(task);
			System.out.println("WORKER: I am taking a long time to solve this task. I will return it to workerHandler");
		}
	}

	public String getSearchType() {
		return searchType;
	}

	public static void main(String[] args) {
		if (args.length != 3)
			System.out.println(
					"It must be: java worker.Worker <server adress, port, search type: i.e rotation90, rotation180, simple >");
		else {
			Thread worker = new Thread(new Worker(args[0], Integer.parseInt(args[1]), args[2]));
			worker.start();
		}
		// to test <"127.0.0.1", 8080, simple/rotation90/rotation180>;
	}

}
