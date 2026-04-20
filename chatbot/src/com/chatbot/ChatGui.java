package com.chatbot;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class ChatGui extends JFrame {
    private JTextArea chatArea;
    private JTextField inputField;
    private JButton sendButton;
    private final ChatEngine engine;

    private final Color BACKGROUND_COLOR = new Color(18, 18, 18);
    private final Color PANEL_COLOR = new Color(30, 30, 30);
    private final Color TEXT_COLOR = new Color(224, 224, 224);
    private final Color ACCENT_COLOR = new Color(0, 150, 255);
    private final Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    public ChatGui() {
        engine = new ChatEngine();
        setupFrame();
        initComponents();
        layoutComponents();
        addListeners();
    }

    private void setupFrame() {
        setTitle("Java Chatbot Premium");
        setSize(400, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_COLOR);
    }

    private void initComponents() {
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setBackground(BACKGROUND_COLOR);
        chatArea.setForeground(TEXT_COLOR);
        chatArea.setFont(MAIN_FONT);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setMargin(new Insets(10, 10, 10, 10));

        inputField = new JTextField();
        inputField.setBackground(PANEL_COLOR);
        inputField.setForeground(TEXT_COLOR);
        inputField.setCaretColor(TEXT_COLOR);
        inputField.setFont(MAIN_FONT);
        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        sendButton = new JButton("Send");
        sendButton.setBackground(ACCENT_COLOR);
        sendButton.setForeground(Color.WHITE);
        sendButton.setFocusPainted(false);
        sendButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        sendButton.setBorder(new EmptyBorder(5, 15, 5, 15));
        sendButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void layoutComponents() {
        setLayout(new BorderLayout(10, 10));

        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setBackground(BACKGROUND_COLOR);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBackground(BACKGROUND_COLOR);
        bottomPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        bottomPanel.add(inputField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        // Welcome Message
        appendMessage("Bot: Hello! I'm your premium Java Chatbot. How can I help you today?");
    }

    private void addListeners() {
        sendButton.addActionListener(e -> sendMessage());

        inputField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    sendMessage();
                }
            }
        });
    }

    private void sendMessage() {
        String text = inputField.getText().trim();
        if (!text.isEmpty()) {
            appendMessage("You: " + text);
            inputField.setText("");
            
            // Artificial delay to make it feel like "thinking"
            Timer timer = new Timer(500, e -> {
                String response = engine.getResponse(text);
                appendMessage("Bot: " + response);
            });
            timer.setRepeats(false);
            timer.start();
        }
    }

    private void appendMessage(String message) {
        chatArea.append(message + "\n\n");
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }
}
