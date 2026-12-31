package client;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import communicationTools.ClientInformation;
import communicationTools.Task;
import utils.ImageConversion;

/*
* LogoFinderApp
* PCD 2019/2020
* @author Elsa Teixeira, N.78641, LEI
* 
*/
public class ClientGUI {

	private static final String DIRECTORY = "C:\\Users\\35196\\Desktop\\PCD project\\imagens";
	private Client client;
	private JFrame frame = new JFrame("LogoFinderApp"); // main Window
	private JTextField nameOfFolder;
	private JTextField nameOfSubimage;
	private JButton folder = new JButton("Folder");
	private JButton image = new JButton("Image");
	private JButton searchButton = new JButton("Search");
	private JFileChooser choosingFolder = new JFileChooser();
	private File subImage;
	private JLabel labelForImageDisplay = new JLabel(); // show images on the center of the frame
	private JProgressBar progressBar = new JProgressBar(); // ProgressBAr

	private List<File> resultList = new ArrayList<File>();
	private File[] fileListOnFolder = new File[200]; // to store the images of the chosen folder

	private List<String> searchTypesList = new ArrayList<String>();
	private List<String> searchTypesPicked = new ArrayList<String>(); // to store search types chosen by user

	private DefaultListModel<String> displayImgs = new DefaultListModel<>();
	private DefaultListModel<String> displaySearch = new DefaultListModel<String>();

	private JList<String> imagesJList;
	private JList<String> searchTypeJList;

	private static final int WIDTH_FRAME = 800;
	private static final int HEIGHT_FRAME = 600;

	private static final int MY_MINIMUM = 0; // ProgressBAr
	private static final int MY_MAXIMUM = 100;
	private boolean isTaskDone = false;

	private static final String REQUEST = "END_CONNECTION"; 

	
	
	
	public ClientGUI(Client client) {
		this.client = client;
		imagesJList = new JList<String>();
		searchTypeJList = new JList<String>();
		createWindow();
		frame.pack();
	}

	
	public void open() {
		frame.setSize(WIDTH_FRAME, HEIGHT_FRAME);
		progressBar.setMinimum(MY_MINIMUM); // ProgressBar
		progressBar.setMaximum(MY_MAXIMUM);
		frame.setVisible(true);
		frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

		frame.addWindowListener(new WindowAdapter() {      //Sends final message to server when closing window.
			@Override
			public void windowClosing(WindowEvent windowEvent) {
				int button = JOptionPane.showConfirmDialog(frame, "Are you sure?", "EXIT", 2);
				if (button == JOptionPane.OK_OPTION) {
					System.exit(0);
					Thread finisher = new Thread(new Runnable() { 
						@Override
						public void run() {
							try {
								client.sendToServer(new ClientInformation(REQUEST));
							} catch (IOException e) {
								e.printStackTrace();
							}
						}
					});
					finisher.start();
					
				} else if (button == JOptionPane.CANCEL_OPTION) {
					frame.setVisible(true);
				}
			}
		});
	}

	
	/*
	 * initialization of different panels and incorporation into JFrame;
	 */
	private void createWindow() {

		JPanel panelBase = new JPanel();
		JPanel panelSouth = new JPanel();
		JPanel panelText = new JPanel();
		JPanel panelButton = new JPanel();

		panelBase.setLayout(new BorderLayout());
		panelText.setLayout(new GridLayout(2, 1));
		panelButton.setLayout(new GridLayout(2, 1));
		panelSouth.setLayout(new BorderLayout());

		frame.add(panelBase);

		// JLists configuration
		imagesJList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		imagesJList.setLayoutOrientation(JList.VERTICAL);
		imagesJList.setVisibleRowCount(-1);
		imagesJList.addListSelectionListener(new ListSelectionListener() {

			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (e.getValueIsAdjusting()) {
					ImageIcon icon = new ImageIcon(resultList.get(imagesJList.getSelectedIndex()).getAbsolutePath());
					labelForImageDisplay.setIcon(icon);
					icon.getImage().flush(); // clear cache memory, to open the newest result
				}
			}
		});
		
		searchTypeJList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
		searchTypeJList.setLayoutOrientation(JList.VERTICAL);
		searchTypeJList.setVisibleRowCount(-1);
		searchTypeJList.addListSelectionListener(new ListSelectionListener() {

			@Override
			public void valueChanged(ListSelectionEvent e) {
				searchTypesPicked = searchTypeJList.getSelectedValuesList();
				System.out.println("CLIENT: I picked these types of search: " + searchTypesPicked);
			}
		});

		
		// TextField Configuration
		nameOfFolder = new JTextField("");
		nameOfFolder.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				nameOfFolder.setText("");
			}
		});

		nameOfSubimage = new JTextField("");
		nameOfSubimage.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				nameOfSubimage.setText("");
			}
		});
		

		// JButton to choose folder - Configuration
		folder.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {

				choosingFolder.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
				choosingFolder.setCurrentDirectory(new java.io.File(DIRECTORY));

				if (choosingFolder.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {

					File folderToChoose = choosingFolder.getSelectedFile();
					String folderName = folderToChoose.getName();
					nameOfFolder.setText(folderName);

					if (folderToChoose.isDirectory()) {
						fileListOnFolder = folderToChoose.listFiles(); // return files in the choosen folder
					} else {
						JOptionPane.showMessageDialog(frame, "Select a folder. Not a file!");
					}
				} else {
					JOptionPane.showMessageDialog(frame, "You haven't selected any folder!");
				}
			}
		});
		

		// JButton to choose subimage - configuration
		image.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				choosingFolder.setCurrentDirectory(choosingFolder.getCurrentDirectory());
				choosingFolder.setDialogTitle("Choose on subimage");
				choosingFolder.setFileSelectionMode(JFileChooser.FILES_ONLY);

				if (choosingFolder.showOpenDialog(null) == JFileChooser.APPROVE_OPTION
						&& choosingFolder.getSelectedFile().getAbsolutePath().endsWith(".png")) {
					subImage = choosingFolder.getSelectedFile();
					String subimage_Path = choosingFolder.getSelectedFile().getAbsolutePath();
					nameOfSubimage.setText(subimage_Path);

				} else {
					JOptionPane.showMessageDialog(frame,
							"You have not selected any subImage with the .PNG extension. Only images *.PNG are allowed ");
				}
			}
		});

		
		// Search JButton - configuration
		searchButton.setEnabled(false); // disables button in the beginning
		searchButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {

				labelForImageDisplay.setIcon(null); // resets last search from JLabel

				if (!nameOfFolder.getText().isEmpty() || !nameOfSubimage.getText().isEmpty()) { // Update imagesJList
					if (!searchTypesPicked.isEmpty()) {

						try {
							if (fileListOnFolder.length != 0 && subImage.getName().endsWith(".png")) {
								byte[] subimg = ImageConversion.convertFileToByteArray(subImage);

								Thread sender = new Thread(new Runnable() { // another thread specific to send files to
																		// server
									@Override
									public void run() {
										searchButton.setEnabled(false);
										displayImgs.clear();
										resultList.clear();
										client.saveImageName(fileListOnFolder);

										try {
											List<byte[]> folder = ImageConversion
													.convertFileFolderToByteArray(fileListOnFolder);
											Task task = new Task(searchTypesPicked, subimg, folder);
											client.sendToServer(task);
										} catch (IOException e) {
											e.printStackTrace();
										}
									}
								});
								sender.start();

								Thread t1 = new Thread(new Runnable() { // Another thread to load progress bar
									@Override
									public void run() {
										loadingProgressBar();
									}
								});
								t1.start();

							} else
								JOptionPane.showMessageDialog(frame, "Empty folder/image hasn't .png extension. ");
						} catch (IOException e1) {
							System.out.println("Problems sending task to server");
						}
						System.out.println(
								"CLIENT: I sent " + searchTypesPicked + subImage + fileListOnFolder + " to server");
					} else
						JOptionPane.showMessageDialog(frame, "You must choose a search type at least. ");
				} else {
					JOptionPane.showMessageDialog(frame, "Both fields must be completed. ");
				}
			}
		});

		class MyDocListener implements DocumentListener { // another listener to search button, to enable it if search
															// fields are null
			@Override
			public void changedUpdate(DocumentEvent e) {
			}
			@Override
			public void insertUpdate(DocumentEvent e) {
				if (!nameOfFolder.getText().isEmpty() && !nameOfSubimage.getText().isEmpty()) {
					searchButton.setEnabled(true);
					return;
				}
			}
			@Override
			public void removeUpdate(DocumentEvent e) {
			}
		}
		DocumentListener myDocListener = new MyDocListener();
		nameOfSubimage.getDocument().addDocumentListener(myDocListener);
		nameOfFolder.getDocument().addDocumentListener(myDocListener);

		
		// Adds all GUI components to main panel
		panelBase.add(folder, BorderLayout.SOUTH);
		panelText.add(nameOfFolder, BorderLayout.CENTER);
		panelText.add(nameOfSubimage, BorderLayout.CENTER);
		panelButton.add(folder, BorderLayout.EAST);
		panelButton.add(image, BorderLayout.EAST);

		panelSouth.add(progressBar, BorderLayout.NORTH); // ProgressBar
		panelSouth.add(searchButton, BorderLayout.SOUTH);
		panelSouth.add(panelText, BorderLayout.CENTER);
		panelSouth.add(panelButton, BorderLayout.EAST);
		panelBase.add(panelSouth, BorderLayout.SOUTH);
		panelBase.add(labelForImageDisplay, BorderLayout.CENTER);

		// Scroll for images list
		JScrollPane scrollImageList = new JScrollPane(imagesJList);
		scrollImageList.setPreferredSize(new Dimension(85, 80));
		panelBase.add(scrollImageList, BorderLayout.EAST);

		// Scroll for search types list
		JScrollPane scrollTypeList = new JScrollPane(searchTypeJList);
		scrollTypeList.setPreferredSize(new Dimension(100, 80));
		panelBase.add(scrollTypeList, BorderLayout.WEST);

		// Scroll for images
		JScrollPane scrollForImages = new JScrollPane(labelForImageDisplay, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
				JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		panelBase.add(scrollForImages);
	}

	/*
	 * Updates search types available list received from server
	 */
	protected void updateSearchTypesList(HashSet<String> searchTypeSet) {
		searchTypesList.clear();
		displaySearch.clear();
		searchTypesList.addAll(searchTypeSet);

		if (!searchTypesList.isEmpty()) {
			for (String t : searchTypesList) {
				displaySearch.addElement(t);
			}
		} else {
			JOptionPane.showMessageDialog(frame, "No workers available at the moment.");
		}
		searchTypeJList.setModel(displaySearch);
	}

	/*
	 * Updates files list containing subImage
	 */
	protected void updateFileList(List<File> list) {

		resultList.addAll(list);

		if (!resultList.isEmpty()) {
			for (File f : resultList) {
				displayImgs.addElement(f.getName());
			}
		} else {
			JOptionPane.showMessageDialog(frame, "No subimages found in this folder.");
		}
		imagesJList.setModel(displayImgs);
		searchButton.setEnabled(true);
		isTaskDone = true;

	}

	//extra
	private void loadingProgressBar() { // TODO to be improved later
		List<String> searchChoosen = new ArrayList<String>();
		searchChoosen.addAll(searchTypesPicked);

		isTaskDone = false;
		progressBar.setForeground(Color.green);

		for (int i = MY_MINIMUM; i <= MY_MAXIMUM; i++) {
			progressBar.setValue(i);
			progressBar.setStringPainted(true);
			if (isTaskDone) {
				progressBar.setValue(MY_MAXIMUM);
				progressBar.setStringPainted(true);
				return;
			}
			if (!isTaskDone && i == MY_MAXIMUM) {
				JOptionPane.showMessageDialog(frame, "A problem occurred. Try again.");
				return;
			}
			if (!searchTypesList.containsAll(searchChoosen)) {   //TODO later
				JOptionPane.showMessageDialog(frame,
						"Unfortunatelly, one or more types of search choosen, are no longer available.");
				progressBar.setValue(MY_MAXIMUM);
				return;
			}
			try {
				Thread.sleep(2000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}

	}
}
