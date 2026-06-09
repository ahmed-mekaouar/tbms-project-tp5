package tbms;

import java.lang.reflect.Method;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Choose an application to run:");
        System.out.println("1. Console Application");
        System.out.println("2. GUI Application");
        System.out.print("Enter your choice (1 or 2): ");

        String choice = scanner.nextLine().trim();

        if (choice.equals("1")) {
            ReservationsConsole.main(args);
            System.out.println();
            System.out.println("What do you want to do next?");
            System.out.println("1. Open GUI Application");
            System.out.println("2. Exit");
            System.out.print("Enter your choice (1 or 2): ");

            String nextChoice = scanner.nextLine().trim();
            if (nextChoice.equals("1")) {
                launchGui(args);
            } else if (nextChoice.equals("2")) {
                System.exit(0);
            } else {
                System.out.println("Invalid choice. Exiting the app.");
                System.exit(1);
            }
        } else if (choice.equals("2")) {
            launchGui(args);
        } else {
            System.out.println("Invalid choice. Please enter 1 or 2.");
            System.exit(1);
        }
    }

    private static void launchGui(String[] args) throws Exception {
        try {
            Class<?> mainAppClass = Class.forName("tbms.gui.MainApp");
            Method launchMethod = mainAppClass.getMethod("main", String[].class);
            launchMethod.invoke(null, (Object) args);
        } catch (ClassNotFoundException | LinkageError e) {
            System.err.println("GUI mode is not available because JavaFX classes are missing from the launcher classpath.");
            System.err.println("Configure Launch4j to include the JavaFX jars from lib/javafx-sdk-21.0.11/lib.");
        }
    }
}