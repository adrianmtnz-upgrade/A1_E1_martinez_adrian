import java.io.*;
import java.util.ArrayList;

public class GeneradorExperimentos {
    public static void main(String[] args) {

        // Fichero de donde se obtiene los experimentos
        String entradaTxt = "src/main/resources/experiments/ListaExperimentos.txt";
        // Fichero donde se guardan los experimentos asignados a este proceso
        String salidaTxt= "src/main/resources/output_documents/experimentos_proceso_"+System.getenv("idProceso")+".txt";

        // Generar numeros aleatorios entre 1 y 100 y guardarlos en ArrayList
        int cantidad = Integer.parseInt(args[0]);
        ArrayList<Integer> listaAleatorios = new ArrayList<>();

        // Iteracion variable en funcion del argumento del programa
        for (int i = 0; i < cantidad; i++) {

            while (true) {
                int n = (int) (Math.random() * 100) + 1;

                // Comprobar que no se repita el numero en el ArrayList
                if(!listaAleatorios.contains(n)) {

                    // Asignar el numero a la lista
                    listaAleatorios.add(n);
                    break;
                }
            }
        }

        // Ordenar la lista en orden ascendente
        listaAleatorios.sort(Integer :: compare);

        // Abrir conexion de lectura y escritura de ficheros
        try (BufferedReader br = new BufferedReader(new FileReader(entradaTxt));
             FileWriter fw = new FileWriter(salidaTxt)) {

            // Creacion de Array para almacenar los experimentos asignados
            String[] experimentos = new String[cantidad];
            String linea;

            int contador = 1;
            int indice = 0;

            // Leer el fichero linea a linea hasta llegar a la linea del aleatorio mas grande
            while (contador <= listaAleatorios.getLast()) {
                linea = br.readLine();

                // Si el numero de linea es igual que uno de los numeros aleatorios de la lista
                // agrega la linea al String Array de experimentos
                if (listaAleatorios.contains(contador)) {
                    experimentos[indice] = linea;
                    indice++;
                };

                contador++;
            }

            int i = 1;
            // Escribir los experimentos del Array en el fichero
            for (String experimento : experimentos) {
                fw.write("Experimento " + i + ":\t" +experimento+"\n");
                i++;
            }

        } catch (FileNotFoundException e) {
            System.err.println("Error archivo no encontrado: \n"+e.getMessage());
        } catch (IOException e) {
            System.err.println("Error durante la conexion con los ficheros: \n"+e.getMessage());
        }
    }
}
