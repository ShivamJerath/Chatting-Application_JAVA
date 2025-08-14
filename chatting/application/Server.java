package chatting.application;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.Calendar;
import java.text.SimpleDateFormat;
import java.net.*;
import java.io.*;

public class Server implements ActionListener {
    private JTextField text;
    private static JPanel a1;
    private static Box vertical = Box.createVerticalBox();
    private static JFrame f = new JFrame();
    private ServerSocket serverSocket;
    private Socket s;
    private DataInputStream din;
    private DataOutputStream dout;

    public Server() {
        f.setLayout(null);
        f.setSize(450, 700);
        f.setLocation(300, 50);
        f.setUndecorated(true);
        f.getContentPane().setBackground(Color.WHITE);

        // Header panel
        JPanel p1 = new JPanel();
        p1.setBackground(new Color(7, 94, 84));
        p1.setBounds(0, 0, 450, 70);
        p1.setLayout(null);
        f.add(p1);

        // Back button (for exit)
        ImageIcon i1 = new ImageIcon(ClassLoader.getSystemResource("icons/3.png"));
        Image i2 = i1.getImage().getScaledInstance(25, 25, Image.SCALE_DEFAULT);
        ImageIcon i3 = new ImageIcon(i2);
        JLabel back = new JLabel(i3);
        back.setBounds(5, 20, 25, 25);
        p1.add(back);
        back.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent ae) {
                System.exit(0);
            }
        });

        // Profile image
        ImageIcon i4 = new ImageIcon(ClassLoader.getSystemResource("icons/4.png"));
        Image i5 = i4.getImage().getScaledInstance(50, 50, Image.SCALE_DEFAULT);
        ImageIcon i6 = new ImageIcon(i5);
        JLabel profile = new JLabel(i6);
        profile.setBounds(40, 10, 50, 50);
        p1.add(profile);

        // Video call icon
        ImageIcon i7 = new ImageIcon(ClassLoader.getSystemResource("icons/video.png"));
        Image i8 = i7.getImage().getScaledInstance(30, 30, Image.SCALE_DEFAULT);
        ImageIcon i9 = new ImageIcon(i8);
        JLabel video = new JLabel(i9);
        video.setBounds(300, 20, 30, 30);
        p1.add(video);

        // Phone call icon
        ImageIcon i10 = new ImageIcon(ClassLoader.getSystemResource("icons/phone.png"));
        Image i11 = i10.getImage().getScaledInstance(35, 30, Image.SCALE_DEFAULT);
        ImageIcon i12 = new ImageIcon(i11);
        JLabel phone = new JLabel(i12);
        phone.setBounds(360, 20, 35, 30);
        p1.add(phone);

        // More options icon
        ImageIcon i13 = new ImageIcon(ClassLoader.getSystemResource("icons/3icon.png"));
        Image i14 = i13.getImage().getScaledInstance(10, 25, Image.SCALE_DEFAULT);
        ImageIcon i15 = new ImageIcon(i14);
        JLabel morevert = new JLabel(i15);
        morevert.setBounds(420, 20, 10, 25);
        p1.add(morevert);

        // Contact name and status
        JLabel name = new JLabel("Shivam");
        name.setBounds(110, 15, 100, 18);
        name.setForeground(Color.WHITE);
        name.setFont(new Font("SAN_SERIF", Font.BOLD, 18));
        p1.add(name);

        JLabel status = new JLabel("Active Now");
        status.setBounds(110, 35, 100, 18);
        status.setForeground(Color.WHITE);
        status.setFont(new Font("SAN_SERIF", Font.BOLD, 14));
        p1.add(status);

        // Chat area
        a1 = new JPanel();
        a1.setBounds(5, 75, 440, 570);
        f.add(a1);

        // Text input
        text = new JTextField();
        text.setBounds(5, 655, 310, 40);
        text.setFont(new Font("SAN_SERIF", Font.PLAIN, 16));
        f.add(text);

        // Send button
        JButton send = new JButton("Send");
        send.setBounds(320, 655, 123, 40);
        send.setBackground(new Color(7, 94, 84));
        send.setForeground(Color.WHITE);
        send.addActionListener(this);
        send.setFont(new Font("SAN_SERIF", Font.PLAIN, 16));
        f.add(send);

        f.setVisible(true);

        // Start server in a separate thread
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(6001);
                s = serverSocket.accept();
                din = new DataInputStream(s.getInputStream());
                dout = new DataOutputStream(s.getOutputStream());

                while (true) {
                    String msg = din.readUTF();
                    JPanel panel = formatLabel(msg, "left");
                    // Server messages (white) aligned to right
                    JPanel rightPanel = new JPanel(new BorderLayout());
                    rightPanel.add(panel, BorderLayout.LINE_END);
                    SwingUtilities.invokeLater(() -> {
                        vertical.add(rightPanel);
                        vertical.add(Box.createVerticalStrut(15));
                        a1.add(vertical);
                        a1.revalidate();
                        a1.repaint();
                    });
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(f, "Error: " + e.getMessage());
            }
        }).start();
    }

    public void actionPerformed(ActionEvent ae) {
        try {
            String out = text.getText().trim();
            if (!out.isEmpty()) {
                JPanel p2 = formatLabel(out, "right");
                // Client messages (green) aligned to left
                JPanel leftPanel = new JPanel(new BorderLayout());
                leftPanel.add(p2, BorderLayout.LINE_START);
                vertical.add(leftPanel);
                vertical.add(Box.createVerticalStrut(15));
                a1.add(vertical);
                dout.writeUTF(out);
                dout.flush();
                text.setText("");
                a1.revalidate();
                a1.repaint();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(f, "Error sending message: " + e.getMessage());
        }
    }

    public static JPanel formatLabel(String out, String alignment) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel output = new JLabel("<html><p style=\"width: 150px\">" + out + "</p></html>");
        output.setFont(new Font("Tahoma", Font.PLAIN, 16));
        output.setOpaque(true);
        output.setBorder(new EmptyBorder(15, 15, 15, 50));
        
        // Color and alignment logic (ONLY changed this part)
        if ("right".equals(alignment)) {
            output.setBackground(new Color(37, 211, 102)); // Client (green) - now LEFT aligned
            output.setAlignmentX(Component.LEFT_ALIGNMENT);
        } else {
            output.setBackground(new Color(240, 240, 240)); // Server (white) - now RIGHT aligned
            output.setAlignmentX(Component.RIGHT_ALIGNMENT);
        }

        panel.add(output);

        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
        JLabel time = new JLabel(sdf.format(cal.getTime()));
        time.setAlignmentX(alignment.equals("right") ? Component.LEFT_ALIGNMENT : Component.RIGHT_ALIGNMENT);
        time.setForeground(Color.GRAY);
        time.setFont(new Font("Tahoma", Font.PLAIN, 12));

        panel.add(time);

        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Server());
    }
}