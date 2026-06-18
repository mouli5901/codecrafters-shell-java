import java.io.File;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("$ ");
            String input = scanner.nextLine();

            String[] parts = parseInput(input);
            String command = parts[0];

            if (command.equals("exit")) {
                break;
            }else if (command.equals("echo")) {

                String[] echoArgs = new String[parts.length - 1];
                System.arraycopy(parts, 1, echoArgs, 0, parts.length - 1);
                System.out.println(String.join(" ", echoArgs));

            }else if (command.equals("pwd")) {
                System.out.println(System.getProperty("user.dir"));
            }else if (command.equals("cd")) {
                if (parts.length < 2) {
                    System.out.println("cd: missing argument");
                } else {
                    String dir = parts[1];
                    if (dir.equals("~")) dir = System.getenv("HOME");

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

    static String[] parseInput(String input) {
        java.util.List<String> tokens = new java.util.ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inSingleQuote = false;
        boolean inDoubleQuote = false;

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);

            if (inSingleQuote) {
                if (c == '\'') {
                    inSingleQuote = false; // closing quote, don't add it
                } else {
                    current.append(c); // everything literal inside quotes
                }
            } else if (inDoubleQuote) {
                if (c == '\\') {
                    char next = i + 1 < input.length() ? input.charAt(i + 1) : 0;
                    if (next == '"' || next == '\\') {
                       current.append(next); // escape it, drop the backslash
                       i++;
                    } else {
                        current.append(c); // backslash is literal for anything else
                }
                } else if (c == '"') {
                    inDoubleQuote = false;
                } else {
                    current.append(c);
                }
            } else {
                if (c == '\\') {
                    i++; // skip backslash, take next char literally
                    if (i < input.length()) {
                        current.append(input.charAt(i));
                    }
                } else if (c == '\'') {
                    inSingleQuote = true; // opening quote, don't add it
                } else if (c == '"') {
                    inDoubleQuote = true; // opening quote, don't add it
                } else if (c == ' ') {
                    if (current.length() > 0) {
                        tokens.add(current.toString());
                        current.setLength(0); // reset for next token
                    }
                } else {
                    current.append(c);
                }
            }
        }

        if (current.length() > 0) tokens.add(current.toString());

        return tokens.toArray(new String[0]);
    }
}