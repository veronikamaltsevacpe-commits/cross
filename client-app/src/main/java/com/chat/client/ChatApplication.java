package com.chat.client;

import com.chat.client.service.AuthService;
import com.chat.client.service.WebSocketService;
import com.chat.common.dto.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Arrays;

public class ChatApplication {
    private JFrame frame;
    private JTextArea chatArea;
    private JTextField messageField;
    private final DefaultListModel<String> chatListModel = new DefaultListModel<>();
    private final JList<String> chatList = new JList<>(chatListModel);

    private final AuthService api = new AuthService("");
    private final WebSocketService ws = new WebSocketService("ws://localhost:8082/ws");

    private String currentUser, token, selectedRecipient;

    private final Color PRIMARY_COLOR = new Color(0, 132, 255);
    private final Color SUCCESS_COLOR = new Color(66, 183, 42);
    private final Color BG_COLOR = new Color(240, 242, 245);
    private final Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 15);
    private final Font BOLD_FONT = new Font("Segoe UI", Font.BOLD, 15);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ChatApplication().showLogin());
    }

    private void showLogin() {
        frame = new JFrame("Messenger");
        frame.setSize(400, 320);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel container = new JPanel(new GridBagLayout());
        container.setBackground(BG_COLOR);
        container.setBorder(new EmptyBorder(20, 30, 20, 30));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(8, 8, 8, 8);

        JLabel title = new JLabel("Welcome", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        g.gridx=0; g.gridy=0; g.gridwidth=2; container.add(title, g);

        JTextField u = new JTextField(15);
        u.setFont(MAIN_FONT);
        u.setBorder(BorderFactory.createCompoundBorder(new LineBorder(Color.LIGHT_GRAY), new EmptyBorder(8,8,8,8)));

        JPasswordField pw = new JPasswordField(15);
        pw.setFont(MAIN_FONT);
        pw.setBorder(BorderFactory.createCompoundBorder(new LineBorder(Color.LIGHT_GRAY), new EmptyBorder(8,8,8,8)));

        g.gridwidth=1; g.gridy=1; container.add(new JLabel("Username:"), g);
        g.gridx=1; container.add(u, g);

        g.gridx=0; g.gridy=2; container.add(new JLabel("Password:"), g);
        g.gridx=1; container.add(pw, g);

        JButton lb = createStyledButton("Log In", PRIMARY_COLOR);
        lb.addActionListener(e -> auth(u.getText(), new String(pw.getPassword()), true));

        JButton rb = createStyledButton("Sign Up", SUCCESS_COLOR);
        rb.addActionListener(e -> auth(u.getText(), new String(pw.getPassword()), false));

        JPanel bp = new JPanel(new GridLayout(1, 2, 10, 0));
        bp.setBackground(BG_COLOR); bp.add(lb); bp.add(rb);

        g.gridx=0; g.gridy=3; g.gridwidth=2; container.add(bp, g);

        frame.add(container);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void auth(String u, String p, boolean l) {
        if(u.isEmpty() || p.isEmpty()) return;
        try {
            AuthResponse r = l ? api.login(new AuthRequest(u, p)) : api.register(new AuthRequest(u, p));
            this.token = r.getToken(); this.currentUser = r.getUsername();
            frame.dispose(); showMain();
            ws.connect(token, this::handleIncomingMessage);
            refreshChats();
        } catch (Exception e) { JOptionPane.showMessageDialog(null, "Error: " + e.getMessage()); }
    }

    private void showMain() {
        frame = new JFrame("Messenger: " + currentUser);
        frame.setSize(900, 700);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel left = new JPanel(new BorderLayout());
        left.setBackground(Color.WHITE);
        left.setBorder(new MatteBorder(0, 0, 0, 1, Color.LIGHT_GRAY));
        left.setPreferredSize(new Dimension(250, 0));

        chatList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        chatList.setFont(BOLD_FONT);
        chatList.setFixedCellHeight(50);
        chatList.setSelectionBackground(new Color(231, 243, 255));
        chatList.setSelectionForeground(PRIMARY_COLOR);
        chatList.addListSelectionListener(e -> { if(!e.getValueIsAdjusting()) loadChatHistory(chatList.getSelectedValue()); });

        JLabel sideTitle = new JLabel("  Recent Chats");
        sideTitle.setPreferredSize(new Dimension(0, 50));
        sideTitle.setFont(BOLD_FONT);

        left.add(sideTitle, BorderLayout.NORTH);
        left.add(new JScrollPane(chatList), BorderLayout.CENTER);

        JButton addBtn = createStyledButton("+ New Message", PRIMARY_COLOR);
        addBtn.addActionListener(e -> {
            String t = JOptionPane.showInputDialog("Recipient username:");
            if(t != null && !t.isEmpty()) {
                if(!chatListModel.contains(t)) chatListModel.addElement(t);
                chatList.setSelectedValue(t, true);
            }
        });
        JPanel bp = new JPanel(new BorderLayout()); bp.setBorder(new EmptyBorder(10,10,10,10));
        bp.setBackground(Color.WHITE); bp.add(addBtn);
        left.add(bp, BorderLayout.SOUTH);

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(BG_COLOR);

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(MAIN_FONT);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setMargin(new Insets(10, 15, 10, 15));
        chatArea.setBackground(BG_COLOR);

        JScrollPane scroll = new JScrollPane(chatArea);
        scroll.setBorder(null);
        right.add(scroll, BorderLayout.CENTER);

        JPanel inputArea = new JPanel(new BorderLayout(10, 0));
        inputArea.setBackground(Color.WHITE);
        inputArea.setBorder(new EmptyBorder(15, 15, 15, 15));

        messageField = new JTextField();
        messageField.setFont(MAIN_FONT);
        messageField.setBorder(BorderFactory.createCompoundBorder(new LineBorder(Color.LIGHT_GRAY), new EmptyBorder(8,10,8,10)));
        messageField.addActionListener(e -> send());

        JButton sendBtn = createStyledButton("Send", PRIMARY_COLOR);
        sendBtn.setPreferredSize(new Dimension(100, 40));
        sendBtn.addActionListener(e -> send());

        inputArea.add(messageField, BorderLayout.CENTER);
        inputArea.add(sendBtn, BorderLayout.EAST);
        right.add(inputArea, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setDividerSize(1);
        frame.add(split);

        JMenuBar mb = new JMenuBar();
        JMenu m = new JMenu("Account");
        JMenuItem lo = new JMenuItem("Log Out");
        lo.addActionListener(e -> { frame.dispose(); showLogin(); });
        m.add(lo); mb.add(m);
        frame.setJMenuBar(mb);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void refreshChats() {
        new Thread(() -> {
            try {
                List<ChatDto> chats = api.getMyChats(token);
                SwingUtilities.invokeLater(() -> {
                    String sel = chatList.getSelectedValue();
                    chatListModel.clear();
                    for (ChatDto c : chats) {
                        for (String p : c.getParticipants()) if (!p.equals(currentUser) && !chatListModel.contains(p)) {
                            chatListModel.addElement(p);
                        }
                    }
                    if (sel != null) chatList.setSelectedValue(sel, true);
                });
            } catch (Exception ignored) {}
        }).start();
    }

    private void loadChatHistory(String target) {
        if (target == null) return;
        this.selectedRecipient = target;
        chatArea.setText("\n  Connecting...");
        new Thread(() -> {
            try {
                List<MessageDto> msgs = api.getMessages(token, generateChatId(currentUser, target));
                SwingUtilities.invokeLater(() -> {
                    chatArea.setText("");
                    for (int i = msgs.size() - 1; i >= 0; i--) displayMessage(msgs.get(i));
                    chatArea.append("\n --- Previous messages with " + target + " ---\n\n");
                });
            } catch (Exception e) { SwingUtilities.invokeLater(() -> chatArea.setText("\n Start chatting!\n")); }
        }).start();
    }

    private void send() {
        if (selectedRecipient == null) return;
        String t = messageField.getText().trim();
        if (t.isEmpty()) return;
        MessageDto m = MessageDto.builder().sender(currentUser).recipient(selectedRecipient).content(t).type(MessageType.TEXT).createdAt(LocalDateTime.now()).build();
        ws.sendPrivateMessage(m);
        displayMessage(m);
        messageField.setText("");
    }

    private void handleIncomingMessage(MessageDto m) {
        SwingUtilities.invokeLater(() -> {
            if (m.getSender().equals(selectedRecipient)) displayMessage(m);
            refreshChats();
        });
    }

    private void displayMessage(MessageDto m) {
        String p = m.getSender().equals(currentUser) ? "You: " : m.getSender() + ": ";
        chatArea.append(" " + p + m.getContent() + "\n");
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(BOLD_FONT);
        b.setForeground(Color.WHITE);
        b.setBackground(bg);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private String generateChatId(String u1, String u2) {
        String[] a = {u1, u2}; Arrays.sort(a); return a[0] + "_" + a[1];
    }

    static class MatteBorder extends EmptyBorder {
        private final Color color;
        public MatteBorder(int t, int l, int b, int r, Color c) { super(t, l, b, r); this.color = c; }
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            g.setColor(color); g.drawLine(w - 1, 0, w - 1, h);
        }
    }
}