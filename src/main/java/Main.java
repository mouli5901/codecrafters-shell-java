import java.io.File;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("$ ");
            String input = scanner.nextLine();

            String[] parts = input.split(" ");
            String command = parts[0];

            if (command.equals("exit")) {
                break;
            }else if (command.equals("echo")) {
                System.out.println(input.substring(5));
            }else if (command.equals("pwd")) {
                System.out.println(System.getProperty("user.dir"));
            }else if (command.equals("cd")) {
                if (parts.length < 2) {
                    System.out.println("cd: missing argument");
                } else {
                    String dir = parts[1];
                    if (dir.equals("~")) dir = System.getProperty("user.home");

                    File file = new File(dir);
                    if (!file.isAbsolute()) file = new File(System.getProperty("user.dir"), dir);

                    try {
                        if (file.exists() && file.isDirectory()) {
                            System.setProperty("user.dir", file.getCanonicalPath());
                        } else {
                            System.out.println("cd: " + dir + ": No such file or directory");
                        }
                    } catch (Exception e) {
                        System.out.println("cd: " + e.getMessage());
                    }
                }
            }else if (command.equals("type")) {
                String target = parts[1];
                if (target.equals("echo") || target.equals("exit") || target.equals("type") || target.equals("pwd") || target.equals("cd")) {
                    System.out.println(target + " is a shell builtin");
                } else {
                    String found = findInPath(target);
                    if (found != null) {
                        System.out.println(target + " is " + found);
                    } else {
                        System.out.println(target + ": not found");
                    }
                }
            } else {
                String found = findInPath(command);
                if (found != null) {
                    try {
                        ProcessBuilder pb = new ProcessBuilder(parts);
                        pb.inheritIO();
                        Process p = pb.start();
                        p.waitFor();
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                } else {
                    System.out.println(command + ": command not found");
                }
            }
        }
    }

    static String findInPath(String command) {
        String path = System.getenv("PATH");
        if (path == null) return null;

        for (String dir : path.split(":")) {
            File file = new File(dir, command);
            if (file.exists() && file.canExecute()) {
                return file.getAbsolutePath();
            }
        }
        return null;
    }
}