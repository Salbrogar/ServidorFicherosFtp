package org.example;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPFile;
import org.apache.commons.net.ftp.FTPReply;



public class ListaFicherosFTP {

    public static void main(String[] args) {

        if (args.length < 1) {
            System.out.println("ERROR: indicar como parámetros: servidor usuario contraseña");
            System.exit(1);
        }
        String servidorFTP = args[0];
        String usuario = "anonymous";
        String password = "";

        if (args.length >= 2) usuario = args[1];
        if (args.length >= 3) password = args[2];

        FTPClient clienteFTP = new FTPClient();

        try {
            System.out.println("Conectando a " + servidorFTP + "...");
            clienteFTP.connect(servidorFTP);

            int codResp = clienteFTP.getReplyCode();
            if (!FTPReply.isPositiveCompletion(codResp)) {
                System.out.printf("ERROR: Conexión rechazada. Código: %d.\n", codResp);
                System.exit(2);
            }

            clienteFTP.enterLocalPassiveMode();
            clienteFTP.setFileType(FTP.BINARY_FILE_TYPE);

            if (clienteFTP.login(usuario, password)) {
                System.out.println("INFO: Login correcto con usuario " + usuario);


                String dirNuevo = "desdeJava";
                boolean creado = clienteFTP.makeDirectory(dirNuevo);
                if (creado) {
                    System.out.println("1. Carpeta '" + dirNuevo + "' creada exitosamente.");
                } else {
                    System.out.println("1. No se pudo crear la carpeta '" + dirNuevo + "' (probablemente ya existe).");
                }

                boolean cambiado = clienteFTP.changeWorkingDirectory(dirNuevo);
                if (cambiado) {
                    System.out.println("2. Entramos en el directorio: " + clienteFTP.printWorkingDirectory());
                }

                String nombreArchivo = "desdeElPrograma.txt";
                String textoContenido = "texto";

                InputStream input = new ByteArrayInputStream(textoContenido.getBytes());
                boolean subido = clienteFTP.storeFile(nombreArchivo, input);
                input.close(); // Cerramos el flujo local

                if (subido) System.out.println("3. Archivo '" + nombreArchivo + "' subido correctamente.");
                else System.out.println("3. Error al subir el archivo.");

                System.out.println("4. Leyendo contenido del fichero subido:");
                InputStream streamDescarga = clienteFTP.retrieveFileStream(nombreArchivo);
                if (streamDescarga != null) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(streamDescarga));
                    String linea;
                    System.out.println("   --- CONTENIDO DEL ARCHIVO ---");
                    while ((linea = reader.readLine()) != null) {
                        System.out.println("   " + linea);
                    }
                    System.out.println("   -----------------------------");
                    reader.close();
                    streamDescarga.close();

                    if (clienteFTP.completePendingCommand()) {
                        System.out.println("   (Lectura finalizada correctamente)");
                    }
                } else {
                    System.out.println("   Error: No se pudo obtener el stream del archivo.");
                }

                System.out.println("5. Listando archivos en carpeta actual (" + clienteFTP.printWorkingDirectory() + "):");
                FTPFile[] archivosHijos = clienteFTP.listFiles();
                for (FTPFile f : archivosHijos) {
                    System.out.println("   - " + f.getName());
                }

                clienteFTP.changeToParentDirectory();
                System.out.println("6. Volviendo al directorio padre. Ruta actual: " + clienteFTP.printWorkingDirectory());

                System.out.println("7. Listando archivos en directorio padre:");
                FTPFile[] archivosPadre = clienteFTP.listFiles();
                for (FTPFile f : archivosPadre) {
                    String tipo = (f.isDirectory()) ? "(DIR) " : "(FILE)";
                    System.out.println("   " + tipo + " " + f.getName());
                }


                clienteFTP.logout();
            } else {
                System.out.println("ERROR: Login incorrecto.");
            }

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (clienteFTP.isConnected()) {
                    clienteFTP.disconnect();
                    System.out.println("INFO: Conexión cerrada.");
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }
}