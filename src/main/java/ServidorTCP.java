import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ServidorTCP {

    private static final String COD_TEXTO = "UTF-8";

    public static void main(String[] args) {

        if (args.length < 1) {
            System.err.println("Uso: java ServidorTCP <puerto>");
            System.exit(1);
        }

        int numPuerto = Integer.parseInt(args[0]);

        try (ServerSocket serverSocket = new ServerSocket(numPuerto)) {
            System.out.println("Servidor escuchando en puerto " + numPuerto);

            Pattern patron = Pattern.compile("@(\\w+)#(.*)@");

            while (true) {
                try (Socket cliente = serverSocket.accept();
                     BufferedReader br = new BufferedReader(new InputStreamReader(cliente.getInputStream(), COD_TEXTO));
                     BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(cliente.getOutputStream(), COD_TEXTO))
                ) {
                    System.out.println("Cliente conectado desde " + cliente.getInetAddress().getHostAddress() + ":" + cliente.getPort());

                    String linea;
                    while ((linea = br.readLine()) != null) {
                        Matcher m = patron.matcher(linea);

                        if (!m.matches()) {
                            System.out.println("Comando no válido recibido: " + linea);
                            continue;
                        }

                        String comando = m.group(1);
                        String argumento = m.group(2);

                        if (comando.equalsIgnoreCase("rcat")) {
                            File archivo = new File(argumento);
                            if (archivo.exists() && archivo.canRead()) {
                                bw.write("@rcat_reply_start#0@");
                                bw.newLine();
                                bw.flush();

                                try (BufferedReader brArchivo = new BufferedReader(new InputStreamReader(new FileInputStream(archivo), COD_TEXTO))) {
                                    String contenido;
                                    while ((contenido = brArchivo.readLine()) != null) {
                                        bw.write(contenido);
                                        bw.newLine();
                                        bw.flush();
                                    }
                                }

                                bw.write("@rcat_reply_end#@");
                                bw.newLine();
                                bw.flush();
                            } else {
                                bw.write("@rcat_reply_start#1@");
                                bw.newLine();
                                bw.flush();
                            }
                        } else if (comando.equalsIgnoreCase("exit")) {
                            bw.write("@exit_reply#@");
                            bw.newLine();
                            bw.flush();
                            System.out.println("Cliente pidió salir. Cerrando conexión.");
                            break;
                        } else {
                            System.out.println("Comando desconocido: " + comando);
                        }
                    }

                    System.out.println("Cliente desconectado.");

                } catch (IOException ex) {
                    System.out.println("Error en la conexión con un cliente.");
                    ex.printStackTrace();
                }
            }

        } catch (IOException e) {
            System.err.println("Error al crear el socket del servidor: " + e.getMessage());
            System.exit(1);
        }
    }
}
