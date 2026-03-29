import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class ChessMenu {

    static final String CHESS_JAR  = "chess_game/ChessGame.jar";
    static final String PUZZLE_JAR = "chess_puzzles/ChessPuzzles.jar";

    static final Color C_BG       = new Color(10,  12,  18);
    static final Color C_CARD     = new Color(20,  24,  36, 220);
    static final Color C_CARD_HOV = new Color(32,  38,  58, 235);
    static final Color C_GOLD     = new Color(212, 175,  55);
    static final Color C_GOLD_LT  = new Color(255, 215,  90);
    static final Color C_GOLD_DIM = new Color(100,  80,  20);
    static final Color C_TXT      = new Color(225, 220, 205);
    static final Color C_TXT2     = new Color(150, 152, 168);
    static final Color C_MUTED    = new Color( 80,  83,  98);
    static final Color C_BLUE     = new Color( 80, 140, 210);
    static final Color C_BORDER   = new Color( 50,  55,  75);
    static final Color C_BRD_GOLD = new Color( 90,  72,  22);


    static Font fDisp(int s) { return new Font("Georgia",   Font.BOLD,  s); }
    static Font fBody(int s) { return new Font("SansSerif", Font.PLAIN, s); }
    static Font fBold(int s) { return new Font("SansSerif", Font.BOLD,  s); }


    //  CARD PANEL
    static class RCard extends JPanel {
        Color bg, border;
        float bw;
        int   r;

        RCard(Color bg, Color border, float bw, int r) {
            this.bg = bg; this.border = border; this.bw = bw; this.r = r;
            setOpaque(false);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), r, r));
            if (border != null && bw > 0) {
                g2.setColor(border);
                g2.setStroke(new BasicStroke(bw));
                g2.draw(new RoundRectangle2D.Double(
                        bw / 2, bw / 2, getWidth() - bw, getHeight() - bw, r, r));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class Btn extends JButton {
        enum T { PRIMARY, GHOST }
        final T t;
        boolean hov, prs;

        Btn(String lbl, T type) {
            super(lbl); t = type;
            setOpaque(false); setContentAreaFilled(false);
            setBorderPainted(false); setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFont(fBold(15));
            setForeground(type == T.PRIMARY ? C_BG : C_TXT);
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e)  { hov = true;  repaint(); }
                public void mouseExited (MouseEvent e)  { hov = false; repaint(); }
                public void mousePressed(MouseEvent e)  { prs = true;  repaint(); }
                public void mouseReleased(MouseEvent e) { prs = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            Shape sh = new RoundRectangle2D.Double(0, 0, w, h, 12, 12);
            if (t == T.PRIMARY) {
                Color base = prs ? C_GOLD_DIM : hov ? C_GOLD_LT : C_GOLD;
                g2.setPaint(new GradientPaint(0, 0, base, 0, h, base.darker()));
                g2.fill(sh);
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fill(new RoundRectangle2D.Double(1, 1, w - 2, h / 2.0, 10, 10));
            } else {
                g2.setColor(hov ? C_CARD_HOV : C_CARD); g2.fill(sh);
                g2.setColor(hov ? C_GOLD : C_BORDER);
                g2.setStroke(new BasicStroke(1.5f)); g2.draw(sh);
            }
            g2.dispose();
            super.paintComponent(g);
        }

        @Override public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(Math.max(d.width + 40, 160), Math.max(d.height, 48));
        }
    }


    static class RootPanel extends JPanel {
        BufferedImage img;

        RootPanel() {
            setLayout(new BorderLayout());
            setBackground(C_BG);
            // Must be opaque so Swing paints this panel before children
            setOpaque(true);
        }

        @Override protected void paintComponent(Graphics g) {
            // 1. fill background colour
            g.setColor(C_BG);
            g.fillRect(0, 0, getWidth(), getHeight());

            // 2. draw image cover-fit
            if (img != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                int w = getWidth(), h = getHeight();
                double ir = (double) img.getWidth() / img.getHeight();
                double pr = (double) w / h;
                int dw, dh, dx, dy;
                if (ir > pr) { dh = h; dw = (int)(h * ir); dx = (w - dw) / 2; dy = 0; }
                else         { dw = w; dh = (int)(w / ir); dx = 0; dy = (h - dh) / 2; }
                g2.drawImage(img, dx, dy, dw, dh, null);
                // dark vignette so UI text is readable
                g2.setColor(new Color(0, 0, 0, 150));
                g2.fillRect(0, 0, w, h);
                g2.dispose();
            }
            // 3. Swing will paint children on top automatically
        }
    }


    //  MAIN WINDOW

    static class Win extends JFrame {

        Win(String imgPath) {
            setTitle("Chess");
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setSize(900, 620);
            setMinimumSize(new Dimension(720, 500));
            setLocationRelativeTo(null);

            RootPanel root = new RootPanel();

            // load background image
            try { root.img = ImageIO.read(new File(imgPath)); }
            catch (IOException e) { System.err.println("Image not found: " + imgPath); }

            // Build all UI directly into root (which is the content pane)
            buildUI(root);

            setContentPane(root);
            setVisible(true);
        }

        void buildUI(RootPanel root) {

            // HEADER
            JPanel header = new JPanel(new BorderLayout());
            header.setOpaque(false);
            header.setBorder(new EmptyBorder(24, 32, 0, 32));

            RCard logoPill = new RCard(new Color(10, 14, 22, 185), C_BRD_GOLD, 1f, 22);
            logoPill.setLayout(new FlowLayout(FlowLayout.CENTER, 14, 9));
            JLabel logoLbl = new JLabel("Chess");
            logoLbl.setFont(fDisp(17)); logoLbl.setForeground(C_GOLD);
            logoPill.add(logoLbl);
            header.add(logoPill, BorderLayout.WEST);

            root.add(header, BorderLayout.NORTH);

            // CENTRE
            JPanel centre = new JPanel(new GridBagLayout());
            centre.setOpaque(false);

            JPanel col = new JPanel();
            col.setOpaque(false);
            col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));

            // title block
            RCard titleBlk = new RCard(new Color(8, 10, 18, 160), null, 0, 14);
            titleBlk.setLayout(new BoxLayout(titleBlk, BoxLayout.Y_AXIS));
            titleBlk.setBorder(new EmptyBorder(20, 40, 20, 40));
            titleBlk.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel title = lbl("Welcome to Chess", fDisp(36), C_TXT);
            title.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel sub   = lbl("Select a game mode to begin", fBody(16), C_TXT2);
            sub.setAlignmentX(Component.CENTER_ALIGNMENT);

            titleBlk.add(title);
            titleBlk.add(Box.createVerticalStrut(8));
            titleBlk.add(sub);

            // two game cards side by side
            JPanel cards = new JPanel(new GridLayout(1, 2, 24, 0));
            cards.setOpaque(false);
            cards.setMaximumSize(new Dimension(720, 260));
            cards.setAlignmentX(Component.CENTER_ALIGNMENT);

            cards.add(buildGameCard(
                    "Classic Chess",
                    "Play a full chess match using standard FIDE rules against your opponent.",
                    "Play Now",
                    CHESS_JAR,
                    C_GOLD));

            cards.add(buildGameCard(
                    "Chess Puzzles",
                    "Train your tactical vision by solving carefully crafted chess puzzles.",
                    "Solve Puzzles",
                    PUZZLE_JAR,
                    C_BLUE));

            col.add(titleBlk);
            col.add(Box.createVerticalStrut(36));
            col.add(cards);

            centre.add(col);
            root.add(centre, BorderLayout.CENTER);
        }

        JPanel buildGameCard(String title, String desc, String btnLbl,
                             String jar, Color accent) {
            RCard card = new RCard(new Color(20, 24, 36, 210), C_BORDER, 1f, 16);
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBorder(new EmptyBorder(28, 28, 28, 28));

            card.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    card.bg = C_CARD_HOV; card.repaint();
                }
                public void mouseExited(MouseEvent e) {
                    card.bg = new Color(20, 24, 36, 210); card.repaint();
                }
            });

            JLabel t = lbl(title, fDisp(18), accent);
            t.setAlignmentX(LEFT_ALIGNMENT);

            JSeparator sep = new JSeparator();
            sep.setForeground(C_BORDER);
            sep.setMaximumSize(new Dimension(9999, 1));

            JTextArea body = new JTextArea(desc);
            body.setFont(fBody(13)); body.setForeground(C_TXT2);
            body.setOpaque(false); body.setEditable(false);
            body.setLineWrap(true); body.setWrapStyleWord(true);
            body.setFocusable(false); body.setAlignmentX(LEFT_ALIGNMENT);
            body.setMaximumSize(new Dimension(9999, 65));


            Btn btn = new Btn(btnLbl, Btn.T.PRIMARY);
            btn.setAlignmentX(LEFT_ALIGNMENT);
            btn.addActionListener(e -> launch(jar, title));

            card.add(t);
            card.add(Box.createVerticalStrut(12));
            card.add(sep);
            card.add(Box.createVerticalStrut(12));
            card.add(body);
            card.add(Box.createVerticalStrut(12));
            card.add(Box.createVerticalGlue());
            card.add(Box.createVerticalStrut(20));
            card.add(btn);
            return card;
        }

        void launch(String jar, String name) {
            File f = new File(jar);
            if (!f.exists()) {
                JOptionPane.showMessageDialog(this,
                        "Game JAR not found at:\n  " + jar
                        + "\n\nPlace your game JAR at that path and try again.",
                        name + " - Not Found",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                new ProcessBuilder(Arrays.asList("java", "-jar", f.getAbsolutePath()))
                        .inheritIO()
                        .start();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Could not launch the game:\n" + ex.getMessage(),
                        "Launch Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    static JLabel lbl(String t, Font f, Color c) {
        JLabel l = new JLabel(t); l.setFont(f); l.setForeground(c); return l;
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
            new Win("chess.jpg");
        });
    }
}
