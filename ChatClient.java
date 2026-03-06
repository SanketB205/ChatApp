import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

public class ChatClient extends Frame implements ActionListener {
    private static final String SERVER_ADDRESS = "127.0.0.1";
    private static final int SERVER_PORT = 8080;

    private TextArea chatArea;
    private TextField inputField;
    private Button sendButton;
    private String username;

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    public ChatClient() {
        super("VARTALAP");

        // Color Palette
        Color headerColor = new Color(0, 128, 105); // Dark Green
        Color chatBgColor = new Color(239, 234, 226); // Beige Background
        Color inputBgColor = new Color(240, 242, 245); // Light Gray for bottom area
        Color sendBtnColor = new Color(0, 168, 132); // Light Green
        Color textColor = new Color(17, 27, 33); // Dark text

        // UI Setup
        setLayout(new BorderLayout());
        setBackground(chatBgColor);

        // --- Header Panel (Top) ---
        Panel headerPanel = new Panel();
        headerPanel.setBackground(headerColor);
        headerPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 15));

        Label titleLabel = new Label("VARTALAP");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        headerPanel.add(titleLabel);

        add(headerPanel, BorderLayout.NORTH);

        // --- Chat Area (Center) ---
        chatArea = new TextArea();
        chatArea.setEditable(false);
        chatArea.setBackground(chatBgColor);
        chatArea.setForeground(textColor);
        chatArea.setFont(new Font("SansSerif", Font.PLAIN, 15));
        add(chatArea, BorderLayout.CENTER);

        // --- Bottom Panel (Input & Send) ---
        Panel bottomPanel = new Panel();
        bottomPanel.setBackground(inputBgColor);
        bottomPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));

        inputField = new TextField(35);
        inputField.setFont(new Font("SansSerif", Font.PLAIN, 15));
        inputField.addActionListener(this); // Pressing enter sends message
        bottomPanel.add(inputField);

        sendButton = new Button("Send");
        sendButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        sendButton.setBackground(sendBtnColor);
        sendButton.setForeground(Color.WHITE);
        sendButton.addActionListener(this);
        bottomPanel.add(sendButton);

        add(bottomPanel, BorderLayout.SOUTH);

        setSize(500, 600);

        // Window closing event
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                disconnect();
                System.exit(0);
            }
        });

        // Center on screen initially
        setLocationRelativeTo(null);
        setVisible(true);

        // Get Username dialog
        username = getUsername();
        if (username == null || username.trim().isEmpty()) {
            username = "Anonymous";
        }
        titleLabel.setText("VARTALAP " + username);

        // Connect to server
        connectToServer();
        inputField.requestFocus();
    }

    private String getUsername() {
        Dialog d = new Dialog(this, "Enter Username", true);
        d.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 20));
        d.setSize(300, 120);
        d.setBackground(new Color(240, 242, 245));

        TextField tf = new TextField(15);
        tf.setFont(new Font("SansSerif", Font.PLAIN, 14));

        Button b = new Button("JOIN");
        b.setBackground(new Color(0, 128, 105));
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));

        final String[] name = new String[1];

        ActionListener actionListener = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                name[0] = tf.getText();
                d.setVisible(false);
            }
        };

        b.addActionListener(actionListener);
        tf.addActionListener(actionListener); // Allow pressing Enter in text field

        Label l = new Label("Username:");
        l.setFont(new Font("SansSerif", Font.BOLD, 14));
        d.add(l);
        d.add(tf);
        d.add(b);
        d.setLocationRelativeTo(this);

        // Handle dialog window close
        d.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                d.setVisible(false);
            }
        });

        d.setVisible(true);
        return name[0];
    }

    private void connectToServer() {
        try {
            socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            out.println("[" + username + "] has joined the chat.");
            chatArea.append("=== Connected to VARTALAP Server! ===\n\n");

            // Thread for reading messages
            Thread listenerThread = new Thread(() -> {
                try {
                    String serverMessage;
                    while ((serverMessage = in.readLine()) != null) {
                        chatArea.append(" " + serverMessage + "\n\n");
                    }
                } catch (IOException e) {
                    chatArea.append(" Disconnected from server.\n");
                }
            });
            listenerThread.start();
        } catch (IOException e) {
            chatArea.append(" Error connecting to server: " + e.getMessage() + "\n");
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String message = inputField.getText().trim();
        if (!message.isEmpty() && out != null) {
            out.println("[" + username + "]: " + message);
            inputField.setText("");
        }
    }

    private void disconnect() {
        if (out != null) {
            out.println("[" + username + "] has left the chat.");
        }
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new ChatClient();
    }
}
