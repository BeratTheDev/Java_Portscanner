import javax.swing.JFrame;
import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

import java.net.Socket;
import java.net.InetSocketAddress;
import java.io.IOException;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import java.awt.Color;

public class TrafficGUI {

    JTextField textField;
    JTextArea results;
    JFrame frame;

    public void PortScan(String targetIP, int startPort, int endPort) {

        ExecutorService executor = Executors.newFixedThreadPool(10);

        results.setText("Scanning " + targetIP + "...\n");

        for (int port = startPort; port <= endPort; port++) {

            final int currentPort = port;

            executor.submit(() -> {

                try (Socket socket = new Socket()) {

                    socket.connect(
                        new InetSocketAddress(targetIP, currentPort),
                        500
                    );

                    SwingUtilities.invokeLater(() ->
                        results.append("Port " + currentPort + " is OPEN\n")
                    );

                } catch (IOException e) {
                    // Connection failed.
                }
            });
        }

        executor.shutdown();
    }

    public void startAnalysis() {

        String targetIP = textField.getText().trim();

        if (targetIP.isEmpty()) {
            results.setText("Please enter an IP address.");
            return;
        }

        PortScan(targetIP, 1, 100);
    }

    public TrafficGUI() {

        frame = new JFrame();

        frame.setTitle("SpiderWeb Traffic Analyzer");
        frame.setSize(900, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(Color.decode("#2B2B2B"));

        frame.setLayout(null);

        textField = new JTextField();
        textField.setBounds(20, 20, 670, 30);
        frame.add(textField);

        JButton button = new JButton("Scan ports");
        button.setBounds(730, 20, 150, 30);
        frame.add(button);

        results = new JTextArea();
        results.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(results);
        scrollPane.setBounds(20, 100, 850, 400);
        frame.add(scrollPane);

        button.addActionListener(e -> startAnalysis());

        frame.setVisible(true);
    }
}