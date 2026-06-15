import java.util.Scanner;
import java.util.Set;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        

        while (true) {
            System.out.print("$ ");
            String input = scanner.nextLine();

            String[] parts = input.split(" ");
            String command = parts[0];

            if (command.equals("exit") &&
                parts.length > 1 &&
                parts[1].equals("0")) {
                break;
            }

            if (command.equals("echo")) {
                System.out.println(
                    input.substring(5)
                );
            } else if (command.equals("type")) {
                String target = parts[1];

                if (target.equals("echo") || target.equals("exit") || target.equals("type")) {

                    System.out.println(target + " is a shell builtin");
                } else {
                    System.out.println(target + ": not found");
                }
            }
            } else {
                System.out.println(
                    command + ": command not found"
                );
            }
        }
    }
}
