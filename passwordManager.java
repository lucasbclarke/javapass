import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.util.Random;

public class passwordManager {
    private static void copyToClipboard(String data) {
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"wl-copy", "--paste-once"});
            OutputStream os = p.getOutputStream();
            os.write(data.getBytes(StandardCharsets.UTF_8));
            os.close();
            p.waitFor();
        } catch (IOException e) {
            System.out.println("Copying of password failed");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Copying of password failed");
        }
    }

    private static void generatePassword() {
        String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!\"#$%&'()*+,-./:;<=>?@[\\]^_`{|}~";
        Random random = new Random();
        String result = "";

        for (int i = 0; i < 20; i++) {
            int randomIndex = random.nextInt(CHARACTERS.length()); 
            char randomChar = CHARACTERS.charAt(randomIndex); 
            String randomStr = String.valueOf(randomChar);
            result = result + randomStr;
        }

        copyToClipboard(result);

        try {
            Runtime.getRuntime().exec(new String[]{"notify-send", "Password Generation Complete", "Your password has been generated successfully and is ready for use in your clipboard"});
        } catch (IOException e) {
            System.out.println("Sending of notification failed");
        }

    }

    private static void findPassword(String service, String secretPath) {
        boolean serviceFound = false;
        int linesAfterMatch = 0;
        Process proc;
        try {
            proc = Runtime.getRuntime().exec(new String[]{"sops", "-d", secretPath});
        } catch (IOException e) {
            System.out.println("Retrieval of passwords failed");
            return;
        }

        BufferedReader stdInput = new BufferedReader(new InputStreamReader(proc.getInputStream()));
        String data = null;
        try {
            while ((data = stdInput.readLine()) != null) {
                if (serviceFound) {
                    linesAfterMatch++;

                    if (linesAfterMatch == 2) {
                        if (data.contains("password")) {
                            String password = data.replace("password: ", "").trim().replaceAll("^[\"']|[\"']$", "");
                            copyToClipboard(password);

                            try {
                                Runtime.getRuntime().exec(new String[]{"notify-send", "Password Generation Complete", "Your password has been found successfully and is ready for use in your clipboard"});
                            } catch (IOException e) {
                                System.out.println("Sending of notification failed");
                            }
                        }
                        break;
                    }
                } else if (data.contains(service)) {
                    serviceFound = true;
                }
            }

            if (!serviceFound) {
                System.out.println("You have not provided a valid service as the second argument");
            }

        } catch (IOException e) {
            System.out.println("Data has failed to be read correctly");
        }
    }

    public static void main(String[] args) throws IOException{
        if (args.length > 0) {
            switch (args[0]) {
                case "generate":
                    generatePassword();
                    break;
                case "find":
                    if (args.length >= 3 && args[1].length() > 0 && args[2].length() > 0) {
                        findPassword(args[1], args[2]);
                    } else {
                        System.out.println("Usage: javapass find <service> <secrets-file>");
                    }
                    break;
                default:
                    System.out.println("Incorrect argument provided, available arguments are generate and find");
                    break;
            }
        } else {
            System.out.println("No argument provided, available arguments are generate and find");
        }
    }

}
