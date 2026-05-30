import java.io.IOException;

public class Main {

    private static final String INPUT_FILEPATH = "Resources/24n_01.csv";

    public static void main(String[] args) {
        try {
            GraphAnalyse g = GraphAnalyse.ausCsvLaden(INPUT_FILEPATH);
            g.analyseAusgeben();
        } catch (IOException e) {
            System.err.println("Fehler beim Lesen der Datei '"
                    + INPUT_FILEPATH + "': " + e.getMessage());
            System.exit(1);
        } catch (NumberFormatException e) {
            System.err.println("Fehler beim Parsen der CSV: " + e.getMessage());
            System.exit(1);
        }
    }
}