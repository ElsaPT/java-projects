package server;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.HashMap;
import communicationTools.BlockingQueue;
import communicationTools.ClientInformation;
import communicationTools.Message;
import communicationTools.Task;
import communicationTools.WorkerInformation;

/**
 * LogoFinderApp PCD 2019/2020
 * 
 * @author Elsa Teixeira, N.78641, LEI
 */
public class Server {

	private ServerSocket serverSocket;
	private Socket socket;
	private int port;
	private ObjectOutputStream out;
	private ObjectInputStream in;
	private Message message;
	private String searchType;
	private int checkClient;
	private static final String REQUEST = "INFORMATION";
	private BlockingQueue<Task> tasksToDo = new BlockingQueue<Task>();
	private HashSet<String> searchTypes = new HashSet<>(); // no repetition
	private Map<String, LinkedList<WorkerHandler>> workerConnections = new HashMap<>();
	private Map<Integer, ClientHandler> clientConnections = new HashMap<>(); // no repetition and O(1) - delete &
																				// insertion & find;
																				// allows to give same ID to same
																				// client Object.

	/*
	 * Constructor
	 */
	public Server(int port) {
		checkClient = 0;
		this.port = port;
	}

	/*
	 * Establishment of communication channel
	 */
	public void serverInit() {
		try {
			serverSocket = new ServerSocket(port);
			System.out.println("ServerSocket: " + serverSocket + "has been realesed");

			while (true) {
				socket = serverSocket.accept(); // Blocking operation - waits for user connection
				if (socket.isConnected())
					doConnection();
			}
		} catch (IOException e) {
			System.out.println("This port is already in use. Choose another one.");
		}
//		} finally {     
//			try {
//				serverSocket.close();
//			} catch (IOException e) {
//				System.out.println("server connection ended up.");
//			}
//		}
	}

	/*
	 * Start of communication with user
	 */
	private void doConnection() throws IOException {

		out = new ObjectOutputStream(socket.getOutputStream());
		in = new ObjectInputStream(socket.getInputStream());

		try {
			message = (Message) in.readObject();
			System.out.println("Server has accepted " + message.getEntityType() + " connection, in socket " + socket);

			if (message instanceof WorkerInformation) {
				workerInit();
			} else if (message instanceof ClientInformation) {
				clientInit();
			}
		} catch (ClassNotFoundException e) {
			System.out.println("Problem with users connection");
		}
	}

	/*
	 * Server prepares Worker connection
	 */
	private void workerInit() {
		searchType = ((WorkerInformation) message).getWorkerType();
		WorkerHandler workerh = new WorkerHandler(this, socket, searchType, in, out);
		workerh.start();

		if (searchType != null) {
			addWorkerConnections(searchType, workerh);
			System.out.println("SERVER: workers list: " + workerConnections);
		}
	}

	/*
	 * Server prepares Client connection
	 */
	private void clientInit() {
		ClientHandler clienth = new ClientHandler(this, socket, in, out, checkClient++);
		clienth.start();
		clientConnections.put(clienth.getIdClient(), clienth);
		System.out.println("SERVER: clients list -> id - client: " + clientConnections);

		try {
			out.writeObject(new Message(REQUEST, searchTypes));
			out.reset();
			System.out.println(
					"SERVER: I've sent to client id :" + clienth.getIdClient() + " search types list: " + searchTypes);
		} catch (IOException e) {
			e.printStackTrace();
			System.out.println("SERVER: Problems while sending search types list to client");
		}
	}

	/*
	 * Adds each new worker to a hashMap, grouping them by search type mode.
	 */
	private void addWorkerConnections(String searchTypeKey, WorkerHandler worker) {

		LinkedList<WorkerHandler> workers = workerConnections.get(searchTypeKey);
		if (workers == null) {
			workers = new LinkedList<WorkerHandler>();
			workerConnections.put(searchTypeKey, workers);

			Set<String> search_temp = workerConnections.keySet();
			searchTypes.addAll(search_temp); // because Set isn't serializable

			System.out.println("SERVER: search types available: " + searchTypes);

			if (!clientConnections.isEmpty())
				sendWorkerTypesToAllClient(); // if new searchType introduced, sends for all clients new searchTypes list
		}
		workers.add(worker);
	}

	/*
	 * Removes the worker from the worker list and the search type from the map if
	 * that search type has no workers assigned
	 */
	public void removeWorkerConnections(WorkerHandler worker) {
		LinkedList<WorkerHandler> workers = workerConnections.get(worker.getSearchType());
		workers.remove(worker);
		if (workers.isEmpty()) {
			workerConnections.remove(worker.getSearchType());
			System.out.println("SERVER: worker connection now: " + getWorkerConnections());
			searchTypes.remove(worker.getSearchType());
			sendWorkerTypesToAllClient(); // if one searchType gets unavailable, all clients received new list
		}
	}

	/*
	 * Sends search types list available at the moment, to all clients.
	 */
	private void sendWorkerTypesToAllClient() {
		try {
			for (Map.Entry<Integer, ClientHandler> client : clientConnections.entrySet()) {

				ObjectOutputStream out = client.getValue().getOutPutStream();
				out.writeObject(new Message(REQUEST, searchTypes));
				out.reset();
				out.flush();
				System.out.println(
						"SERVER: I sent to client id :" + client.getKey() + " the updated list " + searchTypes);
			}
		} catch (IOException e) {
			e.printStackTrace();
			System.out.println("After all, search types list not sended to clients connected");
		}
	}

	/*
	 * Removes a thread "client handler" from the client connections map
	 */
	protected void removeClientConnections(ClientHandler clienth) {

		Iterator<Entry<Integer, ClientHandler>> it = clientConnections.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<Integer, ClientHandler> ch = (Map.Entry<Integer, ClientHandler>) it.next();
			if (ch.getValue().equals(clienth)) {
//				clientConnections.remove(ch.getKey());    //TODO ERRO na versão entregue
				it.remove();
			}
		}
	}

	/*
	 * Returns connected workers according to their search type
	 */
	public Map<String, LinkedList<WorkerHandler>> getWorkerConnections() {
		return workerConnections;
	}

	/*
	 * Returns current connected clients
	 */
	public Map<Integer, ClientHandler> getClientConnections() {
		return clientConnections;
	}

	/*
	 * Returns the list of tasks to be done by the worker
	 */
	public Set<String> getSearchTypes() {
		return searchTypes;
	}

	/*
	 * Returns bloqckingQueue containing all the tasks from this specific client
	 * waiting to be done
	 */
	protected BlockingQueue<Task> getTasksToDo() {
		return tasksToDo;
	}

	protected int getClientId(ClientHandler clienth) {
		int id = -1;
		for (Entry<Integer, ClientHandler> ch : clientConnections.entrySet()) {
			if (ch.getValue().equals(clienth)) {
				id = ch.getKey();
			}
		}
		if (id < 0)
			System.out.println("SERVER: client unavailable.");

		return id;
	}

	public static void main(String[] args) {

		if (args.length != 1)
			System.out.println("Server must be runned with argument <port>");
		else {
			new Server(Integer.parseInt(args[0])).serverInit();
		}
	}

}
