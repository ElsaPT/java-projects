package server;

import java.awt.Point;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import communicationTools.Barrier;
import communicationTools.Message;
import communicationTools.SearchResult;
import communicationTools.Task;
import communicationTools.WorkerInformation;


/**
* LogoFinderApp
* PCD 2019/2020
* @author Elsa Teixeira, N.78641, LEI
*/
public class ClientHandler extends Handler {

	private static final String REQUEST = "RESULTS";
	private int idClient;
	private int tasksNumber;
	private Barrier<SearchResult> results;
	private List<SearchResult> concatenatedResults;
	private List<byte[]> folder;

	/*
	 * Constructor
	 */
	public ClientHandler(Server server, Socket socket, ObjectInputStream in, ObjectOutputStream out, int idClient) {
		super(server, socket, in, out);
		this.idClient = idClient;
	}

	@Override
	public void run() {
		try {
			while (!getSocket().isClosed()) {
				receive();
				send();
			}
		} catch (InterruptedException | IOException e) {
			System.out.println("CLIENTHANDLER: Bye Bye client id " + getServer().getClientId(this));
			getServer().removeClientConnections(this);
			System.out
					.println("CLIENTHANDLER: Client Connections at the moment: " + getServer().getClientConnections());
		}
	}

	/*
	 * Receives tasks from client, generate multiples tasks according to images
	 * number and search types number and adds them to blockingQueue.
	 */
	@Override
	public void receive() throws InterruptedException, IOException {

		try {
			Object object = getIn().readObject();

			if (object instanceof Task) {
				Task task = (Task) object;
				System.out.println(
						"CLIENTEhandler: I've received a task from client with id: " + getServer().getClientId(this));

				folder = ((Task) object).getFolder();
				addToDoTasks(task.getSearchTypeList(), task.getSubImg(), folder);
				results = new Barrier<SearchResult>(this.tasksNumber); 

			} else if (object instanceof WorkerInformation) {
				WorkerInformation info = (WorkerInformation) object;
				if (info.getRequestType().equals(Message.RequestType.END_CONNECTION)) {
					this.interrupt();
					closeSocket();
				}
			}
		} catch (ClassNotFoundException e) {
			System.out.println("WORKER: Problemas while reading object from client");
		}
	}

	/*
	 * Gets all client barrier results and send them to client
	 */
	@Override
	public void send() throws IOException {
		if (getServer().getClientConnections().containsValue(this)) {
			List<SearchResult> temp_results = results.getResults(); // get results from his barrier
			concatenatedResults = concatenateSortResults(temp_results);

			Message messageWithResults = new Message(REQUEST, concatenatedResults);
			getOut().writeObject(messageWithResults);
			concatenatedResults.clear();

			System.out.println(
					"ClIENTEhandler id: " + getServer().getClientId(this) + " :. I've sent final results to my Client");
		}
	}

	/*
	 * Adds tasks to client BlockingQueue.
	 */
	private synchronized void addToDoTasks(List<String> searchPicked, byte[] subimg, List<byte[]> folder)
			throws IOException, InterruptedException {

		int imgID = 0;
		tasksNumber = 0;

		for (String s : searchPicked) {
			for (byte[] img : folder) {
				imgID = folder.indexOf(img);
				getServer().getTasksToDo().put(new Task(s, subimg, img, imgID, this.idClient));
				tasksNumber++;
			}
		}
		System.out.println("CLIENTHANDLER id " + getServer().getClientId(this) + " : tasks number added to BQ: "
				+ getServer().getTasksToDo().size());
	}

	/*
	 * Concatenates and sorts results received from worker
	 */
	private List<SearchResult> concatenateSortResults(List<SearchResult> list) {

		List<SearchResult> result = new ArrayList<SearchResult>();
		byte[] biggerImg = null;

		for (int i = 0; i < folder.size(); i++) {
			SearchResult resultForImgi = null;
			List<List<Point>> totalMatchPoint = new ArrayList<>();
			for (SearchResult s : list) {
				if (s.getImgID() == i) {

					totalMatchPoint.addAll(s.getMatchPoint());
					biggerImg = s.getBiggerImg();
				}
				resultForImgi = new SearchResult(i, biggerImg, totalMatchPoint);
			}
			if (!resultForImgi.getTotalMatchPoint().isEmpty())
				result.add(resultForImgi);
		}
		Collections.sort(result);
		return result;
	}

	/*
	 * Gives access to barrier containing client results
	 */
	public Barrier<SearchResult> getBarrier() {
		return results;
	}

	public int getIdClient() {
		return idClient;
	}

	protected ObjectOutputStream getOutPutStream() {
		return getOut();
	}
}
