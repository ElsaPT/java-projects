package communicationTools;
import java.io.Serializable;
import java.util.List;

/**
* LogoFinderApp
* PCD 2019/2020
* @author Elsa Teixeira, N.78641, LEI
* 
*/
public class Task implements Serializable {

	private static final long serialVersionUID = -3860711487335355902L;
	private int clientID;
	private int bigimgID;
	private List<String> searchTypeList;
	private String searchType;
	private List<byte[]> folder;
	private byte[] subimg;
	private byte[] bigimg;

	/*
	 * Constructor to be used by the client to request new task to do
	 */
	public Task(List<String> searchTypelist, byte[] subimg, List<byte[]> folder) {
		this.searchTypeList = searchTypelist;
		this.subimg = subimg;
		this.folder = folder;

	}

	/*
	 * Constructor to be used by ClientHandler to add new task to the BlockingQueue
	 */
	public Task(String searchType, byte[] subimg, byte[] bigimg, int bigimgID, int clientID) {
		this.searchType = searchType;
		this.subimg = subimg;
		this.bigimg = bigimg;
		this.clientID = clientID;
		this.bigimgID = bigimgID;

	}

	public Task(String searchType) {

	}

	public int getIdClient() {
		return clientID;
	}

	public byte[] getBiggerImg() {
		return bigimg;
	}

	public String getSearchType() {
		return searchType;
	}

	public List<byte[]> getFolder() {
		return folder;
	}

	public byte[] getSubImg() {
		return subimg;
	}

	public List<String> getSearchTypeList() {
		return searchTypeList;
	}

	public int getBigimgID() {
		return bigimgID;
	}

}
