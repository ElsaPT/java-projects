package server;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;


/**
* LogoFinderApp
* PCD 2019/2020
* @author Elsa Teixeira, N.78641, LEI
*/
public abstract class Handler extends Thread {

	private Server server; 
	private Socket socket;
	private ObjectInputStream in;
	private ObjectOutputStream out;
	
	
	public Handler(Server server, Socket socket, ObjectInputStream in, ObjectOutputStream out) {
		this.server = server;
		this.socket = socket;
		this.in = in;
		this.out = out;
	}
	
	 
	public abstract void send() throws IOException, InterruptedException;
	
	public abstract void receive() throws IOException, ClassNotFoundException, InterruptedException;
	
	public void closeSocket() {
		try {
			socket.close();
		} catch (IOException e) {
			System.out.println("Close Socket : error");
		}
	}


	public ObjectInputStream getIn() {
		return in;
	}

	public ObjectOutputStream getOut() {
		return out;
	}
	
	public Socket getSocket() {
		return socket;
	}
	
	public Server getServer() {
		return server;
	}

	
}
