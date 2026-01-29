import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ClienteTCP {

    private final static String COD_TEXTO = "UTF-8";

    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("Uso: java ClienteTCP <host> <puerto>");
            System.exit(1);
        }

        String host = args[0];
        int numPuerto = Integer.parseInt(args[1]);

        try (
                Socket socket = new Socket(host, numPuerto);
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), COD_TEXTO));
                BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in))
        ) {
            System.out.println("Conectado al servidor " + host + ":" + numPuerto);

            String userInput;
            Pattern patron = Pattern.compile("@(\\w+)#(.*)@");

            while (true) {
                System.out.print("Comando: ");
                userInput = stdIn.readLine();

                if (userInput == null) break;

                Matcher matcher = patron.matcher(userInput);

                if (!matcher.matches()) {
                    System.out.println("Comando no válido. Debe ser @comando#argumento@");
                    continue;
                }

                String comando = matcher.group(1);
                String argumento = matcher.group(2);

                out.println(userInput);

                if (comando.equalsIgnoreCase("rcat")) {
                    String respuesta = in.readLine();
                    if (respuesta == null) break;

                    if (respuesta.startsWith("@rcat_reply_start#0")) {
                        String linea;
                        while (!(linea = in.readLine()).equals("@rcat_reply_end#@")) {
                            System.out.println(linea);
                        }
                        System.out.println("Fin del archivo.");
                    } else {
                        System.out.println("Error al abrir archivo en el servidor.");
                    }
                } else if (comando.equalsIgnoreCase("exit")) {
                    String reply = in.readLine();
                    if (reply != null && reply.equals("@exit_reply#@")) {
                        System.out.println("Servidor cerró la conexión. Saliendo...");
                        break;
                    }
                }
            }

        } catch (UnknownHostException e) {
            System.err.println("No se conoce el host: " + host);
        } catch (IOException e) {
            System.err.println("Error de E/S: " + e.getMessage());
        }
    }
}
