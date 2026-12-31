package communicationTools;
import java.io.Serializable;

/*
* LogoFinderApp
* PCD 2019/2020
* @author Elsa Teixeira, N.78641, LEI
* 
*/
public class Message implements Serializable {

	private static final long serialVersionUID = 6463882831266297194L;
	private RequestType requestType;
	private EntityType entityType;
	private Object content;

	public enum RequestType {
		CONNECTION, INFORMATION, TASK_REQUEST, RESULTS, END_CONNECTION;
	}

	public enum EntityType {
		CLIENT, WORKER;
	}

	public Message(String requestType) {
		this.requestType = RequestType.valueOf(requestType);
	}

	public Message(String requestType, String entityType) {
		this.requestType = RequestType.valueOf(requestType);
		this.entityType = EntityType.valueOf(entityType);
	}

	public Message(String requestType, Object content) {
		this.requestType = RequestType.valueOf(requestType);
		this.content = content;
	}

	public EntityType getEntityType() {
		return entityType;
	}

	public RequestType getRequestType() {
		return requestType;
	}

	public Object getContent() {
		return content;
	}

}
