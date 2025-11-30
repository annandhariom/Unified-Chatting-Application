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

public class GroupChatUser implements ActionListener, Runnable {
    
    private JTextField text;
    private JPanel a1;
    private Box vertical = Box.createVerticalBox();
    private JFrame f = new JFrame();
    private BufferedWriter writer;
    private BufferedReader reader;
    private String username;
    
    public GroupChatUser(String username, int xPos) {
        this.username = username;
        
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
            public void mouseClicked(MouseEvent ae) {
                f.setVisible(false);
                f.dispose(); 
            }
        });
        
        // --- PROFILE IMAGE ---
        ImageIcon i4 = new ImageIcon(ClassLoader.getSystemResource("icons/avengers.png"));
        Image i5 = i4.getImage().getScaledInstance(50, 50, Image.SCALE_DEFAULT);
        JLabel profile = new JLabel(new ImageIcon(i5));
        profile.setBounds(33, 4, 50, 50);
        p1.add(profile);
        
        // --- FEATURE: CLICK PROFILE (FIXED CLOSE LOGIC) ---
        profile.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // 1. Create a Panel that covers the WHOLE chat window
                JPanel overlayPanel = new JPanel();
                overlayPanel.setBounds(0, 0, 372, 578); 
                overlayPanel.setBackground(new Color(14, 88, 136, 240)); 
                overlayPanel.setLayout(null); 

                // 2. Calculate Image Size
                int imgSize = 280; 
                int xCenter = (372 - imgSize) / 2;
                int yCenter = (578 - imgSize) / 2;

                ImageIcon originalIcon = new ImageIcon(ClassLoader.getSystemResource("icons/avengers.png"));
                Image bigImage = originalIcon.getImage().getScaledInstance(imgSize, imgSize, Image.SCALE_SMOOTH);
                JLabel bigLabel = new JLabel(new ImageIcon(bigImage));
                
                // Position centered
                bigLabel.setBounds(xCenter, yCenter, imgSize, imgSize);
                
                overlayPanel.add(bigLabel);

                // 3. Close Logic (FIX: setVisible(false) first)
                MouseAdapter closeListener = new MouseAdapter() {
                    public void mouseClicked(MouseEvent e) {
                        overlayPanel.setVisible(false); // Hide immediately
                        f.remove(overlayPanel);         // Remove from frame
                        f.repaint();                    // Refresh frame
                    }
                };
                
                // Add listener to BOTH the panel (background) and label (image)
                overlayPanel.addMouseListener(closeListener);
                bigLabel.addMouseListener(closeListener);

                // 4. Add Overlay
                f.add(overlayPanel);
                f.setComponentZOrder(overlayPanel, 0); // Bring to front
                f.repaint();
            }
        });
        
        // Icons
        ImageIcon i7 = new ImageIcon(ClassLoader.getSystemResource("icons/video.png"));
        JLabel video = new JLabel(new ImageIcon(i7.getImage().getScaledInstance(25, 25, Image.SCALE_DEFAULT)));
        video.setBounds(248, 16, 25, 25);
        p1.add(video);
        
        ImageIcon i10 = new ImageIcon(ClassLoader.getSystemResource("icons/phone.png"));
        JLabel phone = new JLabel(new ImageIcon(i10.getImage().getScaledInstance(29, 25, Image.SCALE_DEFAULT)));
        phone.setBounds(297, 16, 29, 25);
        p1.add(phone);
        
        ImageIcon i13 = new ImageIcon(ClassLoader.getSystemResource("icons/3icon.png"));
        JLabel morevert = new JLabel(new ImageIcon(i13.getImage().getScaledInstance(9, 21, Image.SCALE_DEFAULT)));
        morevert.setBounds(347, 16, 9, 21);
        p1.add(morevert);
        
        // Header Text
        JLabel groupName = new JLabel("Avengers Group");
        groupName.setBounds(90, 8, 150, 18);
        groupName.setForeground(Color.WHITE);
        groupName.setFont(new Font("SAN_SERIF", Font.BOLD, 15));
        p1.add(groupName);
        
        JLabel status = new JLabel("<html><b>Tony, Steve, Thor</b>...</html>");
        status.setBounds(90, 26, 150, 18);
        status.setForeground(Color.WHITE);
        status.setFont(new Font("SAN_SERIF", Font.PLAIN, 12));
        p1.add(status);
        
        // --- Chat Area ---
        a1 = new JPanel();
        a1.setBackground(Color.WHITE);
        a1.setLayout(new BorderLayout()); 
        a1.add(vertical, BorderLayout.PAGE_START);
        
        JScrollPane scrollPane = new JScrollPane(a1);
        scrollPane.setBounds(4, 62, 363, 468);
        scrollPane.setBorder(BorderFactory.createEmptyBorder()); 
        f.add(scrollPane);
        
        // --- Footer Area ---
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
        send.setFont(new Font("SAN_SERIF", Font.PLAIN, 13));
        f.add(send);
        
        // Frame Settings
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
            
            writer.write("LOGIN:" + username + "\r\n");
            writer.flush();
            System.out.println(username + " connected.");
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @Override
    public void actionPerformed(ActionEvent ae) {
        try {
            String message = text.getText().trim();
            if (message.isEmpty()) return;
            
            String safeMessage = addLineBreaks(message);
            
            // 1. Display on Sender's Screen (Right side)
            JPanel p2 = formatLabel(username, safeMessage, true); 
            
            JPanel right = new JPanel(new BorderLayout());
            right.setBackground(Color.WHITE);
            right.add(p2, BorderLayout.LINE_END);
            right.setMaximumSize(new Dimension(Integer.MAX_VALUE, right.getPreferredSize().height));
            
            vertical.add(right);
            vertical.add(Box.createVerticalStrut(12));
            
            refreshUI();
            
            // 2. Send to Server
            writer.write("GROUP:" + username + ":" + message + "\r\n");
            writer.flush();
            
            text.setText("");
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void run() {
        try {
            String msg = "";
            while ((msg = reader.readLine()) != null) {
                
                if (msg.startsWith("<html><p>")) {
                    String senderName = "";
                    String messageBody = "";
                    
                    try {
                        int nameStart = msg.indexOf("<p>") + 3;
                        int nameEnd = msg.indexOf("</p>", nameStart);
                        senderName = msg.substring(nameStart, nameEnd);
                        
                        int msgStart = msg.indexOf("<p>", nameEnd) + 3;
                        int msgEnd = msg.indexOf("</p>", msgStart);
                        messageBody = msg.substring(msgStart, msgEnd);
                        
                        if (senderName.equals(username)) {
                            continue;
                        }
                        
                        String safeMessage = addLineBreaks(messageBody);
                        
                        JPanel panel = formatLabel(senderName, safeMessage, false); 
                        
                        JPanel left = new JPanel(new BorderLayout());
                        left.setBackground(Color.WHITE);
                        left.add(panel, BorderLayout.LINE_START);
                        left.setMaximumSize(new Dimension(Integer.MAX_VALUE, left.getPreferredSize().height));
                        
                        vertical.add(left);
                        vertical.add(Box.createVerticalStrut(12));
                        
                        refreshUI();
                        
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } 
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public JPanel formatLabel(String sender, String message, boolean isMyMessage) {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        
        // Construct HTML
        String htmlContent = "<html><b>" + sender + "</b><br/>" + message + "</html>";
        
        JLabel output = new JLabel("<html><p style=\"width: 150px\">" + htmlContent + "</p></html>");
        output.setFont(new Font("Tahoma", Font.PLAIN, 14));
        output.setBackground(new Color(160, 210, 255)); // Light Blue Bubble
        output.setOpaque(true);
        output.setBorder(new EmptyBorder(8, 10, 8, 10));
        
        // --- ADD MOUSE LISTENER FOR POPUP MENU ---
        output.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    JPopupMenu menu = new JPopupMenu();
                    
                    JMenuItem copy = new JMenuItem("Copy");
                    JMenuItem delete = new JMenuItem("Delete for me"); 
                    
                    // --- ACTION: COPY ---
                    copy.addActionListener(event -> {
                        String rawText = output.getText().replaceAll("\\<.*?\\>", "");
                        String onlyMsg = rawText.replace(sender, "").trim();
                        
                        StringSelection stringSelection = new StringSelection(onlyMsg);
                        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
                        clipboard.setContents(stringSelection, null);
                    });

                    // --- ACTION: DELETE FOR ME ---
                    delete.addActionListener(event -> {
                        Container parent = panel.getParent(); 
                        vertical.remove(parent); 
                        refreshUI(); 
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
        JLabel time = new JLabel();
        time.setText(sdf.format(cal.getTime()));
        time.setFont(new Font("Tahoma", Font.PLAIN, 10));
        time.setForeground(new Color(120, 120, 120));
        
        panel.add(time);
        
        return panel;
    }
    
    private void refreshUI() {
        a1.repaint();
        a1.revalidate();
        
        SwingUtilities.invokeLater(() -> {
            if (a1.getParent() != null && a1.getParent().getParent() instanceof JScrollPane) {
                JScrollBar verticalBar = ((JScrollPane)a1.getParent().getParent()).getVerticalScrollBar();
                verticalBar.setValue(verticalBar.getMaximum());
            }
        });
    }
    
    private String addLineBreaks(String message) {
        StringBuilder sb = new StringBuilder();
        int len = message.length();
        int limit = 25; 
        
        int counter = 0;
        for (int i = 0; i < len; i++) {
            char c = message.charAt(i);
            sb.append(c);
            counter++;
            if (Character.isWhitespace(c)) {
                counter = 0; 
            }
            if (counter >= limit) {
                sb.append("<br>"); 
                counter = 0;
            }
        }
        return sb.toString();
    }
}