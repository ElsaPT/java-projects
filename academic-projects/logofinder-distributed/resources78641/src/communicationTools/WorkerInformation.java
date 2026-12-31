package communicationTools;

/*
* LogoFinderApp
* PCD 2019/2020
* @author Elsa Teixeira, N.78641, LEI
* 
*/
public class WorkerInformation extends Message {

	private static final long serialVersionUID = -236754143576341317L;
	private String workerType;

	/*
	 * Constructor - to be used when the user connects to server;
	 */
	public WorkerInformation(String requestType, String entityType, String workerType) {
		super(requestType, entityType);
		this.workerType = workerType;
	}

	public String getWorkerType() {
		return workerType;
	}

}
