import java.io.File;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;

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
            } else if (command.equals("echo")) {
                int idx = findRedirect(parts, ">");
                if (idx == -1) idx = findRedirect(parts, "1>");

                if (idx != -1) {
                    String filename = parts[idx + 1];
                    StringBuilder sb = new StringBuilder();
                    for (int i = 1; i < idx; i++) {
                        if (i > 1) sb.append(" ");
                        sb.append(parts[i]);
                    }
                    try {
                        java.io.FileWriter fw = new java.io.FileWriter(filename, false);
                        fw.write(sb.toString() + "\n");
                        fw.close();
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                } else {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 1; i < parts.length; i++) {
                        if (i > 1) sb.append(" ");
                        sb.append(parts[i]);
                    }
                    System.out.println(sb.toString());
                }
            } else if (command.equals("pwd")) {
                System.out.println(System.getProperty("user.dir"));
            } else if (command.equals("cd")) {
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
            } else if (command.equals("type")) {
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
                    int idx = findRedirect(parts, ">");
                    if (idx == -1) idx = findRedirect(parts, "1>");

                    try {
                        List<String> cmd = new ArrayList<>();
                        for (int i = 0; i < (idx == -1 ? parts.length : idx); i++) {
                            cmd.add(parts[i]);
                        }
                        ProcessBuilder pb = new ProcessBuilder(cmd);
                        if (idx != -1) {
                            pb.redirectOutput(new File(parts[idx + 1]));
                        } else {
                            pb.inheritIO();
                        }
                        pb.redirectError(ProcessBuilder.Redirect.INHERIT);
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
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inSingleQuote = false;
        boolean inDoubleQuote = false;

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);

            if (inSingleQuote) {
                if (c == '\'') {
                    inSingleQuote = false;
                } else {
                    current.append(c);
                }
            } else if (inDoubleQuote) {
                if (c == '\\') {
                    char next = i + 1 < input.length() ? input.charAt(i + 1) : 0;
                    if (next == '"' || next == '\\') {
                        current.append(next);
                        i++;
                    } else {
                        current.append(c);
                    }
                } else if (c == '"') {
                    inDoubleQuote = false;
                } else {
                    current.append(c);
                }
            } else {
                if (c == '\\') {
                    i++;
                    if (i < input.length()) {
                        current.append(input.charAt(i));
                    }
                } else if (c == '\'') {
                    inSingleQuote = true;
                } else if (c == '"') {
                    inDoubleQuote = true;
                } else if (c == ' ') {
                    if (current.length() > 0) {
                        tokens.add(current.toString());
                        current.setLength(0);
                    }
                } else {
                    current.append(c);
                }
            }
        }

        if (current.length() > 0) tokens.add(current.toString());

        return tokens.toArray(new String[0]);
    }

    static int findRedirect(String[] parts, String op) {
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].equals(op)) return i;
        }
        return -1;
    }
}