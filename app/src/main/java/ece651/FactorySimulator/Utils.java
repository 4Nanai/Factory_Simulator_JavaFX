package ece651.FactorySimulator;

import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class Utils {
    public static String readFile(String filePath) throws IOException {
        StringBuilder content = new StringBuilder();
        try (FileReader fileReader = new FileReader(filePath)) {
            BufferedReader bufferedReader = new BufferedReader(fileReader);
            while (bufferedReader.ready()) {
                content.append(bufferedReader.readLine());
            }
            return content.toString();
        }
    }

    public static void writeFile(String filePath, String content) throws IOException {
        try (FileWriter fileWriter = new FileWriter(filePath)) {
            fileWriter.write(content);
        }
    }

    public static <T> boolean isAt(T[] array, int index, T value) {
        return index >= 0 && index < array.length && array[index].equals(value);
    }

    public static boolean isStringLiteral(String argument) {
        return argument.startsWith("'") && argument.endsWith("'");
    }

    public static String removeStringLiteral(String argument) {
        return argument.substring(1, argument.length() - 1);
    }

    public static Stage createModalDialog(Window owner, Scene scene, String title) {
        Stage dialogStage = new Stage();
        dialogStage.setTitle(title);
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.initOwner(owner);
        dialogStage.setScene(scene);
        dialogStage.setResizable(false);
        return dialogStage;
    }
}
