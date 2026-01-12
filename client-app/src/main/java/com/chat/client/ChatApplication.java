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
    private final Color BG_COLOR = new Color(240, 242, 245);
    private final Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 15);
    private final Font BOLD_FONT = new Font("Segoe UI", Font.BOLD, 15);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ChatApplication().showLogin());
    }

    private void showLogin() {
        frame = new JFrame("Messenger - Login");
        frame.setSize(400, 320);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel c = new JPanel(new GridBagLayout());
        c.setBackground(BG_COLOR); c.setBorder(new EmptyBorder(20, 30, 20, 30));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(8, 8, 8, 8);

        JLabel t = new JLabel("Welcome", SwingConstants.CENTER);
        t.setFont(new Font("Segoe UI", Font.BOLD, 24));
        g.gridx=0; g.gridy=0; g.gridwidth=2; c.add(t, g);

        JTextField u = new JTextField(15); u.setFont(MAIN_FONT);
        JPasswordField p = new JPasswordField(15); p.setFont(MAIN_FONT);

        g.gridwidth=1; g.gridy=1; c.add(new JLabel("User:"), g); g.gridx=1; c.add(u, g);
        g.gridx=0; g.gridy=2; c.add(new JLabel("Pass:"), g); g.gridx=1; c.add(p, g);

        JButton lb = createBtn("Log In", PRIMARY_COLOR);
        lb.addActionListener(e -> auth(u.getText(), new String(p.getPassword()), true));
        JButton rb = createBtn("Sign Up", new Color(66, 183, 42));
        rb.addActionListener(e -> auth(u.getText(), new String(p.getPassword()), false));

        JPanel bp = new JPanel(new GridLayout(1, 2, 10, 0));
        bp.setBackground(BG_COLOR); bp.add(lb); bp.add(rb);
        g.gridx=0; g.gridy=3; g.gridwidth=2; c.add(bp, g);

        frame.add(c); frame.setLocationRelativeTo(null); frame.setVisible(true);
    }

    private void auth(String u, String p, boolean l) {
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
        left.setPreferredSize(new Dimension(250, 0));
        chatList.setFont(BOLD_FONT); chatList.setFixedCellHeight(50);
        chatList.addListSelectionListener(e -> { if(!e.getValueIsAdjusting()) loadChatHistory(chatList.getSelectedValue()); });
        left.add(new JLabel("  Recent Chats"), BorderLayout.NORTH);
        left.add(new JScrollPane(chatList), BorderLayout.CENTER);
        JButton add = createBtn("+ New Message", PRIMARY_COLOR);
        add.addActionListener(e -> {
            String t = JOptionPane.showInputDialog("Username:");
            if(t != null && !t.isEmpty()) { if(!chatListModel.contains(t)) chatListModel.addElement(t); chatList.setSelectedValue(t, true); }
        });
        JPanel bp = new JPanel(new BorderLayout()); bp.setBorder(new EmptyBorder(10,10,10,10));
        bp.setBackground(Color.WHITE); bp.add(add); left.add(bp, BorderLayout.SOUTH);

        JPanel right = new JPanel(new BorderLayout());
        chatArea = new JTextArea(); chatArea.setEditable(false); chatArea.setFont(MAIN_FONT);
        chatArea.setBackground(BG_COLOR); chatArea.setMargin(new Insets(10,10,10,10));
        right.add(new JScrollPane(chatArea), BorderLayout.CENTER);

        JPanel inpArea = new JPanel(new BorderLayout(10, 0));
        inpArea.setBorder(new EmptyBorder(10,10,10,10)); inpArea.setBackground(Color.WHITE);
        messageField = new JTextField(); messageField.setFont(MAIN_FONT); messageField.addActionListener(e -> send());
        JButton sBtn = createBtn("Send", PRIMARY_COLOR); sBtn.addActionListener(e -> send());
        inpArea.add(messageField, BorderLayout.CENTER); inpArea.add(sBtn, BorderLayout.EAST);
        right.add(inpArea, BorderLayout.SOUTH);

        frame.add(new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right));
        JMenuBar mb = new JMenuBar(); JMenu m = new JMenu("Account"); JMenuItem lo = new JMenuItem("Logout");
        lo.addActionListener(e -> { frame.dispose(); showLogin(); });
        m.add(lo); mb.add(m); frame.setJMenuBar(mb);
        frame.setLocationRelativeTo(null); frame.setVisible(true);
    }

    private void refreshChats() {
        new Thread(() -> {
            try {
                List<ChatDto> chats = api.getMyChats(token);
                SwingUtilities.invokeLater(() -> {
                    String sel = chatList.getSelectedValue(); chatListModel.clear();
                    for (ChatDto c : chats) for (String p : c.getParticipants()) if (!p.equals(currentUser)) chatListModel.addElement(p);
                    if (sel != null) chatList.setSelectedValue(sel, true);
                });
            } catch (Exception ignored) {}
        }).start();
    }

    private void loadChatHistory(String target) {
        if (target == null) return;
        this.selectedRecipient = target;
        new Thread(() -> {
            try {
                List<MessageDto> msgs = api.getMessages(token, generateChatId(currentUser, target));
                SwingUtilities.invokeLater(() -> {
                    chatArea.setText("");
                    for (int i = msgs.size() - 1; i >= 0; i--) display(msgs.get(i));
                    chatArea.append("\n --- Chat with " + target + " ---\n");
                });
            } catch (Exception e) { SwingUtilities.invokeLater(() -> chatArea.setText("Start chatting with " + target + "!\n")); }
        }).start();
    }

    private void send() {
        if (selectedRecipient == null) return;
        String t = messageField.getText().trim();
        if (t.isEmpty()) return;
        MessageDto m = MessageDto.builder().sender(currentUser).recipient(selectedRecipient).content(t).type(MessageType.TEXT).createdAt(LocalDateTime.now()).build();
        ws.sendPrivateMessage(m); display(m); messageField.setText("");
    }

    private void handleIncomingMessage(MessageDto m) {
        SwingUtilities.invokeLater(() -> {
            if (m.getSender().equals(selectedRecipient)) display(m);
            refreshChats();
        });
    }

    private void display(MessageDto m) {
        chatArea.append((m.getSender().equals(currentUser) ? "Me: " : m.getSender() + ": ") + m.getContent() + "\n");
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }

    private JButton createBtn(String t, Color bg) {
        JButton b = new JButton(t); b.setFont(BOLD_FONT); b.setForeground(Color.WHITE);
        b.setBackground(bg); b.setOpaque(true); b.setBorderPainted(false);
        return b;
    }

    private String generateChatId(String u1, String u2) {
        String[] a = {u1, u2}; Arrays.sort(a); return a[0] + "_" + a[1];
    }
}