import javax.swing.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class Client {
    public static void main(String[] args) throws IOException {


        Role[] roles = Role.values();
        int role = JOptionPane.showOptionDialog(null, "Select your role: ",
                "Application mode",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, roles, roles[0]);

        //        Argument	                Odpowiedzialność

//        null	                    Brak nadrzędnego okna
//        "Select your role:"	    Treść komunikatu
//        "Application mode"	    Tytuł okna
//        DEFAULT_OPTION	        Korzystamy z własnych opcji
//        QUESTION_MESSAGE	        Ikona znaku zapytania
//        null	                    Brak własnej ikony
//        roles	                    Tablica dostępnych przycisków
//        roles[0]	                Domyślnie wybrana opcja

        if (role < 0) {
            return;
        }

        Role selectedRole = roles[role];
        System.out.println(selectedRole);

        try (Socket socket = new Socket("localhost", 4500)) {
            System.out.println("Connected to server!");
            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer.println(selectedRole.name());


            if (selectedRole == Role.PUBLISHER) {
                String text = JOptionPane.showInputDialog("Enter to your message: ");
                if (text == null) {
                    return;
                }
                writer.println(text);
                String message = bufferedReader.readLine();
                if (message == null) {
                    return;
                }
                JOptionPane.showMessageDialog(null, message);

            } else if (selectedRole == Role.CONSUMER) {
                while (true) {
                    String message = bufferedReader.readLine();
                    if (message == null) {
                        break;
                    }
                    System.out.println(message);
                }
            }
        }
    }
}
