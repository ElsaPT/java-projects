package communicationTools;

/*
* LogoFinderApp
* PCD 2019/2020
* @author Elsa Teixeira, N.78641, LEI
* 
*/
public class ClientInformation extends Message {

	private static final long serialVersionUID = 7172261177213255124L;

	public ClientInformation(String requestType, String entityType) {
		super(requestType, entityType);
	}

	public ClientInformation(String requestType) {
		super(requestType);
	}

}
