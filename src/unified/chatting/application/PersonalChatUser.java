package unified.chatting.application;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.datatransfer.*; 
import java.util.*;
import java.text.*;
import java.net.*;
import java.io.*;

public class PersonalChatUser implements ActionListener, Runnable {
    
    private JFrame f = new JFrame();
    private JTextField text;
    private JPanel a1;
    private Box currentVertical = Box.createVerticalBox();
    
    private BufferedWriter writer;
    private BufferedReader reader;
    
    private String myUsername;
    private String currentChatPartner;
    
    private HashMap<String, JButton> userButtons = new HashMap<>();
    private HashMap<String, Box> chatHistories = new HashMap<>();
    
    public PersonalChatUser(String myUsername, String[] allUsers, int xPos) {
        this.myUsername = myUsername;
        
        // 1. Initialize Chat Histories & Find Default Partner
        for (String user : allUsers) {
            if (!user.equals(myUsername)) {
                chatHistories.put(user, Box.createVerticalBox());
                if (currentChatPartner == null) currentChatPartner = user; 
            }
        }
        
        f.setLayout(null);
        
        // --- Header Panel (Blue Theme) ---
        JPanel p1 = new JPanel();
        p1.setBackground(new Color(14, 88, 136)); 
        p1.setBounds(0, 0, 372, 57);
        p1.setLayout(null);
        f.add(p1);
        
        // Back Button
        ImageIcon i1 = new ImageIcon(ClassLoader.getSystemResource("icons/3.png"));
        Image i2 = i1.getImage().getScaledInstance(21, 21, Image.SCALE_DEFAULT);
        JLabel back = new JLabel(new ImageIcon(i2));
        back.setBounds(4, 16, 21, 21);
        p1.add(back);
        
        back.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent ae) { f.dispose(); }
        });
        
        // --- PROFILE ICON (FIXED: Dynamic based on username) ---
        // Loads icons/Anand.png, icons/Aditya.png, etc. based on login
        ImageIcon i4 = new ImageIcon(ClassLoader.getSystemResource("icons/" + myUsername + ".png"));
        Image i5 = i4.getImage().getScaledInstance(42, 42, Image.SCALE_DEFAULT);
        JLabel profile = new JLabel(new ImageIcon(i5));
        profile.setBounds(33, 8, 42, 42);
        p1.add(profile);

        // --- ENLARGE PROFILE PICTURE (FIXED: Dynamic based on username) ---
        profile.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // 1. Create Overlay Panel
                JPanel overlayPanel = new JPanel();
                overlayPanel.setBounds(0, 0, 372, 578);
                overlayPanel.setBackground(new Color(14, 88, 136, 240)); 
                overlayPanel.setLayout(null);

                // 2. Calculate Image Size
                int imgSize = 280;
                int xCenter = (372 - imgSize) / 2;
                int yCenter = (578 - imgSize) / 2;

                // Load the specific user's image dynamically
                ImageIcon originalIcon = new ImageIcon(ClassLoader.getSystemResource("icons/" + myUsername + ".png"));
                Image bigImage = originalIcon.getImage().getScaledInstance(imgSize, imgSize, Image.SCALE_SMOOTH);
                JLabel bigLabel = new JLabel(new ImageIcon(bigImage));
                bigLabel.setBounds(xCenter, yCenter, imgSize, imgSize);
                
                overlayPanel.add(bigLabel);

                // 3. Close Logic
                MouseAdapter closeListener = new MouseAdapter() {
                    public void mouseClicked(MouseEvent e) {
                        overlayPanel.setVisible(false);
                        f.remove(overlayPanel);
                        f.repaint();
                    }
                };
                overlayPanel.addMouseListener(closeListener);
                bigLabel.addMouseListener(closeListener);

                // 4. Add to Frame
                f.add(overlayPanel);
                f.setComponentZOrder(overlayPanel, 0); 
                f.repaint();
            }
        });
        
        // Icons
        ImageIcon videoIconRaw = new ImageIcon(ClassLoader.getSystemResource("icons/video.png"));
        Image videoImg = videoIconRaw.getImage().getScaledInstance(25, 25, Image.SCALE_DEFAULT);
        JLabel video = new JLabel(new ImageIcon(videoImg));
        video.setBounds(248, 16, 25, 25);
        p1.add(video);
        
        ImageIcon phoneIconRaw = new ImageIcon(ClassLoader.getSystemResource("icons/phone.png"));
        Image phoneImg = phoneIconRaw.getImage().getScaledInstance(29, 25, Image.SCALE_DEFAULT);
        JLabel phone = new JLabel(new ImageIcon(phoneImg));
        phone.setBounds(297, 16, 29, 25);
        p1.add(phone);
        
        ImageIcon moreIconRaw = new ImageIcon(ClassLoader.getSystemResource("icons/3icon.png"));
        Image moreImg = moreIconRaw.getImage().getScaledInstance(9, 21, Image.SCALE_DEFAULT);
        JLabel morevert = new JLabel(new ImageIcon(moreImg));
        morevert.setBounds(347, 16, 9, 21);
        p1.add(morevert);
        
        // User Name
        JLabel nameLabel = new JLabel(myUsername);
        nameLabel.setBounds(90, 12, 123, 18);
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("SAN_SERIF", Font.BOLD, 15));
        p1.add(nameLabel);
        
        JLabel status = new JLabel("Online");
        status.setBounds(90, 29, 83, 15);
        status.setForeground(Color.WHITE);
        status.setFont(new Font("SAN_SERIF", Font.PLAIN, 12));
        p1.add(status);
        
        // --- Chat Selection Panel ---
        JPanel selectPanel = new JPanel();
        selectPanel.setBackground(new Color(240, 240, 240));
        selectPanel.setBounds(0, 57, 372, 45);
        selectPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        f.add(selectPanel);
        
        JLabel lblWith = new JLabel("Chatting with:");
        lblWith.setFont(new Font("SAN_SERIF", Font.BOLD, 12));
        selectPanel.add(lblWith);
        
        for (String user : chatHistories.keySet()) {
            JButton btn = new JButton(user);
            btn.setFont(new Font("SAN_SERIF", Font.PLAIN, 12));
            btn.setFocusPainted(false);
            btn.addActionListener(e -> switchChat(user));
            userButtons.put(user, btn);
            selectPanel.add(btn);
        }
        updateButtonStyles(); 
        
        // --- Chat Area ---
        a1 = new JPanel();
        a1.setBackground(Color.WHITE);
        a1.setLayout(new BorderLayout());
        
        if (currentChatPartner != null) {
            currentVertical = chatHistories.get(currentChatPartner);
            a1.add(currentVertical, BorderLayout.PAGE_START);
        }
        
        JScrollPane scrollPane = new JScrollPane(a1);
        scrollPane.setBounds(4, 105, 363, 430);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        f.add(scrollPane);
        
        // --- Footer ---
        text = new JTextField();
        text.setBounds(4, 540, 255, 33);
        text.setFont(new Font("SAN_SERIF", Font.PLAIN, 13));
        text.addActionListener(this);
        f.add(text);
        
        JButton send = new JButton("Send");
        send.setBounds(264, 540, 101, 33);
        send.setBackground(new Color(14, 88, 136)); 
        send.setForeground(Color.WHITE);
        send.addActionListener(this);
        f.add(send);
        
        // Frame Config
        f.setSize(372, 578);
        f.setLocation(xPos, 50);
        f.setUndecorated(true);
        f.getContentPane().setBackground(Color.WHITE);
        f.setVisible(true);
        
        // --- Connection ---
        try {
            Socket socket = new Socket("localhost", 2003);
            writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            
            writer.write("LOGIN:" + myUsername + "\r\n");
            writer.flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void switchChat(String newPartner) {
        currentChatPartner = newPartner;
        updateButtonStyles();
        a1.removeAll();
        currentVertical = chatHistories.get(currentChatPartner);
        a1.add(currentVertical, BorderLayout.PAGE_START);
        a1.revalidate();
        a1.repaint();
    }
    
    private void updateButtonStyles() {
        for (String user : userButtons.keySet()) {
            JButton btn = userButtons.get(user);
            if (user.equals(currentChatPartner)) {
                btn.setBackground(new Color(14, 88, 136)); 
                btn.setForeground(Color.WHITE);
            } else {
                btn.setBackground(new Color(150, 150, 150)); 
                btn.setForeground(Color.WHITE);
            }
        }
    }
    
    @Override
    public void actionPerformed(ActionEvent ae) {
        try {
            String message = text.getText().trim();
            if (message.isEmpty()) return;
            
            String safeMsg = addLineBreaks(message);
            
            JPanel p2 = formatLabel(safeMsg);
            
            JPanel right = new JPanel(new BorderLayout());
            right.setBackground(Color.WHITE);
            right.add(p2, BorderLayout.LINE_END);
            right.setMaximumSize(new Dimension(Integer.MAX_VALUE, right.getPreferredSize().height));
            
            Box targetBox = chatHistories.get(currentChatPartner);
            targetBox.add(right);
            targetBox.add(Box.createVerticalStrut(15));
            
            writer.write("PERSONAL:" + myUsername + ":" + currentChatPartner + ":" + message + "\r\n");
            writer.flush();
            
            text.setText("");
            
            a1.revalidate();
            a1.repaint();
            scrollToBottom();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void run() {
        try {
            String msg = "";
            while ((msg = reader.readLine()) != null) {
                if (msg.startsWith("PERSONAL_MSG:")) {
                    String[] parts = msg.split(":", 3);
                    if (parts.length >= 3) {
                        String sender = parts[1];
                        String message = parts[2];
                        
                        String safeMsg = addLineBreaks(message);
                        
                        Box senderHistory = chatHistories.get(sender);
                        if (senderHistory != null) {
                            JPanel panel = formatLabel(safeMsg);
                            
                            JPanel left = new JPanel(new BorderLayout());
                            left.setBackground(Color.WHITE);
                            left.add(panel, BorderLayout.LINE_START);
                            left.setMaximumSize(new Dimension(Integer.MAX_VALUE, left.getPreferredSize().height));
                            
                            senderHistory.add(left);
                            senderHistory.add(Box.createVerticalStrut(15));
                            
                            if (sender.equals(currentChatPartner)) {
                                a1.revalidate();
                                a1.repaint();
                                scrollToBottom();
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public JPanel formatLabel(String out) {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        
        JLabel output = new JLabel("<html><p style=\"width: 150px\">" + out + "</p></html>");
        output.setFont(new Font("Tahoma", Font.PLAIN, 14));
        output.setBackground(new Color(160, 210, 255)); 
        output.setOpaque(true);
        output.setBorder(new EmptyBorder(8, 10, 8, 10));
        
        output.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    JPopupMenu menu = new JPopupMenu();
                    
                    JMenuItem copy = new JMenuItem("Copy");
                    JMenuItem delete = new JMenuItem("Delete for me");

                    copy.addActionListener(event -> {
                        String rawText = output.getText().replaceAll("\\<.*?\\>", "");
                        StringSelection stringSelection = new StringSelection(rawText);
                        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
                        clipboard.setContents(stringSelection, null);
                    });

                    delete.addActionListener(event -> {
                        Container parent = panel.getParent(); 
                        currentVertical.remove(parent); 
                        for (Box history : chatHistories.values()) {
                            history.remove(parent);
                        }
                        a1.revalidate();
                        a1.repaint();
                    });

                    menu.add(copy);
                    menu.add(delete);
                    menu.show(output, e.getX(), e.getY());
                }
            }
        });

        panel.add(output);
        
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
        JLabel time = new JLabel(sdf.format(cal.getTime()));
        time.setFont(new Font("Tahoma", Font.PLAIN, 10));
        time.setForeground(new Color(120, 120, 120));
        panel.add(time);
        
        return panel;
    }
    
    private String addLineBreaks(String message) {
        StringBuilder sb = new StringBuilder();
        int len = message.length();
        int count = 0;
        for (int i = 0; i < len; i++) {
            char c = message.charAt(i);
            sb.append(c);
            count++;
            if (Character.isWhitespace(c)) count = 0;
            if (count >= 25) {
                sb.append("<br>");
                count = 0;
            }
        }
        return sb.toString();
    }

    private void scrollToBottom() {
        SwingUtilities.invokeLater(() -> {
            if (a1.getParent() != null && a1.getParent().getParent() instanceof JScrollPane) {
                JScrollPane sp = (JScrollPane) a1.getParent().getParent();
                sp.getVerticalScrollBar().setValue(sp.getVerticalScrollBar().getMaximum());
            }
        });
    }
}