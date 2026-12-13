import java.util.Scanner;

public class Helpers {
    static int readInt(Scanner scanner, String prompt) {
        System.out.println(prompt);
        String input;
        int number = -1;
        boolean flag = true;

        while(flag) {
            try {
                input = scanner.nextLine();
                number = Integer.parseInt(input);
                flag = false;
            } catch (NumberFormatException e) {
                System.out.println("That's not a valid number.");
            }
        }

        return number;
    }
}
