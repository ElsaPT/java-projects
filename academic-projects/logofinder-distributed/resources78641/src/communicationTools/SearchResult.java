package communicationTools;
import java.util.List;
import java.awt.Point;
import java.io.Serializable;
import java.util.ArrayList;

/*
* LogoFinderApp
* PCD 2019/2020
* @author Elsa Teixeira, N.78641, LEI
* 
*/
public class SearchResult implements Comparable<SearchResult>, Serializable {

	private static final long serialVersionUID = -8832266094303211415L;
	private Integer clientID;
	private Integer imgID;
	private byte[] bigimg;
	private List<List<Point>> matchPoint = new ArrayList<>();
	private List<List<Point>> totalMatchPoint = new ArrayList<>();

	/*
	 * Constructor one - To send results from worker to server
	 */
	public SearchResult(Integer clientID, Integer imgID, byte[] bigimg, List<List<Point>> matchPoints) {
		this.clientID = clientID;
		this.imgID = imgID;
		this.bigimg = bigimg;
		this.matchPoint = matchPoints;
	}

	/*
	 * Constructor two - Simplified results, ready to be send to client
	 */
	public SearchResult(Integer imgID, byte[] bigimg, List<List<Point>> totalMatchPoint) {
		this.bigimg = bigimg;
		this.totalMatchPoint = totalMatchPoint;
		this.imgID = imgID;

	}

	/*
	 * Arranges the images to be returned in order of occurrence of the subimage in
	 * it
	 */
	@Override
	public int compareTo(SearchResult tr) {
//		System.out.println("SearchResult: ocorrências na imagem " + tr.getBiggerImg() + " - " + tr.totalMatchPoint.size()); 
		return tr.totalMatchPoint.size() - this.totalMatchPoint.size();

	}

	public Integer getClientID() {
		return clientID;
	}

	public List<List<Point>> getMatchPoint() {
		return matchPoint;
	}

	public List<List<Point>> getTotalMatchPoint() {
		return totalMatchPoint;
	}

	public byte[] getBiggerImg() {
		return bigimg;
	}

	public Integer getImgID() {
		return imgID;
	}

}
