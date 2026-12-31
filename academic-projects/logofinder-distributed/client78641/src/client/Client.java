package client;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import javax.swing.SwingUtilities;
import communicationTools.ClientInformation;
import communicationTools.Message;
import communicationTools.SearchResult;
import utils.FindImage;
import utils.ImageConversion;

/*
* LogoFinderApp
* PCD 2019/2020
* @author Elsa Teixeira, N.78641, LEI
* 
*/
public class Client implements Runnable {

	private ClientGUI gui;
	private String server_adress;
	private int port;
	protected ObjectOutputStream out;
	protected ObjectInputStream in;
	private Socket socket;
	private static final String REQUEST_TYPE = "CONNECTION";
	private static final String ENTITY_TYPE = "CLIENT";
	private ContentGuiUpdater updaterThread;
	private HashMap<Integer, String> imgNamesMap = new HashMap<Integer, String>(); // saves each name image by id
	private List<File> imagesToShow = new ArrayList<File>();
	private HashSet<String> searchTypes;

	/*
	 * Constructor
	 */
	public Client(String server_adress, int port) {
		this.server_adress = server_adress;
		this.port = port;
		gui = new ClientGUI(this);
		updaterThread = new ContentGuiUpdater(this);
	}

	@Override
	public void run() {
		try {
			clientInit();
			SwingUtilities.invokeLater(new Runnable() { // Asynchronous
				@Override
				public void run() {
					gui.open();
				}
			});
		} catch (IOException e) {
			e.printStackTrace();
			System.out.println("This client has lost connection with server.");
			updaterThread.interrupt();
			try {
				socket.close();
			} catch (IOException e1) {
				e1.printStackTrace();
			}

		}
	}

	/*
	 * Connection to server
	 */
	protected void clientInit() throws IOException {

		boolean connectionOn = false;
		while (!connectionOn) {
			try {
				// 1º Connection configuration
				this.socket = new Socket(server_adress, port);

				out = new ObjectOutputStream(socket.getOutputStream());
				in = new ObjectInputStream(socket.getInputStream());

				System.out.println("Client is now connected to Server at the adress " + server_adress);

				// 2º When a connection is started, user informs server that's a client
				sendToServer(new ClientInformation(REQUEST_TYPE, ENTITY_TYPE));

				// 3º Receives first info from server and updates GUI
				updaterThread.start();

				connectionOn = true;

			} catch (IOException e) {
				e.printStackTrace();
				System.out.println("Client cannot connect to server. Reconnection will be done");
				run();
				try {
					Thread.sleep(2000);
				} catch (InterruptedException e1) {

				}
			}
		}
	}

	/*
	 * Allows client to send objects to server
	 */
	protected void sendToServer(Object obj) throws IOException {
		try {
			out.writeObject(obj);
		} catch (IOException e) {
			System.out.println("Connection has been losted. Client will try to connect again ");
			clientInit();
			sendToServer(obj);
		}
	}

	/*
	 * Saves image names to be recognized when they return to client
	 */
	protected void saveImageName(File[] folder) {
		imgNamesMap.clear();
		int id = 0;
		for (File f : folder) {
			imgNamesMap.put(id, f.getName());
			id++;
		}
		System.out.println("CLIENT: images mapping - id-name - " + imgNamesMap);
	}

	/*
	 * Allows Client to receive all data output from server
	 */
	@SuppressWarnings("unchecked")
	protected void receiveFromServer() {

		try {

			Message message = (Message) in.readObject();

			if (message.getRequestType().equals(Message.RequestType.RESULTS)) {
				List<SearchResult> resultsFromServer = (List<SearchResult>) message.getContent();
				System.out.println("CLIENT: result received " + resultsFromServer);
				showResults(resultsFromServer);
				resultsFromServer.clear();
			} else if (message.getRequestType().equals(Message.RequestType.INFORMATION)) {
				searchTypes = (HashSet<String>) message.getContent();
				System.out.println("CLIENT: i've received search types list: " + message.getContent());

				SwingUtilities.invokeLater(new Runnable() {
					@Override
					public void run() {
						gui.updateSearchTypesList(searchTypes);
					}
				});
			}
		} catch (ClassNotFoundException | IOException e) {
			e.printStackTrace();
		}
	}

	/*
	 * Gets a list of matching server search results, draws rectangles on images,
	 * and returns a list of these images.
	 */
	private void showResults(List<SearchResult> resultsFromServer) {

		imagesToShow.clear();

		for (SearchResult s : resultsFromServer) {
			BufferedImage img = ImageConversion.convertByteToBuffered(s.getBiggerImg());
			FindImage.drawRectangle(img, s.getTotalMatchPoint());
			String imgName = imgNamesMap.get(s.getImgID()); // retrieves original image name
			File finalImg = ImageConversion.convertBufferedToFile(img, imgName);
			imagesToShow.add(finalImg);
		}
		
		SwingUtilities.invokeLater(new Runnable() {
			@Override
			public void run() {
				gui.updateFileList(imagesToShow);;
			}
		});
	}

	
	
	public static void main(String[] args) {
		if (args.length != 2) {
			System.out.println("Client start - correct way: java client.Client <server adress, port>");
		} else {
			Thread client = new Thread(new Client(args[0], Integer.parseInt(args[1])));
			client.start();
		}
		// to test<"127.0.0.1", 8080>;
	}

}
