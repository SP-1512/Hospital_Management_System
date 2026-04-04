import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.print.*;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Serializable;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

// ══════════════════════════════════════════════════════════════
//  DBConnection — Manages the single shared MySQL connection
// ══════════════════════════════════════════════════════════════
class DBConnection {
    // ▶ CHANGE THESE 3 values to match your MySQL setup
    private static final String URL      = "jdbc:mysql://localhost:3306/hospital_db";
    private static final String USER     = "root";           // your MySQL username
    private static final String PASSWORD = "root";  // your MySQL password

    private static Connection connection = null;

    /** Returns an open connection. Creates one if it doesn't exist or was closed. */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("[DB] Connected to hospital_db");
        }
        return connection;
    }

    /** Call this when the application closes to cleanly release the connection. */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connection closed");
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }
}

// ══════════════════════════════════════════════════════════════
//  HospitalDAO — All SQL operations (Insert / Update / Delete / Select)
// ══════════════════════════════════════════════════════════════
class HospitalDAO {

    // ── PATIENT OPERATIONS ─────────────────────────────

    /** INSERT a new patient. Called when user adds a patient in the UI. */
    public static void insertPatient(HospitalSystem.Patient p) {
        String sql = "INSERT INTO patients (id, name, age, disease, admitted, bed_no) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.id);
            ps.setString(2, p.name);
            ps.setInt(3, p.age);
            ps.setString(4, p.disease);
            ps.setBoolean(5, p.admitted);
            ps.setInt(6, p.bedNo);
            ps.executeUpdate();
            System.out.println("[DB] Patient inserted: " + p.name);
        } catch (SQLException e) {
            System.err.println("[DB] insertPatient failed: " + e.getMessage());
        }
    }

    /** UPDATE patient admission status and bed number. */
    public static void updatePatientAdmission(int patientId, boolean admitted, int bedNo) {
        String sql = "UPDATE patients SET admitted = ?, bed_no = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, admitted);
            ps.setInt(2, bedNo);
            ps.setInt(3, patientId);
            ps.executeUpdate();
            System.out.println("[DB] Patient updated: id=" + patientId + ", admitted=" + admitted);
        } catch (SQLException e) {
            System.err.println("[DB] updatePatientAdmission failed: " + e.getMessage());
        }
    }

    /** DELETE a patient record. Called when user deletes a patient row. */
    public static void deletePatient(int patientId) {
        String sql = "DELETE FROM patients WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ps.executeUpdate();
            System.out.println("[DB] Patient deleted: id=" + patientId);
        } catch (SQLException e) {
            System.err.println("[DB] deletePatient failed: " + e.getMessage());
        }
    }

    /** SELECT all patients from DB — called once at app startup. */
    public static ArrayList<HospitalSystem.Patient> loadAllPatients() {
        ArrayList<HospitalSystem.Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM patients";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                HospitalSystem.Patient p = new HospitalSystem.Patient(
                    rs.getInt("id"), rs.getString("name"),
                    rs.getInt("age"), rs.getString("disease")
                );
                p.admitted = rs.getBoolean("admitted");
                p.bedNo    = rs.getInt("bed_no");
                list.add(p);
            }
            System.out.println("[DB] Loaded " + list.size() + " patients");
        } catch (SQLException e) {
            System.err.println("[DB] loadAllPatients failed: " + e.getMessage());
        }
        return list;
    }

    // ── MEDICINE OPERATIONS ────────────────────────────

    /** INSERT a new medicine. Called when user adds medicine in Pharmacy tab. */
    public static void insertMedicine(HospitalSystem.Medicine m) {
        String sql = "INSERT INTO medicines (id, name, qty, exp_date) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, m.id);
            ps.setString(2, m.name);
            ps.setInt(3, m.qty);
            ps.setDate(4, Date.valueOf(m.exp)); // LocalDate -> java.sql.Date
            ps.executeUpdate();
            System.out.println("[DB] Medicine inserted: " + m.name);
        } catch (SQLException e) {
            System.err.println("[DB] insertMedicine failed: " + e.getMessage());
        }
    }

    /** DELETE a medicine record. */
    public static void deleteMedicine(int medicineId) {
        String sql = "DELETE FROM medicines WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, medicineId);
            ps.executeUpdate();
            System.out.println("[DB] Medicine deleted: id=" + medicineId);
        } catch (SQLException e) {
            System.err.println("[DB] deleteMedicine failed: " + e.getMessage());
        }
    }

    /** SELECT all medicines from DB — called once at app startup. */
    public static ArrayList<HospitalSystem.Medicine> loadAllMedicines() {
        ArrayList<HospitalSystem.Medicine> list = new ArrayList<>();
        String sql = "SELECT * FROM medicines";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                HospitalSystem.Medicine m = new HospitalSystem.Medicine(
                    rs.getInt("id"), rs.getString("name"),
                    rs.getInt("qty"),
                    rs.getDate("exp_date").toLocalDate() // java.sql.Date -> LocalDate
                );
                list.add(m);
            }
            System.out.println("[DB] Loaded " + list.size() + " medicines");
        } catch (SQLException e) {
            System.err.println("[DB] loadAllMedicines failed: " + e.getMessage());
        }
        return list;
    }

    // ── BED OPERATIONS ─────────────────────────────────

    /** UPDATE a single bed's occupied status. */
    public static void updateBed(int bedNo, boolean isOccupied) {
        String sql = "UPDATE beds SET is_occupied = ? WHERE bed_no = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, isOccupied);
            ps.setInt(2, bedNo);
            ps.executeUpdate();
            System.out.println("[DB] Bed " + bedNo + " -> occupied=" + isOccupied);
        } catch (SQLException e) {
            System.err.println("[DB] updateBed failed: " + e.getMessage());
        }
    }

    /** SELECT all beds from DB — returns boolean[] where index = bedNo - 1. */
    public static boolean[] loadBeds(int maxBeds) {
        boolean[] beds = new boolean[maxBeds];
        String sql = "SELECT bed_no, is_occupied FROM beds ORDER BY bed_no";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                int idx = rs.getInt("bed_no") - 1; // bed_no 1..20 -> index 0..19
                if (idx >= 0 && idx < maxBeds)
                    beds[idx] = rs.getBoolean("is_occupied");
            }
            System.out.println("[DB] Beds loaded");
        } catch (SQLException e) {
            System.err.println("[DB] loadBeds failed: " + e.getMessage());
        }
        return beds;
    }
}

public class HospitalSystem extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final int MAX_BEDS = 20;

    // ── Apple Dark Palette ─────────────────────────────
    private boolean isDark = true;
    private Color C_BG        = new Color(10, 10, 15);
    private Color C_SIDEBAR    = new Color(17, 17, 22);
    private Color C_CARD       = new Color(28, 28, 36);
    private Color C_CARD2      = new Color(36, 36, 46);
    private Color C_BORDER     = new Color(255, 255, 255, 18);
    private Color C_TEXT       = new Color(240, 240, 248);
    private Color C_MUTED      = new Color(140, 140, 158);
    private Color C_DIM        = new Color(72, 72, 88);
    private Color C_ALT        = new Color(32, 32, 42);
    private Color C_BLUE       = new Color(10,  132, 255);
    private Color C_GREEN      = new Color(48,  209, 88);
    private Color C_RED        = new Color(255, 69,  58);
    private Color C_ORANGE     = new Color(255, 159, 10);
    private Color C_PURPLE     = new Color(191, 90,  242);

    // ── Fonts ──────────────────────────────────────────
    private Font F_TITLE  = new Font("SansSerif", Font.BOLD,   28);
    private Font F_HEAD   = new Font("SansSerif", Font.BOLD,   15);
    private Font F_BODY   = new Font("SansSerif", Font.PLAIN,  13);
    private Font F_SMALL  = new Font("SansSerif", Font.PLAIN,  11);
    private Font F_BOLD   = new Font("SansSerif", Font.BOLD,   13);
    private Font F_MONO   = new Font("Monospaced",Font.PLAIN,  13);
    private Font F_NUM    = new Font("SansSerif", Font.BOLD,   44);

    // ── Data ───────────────────────────────────────────
    private ArrayList<Patient>  patients  = new ArrayList<>();
    private ArrayList<Medicine> medicines = new ArrayList<>();
    private boolean[]           beds      = new boolean[MAX_BEDS];

    static class Patient implements Serializable {
        private static final long serialVersionUID = 1L;
        int id; String name; int age; String disease;
        boolean admitted = false; int bedNo = -1;
        Patient(int id,String name,int age,String disease){
            this.id=id;this.name=name;this.age=age;this.disease=disease;
        }
    }
    static class Medicine implements Serializable {
        private static final long serialVersionUID = 1L;
        int id; String name; int qty; LocalDate exp;
        Medicine(int id,String name,int qty,LocalDate exp){
            this.id=id;this.name=name;this.qty=qty;this.exp=exp;
        }
        long daysLeft(){ return ChronoUnit.DAYS.between(LocalDate.now(),exp); }
    }

    // ── Particle System ────────────────────────────────
    private static class Particle {
        double x,y,vx,vy,r;
        Particle(int W,int H){
            x=Math.random()*W; y=Math.random()*H;
            vx=(Math.random()-.5)*.5; vy=(Math.random()-.5)*.5;
            r=1.5+Math.random()*2;
        }
        void update(int W,int H){
            x+=vx; y+=vy;
            if(x<0||x>W) vx=-vx;
            if(y<0||y>H) vy=-vy;
        }
    }
    private ArrayList<Particle> particles = new ArrayList<>();
    private int mx=-1,my=-1;

    // ── UI Refs ────────────────────────────────────────
    private JPanel           rootPane, sidePanel, mainPanel;
    private CardLayout       cards;
    private DefaultTableModel patientModel, medicineModel;
    private JTable           patientTable, medicineTable;
    private JTextArea        bedLog;
    private JLabel           statPatients,statBeds,statMeds,statExpired;
    private JLabel           statusLabel;
    private JPanel[]         bedCells = new JPanel[MAX_BEDS];
    private JLabel[]         bedLabels = new JLabel[MAX_BEDS];
    private String           activeTab = "Dashboard";
    private ArrayList<JPanel> navItems = new ArrayList<>();

    // ══════════════════════════════════════════════════
    public HospitalSystem() {
        setTitle("HMS — Hospital Management System");
        setSize(1300, 800);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Root panel with particle background
        rootPane = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Background
                g2.setColor(C_BG);
                g2.fillRect(0,0,getWidth(),getHeight());
                // Radial ambient glow top-left
                for(int i=400;i>0;i-=16){
                    int alpha = (int)(8.0*(1.0-i/400.0));
                    g2.setColor(new Color(C_BLUE.getRed(),C_BLUE.getGreen(),C_BLUE.getBlue(), alpha));
                    g2.fillOval(150-i,100-i,i*2,i*2);
                }
                // Draw particles + connections
                for(Particle p : particles){
                    g2.setColor(new Color(C_BLUE.getRed(),C_BLUE.getGreen(),C_BLUE.getBlue(),30));
                    g2.fill(new Ellipse2D.Double(p.x-p.r,p.y-p.r,p.r*2,p.r*2));
                    for(Particle o : particles){
                        double d=Math.hypot(p.x-o.x,p.y-o.y);
                        if(d<100){
                            int a=(int)(20*(1-d/100));
                            g2.setColor(new Color(C_BLUE.getRed(),C_BLUE.getGreen(),C_BLUE.getBlue(),a));
                            g2.setStroke(new BasicStroke(.5f));
                            g2.draw(new Line2D.Double(p.x,p.y,o.x,o.y));
                        }
                    }
                    if(mx>0){
                        double d=Math.hypot(p.x-mx,p.y-my);
                        if(d<160){
                            int a=(int)(55*(1-d/160));
                            g2.setColor(new Color(C_BLUE.getRed(),C_BLUE.getGreen(),C_BLUE.getBlue(),a));
                            g2.setStroke(new BasicStroke(.8f));
                            g2.draw(new Line2D.Double(p.x,p.y,mx,my));
                        }
                    }
                }
                g2.dispose();
            }
        };
        rootPane.setOpaque(false);
        rootPane.addMouseMotionListener(new MouseMotionAdapter(){
            public void mouseMoved(MouseEvent e){ mx=e.getX(); my=e.getY(); }
        });
        setContentPane(rootPane);

        // Init particles
        for(int i=0;i<60;i++) particles.add(new Particle(1300,800));
        new Timer(33, e -> {
            for(Particle p:particles) p.update(rootPane.getWidth(),rootPane.getHeight());
            rootPane.repaint();
        }).start();

        // ── Load persisted data from MySQL on startup ──────
        patients  = HospitalDAO.loadAllPatients();
        medicines = HospitalDAO.loadAllMedicines();
        beds      = HospitalDAO.loadBeds(MAX_BEDS);
        // ───────────────────────────────────────────────────

        buildSidebar();
        buildMain();
        buildStatusBar();

        // ── Populate UI tables from DB-loaded data ─────────
        for (Patient p : patients) {
            patientModel.addRow(new Object[]{
                p.id, p.name, p.age, p.disease,
                p.admitted, p.bedNo > 0 ? p.bedNo : "—"
            });
        }
        for (Medicine m : medicines) {
            long days = m.daysLeft();
            String status = days < 0 ? "Expired" : days < 30 ? "Expiring" : "Good";
            medicineModel.addRow(new Object[]{m.id, m.name, m.qty, m.exp, status});
        }
        // ───────────────────────────────────────────────────

        // Close DB connection cleanly when the window is closed
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                DBConnection.closeConnection();
            }
        });

        // Dashboard live update
        new Timer(1000, e -> updateDash()).start();

        setVisible(true);
    }

    // ══════════════════════════════════════════════════
    //  SIDEBAR
    // ══════════════════════════════════════════════════
    private void buildSidebar(){
        sidePanel = new JPanel(){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                // Frosted panel
                g2.setColor(new Color(C_SIDEBAR.getRed(),C_SIDEBAR.getGreen(),C_SIDEBAR.getBlue(),230));
                g2.fillRect(0,0,getWidth(),getHeight());
                // Right separator
                g2.setColor(C_BORDER);
                g2.fillRect(getWidth()-1,0,1,getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        sidePanel.setOpaque(false);
        sidePanel.setPreferredSize(new Dimension(230,0));
        sidePanel.setLayout(new BoxLayout(sidePanel, BoxLayout.Y_AXIS));

        sidePanel.add(Box.createVerticalStrut(20));

        // Logo
        JPanel logoRow = transparentPanel(new FlowLayout(FlowLayout.LEFT,16,0));
        logoRow.setMaximumSize(new Dimension(230,52));
        logoRow.add(makeLogoIcon());
        JLabel logoTxt = label("HMS", F_HEAD, C_TEXT);
        logoRow.add(logoTxt);
        sidePanel.add(logoRow);
        sidePanel.add(Box.createVerticalStrut(18));

        // Nav items
        sidePanel.add(sectionLabel("MAIN"));
        addNavItem("Dashboard", C_BLUE,   "⬡");
        addNavItem("Patients",  C_GREEN,  "◎");
        addNavItem("Beds",      C_ORANGE, "⬚");
        addNavItem("Pharmacy",  C_PURPLE, "✦");
        addNavItem("Reports",   C_RED,    "◈");
        sidePanel.add(Box.createVerticalStrut(8));
        sidePanel.add(sectionLabel("INFO"));
        addNavItem("About",     C_DIM,    "◉");
        sidePanel.add(Box.createVerticalGlue());

        // Theme toggle
        JButton themeBtn = new JButton("Light Mode"){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isDark ? new Color(255,255,255,getModel().isRollover()?18:10) : new Color(0,0,0,getModel().isRollover()?15:8));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                g2.setColor(C_MUTED);
                g2.setFont(F_SMALL);
                FontMetrics fm=g2.getFontMetrics();
                String t=isDark?"☀  Light Mode":"☾  Dark Mode";
                g2.drawString(t,(getWidth()-fm.stringWidth(t))/2,(getHeight()+fm.getAscent()-fm.getDescent())/2-1);
                g2.dispose();
            }
        };
        themeBtn.setPreferredSize(new Dimension(160,34));
        themeBtn.setMaximumSize(new Dimension(160,34));
        themeBtn.setContentAreaFilled(false);themeBtn.setBorderPainted(false);themeBtn.setFocusPainted(false);
        themeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        themeBtn.addActionListener(e->toggleTheme());
        JPanel tRow=transparentPanel(new FlowLayout(FlowLayout.LEFT,16,0));
        tRow.setMaximumSize(new Dimension(230,50));
        tRow.add(themeBtn);
        sidePanel.add(tRow);
        sidePanel.add(Box.createVerticalStrut(16));

        rootPane.add(sidePanel, BorderLayout.WEST);
    }

    private JLabel makeLogoIcon(){
        JLabel ic=new JLabel(){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_BLUE);
                g2.fillRoundRect(0,0,36,36,10,10);
                // Glow
                g2.setColor(new Color(C_BLUE.getRed(),C_BLUE.getGreen(),C_BLUE.getBlue(),60));
                g2.setStroke(new BasicStroke(4));
                g2.drawRoundRect(-2,-2,40,40,12,12);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif",Font.BOLD,22));
                FontMetrics fm=g2.getFontMetrics();
                String t="+";
                g2.drawString(t,(36-fm.stringWidth(t))/2,(36+fm.getAscent()-fm.getDescent())/2-1);
                g2.dispose();
            }
        };
        ic.setPreferredSize(new Dimension(36,36));
        return ic;
    }

    private void addNavItem(String name, Color accent, String symbol){
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT,12,0)){
            boolean hov=false;
            {
                addMouseListener(new MouseAdapter(){
                    public void mouseEntered(MouseEvent e){hov=true;repaint();}
                    public void mouseExited(MouseEvent e){hov=false;repaint();}
                    public void mouseClicked(MouseEvent e){switchTab(name);}
                });
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                if(activeTab.equals(name)){
                    GradientPaint gp = new GradientPaint(8, 0, new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),45), getWidth()-16, 0, new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),0));
                    g2.setPaint(gp);
                    g2.fillRoundRect(8,2,getWidth()-16,getHeight()-4,10,10);
                    // Left accent bar
                    g2.setColor(accent);
                    g2.fillRoundRect(8,2,3,getHeight()-4,3,3);
                } else if(hov){
                    g2.setColor(isDark ? new Color(255,255,255,9) : new Color(0,0,0,9));
                    g2.fillRoundRect(8,2,getWidth()-16,getHeight()-4,10,10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        item.setOpaque(false);
        item.setPreferredSize(new Dimension(230,42));
        item.setMaximumSize(new Dimension(230,42));

        // Dot icon
        JLabel dot = new JLabel(){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),50));
                g2.fillRoundRect(0,0,26,26,8,8);
                g2.setColor(activeTab.equals(name)?accent:new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),160));
                g2.setFont(new Font("SansSerif",Font.BOLD,13));
                FontMetrics fm=g2.getFontMetrics();
                g2.drawString(symbol,(26-fm.stringWidth(symbol))/2,(26+fm.getAscent()-fm.getDescent())/2-1);
                g2.dispose();
            }
        };
        dot.setPreferredSize(new Dimension(26,26));

        JLabel lbl = new JLabel(name){
            { putClientProperty("navName",name); }
            @Override protected void paintComponent(Graphics g){
                setForeground(activeTab.equals(name)?C_TEXT:C_MUTED);
                setFont(activeTab.equals(name)?F_BOLD:F_BODY);
                super.paintComponent(g);
            }
        };
        lbl.setFont(F_BODY);
        lbl.setForeground(C_MUTED);

        item.add(dot);
        item.add(lbl);
        navItems.add(item);
        sidePanel.add(item);
    }

    private void switchTab(String name){
        activeTab=name;
        cards.show(mainPanel,name);
        sidePanel.repaint();
        for(JPanel ni:navItems) ni.repaint();
    }

    // ══════════════════════════════════════════════════
    //  MAIN AREA
    // ══════════════════════════════════════════════════
    private void buildMain(){
        cards=new CardLayout();
        mainPanel=new JPanel(cards);
        mainPanel.setOpaque(false);

        mainPanel.add(buildDashboard(),"Dashboard");
        mainPanel.add(buildPatients(), "Patients");
        mainPanel.add(buildBeds(),     "Beds");
        mainPanel.add(buildPharmacy(), "Pharmacy");
        mainPanel.add(buildReports(),  "Reports");
        mainPanel.add(buildAbout(),    "About");

        rootPane.add(mainPanel,BorderLayout.CENTER);
    }

    // ── Page header ───────────────────────────────────
    private JPanel pageHeader(String title,String sub){
        JPanel p=transparentPanel(null);
        p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(38,40,18,40));
        JLabel t=new JLabel(title){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setFont(getFont());
                g2.setColor(C_TEXT);
                g2.drawString(getText(),0,g2.getFontMetrics().getAscent());
                g2.dispose();
            }
        };
        t.setFont(F_TITLE);
        t.setForeground(C_TEXT);
        t.setAlignmentX(LEFT_ALIGNMENT);
        JLabel s=label(sub,F_SMALL,C_MUTED);
        s.setBorder(new EmptyBorder(4,0,0,0));
        s.setAlignmentX(LEFT_ALIGNMENT);
        p.add(t);p.add(s);
        return p;
    }

    // ══════════════════════════════════════════════════
    //  DASHBOARD
    // ══════════════════════════════════════════════════
    private JPanel buildDashboard(){
        JPanel root=transparentPanel(new BorderLayout());
        root.add(pageHeader("Dashboard","Overview of hospital activity"),BorderLayout.NORTH);

        JPanel grid=transparentPanel(new GridLayout(2,2,16,16));
        grid.setBorder(new EmptyBorder(0,40,40,40));

        statPatients = bigNum("0");
        statBeds     = bigNum(String.valueOf(MAX_BEDS));
        statMeds     = bigNum("0");
        statExpired  = bigNum("0");

        grid.add(statCard("Total Patients",  statPatients, C_BLUE,  "P"));
        grid.add(statCard("Available Beds",  statBeds,     C_GREEN, "B"));
        grid.add(statCard("Medicines Stock", statMeds,     C_PURPLE,"M"));
        grid.add(statCard("Expired Meds",    statExpired,  C_RED,   "!"));

        root.add(grid,BorderLayout.CENTER);
        return root;
    }

    private JLabel bigNum(String v){
        JLabel l=new JLabel(v);
        l.setFont(F_NUM); l.setForeground(C_TEXT);
        return l;
    }

    private JPanel statCard(String title, JLabel val, Color accent, String sym){
        JPanel card=new JPanel(new BorderLayout(0,12)){
            boolean hov=false;
            {addMouseListener(new MouseAdapter(){
                public void mouseEntered(MouseEvent e){hov=true;repaint();}
                public void mouseExited(MouseEvent e){hov=false;repaint();}
            });}
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                Color base=hov?new Color(Math.min(255,C_CARD2.getRed()+10),Math.min(255,C_CARD2.getGreen()+10),Math.min(255,C_CARD2.getBlue()+14)):C_CARD2;
                g2.setColor(base);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),20,20);
                // Top accent stripe
                GradientPaint gp=new GradientPaint(0,0,accent,getWidth(),0,new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),80));
                g2.setPaint(gp);
                g2.fillRoundRect(0,0,getWidth(),5,5,5);
                // Border
                g2.setColor(C_BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,20,20);
                // Shadow if hovered
                if(hov){
                    g2.setColor(new Color(0,0,0,40));
                    g2.setStroke(new BasicStroke(1f));
                    g2.drawRoundRect(2,4,getWidth()-4,getHeight()-2,20,20);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(22,22,22,22));

        // Badge circle
        JLabel badge=new JLabel(){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),35));
                g2.fillRoundRect(0,0,44,44,12,12);
                g2.setColor(accent);
                g2.setFont(new Font("SansSerif",Font.BOLD,18));
                FontMetrics fm=g2.getFontMetrics();
                g2.drawString(sym,(44-fm.stringWidth(sym))/2,(44+fm.getAscent()-fm.getDescent())/2-1);
                g2.dispose();
            }
        };
        badge.setPreferredSize(new Dimension(44,44));

        JLabel titleLbl=label(title, F_SMALL, C_MUTED);
        val.setForeground(accent);
        val.setFont(F_NUM);

        JPanel top=transparentPanel(new FlowLayout(FlowLayout.LEFT,0,0));
        top.add(badge);

        JPanel info=transparentPanel(null);
        info.setLayout(new BoxLayout(info,BoxLayout.Y_AXIS));
        info.add(Box.createVerticalStrut(4));
        info.add(titleLbl);
        info.add(Box.createVerticalStrut(6));
        info.add(val);

        card.add(top,BorderLayout.NORTH);
        card.add(info,BorderLayout.CENTER);
        return card;
    }

    private void updateDash(){
        statPatients.setText(String.valueOf(patients.size()));
        int avail=0; for(boolean b:beds) if(!b) avail++;
        statBeds.setText(String.valueOf(avail));
        statMeds.setText(String.valueOf(medicines.size()));
        int exp=0; for(Medicine m:medicines) if(m.daysLeft()<=0) exp++;
        statExpired.setText(String.valueOf(exp));
    }

    // ══════════════════════════════════════════════════
    //  PATIENTS
    // ══════════════════════════════════════════════════
    private JPanel buildPatients(){
        JPanel root=transparentPanel(new BorderLayout());
        root.add(pageHeader("Patients","Manage patient records"),BorderLayout.NORTH);

        patientModel=new DefaultTableModel(new String[]{"ID","Name","Age","Disease","Status","Bed"},0){
            public boolean isCellEditable(int r,int c){return false;}
        };
        patientTable=styledTable(patientModel);
        JScrollPane sp=styledScroll(patientTable);
        sp.setBorder(new EmptyBorder(0,40,0,40));
        root.add(sp,BorderLayout.CENTER);

        root.add(btnBar(new String[]{"＋  Add Patient","✕  Delete","↑  Export CSV"},
            new Color[]{C_BLUE,C_CARD2,C_GREEN},
            new ActionListener[]{e->addPatient(),e->deletePatient(),e->exportPatients()}),
            BorderLayout.SOUTH);
        return root;
    }

    // ══════════════════════════════════════════════════
    //  BEDS
    // ══════════════════════════════════════════════════
    private JPanel buildBeds(){
        JPanel root=transparentPanel(new BorderLayout());
        root.add(pageHeader("Bed Management","Allocate and discharge patients"),BorderLayout.NORTH);

        // Bed grid (4 rows × 5 cols)
        JPanel bedGrid=transparentPanel(new GridLayout(4,5,10,10));
        bedGrid.setBorder(new EmptyBorder(0,40,16,40));
        for(int i=0;i<MAX_BEDS;i++){
            final int idx=i;
            JPanel cell=new JPanel(new GridBagLayout()){
                @Override protected void paintComponent(Graphics g){
                    Graphics2D g2=(Graphics2D)g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    Color base=beds[idx]
                        ?new Color(C_RED.getRed(),C_RED.getGreen(),C_RED.getBlue(),25)
                        :new Color(C_GREEN.getRed(),C_GREEN.getGreen(),C_GREEN.getBlue(),18);
                    g2.setColor(base);
                    g2.fillRoundRect(0,0,getWidth(),getHeight(),12,12);
                    Color border=beds[idx]
                        ?new Color(C_RED.getRed(),C_RED.getGreen(),C_RED.getBlue(),80)
                        :new Color(C_GREEN.getRed(),C_GREEN.getGreen(),C_GREEN.getBlue(),60);
                    g2.setColor(border);
                    g2.setStroke(new BasicStroke(1f));
                    g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            cell.setOpaque(false);

            GridBagConstraints gbc=new GridBagConstraints();
            gbc.gridx=0;gbc.gridy=GridBagConstraints.RELATIVE;gbc.insets=new Insets(1,0,1,0);

            JLabel numLbl=new JLabel(String.valueOf(i+1),SwingConstants.CENTER);
            numLbl.setFont(new Font("SansSerif",Font.BOLD,18));
            numLbl.setForeground(beds[idx]?C_RED:C_GREEN);

            JLabel statusLbl=new JLabel(beds[idx]?"Occupied":"Free",SwingConstants.CENTER);
            statusLbl.setFont(F_SMALL);
            statusLbl.setForeground(beds[idx]?C_RED:C_GREEN);

            cell.add(numLbl,gbc);
            cell.add(statusLbl,gbc);

            bedCells[i]=cell;
            bedLabels[i]=statusLbl;

            // Store num label too for color refresh
            cell.putClientProperty("numLbl",numLbl);
            bedGrid.add(cell);
        }

        // Log area
        bedLog=new JTextArea();
        bedLog.setBackground(C_CARD2);
        bedLog.setForeground(C_GREEN);
        bedLog.setFont(F_MONO);
        bedLog.setEditable(false);
        bedLog.setBorder(new EmptyBorder(14,14,14,14));
        bedLog.setCaretColor(C_GREEN);
        bedLog.setText("Bed management log — ready\n");
        JScrollPane logScroll=styledScroll(bedLog);
        logScroll.setBorder(new EmptyBorder(0,40,0,40));
        logScroll.setPreferredSize(new Dimension(0,160));

        JPanel center=transparentPanel(new BorderLayout());
        center.add(bedGrid,BorderLayout.NORTH);
        center.add(logScroll,BorderLayout.CENTER);
        root.add(center,BorderLayout.CENTER);

        root.add(btnBar(new String[]{"＋  Allocate Bed","↩  Discharge","↑  Export CSV"},
            new Color[]{C_BLUE,C_CARD2,C_GREEN},
            new ActionListener[]{e->allocateBed(),e->dischargePatient(),e->exportBeds()}),
            BorderLayout.SOUTH);
        return root;
    }

    private void refreshBedGrid(){
        for(int i=0;i<MAX_BEDS;i++){
            JPanel cell=bedCells[i];
            JLabel numLbl=(JLabel)cell.getClientProperty("numLbl");
            JLabel stLbl=bedLabels[i];
            numLbl.setForeground(beds[i]?C_RED:C_GREEN);
            stLbl.setText(beds[i]?"Occupied":"Free");
            stLbl.setForeground(beds[i]?C_RED:C_GREEN);
            cell.repaint();
        }
    }

    // ══════════════════════════════════════════════════
    //  PHARMACY
    // ══════════════════════════════════════════════════
    private JPanel buildPharmacy(){
        JPanel root=transparentPanel(new BorderLayout());
        root.add(pageHeader("Pharmacy","Track medicines and expiry dates"),BorderLayout.NORTH);

        medicineModel=new DefaultTableModel(new String[]{"ID","Name","Qty","Exp Date","Status"},0){
            public boolean isCellEditable(int r,int c){return false;}
        };
        medicineTable=styledTable(medicineModel);
        JScrollPane sp=styledScroll(medicineTable);
        sp.setBorder(new EmptyBorder(0,40,0,40));
        root.add(sp,BorderLayout.CENTER);

        root.add(btnBar(new String[]{"＋  Add Medicine","⚠  Expired Meds","↑  Export CSV"},
            new Color[]{C_BLUE,C_CARD2,C_GREEN},
            new ActionListener[]{e->addMedicine(),e->showExpired(),e->exportMedicines()}),
            BorderLayout.SOUTH);
        return root;
    }

    // ══════════════════════════════════════════════════
    //  REPORTS
    // ══════════════════════════════════════════════════
    private JPanel buildReports(){
        JPanel root=transparentPanel(new BorderLayout());
        root.add(pageHeader("Reports","Export and print data"),BorderLayout.NORTH);

        JPanel grid=transparentPanel(new GridLayout(1,2,20,0));
        grid.setBorder(new EmptyBorder(0,40,40,40));
        grid.add(reportCard("Export CSV","Download a CSV spreadsheet of all patient records.",C_BLUE,"↓",e->exportPatients()));
        grid.add(reportCard("Print / PDF","Open print dialog to save a formatted PDF report.",C_GREEN,"⎙",e->exportPDF()));
        root.add(grid,BorderLayout.CENTER);
        return root;
    }

    private JPanel reportCard(String title,String desc,Color accent,String sym,ActionListener al){
        JPanel card=new JPanel(new BorderLayout()){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_CARD2);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),20,20);
                g2.setColor(C_BORDER);
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,20,20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(30,30,30,30));

        // Icon badge
        JLabel icon=new JLabel(){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),35));
                g2.fillRoundRect(0,0,50,50,14,14);
                g2.setColor(accent);
                g2.setFont(new Font("SansSerif",Font.BOLD,22));
                FontMetrics fm=g2.getFontMetrics();
                g2.drawString(sym,(50-fm.stringWidth(sym))/2,(50+fm.getAscent()-fm.getDescent())/2-1);
                g2.dispose();
            }
        };
        icon.setPreferredSize(new Dimension(50,50));

        JLabel t=label(title,F_HEAD,C_TEXT);
        t.setBorder(new EmptyBorder(14,0,8,0));
        JLabel d=label("<html><body style='width:220px'>"+desc+"</body></html>",F_BODY,C_MUTED);
        d.setBorder(new EmptyBorder(0,0,20,0));
        JButton btn=appleBtn(sym+"  "+title,accent);
        btn.addActionListener(al);

        JPanel body=transparentPanel(null);
        body.setLayout(new BoxLayout(body,BoxLayout.Y_AXIS));
        icon.setAlignmentX(LEFT_ALIGNMENT);
        t.setAlignmentX(LEFT_ALIGNMENT);
        d.setAlignmentX(LEFT_ALIGNMENT);
        btn.setAlignmentX(LEFT_ALIGNMENT);
        body.add(icon);body.add(t);body.add(d);body.add(btn);
        card.add(body,BorderLayout.CENTER);
        return card;
    }

    // ══════════════════════════════════════════════════
    //  ABOUT
    // ══════════════════════════════════════════════════
    private JPanel buildAbout(){
        JPanel root=transparentPanel(new BorderLayout());
        root.add(pageHeader("About","Project details and team"),BorderLayout.NORTH);

        JPanel body=transparentPanel(null);
        body.setLayout(new BoxLayout(body,BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(0,40,40,40));

        // Description glass card
        JPanel descCard=glassCard();
        descCard.setMaximumSize(new Dimension(Integer.MAX_VALUE,110));
        JTextArea desc=new JTextArea(
            "Hospital Management System (HMS) is a comprehensive application built entirely in Java Swing with zero external dependencies. "+
            "It provides an intuitive macOS-inspired interface to manage patients, bed allocation, pharmacy inventory, and generate reports."
        );
        desc.setFont(F_BODY); desc.setForeground(C_MUTED);
        desc.setLineWrap(true); desc.setWrapStyleWord(true);
        desc.setOpaque(false); desc.setEditable(false);
        desc.setBorder(new EmptyBorder(18,18,18,18));
        descCard.add(desc,BorderLayout.CENTER);

        JLabel teamLbl=label("Development Team",new Font("SansSerif",Font.BOLD,20),C_TEXT);
        teamLbl.setBorder(new EmptyBorder(22,0,14,0));
        teamLbl.setAlignmentX(LEFT_ALIGNMENT);

        JPanel teamGrid=transparentPanel(new GridLayout(1,4,14,0));
        teamGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE,160));
        String[][]members={
            {"P. Sriram","Team Leader","24B11AI348","#0A84FF"},
            {"P. Vignesh","Developer","24B11AI355","#30D158"},
            {"N. Narayana","Developer","24B11AI298","#BF5AF2"},
            {"K. Akshay","Developer","24B11AI210","#FF9F0A"},
        };
        for(String[]m:members) teamGrid.add(memberCard(m[0],m[1],m[2],Color.decode(m[3])));

        body.add(descCard);
        body.add(teamLbl);
        body.add(teamGrid);
        root.add(body,BorderLayout.CENTER);
        return root;
    }

    private JPanel memberCard(String name,String role,String id,Color accent){
        JPanel c=new JPanel(new BorderLayout()){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_CARD2);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),16,16);
                g2.setColor(C_BORDER);
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,16,16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        c.setOpaque(false);
        c.setBorder(new EmptyBorder(18,16,18,16));

        JLabel av=new JLabel(){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),45));
                g2.fillOval(0,0,46,46);
                g2.setColor(accent);
                g2.setFont(new Font("SansSerif",Font.BOLD,18));
                FontMetrics fm=g2.getFontMetrics();
                String ini=String.valueOf(name.charAt(0));
                g2.drawString(ini,(46-fm.stringWidth(ini))/2,(46+fm.getAscent()-fm.getDescent())/2-1);
                g2.dispose();
            }
        };
        av.setPreferredSize(new Dimension(46,46));

        JLabel n=label(name,F_BOLD,C_TEXT);
        n.setBorder(new EmptyBorder(10,0,3,0));
        JLabel r=label(role,F_SMALL,accent);
        r.setBorder(new EmptyBorder(0,0,3,0));
        JLabel i=label(id,F_SMALL,C_DIM);

        JPanel info=transparentPanel(null);
        info.setLayout(new BoxLayout(info,BoxLayout.Y_AXIS));
        n.setAlignmentX(LEFT_ALIGNMENT);r.setAlignmentX(LEFT_ALIGNMENT);i.setAlignmentX(LEFT_ALIGNMENT);
        info.add(n);info.add(r);info.add(i);

        c.add(av,BorderLayout.NORTH);
        c.add(info,BorderLayout.CENTER);
        return c;
    }

    // ══════════════════════════════════════════════════
    //  TABLE FACTORY
    // ══════════════════════════════════════════════════
    private JTable styledTable(DefaultTableModel model){
        JTable t=new JTable(model){
            @Override public void changeSelection(int row,int col,boolean toggle,boolean extend){
                super.changeSelection(row,col,toggle,extend);
            }
        };
        t.setBackground(C_CARD2);
        t.setForeground(C_TEXT);
        t.setFont(F_BODY);
        t.setRowHeight(46);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0,1));
        t.setSelectionBackground(new Color(C_BLUE.getRed(),C_BLUE.getGreen(),C_BLUE.getBlue(),55));
        t.setSelectionForeground(C_TEXT);
        t.setFillsViewportHeight(true);
        t.setOpaque(true);

        JTableHeader h=t.getTableHeader();
        h.setBackground(new Color(22,22,30));
        h.setForeground(C_MUTED);
        h.setFont(new Font("SansSerif",Font.BOLD,11));
        h.setPreferredSize(new Dimension(0,40));
        h.setBorder(BorderFactory.createMatteBorder(0,0,1,0,C_BORDER));
        h.setReorderingAllowed(false);

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(
                    JTable tb,Object val,boolean sel,boolean foc,int row,int col){
                Component c=super.getTableCellRendererComponent(tb,val,sel,foc,row,col);
                setBorder(new EmptyBorder(0,16,0,8));
                if(!sel) c.setBackground(row%2==0?C_CARD2:C_ALT);
                c.setForeground(C_TEXT);
                ((JLabel)c).setFont(F_BODY);

                // Boolean badge (Admitted/Discharged)
                if(val instanceof Boolean){
                    boolean b=(Boolean)val;
                    return makeBadgeCell(b?"Admitted":"Discharged",
                        b?C_GREEN:C_MUTED,
                        b?new Color(C_GREEN.getRed(),C_GREEN.getGreen(),C_GREEN.getBlue(),40)
                         :(isDark ? new Color(80,80,95) : new Color(220,220,225)),
                        row);
                }
                // String badge (Good/Expiring/Expired)
                if(val instanceof String){
                    String s=(String)val;
                    if("Good".equals(s)||"Expiring".equals(s)||"Expired".equals(s)){
                        Color fg=s.equals("Good")?C_GREEN:s.equals("Expiring")?C_ORANGE:C_RED;
                        Color bg=new Color(fg.getRed(),fg.getGreen(),fg.getBlue(),38);
                        return makeBadgeCell(s,fg,bg,row);
                    }
                }
                return c;
            }

            private JPanel makeBadgeCell(String text,Color fg,Color bg,int row){
                JLabel badge=new JLabel(text,SwingConstants.CENTER){
                    @Override protected void paintComponent(Graphics g){
                        Graphics2D g2=(Graphics2D)g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(bg);
                        g2.fillRoundRect(0,0,getWidth(),getHeight(),20,20);
                        g2.dispose();
                        super.paintComponent(g);
                    }
                };
                badge.setOpaque(false);
                badge.setForeground(fg);
                badge.setFont(new Font("SansSerif",Font.BOLD,11));
                badge.setBorder(new EmptyBorder(4,12,4,12));
                JPanel wrap=new JPanel(new GridBagLayout());
                wrap.setBackground(row%2==0?C_CARD2:C_ALT);
                wrap.add(badge);
                return wrap;
            }
        });
        return t;
    }

    private JScrollPane styledScroll(Component c){
        JScrollPane sp=new JScrollPane(c);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI(){
            protected void configureScrollBarColors(){
                thumbColor=new Color(80,80,95);
                trackColor=new Color(0,0,0,0);
            }
            protected JButton createDecreaseButton(int o){return tiny();}
            protected JButton createIncreaseButton(int o){return tiny();}
            private JButton tiny(){
                JButton b=new JButton();
                b.setPreferredSize(new Dimension(0,0));
                b.setMinimumSize(new Dimension(0,0));
                b.setMaximumSize(new Dimension(0,0));
                return b;
            }
        });
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(5,0));
        return sp;
    }

    // ══════════════════════════════════════════════════
    //  BUTTON BAR
    // ══════════════════════════════════════════════════
    private JPanel btnBar(String[]labels,Color[]colors,ActionListener[]actions){
        JPanel bar=transparentPanel(new FlowLayout(FlowLayout.RIGHT,10,14));
        bar.setBorder(new EmptyBorder(0,32,6,32));
        for(int i=0;i<labels.length;i++){
            JButton btn=appleBtn(labels[i],colors[i]);
            btn.addActionListener(actions[i]);
            bar.add(btn);
        }
        return bar;
    }

    private JButton appleBtn(String text,Color bg){
        boolean isSecondary = bg.equals(C_CARD2) || bg.equals(C_CARD);
        JButton btn=new JButton(text){
            boolean hov=false;
            {addMouseListener(new MouseAdapter(){
                public void mouseEntered(MouseEvent e){hov=true;repaint();}
                public void mouseExited(MouseEvent e){hov=false;repaint();}
            });}
            @Override protected void paintComponent(Graphics g){
                setForeground(isSecondary ? C_MUTED : Color.WHITE);
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                Color currentBg = isSecondary ? C_CARD2 : bg;
                Color c=hov?currentBg.brighter():currentBg;
                g2.setColor(c);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                if(hov){
                    g2.setColor(isDark ? new Color(255,255,255,20) : new Color(0,0,0,15));
                    g2.fillRoundRect(0,0,getWidth(),getHeight()/2,10,10);
                }
                super.paintComponent(g);
                g2.dispose();
            }
        };
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setFont(F_BOLD);
        btn.setBorder(new EmptyBorder(9,18,9,18));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ══════════════════════════════════════════════════
    //  STATUS BAR
    // ══════════════════════════════════════════════════
    private void buildStatusBar(){
        JPanel bar=new JPanel(new FlowLayout(FlowLayout.LEFT,12,6)){
            @Override protected void paintComponent(Graphics g){
                g.setColor(new Color(C_SIDEBAR.getRed(),C_SIDEBAR.getGreen(),C_SIDEBAR.getBlue(),220));
                g.fillRect(0,0,getWidth(),getHeight());
                super.paintComponent(g);
            }
        };
        bar.setOpaque(false);
        bar.setBorder(BorderFactory.createMatteBorder(1,0,0,0,C_BORDER));

        // Green dot
        JLabel dot=new JLabel(){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_GREEN);
                g2.fillOval(0,2,8,8);
                // Glow
                g2.setColor(new Color(C_GREEN.getRed(),C_GREEN.getGreen(),C_GREEN.getBlue(),40));
                g2.fillOval(-2,0,12,12);
                g2.dispose();
            }
        };
        dot.setPreferredSize(new Dimension(12,14));

        statusLabel=new JLabel("Ready  |  HMS v2.0");
        statusLabel.setFont(F_SMALL);
        statusLabel.setForeground(C_MUTED);

        bar.add(dot);
        bar.add(statusLabel);
        rootPane.add(bar,BorderLayout.SOUTH);
    }

    private void setStatus(String msg){
        statusLabel.setText(msg+"   |   "+LocalDate.now());
    }

    // ══════════════════════════════════════════════════
    //  DIALOGS
    // ══════════════════════════════════════════════════
    private String darkInput(String title,String prompt){
        JPanel p=new JPanel(new BorderLayout(0,8));
        p.setBackground(C_CARD);
        p.setBorder(new EmptyBorder(16,16,10,16));
        JLabel lbl=label(prompt,F_SMALL,C_MUTED);
        JTextField tf=new JTextField(22);
        tf.setBackground(isDark ? new Color(50,50,62) : new Color(240,240,245));
        tf.setForeground(C_TEXT);
        tf.setFont(F_BODY);
        tf.setCaretColor(C_TEXT);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(isDark ? new Color(80,80,100) : new Color(200,200,210),1,true),
            new EmptyBorder(8,12,8,12)
        ));
        p.add(lbl,BorderLayout.NORTH);
        p.add(tf,BorderLayout.CENTER);
        UIManager.put("OptionPane.background",C_CARD);
        UIManager.put("Panel.background",C_CARD);
        UIManager.put("OptionPane.messageForeground",C_TEXT);
        int r=JOptionPane.showConfirmDialog(this,p,title,JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);
        return r==JOptionPane.OK_OPTION?tf.getText():null;
    }

    private boolean darkConfirm(String title,String msg){
        UIManager.put("OptionPane.background",C_CARD);
        UIManager.put("Panel.background",C_CARD);
        UIManager.put("OptionPane.messageForeground",C_TEXT);
        return JOptionPane.showConfirmDialog(this,msg,title,JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
    }

    // ══════════════════════════════════════════════════
    //  ACTIONS
    // ══════════════════════════════════════════════════
    private void addPatient(){
        try{
            String s=darkInput("Add Patient","Patient ID (number)");if(s==null)return;
            int id=Integer.parseInt(s.trim());
            String name=darkInput("Add Patient","Full Name");if(name==null||name.trim().isEmpty())return;
            String a=darkInput("Add Patient","Age");if(a==null)return;
            int age=Integer.parseInt(a.trim());
            String disease=darkInput("Add Patient","Diagnosis / Disease");if(disease==null)return;
            patients.add(new Patient(id,name.trim(),age,disease.trim()));
            patientModel.addRow(new Object[]{id,name,age,disease,false,"—"});
            HospitalDAO.insertPatient(patients.get(patients.size()-1)); // ── JDBC: save to DB
            setStatus("Patient added: "+name);
        }catch(Exception ex){setStatus("⚠ Invalid input");}
    }

    private void deletePatient(){
        int row=patientTable.getSelectedRow();
        if(row<0){JOptionPane.showMessageDialog(this,"Select a patient row first.","No Selection",JOptionPane.WARNING_MESSAGE);return;}
        if(darkConfirm("Delete Patient","Remove this patient?")){
            Patient p=patients.get(row);
            if(p.bedNo>0){
                beds[p.bedNo-1]=false;
                HospitalDAO.updateBed(p.bedNo, false); // ── JDBC: free bed in DB
                refreshBedGrid();
            }
            HospitalDAO.deletePatient(p.id); // ── JDBC: delete from DB
            patients.remove(row);patientModel.removeRow(row);
            setStatus("Patient deleted");
        }
    }

    private void allocateBed(){
        String s=darkInput("Allocate Bed","Enter Patient ID");if(s==null||s.trim().isEmpty())return;
        try{
            int pid=Integer.parseInt(s.trim());
            for(Patient p:patients){
                if(p.id==pid&&!p.admitted){
                    for(int i=0;i<beds.length;i++){
                        if(!beds[i]){
                            beds[i]=true;p.admitted=true;p.bedNo=i+1;
                            HospitalDAO.updatePatientAdmission(p.id, true, p.bedNo); // ── JDBC
                            HospitalDAO.updateBed(p.bedNo, true);                    // ── JDBC
                            bedLog.append("["+LocalDate.now()+"] Bed "+(i+1)+" \u2192 "+p.name+"\n");
                            for(int r=0;r<patientModel.getRowCount();r++){
                                if(Integer.parseInt(patientModel.getValueAt(r,0).toString())==pid){
                                    patientModel.setValueAt(true,r,4);
                                    patientModel.setValueAt(p.bedNo,r,5);break;
                                }
                            }
                            refreshBedGrid();setStatus("Bed "+(i+1)+" allocated to "+p.name);return;
                        }
                    }
                    setStatus("No available beds");return;
                }
            }
            setStatus("Patient not found or already admitted");
        }catch(NumberFormatException ex){setStatus("⚠ Invalid ID");}
    }

    private void dischargePatient(){
        String s=darkInput("Discharge","Enter Patient ID");if(s==null||s.trim().isEmpty())return;
        try{
            int pid=Integer.parseInt(s.trim());
            for(Patient p:patients){
                if(p.id==pid&&p.admitted){
                    int oldBed = p.bedNo; // save before clearing
                    beds[p.bedNo-1]=false;
                    HospitalDAO.updateBed(oldBed, false);           // ── JDBC: free bed
                    HospitalDAO.updatePatientAdmission(p.id, false, -1); // ── JDBC: discharge
                    bedLog.append("["+LocalDate.now()+"] Discharged: "+p.name+" from Bed "+p.bedNo+"\n");
                    p.admitted=false;p.bedNo=-1;
                    for(int r=0;r<patientModel.getRowCount();r++){
                        if(Integer.parseInt(patientModel.getValueAt(r,0).toString())==pid){
                            patientModel.setValueAt(false,r,4);patientModel.setValueAt("—",r,5);break;
                        }
                    }
                    refreshBedGrid();setStatus("Patient discharged: "+p.name);return;
                }
            }
            setStatus("Patient not found or not admitted");
        }catch(NumberFormatException ex){setStatus("⚠ Invalid ID");}
    }

    private void addMedicine(){
        try{
            String s=darkInput("Add Medicine","Medicine ID (number)");if(s==null)return;
            int id=Integer.parseInt(s.trim());
            String name=darkInput("Add Medicine","Medicine Name");if(name==null||name.trim().isEmpty())return;
            String q=darkInput("Add Medicine","Quantity");if(q==null)return;
            int qty=Integer.parseInt(q.trim());
            String e=darkInput("Add Medicine","Expiry Date (YYYY-MM-DD)");if(e==null)return;
            LocalDate exp=LocalDate.parse(e.trim());
            Medicine m=new Medicine(id,name.trim(),qty,exp);
            medicines.add(m);
            HospitalDAO.insertMedicine(m); // ── JDBC: save to DB
            long days=m.daysLeft();
            String status=days<0?"Expired":days<30?"Expiring":"Good";
            medicineModel.addRow(new Object[]{id,name,qty,exp,status});
            setStatus("Medicine added: "+name);
        }catch(Exception ex){setStatus("⚠ Invalid medicine data");}
    }

    private void showExpired(){
        JDialog dlg=new JDialog(this,"Expired Medicines",true);
        dlg.setSize(700,420);dlg.setLocationRelativeTo(this);
        JPanel p=new JPanel(new BorderLayout());p.setBackground(C_BG);
        DefaultTableModel em=new DefaultTableModel(new String[]{"ID","Name","Qty","Exp Date"},0);
        JTable et=styledTable(em);
        for(Medicine m:medicines) if(m.daysLeft()<=0) em.addRow(new Object[]{m.id,m.name,m.qty,m.exp});
        p.add(styledScroll(et),BorderLayout.CENTER);
        dlg.add(p);dlg.setVisible(true);
    }

    private void exportPatients(){
        try(FileWriter fw=new FileWriter("patients.csv")){
            fw.write("ID,Name,Age,Disease,Admitted,BedNo\n");
            for(Patient p:patients) fw.write(p.id+","+p.name+","+p.age+","+p.disease+","+p.admitted+","+p.bedNo+"\n");
            setStatus("patients.csv exported");
        }catch(IOException e){setStatus("⚠ Export failed");}
    }

    private void exportBeds(){
        try(FileWriter fw=new FileWriter("beds.csv")){
            fw.write("BedNo,Status,PatientID,PatientName\n");
            for(int i=0;i<MAX_BEDS;i++){
                String pid="N/A",pname="N/A";
                if(beds[i]) for(Patient p:patients) if(p.bedNo==i+1){pid=String.valueOf(p.id);pname=p.name;break;}
                fw.write((i+1)+","+(beds[i]?"Occupied":"Available")+","+pid+","+pname+"\n");
            }
            setStatus("beds.csv exported");
        }catch(IOException e){setStatus("⚠ Export failed");}
    }

    private void exportMedicines(){
        try(FileWriter fw=new FileWriter("medicines.csv")){
            fw.write("ID,Name,Qty,ExpDate\n");
            for(Medicine m:medicines) fw.write(m.id+","+m.name+","+m.qty+","+m.exp+"\n");
            setStatus("medicines.csv exported");
        }catch(IOException e){setStatus("⚠ Export failed");}
    }

    private void exportPDF(){
        PrinterJob job=PrinterJob.getPrinterJob();
        job.setPrintable((g,pf,pi)->{
            Graphics2D g2=(Graphics2D)g;
            g2.translate(pf.getImageableX(),pf.getImageableY());
            int lh=20,rpp=(int)((pf.getImageableHeight()-50)/lh);
            int total=Math.max(1,(int)Math.ceil((double)patients.size()/rpp));
            if(pi>=total) return Printable.NO_SUCH_PAGE;
            int y=20;
            g2.setFont(new Font("SansSerif",Font.BOLD,14));
            g2.drawString("HMS — Hospital Report    Page "+(pi+1),50,y);y+=30;
            g2.setFont(new Font("SansSerif",Font.PLAIN,12));
            int start=pi*rpp,end=Math.min(start+rpp,patients.size());
            for(int i=start;i<end;i++){
                Patient p=patients.get(i);
                g2.drawString(p.id+" | "+p.name+" | Age: "+p.age+" | "+p.disease,50,y);y+=lh;
            }
            return Printable.PAGE_EXISTS;
        });
        try{if(job.printDialog()){job.print();setStatus("PDF printed");}}
        catch(PrinterException ex){setStatus("⚠ PDF failed");}
    }

    // ══════════════════════════════════════════════════
    //  THEME TOGGLE
    // ══════════════════════════════════════════════════
    private void toggleTheme(){
        Color oldText = C_TEXT, oldMuted = C_MUTED, oldDim = C_DIM;
        isDark=!isDark;
        if(isDark){
            C_BG=new Color(10,10,15);C_SIDEBAR=new Color(17,17,22);
            C_CARD=new Color(28,28,36);C_CARD2=new Color(36,36,46);
            C_BORDER=new Color(255,255,255,18);C_TEXT=new Color(240,240,248);
            C_MUTED=new Color(140,140,158);C_DIM=new Color(72,72,88);
            C_ALT=new Color(32,32,42);
        }else{
            C_BG=new Color(242,242,247);C_SIDEBAR=new Color(252,252,255);
            C_CARD=new Color(255,255,255);C_CARD2=new Color(248,248,252);
            C_BORDER=new Color(0,0,0,14);C_TEXT=new Color(20,20,25);
            C_MUTED=new Color(108,108,120);C_DIM=new Color(170,170,185);
            C_ALT=new Color(240,240,245);
        }
        
        updateComponentColors(this, oldText, C_TEXT, oldMuted, C_MUTED, oldDim, C_DIM);
        UIManager.put("OptionPane.background", C_CARD);
        UIManager.put("Panel.background", C_CARD);
        UIManager.put("OptionPane.messageForeground", C_TEXT);

        if(bedLog!=null){bedLog.setBackground(C_CARD2);bedLog.setForeground(isDark?C_GREEN:new Color(20,140,60));}
        if(patientTable!=null){
            patientTable.setBackground(C_CARD2);
            patientTable.setForeground(C_TEXT);
            patientTable.getTableHeader().setBackground(isDark ? new Color(22,22,30) : new Color(235,235,240));
            patientTable.getTableHeader().setForeground(C_MUTED);
            patientTable.getTableHeader().setBorder(BorderFactory.createMatteBorder(0,0,1,0,C_BORDER));
        }
        if(medicineTable!=null){
            medicineTable.setBackground(C_CARD2);
            medicineTable.setForeground(C_TEXT);
            medicineTable.getTableHeader().setBackground(isDark ? new Color(22,22,30) : new Color(235,235,240));
            medicineTable.getTableHeader().setForeground(C_MUTED);
            medicineTable.getTableHeader().setBorder(BorderFactory.createMatteBorder(0,0,1,0,C_BORDER));
        }
        SwingUtilities.updateComponentTreeUI(this);
        rootPane.repaint();sidePanel.repaint();mainPanel.repaint();
    }

    private void updateComponentColors(Container parent, Color oT, Color nT, Color oM, Color nM, Color oD, Color nD) {
        for (Component c : parent.getComponents()) {
            if (c.getForeground() != null) {
                if (c.getForeground().equals(oT)) c.setForeground(nT);
                else if (c.getForeground().equals(oM)) c.setForeground(nM);
                else if (c.getForeground().equals(oD)) c.setForeground(nD);
            }
            if (c instanceof Container) {
                updateComponentColors((Container) c, oT, nT, oM, nM, oD, nD);
            }
        }
    }

    // ══════════════════════════════════════════════════
    //  HELPERS
    // ══════════════════════════════════════════════════
    private JPanel transparentPanel(LayoutManager lm){
        JPanel p=lm==null?new JPanel():new JPanel(lm);
        p.setOpaque(false);return p;
    }
    private JPanel glassCard(){
        JPanel p=new JPanel(new BorderLayout()){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_CARD2);g2.fillRoundRect(0,0,getWidth(),getHeight(),16,16);
                g2.setColor(C_BORDER);g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,16,16);g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);p.setAlignmentX(LEFT_ALIGNMENT);return p;
    }
    private JLabel label(String text,Font font,Color color){
        JLabel l=new JLabel(text);l.setFont(font);l.setForeground(color);return l;
    }
    private JLabel sectionLabel(String t){
        JLabel l=new JLabel("   "+t);
        l.setFont(new Font("SansSerif",Font.BOLD,10));
        l.setForeground(C_DIM);l.setBorder(new EmptyBorder(10,0,4,0));
        l.setMaximumSize(new Dimension(230,28));return l;
    }

    // ══════════════════════════════════════════════════
    //  MAIN
    // ══════════════════════════════════════════════════
    public static void main(String[] args){
        System.setProperty("apple.awt.application.name","HMS");
        try{
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        }catch(Exception ignored){}
        // Override scroll pane colors
        UIManager.put("ScrollPane.background",      new Color(36,36,46));
        UIManager.put("Viewport.background",         new Color(36,36,46));
        UIManager.put("Table.background",            new Color(36,36,46));
        UIManager.put("Table.foreground",            new Color(240,240,248));
        UIManager.put("TableHeader.background",      new Color(22,22,30));
        UIManager.put("TableHeader.foreground",      new Color(140,140,158));
        UIManager.put("OptionPane.background",       new Color(28,28,36));
        UIManager.put("Panel.background",            new Color(28,28,36));
        UIManager.put("TextField.background",        new Color(50,50,62));
        UIManager.put("TextField.foreground",        new Color(240,240,248));
        UIManager.put("Button.background",           new Color(10,132,255));
        UIManager.put("Button.foreground",           Color.WHITE);
        SwingUtilities.invokeLater(HospitalSystem::new);
    }
}