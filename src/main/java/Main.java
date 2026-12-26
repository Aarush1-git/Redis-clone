import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
public class Main {
  public static void main(String[] args){

       Socket clientSocket = null;
       try(ServerSocket serverSocket = new ServerSocket(6379);){         
         // Since the tester restarts your program quite often, setting SO_REUSEADDR
         // ensures that we don't run into 'Address already in use' errors
         serverSocket.setReuseAddress(true);
         // Wait for connection from client.
         while(true){
          clientSocket = serverSocket.accept();
          new Thread(()-> handleClient(clientSocket)).start();
         }
       } catch (IOException e) {
         System.out.println("IOException: " + e.getMessage());
       } finally {
         try {
           if (clientSocket != null) {
             clientSocket.close();
           }
         } catch (IOException e) {
           System.out.println("IOException: " + e.getMessage());
         }
       }
  }
  private static void handleClient(Socket client){
        try(client){
          InputStream in = client.getInputStream();
          OutputStream out = client.getOutputStream();
          byte[] buffer = new byte[1024];

          while(in.read(buffer) != -1){
            out.write("+PONG\r\n".getBytes(StandardCharsets.UTF_8));
            out.flush();
          }
        }catch(IOException e){
          System.out.println("Error: " + e.getMessage());
        }
  }
}