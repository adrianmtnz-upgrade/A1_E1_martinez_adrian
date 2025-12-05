import java.io.*;
import java.util.ArrayList;

public class Principal {

    public static void main(String[] args) {
        
        // 1. VALIDACION DE ARGUMENTOS

        ArrayList<Integer> listaArgumentos = new ArrayList<>();

        if (args.length < 2) {
            System.err.println("Debes introducir al menos dos numeros enteros como argumentos.");
            System.exit(1);
        }

        // Convertir los argumentos a int y almacenarlos en una lista
        for (String arg : args) {
            try {
                int n = Integer.parseInt(arg);

                // Comprobacion negativos y 0
                if (n < 1) {
                    System.err.println("El argumento: " + arg + " no es valido.\n" +
                            "Los numeros menores a 1 no se tendran en cuenta.");
                    continue;
                }
                listaArgumentos.add(n);

            } catch (NumberFormatException ex) {
                System.err.println(
                        "El argumento: " + arg + " no es valido, por lo que " +
                        "no se tendra en cuenta para la ejecucion del programa.");
            }
        }


        // Filtro para comprobar que la cantidad de procesos y la cantidad de argumentos sea igual

        int cantidadProcesos = listaArgumentos.getFirst();
        
        // CASO 1: Menos argumentos que procesos a crear.
        if (listaArgumentos.size() < (listaArgumentos.getFirst() + 1)) {
            // La cantidad de procesos se limita
            cantidadProcesos = listaArgumentos.size() - 1;
            System.out.println(
                    "La cantidad de argumentos introducidos no son suficientes " +
                    "para crear la cantidad de procesos deseada.\n" +
                    "Solo se crearan: " + (cantidadProcesos) + " procesos."
            );

        // CASO 2: Menos procesos a crear que argumentos.
        } else if (listaArgumentos.size() > (listaArgumentos.getFirst() + 1)) {

            System.out.println(
                    "Se han introducido " + (listaArgumentos.size() - cantidadProcesos -1) + " " +
                    "argumentos mas de lo necesario para la cantidad de procesos introducida.\n" +
                    "Solo se tendran en cuenta la cantidad de procesos introducidos ("+cantidadProcesos+
                    ") y los siguientes " + (cantidadProcesos) + " argumentos introducidos."
            );

            // Eliminar argumentos innecesarios
            for (int i = 0; i <= (listaArgumentos.size()-(cantidadProcesos + 1)); i++) {
                listaArgumentos.removeLast();
            }
        }

        // Eliminar el primer argumento de la lista de argumentos
        listaArgumentos.removeFirst();
        if (listaArgumentos.isEmpty()) System.exit(1);


        // 2. INICIAR PROCESOS

        ArrayList<Process> listaProcesos = new ArrayList<>();

        // Creacion de los procesos
        int idProceso = 0;
        for (Integer arg : listaArgumentos) {

            idProceso++;
            ProcessBuilder pb = new ProcessBuilder(
                    "java",
                    "-cp",
                    "target/classes",
                    "GeneradorExperimentos",
                    arg.toString()
            );

            // Agregar idProceso como variable de entorno del proceso
            pb.environment().put("idProceso", Integer.toString(idProceso));

            try {
                // Iniciar proceso y agregegarlo al ArrayList de procesos
                Process p = pb.start();
                listaProcesos.add(p);

            } catch (IOException e) {
                System.err.println("Error al inicializar el proceso " + idProceso + ": \n" + e.getMessage());
            }
        }

        // 3. ESPERAR A QUE TERMINEN Y LEER LOS FICHEROS DE SALIDA

        // Esperar a que los subprocesos terminen
        for (Process p : listaProcesos) {
            try {
                p.waitFor();
            } catch (InterruptedException e) {
                System.out.println("Error proceso: " + p.pid() + " interrumpido.");
            }
        }

        // Leer los ficheros de salida de cada proceso
        idProceso = 0;
        for (Process p : listaProcesos) {

            idProceso++;
            String documentoTxt= "src/main/resources/output_documents/experimentos_proceso_"+idProceso+".txt";

            try (BufferedReader br = new BufferedReader(new FileReader(documentoTxt))){

                System.out.println("\n\u001b[33mExperimentos del PROCESO " + idProceso + ":\u001b[34m\n");

                // Iteracion del BufferedReader imprimiendo la linea leida por salida estandar del proceso principal
                String line;
                while ((line = br.readLine()) != null) {
                    System.out.println("\t" + line);
                }

            } catch (FileNotFoundException e) {
                System.err.println("Error archivo no encontrado: \n"+e.getMessage());
            } catch (IOException e) {
                System.err.println("Error durante la conexion con los ficheros: \n"+e.getMessage());
            }
        }

    }
}
