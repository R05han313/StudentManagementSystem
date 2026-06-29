// ═══════════════════════════════════════════════════════════════════
//  STUDENT MANAGEMENT SYSTEM  |  Complete Java Swing Application
//  Compile:  javac StudentManagementSystem.java
//  Run:      java StudentManagementSystem
// ═══════════════════════════════════════════════════════════════════
import javax.swing.*;
import javax.swing.table.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.io.*;
import java.text.*;
import java.util.*;
import java.util.List;
import java.util.stream.*;

public class StudentManagementSystem {

    // ── THEME ──────────────────────────────────────────────────────
    static final Color BG1   = new Color(11,  13,  21);
    static final Color BG2   = new Color(17,  20,  32);
    static final Color BG3   = new Color(24,  27,  44);
    static final Color BG4   = new Color(36,  40,  60);
    static final Color BG5   = new Color(50,  56,  80);
    static final Color ACCENT = new Color(99, 102, 241);
    static final Color GREEN  = new Color(34, 197,  94);
    static final Color AMBER  = new Color(245,158,  11);
    static final Color RED    = new Color(239,  68,  68);
    static final Color CYAN   = new Color(  6,182, 212);
    static final Color PURPLE = new Color(167,139, 250);
    static final Color PINK   = new Color(236, 72, 153);
    static final Color TXT1   = new Color(241,245, 249);
    static final Color TXT2   = new Color(148,163, 184);
    static final Color TXT3   = new Color( 71, 85, 105);
    static final Color BDR    = new Color( 55, 65,  81);
    static Font FT, FH, FB, FS;
    static final SimpleDateFormat DF  = new SimpleDateFormat("dd/MM/yyyy");
    static final SimpleDateFormat DTF = new SimpleDateFormat("dd MMM yyyy");
    static {
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        Set<String> av = new HashSet<>(Arrays.asList(ge.getAvailableFontFamilyNames()));
        String f = av.contains("Segoe UI") ? "Segoe UI" : av.contains("Ubuntu") ? "Ubuntu" : "SansSerif";
        FT = new Font(f, Font.BOLD, 22);
        FH = new Font(f, Font.BOLD, 14);
        FB = new Font(f, Font.PLAIN, 13);
        FS = new Font(f, Font.PLAIN, 11);
    }

    // ── MODELS ─────────────────────────────────────────────────────
    static class Student implements Serializable {
        static final long serialVersionUID = 1L;
        String id, rollNo, firstName, lastName, gender, email, phone, address;
        String course, batch, section, parentName, parentPhone, status;
        Date dob, admissionDate;

        Student(String rn, String fn, String ln, String g, Date d, String em, String ph,
                String addr, String cr, String bt, String sec, String pn, String pp) {
            id = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            rollNo = rn; firstName = fn; lastName = ln; gender = g; dob = d;
            email = em; phone = ph; address = addr; course = cr; batch = bt;
            section = sec; parentName = pn; parentPhone = pp;
            status = "Active"; admissionDate = new Date();
        }

        String name() { return firstName + " " + lastName; }

        @Override
        public String toString() { return rollNo + " - " + name(); }
    }

    static class Subject implements Serializable {
        static final long serialVersionUID = 1L;
        String id, code, name, type, course;
        int credits;

        Subject(String code, String name, String type, int credits, String course) {
            id = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            this.code = code; this.name = name; this.type = type;
            this.credits = credits; this.course = course;
        }

        @Override
        public String toString() { return code + " - " + name; }
    }

    static class Grade implements Serializable {
        static final long serialVersionUID = 1L;
        String id, studentId, subjectId;
        double theory, practical, maxMarks;
        int semester;

        Grade(String sid, String sub, double th, double pr, double mx, int sem) {
            id = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            studentId = sid; subjectId = sub; theory = th; practical = pr;
            maxMarks = mx; semester = sem;
        }

        double total() { return theory + practical; }
        double pct()   { return maxMarks > 0 ? (total() / maxMarks) * 100 : 0; }
        boolean passed() { return pct() >= 33; }

        String letter() {
            double p = pct();
            if (p >= 90) return "A+"; if (p >= 80) return "A";
            if (p >= 70) return "B+"; if (p >= 60) return "B";
            if (p >= 50) return "C+"; if (p >= 40) return "C";
            if (p >= 33) return "D";  return "F";
        }

        double gp() {
            double p = pct();
            if (p >= 90) return 10; if (p >= 80) return 9;
            if (p >= 70) return 8;  if (p >= 60) return 7;
            if (p >= 50) return 6;  if (p >= 40) return 5;
            if (p >= 33) return 4;  return 0;
        }
    }

    static class AttRecord implements Serializable {
        static final long serialVersionUID = 1L;
        String id, studentId, subjectId, status;
        Date date;

        AttRecord(String sid, String sub, Date d, String st) {
            id = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            studentId = sid; subjectId = sub; date = d; status = st;
        }
    }

    static class Fee implements Serializable {
        static final long serialVersionUID = 1L;
        String id, studentId, feeType, receiptNo, status;
        double amount;
        Date dueDate, paidDate;

        Fee(String sid, String ft, double amt, Date due) {
            id = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            studentId = sid; feeType = ft; amount = amt; dueDate = due;
            status = "Pending";
            receiptNo = "RCP" + (System.currentTimeMillis() % 100000);
        }

        boolean overdue() {
            return "Pending".equals(status) && dueDate != null && dueDate.before(new Date());
        }
    }

    // ── DATA STORE ─────────────────────────────────────────────────
    static class DS implements Serializable {
        static final long serialVersionUID = 1L;
        static DS inst;
        static final String FILE = "sms_data.ser";
        List<Student>   students = new ArrayList<>();
        List<Subject>   subjects = new ArrayList<>();
        List<Grade>     grades   = new ArrayList<>();
        List<AttRecord> atts     = new ArrayList<>();
        List<Fee>       fees     = new ArrayList<>();
        int sctr = 1001;

        static DS get() {
            if (inst == null) {
                File f = new File(FILE);
                if (f.exists()) {
                    try (ObjectInputStream o = new ObjectInputStream(new FileInputStream(f))) {
                        inst = (DS) o.readObject();
                        return inst;
                    } catch (Exception ex) {
                        // Corrupted file – start fresh
                        f.delete();
                    }
                }
                inst = new DS();
                inst.seed();
            }
            return inst;
        }

        void save() {
            try (ObjectOutputStream o = new ObjectOutputStream(new FileOutputStream(FILE))) {
                o.writeObject(this);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }

        // ── Student ──
        void addStudent(Student s) { students.add(s); save(); }

        void delStudent(String id) {
            students.removeIf(s -> s.id.equals(id));
            grades.removeIf(g -> g.studentId.equals(id));
            atts.removeIf(a -> a.studentId.equals(id));
            fees.removeIf(f -> f.studentId.equals(id));
            save();
        }

        Optional<Student> student(String id) {
            return students.stream().filter(s -> s.id.equals(id)).findFirst();
        }

        // ── Grade ──
        void addGrade(Grade g) {
            grades.removeIf(x -> x.studentId.equals(g.studentId)
                    && x.subjectId.equals(g.subjectId)
                    && x.semester == g.semester);
            grades.add(g);
            save();
        }

        void delGrade(String id) { grades.removeIf(g -> g.id.equals(id)); save(); }

        List<Grade> gradesOf(String sid) {
            return grades.stream().filter(g -> g.studentId.equals(sid)).collect(Collectors.toList());
        }

        double gpa(String sid) {
            List<Grade> gs = gradesOf(sid);
            return gs.isEmpty() ? 0 : gs.stream().mapToDouble(Grade::gp).average().orElse(0);
        }

        Optional<Subject> subjectOf(String id) {
            return subjects.stream().filter(s -> s.id.equals(id)).findFirst();
        }

        // ── Attendance ──
        void setAtt(String sid, String subid, Date date, String status) {
            String ds = DF.format(date);
            atts.removeIf(a -> a.studentId.equals(sid)
                    && a.subjectId.equals(subid)
                    && DF.format(a.date).equals(ds));
            atts.add(new AttRecord(sid, subid, date, status));
            save();
        }

        List<AttRecord> attsOf(String sid) {
            return atts.stream().filter(a -> a.studentId.equals(sid)).collect(Collectors.toList());
        }

        double attPct(String sid) {
            List<AttRecord> as = attsOf(sid);
            if (as.isEmpty()) return 0;
            long p = as.stream()
                    .filter(a -> a.status.equals("Present") || a.status.equals("Late"))
                    .count();
            return (p * 100.0) / as.size();
        }

        // ── Fee ──
        void addFee(Fee f) { fees.add(f); save(); }

        void payFee(String fid) {
            fees.stream().filter(f -> f.id.equals(fid)).findFirst()
                    .ifPresent(f -> { f.status = "Paid"; f.paidDate = new Date(); });
            save();
        }

        void delFee(String id) { fees.removeIf(f -> f.id.equals(id)); save(); }

        List<Fee> feesOf(String sid) {
            return fees.stream().filter(f -> f.studentId.equals(sid)).collect(Collectors.toList());
        }

        // ── Subject ──
        void addSubject(Subject s) { subjects.add(s); save(); }
        void delSubject(String id) { subjects.removeIf(s -> s.id.equals(id)); save(); }

        // ── Stats ──
        long total()   { return students.size(); }
        long active()  { return students.stream().filter(s -> "Active".equals(s.status)).count(); }

        double passRate() {
            if (grades.isEmpty()) return 0;
            return grades.stream().filter(Grade::passed).count() * 100.0 / grades.size();
        }

        double pendingFees() {
            return fees.stream().filter(f -> "Pending".equals(f.status))
                    .mapToDouble(v -> v.amount).sum();
        }

        String nextRoll(String course) {
            String p = course.length() >= 3
                    ? course.substring(0, 3).toUpperCase()
                    : course.toUpperCase();
            return p + "-" + new SimpleDateFormat("yy").format(new Date())
                    + String.format("%03d", sctr++);
        }

        List<String> courses() {
            return students.stream().map(s -> s.course).distinct().sorted()
                    .collect(Collectors.toList());
        }

        void seed() {
            subjects.add(new Subject("MA101", "Mathematics",          "Theory",  4, "BCA"));
            subjects.add(new Subject("CS101", "Programming in C",     "Both",    4, "BCA"));
            subjects.add(new Subject("CS102", "Digital Logic",        "Theory",  3, "BCA"));
            subjects.add(new Subject("CS201", "Data Structures",      "Both",    4, "BCA"));
            subjects.add(new Subject("CS202", "Database Management",  "Both",    4, "BCA"));
            subjects.add(new Subject("CS203", "Operating Systems",    "Theory",  3, "BCA"));
            subjects.add(new Subject("MA201", "Discrete Mathematics", "Theory",  3, "MCA"));
            subjects.add(new Subject("CS301", "Software Engineering", "Theory",  3, "MCA"));
            subjects.add(new Subject("CS302", "Machine Learning",     "Both",    4, "MCA"));
            subjects.add(new Subject("CS303", "Web Technologies",     "Both",    4, "MCA"));
            subjects.add(new Subject("CS304", "Cloud Computing",      "Theory",  3, "MCA"));

            String[][] sd = {
                {"Rohan",  "Sharma",  "Male",   "BCA", "15/03/2002"},
                {"Priya",  "Verma",   "Female", "BCA", "22/07/2001"},
                {"Ankit",  "Singh",   "Male",   "BCA", "10/11/2002"},
                {"Sneha",  "Patel",   "Female", "MCA", "05/09/2001"},
                {"Rahul",  "Gupta",   "Male",   "MCA", "18/04/2000"},
                {"Pooja",  "Joshi",   "Female", "BCA", "29/01/2002"},
                {"Arjun",  "Mehta",   "Male",   "BCA", "03/06/2001"},
                {"Kavya",  "Nair",    "Female", "MCA", "14/12/2001"},
                {"Dev",    "Kumar",   "Male",   "BCA", "25/08/2002"},
                {"Tanvi",  "Reddy",   "Female", "MCA", "11/05/2002"},
                {"Vikas",  "Tiwari",  "Male",   "BCA", "17/09/2003"},
                {"Isha",   "Agarwal", "Female", "MCA", "02/03/2001"},
                {"Manish", "Yadav",   "Male",   "BCA", "20/06/2002"},
                {"Riya",   "Sharma",  "Female", "MCA", "08/11/2000"},
                {"Karan",  "Verma",   "Male",   "MCA", "25/07/2001"},
            };

            for (String[] s : sd) {
                try {
                    Date d = DF.parse(s[4]);
                    String rn = nextRoll(s[3]);
                    Student st = new Student(rn, s[0], s[1], s[2], d,
                            s[0].toLowerCase() + "@sms.edu",
                            "9" + String.format("%09d",
                                    (int)(Math.random() * 900000000 + 100000000)),
                            "Agra, Uttar Pradesh", s[3], "2024-25", "A",
                            "Parent of " + s[0],
                            "7" + String.format("%09d",
                                    (int)(Math.random() * 900000000 + 100000000)));
                    students.add(st);
                } catch (ParseException ex) { /* skip bad seed row */ }
            }

            Random rnd = new Random(42);
            String[] statuses = {"Present","Present","Present","Present","Absent","Late","Present"};

            for (int si = 0; si < Math.min(8, students.size()); si++) {
                Student s = students.get(si);
                List<Subject> sub = subjects.stream()
                        .filter(x -> x.course.equals(s.course))
                        .collect(Collectors.toList());
                for (Subject sb : sub) {
                    double th = 45 + rnd.nextInt(50);
                    double pr = "Theory".equals(sb.type) ? 0 : 10 + rnd.nextInt(25);
                    double mx = "Theory".equals(sb.type) ? 100 : 130;
                    grades.add(new Grade(s.id, sb.id, th, pr, mx, 1));
                }
                for (int day = 0; day < 30; day++) {
                    Calendar cal = Calendar.getInstance();
                    cal.add(Calendar.DAY_OF_YEAR, -day);
                    String subId = sub.isEmpty() ? "" : sub.get(0).id;
                    atts.add(new AttRecord(s.id, subId, cal.getTime(),
                            statuses[rnd.nextInt(statuses.length)]));
                }
            }

            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.MONTH, 1);
            Date fut = cal.getTime();
            cal.setTime(new Date());
            cal.add(Calendar.DAY_OF_YEAR, -10);
            Date past = cal.getTime();

            for (int i = 0; i < students.size(); i++) {
                Student s = students.get(i);
                Fee f = new Fee(s.id, "Tuition Fee", 15000, i % 3 == 0 ? past : fut);
                if (i % 2 == 0) { f.status = "Paid"; f.paidDate = new Date(); }
                fees.add(f);
                if (i % 4 == 0) { Fee f2 = new Fee(s.id, "Library Fee", 500, past); fees.add(f2); }
                if (i % 5 == 0) { Fee f3 = new Fee(s.id, "Hostel Fee",  8000, fut); fees.add(f3); }
            }
            save();
        }
    }

    // ── UTILITIES & COMPONENTS ────────────────────────────────────
    // FIX: MF is set only after full MainFrame construction, not in static initializer
    static MainFrame MF;

    // Rounded panel
    static class Rnd extends JPanel {
        Color bg; int r;
        Rnd(Color bg, int r) { this.bg = bg; this.r = r; setOpaque(false); }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, r, r));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Modern hover button
    static class Btn extends JButton {
        Color bg, hov; boolean over; int rad;

        Btn(String t, Color bg, Color fg, int rad) {
            super(t);
            this.bg = bg; hov = bg.brighter(); this.rad = rad;
            setFont(FB); setForeground(fg); setFocusPainted(false);
            setBorderPainted(false); setContentAreaFilled(false); setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { over = true;  repaint(); }
                @Override public void mouseExited (MouseEvent e) { over = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(over ? hov : bg);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), rad, rad));
            g2.dispose();
            super.paintComponent(g);
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width + 24, d.height + 10);
        }
    }

    static JTextField mkField(String ph) {
        JTextField tf = new JTextField(18) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !hasFocus()) {
                    g.setColor(TXT3); g.setFont(FB);
                    g.drawString(ph, 9, getHeight() / 2 + 5);
                }
            }
        };
        tf.setBackground(BG4); tf.setForeground(TXT1); tf.setCaretColor(TXT1); tf.setFont(FB);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BDR, 1, true),
                BorderFactory.createEmptyBorder(7, 9, 7, 9)));
        return tf;
    }

    static JTextArea mkArea(int rows) {
        JTextArea ta = new JTextArea(rows, 18);
        ta.setBackground(BG4); ta.setForeground(TXT1); ta.setCaretColor(TXT1); ta.setFont(FB);
        ta.setLineWrap(true); ta.setWrapStyleWord(true);
        ta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BDR, 1, true),
                BorderFactory.createEmptyBorder(7, 9, 7, 9)));
        return ta;
    }

    static JPasswordField mkPwd() {
        JPasswordField pf = new JPasswordField(18);
        pf.setBackground(BG4); pf.setForeground(TXT1); pf.setCaretColor(TXT1); pf.setFont(FB);
        pf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BDR, 1, true),
                BorderFactory.createEmptyBorder(7, 9, 7, 9)));
        return pf;
    }

    static JComboBox<String> mkCombo(String... items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setBackground(BG4); cb.setForeground(TXT1); cb.setFont(FB);
        cb.setBorder(BorderFactory.createLineBorder(BDR)); cb.setMaximumRowCount(10);
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i,
                                                          boolean sel, boolean foc) {
                super.getListCellRendererComponent(l, v, i, sel, foc);
                setBackground(sel ? BG5 : BG4); setForeground(TXT1); setFont(FB);
                setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
                return this;
            }
        });
        return cb;
    }

    static JLabel mkLbl(String t, Font f, Color c) {
        JLabel l = new JLabel(t); l.setFont(f); l.setForeground(c); return l;
    }

    static JTable mkTable(String[] cols) {
        DefaultTableModel m = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable t = new JTable(m);
        t.setBackground(BG2); t.setForeground(TXT1); t.setFont(FB); t.setRowHeight(42);
        t.setShowGrid(false); t.setIntercellSpacing(new Dimension(0, 2));
        t.setFillsViewportHeight(true);
        t.setSelectionBackground(new Color(99, 102, 241, 55));
        t.setSelectionForeground(TXT1);

        JTableHeader h = t.getTableHeader();
        h.setBackground(BG3); h.setForeground(TXT2); h.setFont(FH);
        h.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT));
        h.setReorderingAllowed(false);
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            { setHorizontalAlignment(LEFT); }
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v,
                                                           boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(tb, v, s, f, r, c);
                setFont(FH); setBackground(BG3); setForeground(TXT2);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT),
                        BorderFactory.createEmptyBorder(10, 14, 10, 14)));
                return this;
            }
        });

        DefaultTableCellRenderer dr = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v,
                                                           boolean sel, boolean f, int r, int c) {
                super.getTableCellRendererComponent(tb, v, sel, f, r, c);
                setFont(FB); setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
                if (sel) { setBackground(new Color(99, 102, 241, 50)); setForeground(TXT1); }
                else     { setBackground(r % 2 == 0 ? BG3 : BG2);    setForeground(TXT1); }
                return this;
            }
        };
        for (int i = 0; i < cols.length; i++)
            t.getColumnModel().getColumn(i).setCellRenderer(dr);
        return t;
    }

    static JScrollPane mkScroll(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(BDR, 1));
        sp.getViewport().setBackground(BG2); sp.setBackground(BG2);
        sp.getVerticalScrollBar().setBackground(BG3);
        sp.getHorizontalScrollBar().setBackground(BG3);
        return sp;
    }

    static JPanel toolbar(Component... cs) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        p.setBackground(BG2);
        p.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BDR));
        for (Component c : cs) p.add(c);
        return p;
    }

    static JPanel fieldRow(String l1, JComponent f1, String l2, JComponent f2) {
        JPanel p = new JPanel(new GridLayout(1, l2 == null ? 2 : 4, 12, 0));
        p.setBackground(BG3);
        JLabel lbl1 = mkLbl(l1, FB, TXT2);
        lbl1.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        p.add(lbl1); p.add(f1);
        if (l2 != null) {
            JLabel lbl2 = mkLbl(l2, FB, TXT2);
            lbl2.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
            p.add(lbl2); p.add(f2);
        }
        return p;
    }

    static Color statusColor(String s) {
        if (s == null) return TXT2;
        switch (s) {
            case "Active": case "Present": case "Paid":    return GREEN;
            case "Inactive": case "Absent": case "Overdue": return RED;
            case "Late": case "Pending":                   return AMBER;
            case "Graduated":                              return CYAN;
            case "Leave":                                  return PURPLE;
            default:                                       return TXT2;
        }
    }

    static Color gradeColor(String g) {
        switch (g) {
            case "A+": case "A": return GREEN;
            case "B+": case "B": return CYAN;
            case "C+": case "C": return AMBER;
            case "D":            return PURPLE;
            case "F":            return RED;
            default:             return TXT2;
        }
    }

    static void info(String msg)    { JOptionPane.showMessageDialog(MF, msg, "Info",    JOptionPane.INFORMATION_MESSAGE); }
    static void warn(String msg)    { JOptionPane.showMessageDialog(MF, msg, "Warning", JOptionPane.WARNING_MESSAGE); }
    static boolean confirm(String msg) {
        return JOptionPane.showConfirmDialog(MF, msg, "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    // ── LOGIN FRAME ───────────────────────────────────────────────
    static class LoginFrame extends JFrame {
        LoginFrame() {
            super("Student Management System — Login");
            // FIX: Use DISPOSE_ON_CLOSE so only this window closes, not the whole JVM
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            // FIX: Add WindowListener to exit JVM when login window is closed (before logging in)
            addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    // Only exit if MainFrame hasn't been created yet
                    if (MF == null) System.exit(0);
                }
            });
            setSize(520, 460); setLocationRelativeTo(null); setResizable(false);

            JPanel bg = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setPaint(new GradientPaint(0, 0, BG1, getWidth(), getHeight(),
                            new Color(20, 18, 55)));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.setColor(new Color(99, 102, 241, 18));
                    g2.fillOval(-100, -100, 340, 340);
                    g2.fillOval(getWidth() - 180, getHeight() - 160, 340, 340);
                    g2.dispose();
                }
            };
            bg.setLayout(new GridBagLayout());

            Rnd card = new Rnd(BG3, 20);
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));
            card.setPreferredSize(new Dimension(410, 390));

            JLabel logo = new JLabel("◎");
            logo.setFont(new Font("SansSerif", Font.PLAIN, 58));
            logo.setForeground(ACCENT);
            logo.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel title = new JLabel("Student Management System");
            title.setFont(FT); title.setForeground(TXT1);
            title.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel sub = new JLabel("Sign in to your account");
            sub.setFont(FS); sub.setForeground(TXT2);
            sub.setAlignmentX(Component.CENTER_ALIGNMENT);

            JTextField    usrF = mkField("");   usrF.setText("admin");
            JPasswordField pwdF = mkPwd();      pwdF.setText("admin123");
            usrF.setAlignmentX(Component.CENTER_ALIGNMENT);
            usrF.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            pwdF.setAlignmentX(Component.CENTER_ALIGNMENT);
            pwdF.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

            JLabel uLbl = mkLbl("Username", FB, TXT2); uLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel pLbl = mkLbl("Password", FB, TXT2); pLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

            Btn loginBtn = new Btn("  Sign In  →", ACCENT, TXT1, 8);
            loginBtn.setFont(FH); loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
            loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

            JSeparator sep = new JSeparator();
            sep.setForeground(BDR);
            sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

            JLabel hint = new JLabel(
                    "<html><center><small><font color='#64748B'>" +
                    "admin / admin123 &nbsp;·&nbsp; teacher / teacher123" +
                    "</font></small></center></html>");
            hint.setAlignmentX(Component.CENTER_ALIGNMENT);

            card.add(logo);
            card.add(Box.createVerticalStrut(6));
            card.add(title);
            card.add(Box.createVerticalStrut(4));
            card.add(sub);
            card.add(Box.createVerticalStrut(28));
            card.add(uLbl);
            card.add(Box.createVerticalStrut(6));
            card.add(usrF);
            card.add(Box.createVerticalStrut(14));
            card.add(pLbl);
            card.add(Box.createVerticalStrut(6));
            card.add(pwdF);
            card.add(Box.createVerticalStrut(22));
            card.add(loginBtn);
            card.add(Box.createVerticalStrut(16));
            card.add(sep);
            card.add(Box.createVerticalStrut(10));
            card.add(hint);

            bg.add(card);
            setContentPane(bg);

            // FIX: Extracted login logic – dispose() AFTER setVisible(true) on MainFrame
            Runnable doLogin = () -> {
                String u = usrF.getText().trim();
                String p = new String(pwdF.getPassword());
                if ((u.equals("admin") && p.equals("admin123"))
                        || (u.equals("teacher") && p.equals("teacher123"))) {
                    MainFrame mf = new MainFrame(u);
                    mf.setVisible(true);
                    // FIX: dispose login AFTER main frame is shown
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Invalid credentials!", "Login Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            };
            loginBtn.addActionListener(e -> doLogin.run());
            pwdF.addActionListener(e -> doLogin.run());
        }
    }

    // ── MAIN FRAME ────────────────────────────────────────────────
    static class MainFrame extends JFrame {
        JPanel content; CardLayout cards; JLabel pageTitle; String currentUser;
        DashboardPanel   dashPanel;
        StudentPanel     studPanel;
        SubjectPanel     subjPanel;
        GradePanel       gradePanel;
        AttendancePanel  attPanel;
        FeePanel         feePanel;
        ReportPanel      repPanel;

        MainFrame(String user) {
            super("Student Management System");
            // FIX: Set MF before anything else so lambdas in buildSidebar can reference it safely
            MF = this;
            currentUser = user;
            // FIX: EXIT_ON_CLOSE on MainFrame so closing it exits the app
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setMinimumSize(new Dimension(1100, 700));
            setSize(1300, 820);
            setLocationRelativeTo(null);
            setExtendedState(JFrame.MAXIMIZED_BOTH);
            getContentPane().setBackground(BG1);
            setLayout(new BorderLayout());

            // Build all panels BEFORE adding sidebar (sidebar lambdas call show() which needs panels)
            cards = new CardLayout();
            content = new JPanel(cards);
            content.setBackground(BG2);

            dashPanel  = new DashboardPanel();
            studPanel  = new StudentPanel();
            subjPanel  = new SubjectPanel();
            gradePanel = new GradePanel();
            attPanel   = new AttendancePanel();
            feePanel   = new FeePanel();
            repPanel   = new ReportPanel();

            content.add(dashPanel,  "dashboard");
            content.add(studPanel,  "students");
            content.add(subjPanel,  "subjects");
            content.add(gradePanel, "grades");
            content.add(attPanel,   "attendance");
            content.add(feePanel,   "fees");
            content.add(repPanel,   "reports");

            JPanel right = new JPanel(new BorderLayout());
            right.setBackground(BG2);
            right.add(buildTopBar(),  BorderLayout.NORTH);
            right.add(content,        BorderLayout.CENTER);

            add(buildSidebar(), BorderLayout.WEST);
            add(right,          BorderLayout.CENTER);
        }

        void show(String key, String title) {
            pageTitle.setText(title);
            cards.show(content, key);
            switch (key) {
                case "dashboard":  dashPanel.refresh();  break;
                case "students":   studPanel.refresh();  break;
                case "subjects":   subjPanel.refresh();  break;
                case "grades":     gradePanel.refresh(); break;
                case "attendance": attPanel.refresh();   break;
                case "fees":       feePanel.refresh();   break;
                case "reports":    repPanel.refresh();   break;
            }
        }

        JPanel buildSidebar() {
            JPanel side = new JPanel();
            side.setBackground(BG1);
            side.setPreferredSize(new Dimension(225, 0));
            side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
            side.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BDR));

            // Brand
            JPanel brand = new JPanel(new BorderLayout());
            brand.setBackground(BG1);
            brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 75));
            brand.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 18));
            JLabel ico = mkLbl("◉  SMS Pro", new Font(FT.getFamily(), Font.BOLD, 18), ACCENT);
            ico.setBorder(BorderFactory.createEmptyBorder(22, 0, 22, 0));
            brand.add(ico, BorderLayout.WEST);

            JSeparator sep = new JSeparator();
            sep.setForeground(BDR);
            sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

            JLabel navLabel = mkLbl("  MAIN MENU", FS, TXT3);
            navLabel.setBorder(BorderFactory.createEmptyBorder(14, 14, 8, 0));
            navLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            String[][] nav = {
                {"⊞", "Dashboard",       "dashboard",  "Dashboard"},
                {"◎", "Students",         "students",   "Student Management"},
                {"✎", "Subjects",         "subjects",   "Subject Management"},
                {"★", "Grades & Results", "grades",     "Grades & Results"},
                {"✓", "Attendance",       "attendance", "Attendance Tracking"},
                {"₹", "Fee Management",  "fees",       "Fee Management"},
                {"≡", "Reports",          "reports",    "Reports & Analytics"},
            };

            ButtonGroup bg = new ButtonGroup();
            side.add(brand); side.add(sep); side.add(navLabel);

            for (int i = 0; i < nav.length; i++) {
                final String key   = nav[i][2];
                final String ttl   = nav[i][3];
                final String icon  = nav[i][0];
                final String label = nav[i][1];

                JToggleButton btn = new JToggleButton(icon + "  " + label) {
                    boolean hov;
                    {
                        setFont(FB); setForeground(TXT2); setFocusPainted(false);
                        setBorderPainted(false); setContentAreaFilled(false); setOpaque(false);
                        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                        setHorizontalAlignment(SwingConstants.LEFT);
                        setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
                        setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 12));
                        addMouseListener(new MouseAdapter() {
                            @Override public void mouseEntered(MouseEvent e) { hov = true;  repaint(); }
                            @Override public void mouseExited (MouseEvent e) { hov = false; repaint(); }
                        });
                        addActionListener(e -> MF.show(key, ttl));
                    }
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
                        boolean sel = isSelected();
                        if (sel) {
                            g2.setColor(new Color(99, 102, 241, 28));
                            g2.fillRoundRect(6, 3, getWidth() - 12, getHeight() - 6, 8, 8);
                            g2.setColor(ACCENT);
                            g2.fillRoundRect(getWidth() - 5, 10, 5, getHeight() - 20, 4, 4);
                            setForeground(ACCENT);
                        } else if (hov) {
                            g2.setColor(new Color(255, 255, 255, 7));
                            g2.fillRoundRect(6, 3, getWidth() - 12, getHeight() - 6, 8, 8);
                            setForeground(TXT1);
                        } else {
                            setForeground(TXT2);
                        }
                        g2.dispose();
                        super.paintComponent(g);
                    }
                };
                bg.add(btn); side.add(btn);
                if (i == 0) btn.setSelected(true);
            }

            side.add(Box.createVerticalGlue());
            JSeparator sep2 = new JSeparator();
            sep2.setForeground(BDR);
            sep2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

            JPanel userArea = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 12));
            userArea.setBackground(BG1);
            userArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
            JLabel av = mkLbl("◉", new Font("SansSerif", Font.PLAIN, 30), ACCENT);
            JLabel un = mkLbl(
                    "<html><b>" + currentUser + "</b><br><small><font color='#94A3B8'>"
                    + (currentUser.equals("admin") ? "Administrator" : "Teacher")
                    + "</font></small></html>",
                    FB, TXT1);
            userArea.add(av); userArea.add(un);
            side.add(sep2); side.add(userArea);
            return side;
        }

        JPanel buildTopBar() {
            JPanel bar = new JPanel(new BorderLayout());
            bar.setBackground(BG2);
            bar.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BDR),
                    BorderFactory.createEmptyBorder(14, 26, 14, 26)));
            bar.setPreferredSize(new Dimension(0, 65));

            pageTitle = mkLbl("Dashboard", FT, TXT1);

            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
            right.setOpaque(false);
            JLabel dt = mkLbl(new SimpleDateFormat("EEE, dd MMM yyyy").format(new Date()), FB, TXT2);
            Btn logout = new Btn("Logout", new Color(239, 68, 68, 40), RED, 6);
            logout.addActionListener(e -> {
                if (confirm("Log out of Student Management System?")) {
                    // FIX: Create login frame BEFORE disposing MainFrame
                    MF = null;
                    LoginFrame lf = new LoginFrame();
                    lf.setVisible(true);
                    dispose();
                }
            });
            right.add(dt); right.add(logout);
            bar.add(pageTitle, BorderLayout.WEST);
            bar.add(right,     BorderLayout.EAST);
            return bar;
        }
    }

    // ── DASHBOARD PANEL ───────────────────────────────────────────
    static class DashboardPanel extends JPanel {
        JLabel lTotal, lActive, lSubj, lPass, lFee;
        DefaultTableModel recentModel;
        JPanel chartPanel;
        // FIX: Store the inner stats panel as a field instead of retrieving by index
        JPanel quickStatsPanel;

        DashboardPanel() {
            setBackground(BG2);
            setLayout(new BorderLayout(0, 0));
            setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

            // Stat cards
            JPanel cards = new JPanel(new GridLayout(1, 5, 14, 0));
            cards.setOpaque(false);
            lTotal = mkLbl("0", new Font(FT.getFamily(), Font.BOLD, 32), ACCENT);
            lActive = mkLbl("0", new Font(FT.getFamily(), Font.BOLD, 32), GREEN);
            lSubj  = mkLbl("0", new Font(FT.getFamily(), Font.BOLD, 32), CYAN);
            lPass  = mkLbl("0%", new Font(FT.getFamily(), Font.BOLD, 32), AMBER);
            lFee   = mkLbl("",   new Font(FT.getFamily(), Font.BOLD, 26), PURPLE);
            cards.add(mkCard("⚑", "Total Students", lTotal, ACCENT));
            cards.add(mkCard("●", "Active Students", lActive, GREEN));
            cards.add(mkCard("✎", "Subjects",        lSubj,  CYAN));
            cards.add(mkCard("★", "Pass Rate",        lPass,  AMBER));
            cards.add(mkCard("₹", "Pending Fees",    lFee,   PURPLE));

            // Middle section
            JPanel mid = new JPanel(new GridLayout(1, 2, 14, 0));
            mid.setOpaque(false);
            chartPanel = buildChart();
            JPanel quickOuter = buildQuick();   // returns the Rnd wrapper
            mid.add(chartPanel); mid.add(quickOuter);

            // Recent students table
            JPanel rec = buildRecent();

            JPanel center = new JPanel(new BorderLayout(0, 14));
            center.setOpaque(false);
            center.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
            center.add(mid, BorderLayout.NORTH);
            center.add(rec, BorderLayout.CENTER);

            add(cards,  BorderLayout.NORTH);
            add(center, BorderLayout.CENTER);
            refresh();
        }

        JPanel mkCard(String icon, String label, JLabel valLbl, Color accent) {
            Rnd c = new Rnd(BG3, 12);
            c.setLayout(new BorderLayout(0, 6));
            c.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
            JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            top.setOpaque(false);
            top.add(mkLbl(icon,                new Font("SansSerif", Font.PLAIN, 16), accent));
            top.add(mkLbl(label.toUpperCase(), FS, TXT2));
            JPanel bar = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(accent);
                    g2.fillRoundRect(0, getHeight() - 4, 52, 4, 3, 3);
                    g2.dispose();
                }
            };
            bar.setOpaque(false); bar.setPreferredSize(new Dimension(52, 8));
            c.add(top,    BorderLayout.NORTH);
            c.add(valLbl, BorderLayout.CENTER);
            c.add(bar,    BorderLayout.SOUTH);
            return c;
        }

        JPanel buildChart() {
            Rnd p = new Rnd(BG3, 12);
            p.setLayout(new BorderLayout(0, 10));
            p.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
            p.setPreferredSize(new Dimension(0, 220));
            p.add(mkLbl("Students by Course", FH, TXT1), BorderLayout.NORTH);

            JPanel chart = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    DS ds = DS.get();
                    Map<String, Long> bc = ds.students.stream()
                            .collect(Collectors.groupingBy(s -> s.course, Collectors.counting()));
                    if (bc.isEmpty()) { g2.dispose(); return; }
                    List<Map.Entry<String, Long>> en = new ArrayList<>(bc.entrySet());
                    en.sort(Map.Entry.comparingByKey());
                    int n = en.size(), w = getWidth(), h = getHeight(), pad = 32;
                    long maxV = en.stream().mapToLong(Map.Entry::getValue).max().orElse(1);
                    Color[] cols = {ACCENT, CYAN, GREEN, AMBER, PURPLE, PINK};
                    int barH = Math.min((h - pad * 2 - 10 * (n - 1)) / Math.max(n, 1), 40);
                    int barW = (int)((w - pad * 2) * 0.72);
                    g2.setFont(FS);
                    for (int i = 0; i < n; i++) {
                        int y = pad + i * (barH + 12);
                        long cnt = en.get(i).getValue();
                        int bw = (int)((cnt * 1.0 / maxV) * barW);
                        Color col = cols[i % cols.length];
                        g2.setColor(new Color(255, 255, 255, 8));
                        g2.fillRoundRect(pad, y, barW, barH, 6, 6);
                        if (bw > 0) { g2.setColor(col); g2.fillRoundRect(pad, y, bw, barH, 6, 6); }
                        g2.setColor(TXT1);
                        g2.drawString(en.get(i).getKey(), pad + barW + 10, y + barH / 2 + 5);
                        g2.setColor(Color.WHITE);
                        if (bw > 22) g2.drawString(String.valueOf(cnt), pad + 6, y + barH / 2 + 5);
                    }
                    g2.dispose();
                }
            };
            chart.setBackground(BG3); chart.setOpaque(false);
            p.add(chart, BorderLayout.CENTER);
            return p;
        }

        // FIX: Store the inner stats JPanel in a field (quickStatsPanel) for safe refresh access
        JPanel buildQuick() {
            Rnd p = new Rnd(BG3, 12);
            p.setLayout(new BorderLayout(0, 10));
            p.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
            p.add(mkLbl("System Overview", FH, TXT1), BorderLayout.NORTH);
            quickStatsPanel = new JPanel(new GridLayout(0, 1, 0, 0));
            quickStatsPanel.setOpaque(false);
            quickStatsPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
            p.add(quickStatsPanel, BorderLayout.CENTER);
            return p;
        }

        void addStatRow(JPanel p, String lbl, String val, Color c) {
            JPanel row = new JPanel(new BorderLayout());
            row.setOpaque(false);
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BDR),
                    BorderFactory.createEmptyBorder(8, 0, 8, 0)));
            row.add(mkLbl(lbl, FB, TXT2), BorderLayout.WEST);
            row.add(mkLbl(val, FH, c),    BorderLayout.EAST);
            p.add(row);
        }

        JPanel buildRecent() {
            JPanel p = new JPanel(new BorderLayout(0, 8));
            p.setOpaque(false);
            JPanel hdr = new JPanel(new BorderLayout());
            hdr.setOpaque(false);
            hdr.add(mkLbl("Recent Students", FH, TXT1), BorderLayout.WEST);
            String[] cols = {"Roll No","Student Name","Course","Batch","Gender","Status","GPA","Att%"};
            JTable rt = mkTable(cols);
            rt.setModel(new DefaultTableModel(cols, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            });
            recentModel = (DefaultTableModel) rt.getModel();
            p.add(hdr,         BorderLayout.NORTH);
            p.add(mkScroll(rt), BorderLayout.CENTER);
            return p;
        }

        void refresh() {
            DS ds = DS.get();
            lTotal.setText(String.valueOf(ds.total()));
            lActive.setText(String.valueOf(ds.active()));
            lSubj.setText(String.valueOf(ds.subjects.size()));
            lPass.setText(String.format("%.0f%%", ds.passRate()));
            lFee.setText(String.format("Rs %.0f", ds.pendingFees()));

            recentModel.setRowCount(0);
            List<Student> recents = new ArrayList<>(ds.students);
            Collections.reverse(recents);
            int cnt = 0;
            for (Student s : recents) {
                if (cnt++ >= 10) break;
                recentModel.addRow(new Object[]{
                    s.rollNo, s.name(), s.course, s.batch, s.gender, s.status,
                    String.format("%.2f", ds.gpa(s.id)),
                    String.format("%.0f%%", ds.attPct(s.id))
                });
            }

            // FIX: Use the stored quickStatsPanel field directly — no fragile getComponent() cast
            quickStatsPanel.removeAll();
            long overdue = ds.fees.stream().filter(Fee::overdue).count();
            long paid    = ds.fees.stream().filter(f -> "Paid".equals(f.status)).count();
            long inactive = ds.students.stream().filter(s -> !"Active".equals(s.status)).count();
            addStatRow(quickStatsPanel, "Grade Records",        String.valueOf(ds.grades.size()), CYAN);
            addStatRow(quickStatsPanel, "Attendance Records",   String.valueOf(ds.atts.size()),   GREEN);
            addStatRow(quickStatsPanel, "Overdue Fees",         String.valueOf(overdue),           RED);
            addStatRow(quickStatsPanel, "Fees Cleared",         String.valueOf(paid),              GREEN);
            addStatRow(quickStatsPanel, "Inactive / Graduated", String.valueOf(inactive),          AMBER);
            addStatRow(quickStatsPanel, "Total Fees Pending",
                    "Rs " + String.format("%.0f", ds.pendingFees()), PURPLE);
            quickStatsPanel.revalidate();
            quickStatsPanel.repaint();

            chartPanel.repaint();
        }
    }

    // ── STUDENT PANEL ─────────────────────────────────────────────
    static class StudentPanel extends JPanel {
        DefaultTableModel model; JTable table;
        JTextField searchF; JComboBox<String> courseF, statusF;
        List<Student> shown = new ArrayList<>();

        StudentPanel() {
            setBackground(BG2); setLayout(new BorderLayout(0, 0));
            searchF = mkField("Search by name, roll, email...");
            searchF.setPreferredSize(new Dimension(250, 36));
            courseF = mkCombo("All Courses", "BCA", "MCA", "B.Sc CS", "M.Sc CS", "B.Tech");
            statusF = mkCombo("All Status", "Active", "Inactive", "Graduated");

            Btn addBtn    = new Btn("+ Add Student",       ACCENT,                       TXT1, 7);
            Btn editBtn   = new Btn("✎ Edit",              new Color(6,  182, 212, 45),  CYAN,   7);
            Btn delBtn    = new Btn("⊗ Delete",            new Color(239, 68,  68, 45),  RED,    7);
            Btn viewBtn   = new Btn("◎ Profile",           new Color(167,139, 250, 45),  PURPLE, 7);
            Btn exportBtn = new Btn("↓ Export CSV",        new Color(34, 197,  94, 45),  GREEN,  7);

            JPanel tb = toolbar(mkLbl("Search:", FB, TXT2), searchF,
                    mkLbl("Course:", FB, TXT2), courseF,
                    mkLbl("Status:", FB, TXT2), statusF,
                    Box.createHorizontalStrut(6),
                    addBtn, editBtn, delBtn, viewBtn, exportBtn);

            String[] cols = {"Roll No","Full Name","Course","Batch","Gender","Status","GPA","Att%"};
            table = mkTable(cols); model = (DefaultTableModel) table.getModel();

            add(tb,            BorderLayout.NORTH);
            add(mkScroll(table), BorderLayout.CENTER);

            DocumentListener dl = new DocumentListener() {
                @Override public void insertUpdate (DocumentEvent e) { applyFilter(); }
                @Override public void removeUpdate (DocumentEvent e) { applyFilter(); }
                @Override public void changedUpdate(DocumentEvent e) { applyFilter(); }
            };
            searchF.getDocument().addDocumentListener(dl);
            courseF.addActionListener(e -> applyFilter());
            statusF.addActionListener(e -> applyFilter());

            addBtn.addActionListener(e -> new AddEditStudentDlg(null, this));
            editBtn.addActionListener(e -> {
                Student s = getSelected();
                if (s == null) { info("Select a student to edit."); return; }
                new AddEditStudentDlg(s, this);
            });
            delBtn.addActionListener(e -> {
                Student s = getSelected();
                if (s == null) { info("Select a student to delete."); return; }
                if (confirm("Delete student: " + s.name() + "?\n"
                        + "This will remove all associated grades, attendance, and fee records.")) {
                    DS.get().delStudent(s.id); refresh();
                }
            });
            viewBtn.addActionListener(e -> {
                Student s = getSelected();
                if (s == null) { info("Select a student."); return; }
                new StudentProfileDlg(s);
            });
            exportBtn.addActionListener(e -> exportCSV());
            refresh();
        }

        Student getSelected() {
            int r = table.getSelectedRow();
            return (r < 0 || r >= shown.size()) ? null : shown.get(r);
        }

        void applyFilter() {
            String q      = searchF.getText().trim().toLowerCase();
            String course = (String) courseF.getSelectedItem();
            String status = (String) statusF.getSelectedItem();
            // FIX: null-guard course and status selections
            if (course == null) course = "All Courses";
            if (status == null) status = "All Status";
            final String fc = course, fs = status;
            shown = DS.get().students.stream().filter(s -> {
                boolean mq = q.isEmpty()
                        || s.name().toLowerCase().contains(q)
                        || s.rollNo.toLowerCase().contains(q)
                        || s.email.toLowerCase().contains(q);
                boolean mc = fc.equals("All Courses") || s.course.equals(fc);
                boolean ms = fs.equals("All Status")  || s.status.equals(fs);
                return mq && mc && ms;
            }).collect(Collectors.toList());
            model.setRowCount(0);
            DS ds = DS.get();
            for (Student s : shown) {
                model.addRow(new Object[]{
                    s.rollNo, s.name(), s.course, s.batch, s.gender, s.status,
                    String.format("%.2f", ds.gpa(s.id)),
                    String.format("%.0f%%", ds.attPct(s.id))
                });
            }
        }

        void refresh() {
            // FIX: Preserve selected course; rebuild combo including dynamically added courses
            String sel = (String) courseF.getSelectedItem();
            List<String> courses = new ArrayList<>();
            courses.add("All Courses");
            DS.get().students.stream().map(s -> s.course).distinct().sorted()
                    .forEach(courses::add);
            // Add any preset options not in student data
            for (String preset : new String[]{"BCA","MCA","B.Sc CS","M.Sc CS","B.Tech"})
                if (!courses.contains(preset)) courses.add(preset);
            courseF.setModel(new DefaultComboBoxModel<>(courses.toArray(new String[0])));
            if (sel != null) courseF.setSelectedItem(sel);
            applyFilter();
        }

        void exportCSV() {
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File("students_export.csv"));
            if (fc.showSaveDialog(MF) != JFileChooser.APPROVE_OPTION) return;
            try (PrintWriter pw = new PrintWriter(fc.getSelectedFile())) {
                pw.println("Roll No,Name,Course,Batch,Gender,Status,Email,Phone,DOB,Admission Date,GPA,Att%,Parent Name");
                DS ds = DS.get();
                for (Student s : shown) {
                    pw.printf("%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%.2f,%.0f%%,%s%n",
                            s.rollNo, s.name(), s.course, s.batch, s.gender, s.status,
                            s.email, s.phone,
                            s.dob           != null ? DTF.format(s.dob)           : "",
                            s.admissionDate != null ? DTF.format(s.admissionDate) : "",
                            ds.gpa(s.id), ds.attPct(s.id), s.parentName);
                }
                JOptionPane.showMessageDialog(MF,
                        "Exported " + shown.size() + " students!", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) { warn("Export failed: " + ex.getMessage()); }
        }
    }

    static class AddEditStudentDlg extends JDialog {
        JTextField tfFN, tfLN, tfDob, tfEmail, tfPhone, tfBatch, tfSec, tfPN, tfPP, tfRoll;
        JTextArea tfAddr;
        JComboBox<String> cbGender, cbCourse, cbStatus;
        Student editing; StudentPanel panel;

        AddEditStudentDlg(Student s, StudentPanel panel) {
            super(MF, s == null ? "Add New Student" : "Edit Student", true);
            editing = s; this.panel = panel;
            setSize(720, 600); setLocationRelativeTo(MF);
            getContentPane().setBackground(BG3); setLayout(new BorderLayout(0, 0));

            JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 14));
            top.setBackground(BG3);
            top.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BDR));
            top.add(mkLbl(s == null ? "New Student Registration"
                    : "Edit: " + s.name(), FT, TXT1));

            JPanel form = new JPanel(new GridLayout(0, 1, 0, 12));
            form.setBackground(BG3);
            form.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));

            tfFN    = mkField("First name");
            tfLN    = mkField("Last name");
            tfDob   = mkField("dd/MM/yyyy");
            tfEmail = mkField("Email address");
            tfPhone = mkField("Mobile number");
            tfBatch = mkField("e.g. 2024-25");
            tfSec   = mkField("A / B / C");
            tfPN    = mkField("Parent/guardian name");
            tfPP    = mkField("Parent phone");
            tfRoll  = mkField("Auto-generated");
            tfAddr  = mkArea(2);
            tfAddr.setPreferredSize(new Dimension(0, 60));
            cbGender = mkCombo("Male", "Female", "Other");
            cbCourse = mkCombo("BCA","MCA","B.Sc CS","M.Sc CS","B.Tech","BBA");
            cbStatus = mkCombo("Active","Inactive","Graduated","Suspended");

            form.add(fieldRow("First Name *", tfFN,    "Last Name *", tfLN));
            form.add(fieldRow("Date of Birth", tfDob,  "Gender",      cbGender));
            form.add(fieldRow("Course *",      cbCourse,"Batch *",    tfBatch));
            form.add(fieldRow("Section",       tfSec,   "Roll No",    tfRoll));
            form.add(fieldRow("Email",         tfEmail, "Phone",      tfPhone));
            form.add(fieldRow("Parent Name",   tfPN,    "Parent Phone",tfPP));
            form.add(fieldRow("Status",        cbStatus, null,         null));
            JScrollPane addrScroll = new JScrollPane(tfAddr);
            addrScroll.setBorder(BorderFactory.createLineBorder(BDR));
            form.add(fieldRow("Address", addrScroll, null, null));

            if (s != null) {
                tfFN.setText(s.firstName); tfLN.setText(s.lastName);
                tfDob.setText(s.dob != null ? DF.format(s.dob) : "");
                tfEmail.setText(s.email); tfPhone.setText(s.phone);
                tfBatch.setText(s.batch); tfSec.setText(s.section);
                tfPN.setText(s.parentName); tfPP.setText(s.parentPhone);
                tfAddr.setText(s.address); tfRoll.setText(s.rollNo);
                cbGender.setSelectedItem(s.gender);
                cbCourse.setSelectedItem(s.course);
                cbStatus.setSelectedItem(s.status);
            }
            tfRoll.setEditable(false);

            JScrollPane sp = new JScrollPane(form);
            sp.setBackground(BG3); sp.getViewport().setBackground(BG3); sp.setBorder(null);

            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
            btnRow.setBackground(BG3);
            btnRow.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BDR));
            Btn save   = new Btn("  Save Student  ", ACCENT, TXT1, 7);
            Btn cancel = new Btn("  Cancel  ",       BG4,    TXT2, 7);
            btnRow.add(cancel); btnRow.add(save);

            add(top,    BorderLayout.NORTH);
            add(sp,     BorderLayout.CENTER);
            add(btnRow, BorderLayout.SOUTH);

            cancel.addActionListener(e -> dispose());
            save.addActionListener(e -> doSave());
            setVisible(true);
        }

        void doSave() {
            String fn = tfFN.getText().trim(), ln = tfLN.getText().trim();
            if (fn.isEmpty() || ln.isEmpty()) { warn("First and Last name are required."); return; }
            Date dob = null;
            String dobs = tfDob.getText().trim();
            if (!dobs.isEmpty()) {
                try { dob = DF.parse(dobs); }
                catch (ParseException ex) { warn("Invalid date format. Use dd/MM/yyyy."); return; }
            }
            DS ds = DS.get();
            if (editing == null) {
                String rn = ds.nextRoll((String) cbCourse.getSelectedItem());
                Student ns = new Student(rn, fn, ln,
                        (String) cbGender.getSelectedItem(), dob,
                        tfEmail.getText().trim(), tfPhone.getText().trim(),
                        tfAddr.getText().trim(),
                        (String) cbCourse.getSelectedItem(),
                        tfBatch.getText().trim(), tfSec.getText().trim(),
                        tfPN.getText().trim(), tfPP.getText().trim());
                ns.status = (String) cbStatus.getSelectedItem();
                ds.addStudent(ns);
            } else {
                editing.firstName   = fn;
                editing.lastName    = ln;
                editing.dob         = dob;
                editing.gender      = (String) cbGender.getSelectedItem();
                editing.email       = tfEmail.getText().trim();
                editing.phone       = tfPhone.getText().trim();
                editing.address     = tfAddr.getText().trim();
                editing.course      = (String) cbCourse.getSelectedItem();
                editing.batch       = tfBatch.getText().trim();
                editing.section     = tfSec.getText().trim();
                editing.parentName  = tfPN.getText().trim();
                editing.parentPhone = tfPP.getText().trim();
                editing.status      = (String) cbStatus.getSelectedItem();
                ds.save();
            }
            panel.refresh(); dispose();
        }
    }

    static class StudentProfileDlg extends JDialog {
        StudentProfileDlg(Student s) {
            super(MF, "Student Profile", true);
            setSize(540, 620); setLocationRelativeTo(MF);
            getContentPane().setBackground(BG3); setLayout(new BorderLayout(0, 0));

            JPanel hdr = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setPaint(new GradientPaint(0, 0, new Color(40, 35, 80),
                            getWidth(), getHeight(), BG3));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.dispose();
                }
            };
            hdr.setLayout(new BorderLayout(16, 0));
            hdr.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
            hdr.setPreferredSize(new Dimension(0, 130));

            JLabel av = mkLbl("◉", new Font("SansSerif", Font.PLAIN, 62), ACCENT);
            JPanel info = new JPanel(new GridLayout(0, 1, 0, 5));
            info.setOpaque(false);
            info.add(mkLbl(s.name(), FT, TXT1));
            info.add(mkLbl(s.rollNo + " · " + s.course + " (" + s.batch + ")", FB, TXT2));

            DS ds = DS.get();
            double gpa = ds.gpa(s.id);
            double att = ds.attPct(s.id);

            JPanel badges = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            badges.setOpaque(false);
            Color gpaCol = gpa >= 8 ? GREEN : gpa >= 6 ? CYAN : gpa >= 4 ? AMBER : RED;

            JLabel stBdg = new JLabel("  " + s.status + "  ") {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(statusColor(s.status));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.dispose(); super.paintComponent(g);
                }
            };
            stBdg.setFont(FS); stBdg.setForeground(Color.WHITE); stBdg.setOpaque(false);

            JLabel gpaBdg = new JLabel(String.format("  GPA: %.2f  ", gpa)) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(gpaCol);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.dispose(); super.paintComponent(g);
                }
            };
            gpaBdg.setFont(FS); gpaBdg.setForeground(Color.WHITE); gpaBdg.setOpaque(false);

            badges.add(stBdg); badges.add(gpaBdg);
            info.add(badges);
            hdr.add(av,   BorderLayout.WEST);
            hdr.add(info, BorderLayout.CENTER);

            JPanel grid = new JPanel(new GridLayout(0, 2, 0, 0));
            grid.setBackground(BG3);
            grid.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

            addRow(grid, "Gender",         s.gender);
            addRow(grid, "Section",        s.section.isEmpty()       ? "—" : s.section);
            addRow(grid, "Date of Birth",  s.dob != null             ? DTF.format(s.dob) : "—");
            addRow(grid, "Admission Date", s.admissionDate != null   ? DTF.format(s.admissionDate) : "—");
            addRow(grid, "Email",          s.email.isEmpty()         ? "—" : s.email);
            addRow(grid, "Phone",          s.phone.isEmpty()         ? "—" : s.phone);
            addRow(grid, "Parent Name",    s.parentName.isEmpty()    ? "—" : s.parentName);
            addRow(grid, "Parent Phone",   s.parentPhone.isEmpty()   ? "—" : s.parentPhone);
            addRow(grid, "Address",        s.address.isEmpty()       ? "—" : s.address);
            addRow(grid, "",               "");
            addRow(grid, "GPA",            String.format("%.2f / 10.00", gpa));
            addRow(grid, "Attendance",     String.format("%.1f%%", att));
            addRow(grid, "Grades Recorded",String.valueOf(ds.gradesOf(s.id).size()));
            double pendingAmt = ds.feesOf(s.id).stream()
                    .filter(f -> "Pending".equals(f.status)).mapToDouble(f -> f.amount).sum();
            addRow(grid, "Pending Fees",   "Rs " + String.format("%.0f", pendingAmt));

            JScrollPane sp = new JScrollPane(grid);
            sp.setBackground(BG3); sp.getViewport().setBackground(BG3); sp.setBorder(null);

            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
            btnRow.setBackground(BG3);
            btnRow.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BDR));
            Btn edit  = new Btn("Edit Student", ACCENT, TXT1, 7);
            Btn close = new Btn("Close",        BG4,    TXT2, 7);
            btnRow.add(close); btnRow.add(edit);

            add(hdr,    BorderLayout.NORTH);
            add(sp,     BorderLayout.CENTER);
            add(btnRow, BorderLayout.SOUTH);

            edit.addActionListener(e -> { dispose(); new AddEditStudentDlg(s, MF.studPanel); });
            close.addActionListener(e -> dispose());
            setVisible(true);
        }

        void addRow(JPanel p, String label, String value) {
            JLabel l = mkLbl(label, FS, TXT2);
            l.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BDR),
                    BorderFactory.createEmptyBorder(10, 2, 10, 0)));
            JLabel v = mkLbl(value, FB, TXT1);
            v.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BDR),
                    BorderFactory.createEmptyBorder(10, 12, 10, 0)));
            p.add(l); p.add(v);
        }
    }

    // ── SUBJECT PANEL ─────────────────────────────────────────────
    static class SubjectPanel extends JPanel {
        DefaultTableModel model; JTable table;

        SubjectPanel() {
            setBackground(BG2); setLayout(new BorderLayout(0, 0));
            Btn addBtn = new Btn("+ Add Subject", ACCENT, TXT1, 7);
            Btn delBtn = new Btn("⊗ Delete", new Color(239, 68, 68, 45), RED, 7);
            JPanel tb = toolbar(addBtn, delBtn,
                    mkLbl("   Manage course subjects and credits", FB, TXT2));
            String[] cols = {"Code","Subject Name","Type","Credits","Course"};
            table = mkTable(cols); model = (DefaultTableModel) table.getModel();
            add(tb,              BorderLayout.NORTH);
            add(mkScroll(table), BorderLayout.CENTER);

            addBtn.addActionListener(e -> new AddSubjectDlg(this));
            delBtn.addActionListener(e -> {
                int r = table.getSelectedRow();
                if (r < 0) { info("Select a subject."); return; }
                DS ds = DS.get();
                if (r < ds.subjects.size()
                        && confirm("Delete subject: " + ds.subjects.get(r).name + "?")) {
                    ds.delSubject(ds.subjects.get(r).id); refresh();
                }
            });
            refresh();
        }

        void refresh() {
            model.setRowCount(0);
            for (Subject s : DS.get().subjects)
                model.addRow(new Object[]{s.code, s.name, s.type, s.credits + " Credits", s.course});
        }
    }

    static class AddSubjectDlg extends JDialog {
        AddSubjectDlg(SubjectPanel panel) {
            super(MF, "Add Subject", true);
            setSize(480, 300); setLocationRelativeTo(MF);
            getContentPane().setBackground(BG3); setLayout(new BorderLayout(0, 0));

            JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 14));
            top.setBackground(BG3);
            top.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BDR));
            top.add(mkLbl("Add New Subject", FT, TXT1));

            JPanel form = new JPanel(new GridLayout(0, 1, 0, 12));
            form.setBackground(BG3);
            form.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

            JTextField tfCode = mkField("e.g. CS201");
            JTextField tfName = mkField("Full subject name");
            JTextField tfCred = mkField("e.g. 4");
            JComboBox<String> cbType   = mkCombo("Theory","Practical","Both");
            JComboBox<String> cbCourse = mkCombo("BCA","MCA","B.Sc CS","M.Sc CS","B.Tech");

            form.add(fieldRow("Subject Code *", tfCode,   "Subject Name *", tfName));
            form.add(fieldRow("Type",           cbType,   "Credits",        tfCred));
            form.add(fieldRow("Course",         cbCourse,  null,             null));

            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
            btnRow.setBackground(BG3);
            btnRow.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BDR));
            Btn save   = new Btn("Save",   ACCENT, TXT1, 7);
            Btn cancel = new Btn("Cancel", BG4,    TXT2, 7);
            btnRow.add(cancel); btnRow.add(save);

            add(top,    BorderLayout.NORTH);
            add(form,   BorderLayout.CENTER);
            add(btnRow, BorderLayout.SOUTH);

            cancel.addActionListener(e -> dispose());
            save.addActionListener(e -> {
                String code = tfCode.getText().trim(), name = tfName.getText().trim();
                if (code.isEmpty() || name.isEmpty()) { warn("Code and Name required."); return; }
                int cr = 4;
                try { cr = Integer.parseInt(tfCred.getText().trim()); } catch (Exception ex) { /* use default */ }
                DS.get().addSubject(new Subject(code, name,
                        (String) cbType.getSelectedItem(), cr,
                        (String) cbCourse.getSelectedItem()));
                panel.refresh(); dispose();
            });
            setVisible(true);
        }
    }

    // ── GRADE PANEL ───────────────────────────────────────────────
    static class GradePanel extends JPanel {
        DefaultTableModel model; JTable table;
        // FIX: Use typed JComboBox<Student> instead of raw JComboBox<Object>
        JComboBox<Student> cbStudent;
        JComboBox<String> cbSem;
        JLabel lblGPA, lblPass, lblFail;
        List<Grade> shownGrades = new ArrayList<>();

        GradePanel() {
            setBackground(BG2); setLayout(new BorderLayout(0, 0));
            cbStudent = new JComboBox<>();
            cbStudent.setBackground(BG4); cbStudent.setForeground(TXT1);
            cbStudent.setFont(FB); cbStudent.setPreferredSize(new Dimension(250, 36));
            // FIX: Add renderer so Student.toString() displays correctly
            cbStudent.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> l, Object v, int i,
                                                              boolean sel, boolean foc) {
                    super.getListCellRendererComponent(l, v, i, sel, foc);
                    setBackground(sel ? BG5 : BG4); setForeground(TXT1); setFont(FB);
                    setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8)); return this;
                }
            });
            cbSem = mkCombo("All Semesters","Sem 1","Sem 2","Sem 3","Sem 4","Sem 5","Sem 6");

            Btn addBtn = new Btn("+ Add Grade",    ACCENT,                      TXT1, 7);
            Btn delBtn = new Btn("⊗ Remove",       new Color(239, 68, 68, 45), RED,  7);
            lblGPA  = mkLbl("GPA: —",   FH, CYAN);
            lblPass = mkLbl("Passed: 0", FB, GREEN);
            lblFail = mkLbl("Failed: 0", FB, RED);

            JPanel tb = toolbar(
                    mkLbl("Student:", FB, TXT2), cbStudent,
                    mkLbl("Semester:", FB, TXT2), cbSem,
                    Box.createHorizontalStrut(8),
                    addBtn, delBtn,
                    Box.createHorizontalStrut(20),
                    lblGPA, Box.createHorizontalStrut(14),
                    lblPass, Box.createHorizontalStrut(14), lblFail);

            String[] cols = {"Subject Code","Subject Name","Theory","Practical",
                             "Total","Max","Pct","Grade","GP","Semester"};
            table = mkTable(cols); model = (DefaultTableModel) table.getModel();

            // Color grade column
            table.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable tb2, Object v,
                                                               boolean sel, boolean f, int r, int c) {
                    super.getTableCellRendererComponent(tb2, v, sel, f, r, c);
                    setForeground(gradeColor(String.valueOf(v))); setFont(FH);
                    setBackground(sel ? new Color(99, 102, 241, 50) : r % 2 == 0 ? BG3 : BG2);
                    setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
                    return this;
                }
            });

            add(tb,              BorderLayout.NORTH);
            add(mkScroll(table), BorderLayout.CENTER);

            cbStudent.addActionListener(e -> loadGrades());
            cbSem.addActionListener(e -> loadGrades());

            addBtn.addActionListener(e -> {
                Student sel = (Student) cbStudent.getSelectedItem();
                if (sel == null) { info("Select a student first."); return; }
                new AddGradeDlg(sel, this);
            });
            delBtn.addActionListener(e -> {
                int r = table.getSelectedRow();
                if (r < 0 || r >= shownGrades.size()) { info("Select a grade to remove."); return; }
                if (confirm("Remove this grade record?")) {
                    DS.get().delGrade(shownGrades.get(r).id); loadGrades();
                }
            });
            refresh();
        }

        void loadGrades() {
            model.setRowCount(0); shownGrades.clear();
            Student s = (Student) cbStudent.getSelectedItem();
            if (s == null) return;
            DS ds = DS.get();
            List<Grade> gs = ds.gradesOf(s.id);
            // FIX: Parse semester safely
            int sem = -1;
            String ss = (String) cbSem.getSelectedItem();
            if (ss != null && !ss.equals("All Semesters")) {
                try { sem = Integer.parseInt(ss.replace("Sem ", "").trim()); }
                catch (NumberFormatException ex) { /* stay at -1 = all */ }
            }
            final int fsem = sem;
            List<Grade> filtered = fsem < 0 ? gs
                    : gs.stream().filter(g -> g.semester == fsem).collect(Collectors.toList());
            long passed = 0, failed = 0; double gpaTot = 0;
            for (Grade g : filtered) {
                shownGrades.add(g);
                Optional<Subject> sub = ds.subjectOf(g.subjectId);
                model.addRow(new Object[]{
                    sub.map(x -> x.code).orElse("N/A"),
                    sub.map(x -> x.name).orElse("N/A"),
                    String.format("%.1f", g.theory),
                    String.format("%.1f", g.practical),
                    String.format("%.1f", g.total()),
                    String.format("%.0f", g.maxMarks),
                    String.format("%.1f%%", g.pct()),
                    g.letter(),
                    String.format("%.1f", g.gp()),
                    "Sem " + g.semester
                });
                if (g.passed()) passed++; else failed++;
                gpaTot += g.gp();
            }
            double gpa = filtered.isEmpty() ? 0 : gpaTot / filtered.size();
            lblGPA.setText(String.format("GPA: %.2f", gpa));
            lblPass.setText("Passed: " + passed);
            lblFail.setText("Failed: " + failed);
        }

        void refresh() {
            Student prev = (Student) cbStudent.getSelectedItem();
            cbStudent.removeAllItems();
            for (Student s : DS.get().students) cbStudent.addItem(s);
            if (prev != null) cbStudent.setSelectedItem(prev);
            loadGrades();
        }
    }

    static class AddGradeDlg extends JDialog {
        AddGradeDlg(Student s, GradePanel gradePanel) {
            super(MF, "Add / Update Grade  —  " + s.name(), true);
            setSize(460, 310); setLocationRelativeTo(MF);
            getContentPane().setBackground(BG3); setLayout(new BorderLayout(0, 0));

            JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 14));
            top.setBackground(BG3);
            top.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BDR));
            top.add(mkLbl("Enter Marks for: " + s.name(), FH, TXT1));

            JPanel form = new JPanel(new GridLayout(0, 1, 0, 12));
            form.setBackground(BG3);
            form.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

            List<Subject> subs = DS.get().subjects;
            JComboBox<Subject> cbSubj = new JComboBox<>(subs.toArray(new Subject[0]));
            cbSubj.setBackground(BG4); cbSubj.setForeground(TXT1); cbSubj.setFont(FB);
            cbSubj.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> l, Object v, int i,
                                                              boolean sel, boolean foc) {
                    super.getListCellRendererComponent(l, v, i, sel, foc);
                    setBackground(sel ? BG5 : BG4); setForeground(TXT1); setFont(FB);
                    setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8)); return this;
                }
            });
            JComboBox<String> cbSem2 = mkCombo("1","2","3","4","5","6");
            JTextField tfTh  = mkField("Theory marks");
            JTextField tfPr  = mkField("Practical (0 if theory only)");
            JTextField tfMax = mkField("Max total marks");

            form.add(fieldRow("Subject *",      cbSubj, "Semester", cbSem2));
            form.add(fieldRow("Theory Marks *", tfTh,   "Practical Marks", tfPr));
            form.add(fieldRow("Maximum Marks *",tfMax,   null,        null));

            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
            btnRow.setBackground(BG3);
            btnRow.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BDR));
            Btn save   = new Btn("Save Grade", ACCENT, TXT1, 7);
            Btn cancel = new Btn("Cancel",     BG4,    TXT2, 7);
            btnRow.add(cancel); btnRow.add(save);

            add(top,    BorderLayout.NORTH);
            add(form,   BorderLayout.CENTER);
            add(btnRow, BorderLayout.SOUTH);

            cancel.addActionListener(e -> dispose());
            save.addActionListener(e -> {
                try {
                    Subject sub = (Subject) cbSubj.getSelectedItem();
                    if (sub == null) { warn("Select a subject."); return; }
                    double th  = Double.parseDouble(tfTh.getText().trim());
                    double pr  = tfPr.getText().trim().isEmpty() ? 0
                               : Double.parseDouble(tfPr.getText().trim());
                    double mx  = Double.parseDouble(tfMax.getText().trim());
                    // FIX: Validate that theory alone doesn't exceed max, and total doesn't exceed max
                    if (th < 0 || pr < 0)     { warn("Marks cannot be negative!"); return; }
                    if (th > mx || th + pr > mx) { warn("Marks exceed maximum!"); return; }
                    int sem = Integer.parseInt((String) cbSem2.getSelectedItem());
                    DS.get().addGrade(new Grade(s.id, sub.id, th, pr, mx, sem));
                    gradePanel.loadGrades();
                    dispose();
                } catch (NumberFormatException ex) {
                    warn("Enter valid numeric values for marks.");
                }
            });
            setVisible(true);
        }
    }

    // ── ATTENDANCE PANEL ──────────────────────────────────────────
    static class AttendancePanel extends JPanel {
        DefaultTableModel model; JTable table;
        JSpinner datePicker; JComboBox<String> cbCourse;
        JComboBox<Subject> cbSubject;   // FIX: typed as JComboBox<Subject>
        List<Student> shownStudents = new ArrayList<>();

        AttendancePanel() {
            setBackground(BG2); setLayout(new BorderLayout(0, 0));
            SpinnerDateModel sdm = new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH);
            datePicker = new JSpinner(sdm);
            JSpinner.DateEditor de = new JSpinner.DateEditor(datePicker, "dd/MM/yyyy");
            datePicker.setEditor(de);
            de.getTextField().setBackground(BG4);
            de.getTextField().setForeground(TXT1);
            de.getTextField().setFont(FB);
            datePicker.setBackground(BG4); datePicker.setFont(FB);
            datePicker.setPreferredSize(new Dimension(140, 36));

            cbCourse  = mkCombo("All Courses","BCA","MCA","B.Sc CS");
            cbSubject = new JComboBox<>();
            cbSubject.setBackground(BG4); cbSubject.setForeground(TXT1);
            cbSubject.setFont(FB); cbSubject.setPreferredSize(new Dimension(210, 36));
            cbSubject.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> l, Object v, int i,
                                                              boolean sel, boolean foc) {
                    super.getListCellRendererComponent(l, v, i, sel, foc);
                    setBackground(sel ? BG5 : BG4); setForeground(TXT1); setFont(FB);
                    setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8)); return this;
                }
            });

            Btn loadBtn   = new Btn("Load Students",        ACCENT,                      TXT1,  7);
            Btn saveBtn   = new Btn("✓ Save Attendance",    GREEN,                        TXT1,  7);
            Btn reportBtn = new Btn("≡ View Report",        new Color(6,  182, 212, 45), CYAN,  7);
            Btn markAllP  = new Btn("Mark All Present",     new Color(34, 197,  94, 45), GREEN, 7);
            Btn markAllA  = new Btn("Mark All Absent",      new Color(239, 68,  68, 45), RED,   7);

            JPanel tb = toolbar(
                    mkLbl("Date:", FB, TXT2), datePicker,
                    mkLbl("Course:", FB, TXT2), cbCourse,
                    mkLbl("Subject:", FB, TXT2), cbSubject,
                    Box.createHorizontalStrut(6),
                    loadBtn, saveBtn,
                    Box.createHorizontalStrut(4),
                    markAllP, markAllA, reportBtn);

            String[] cols = {"Roll No","Student Name","Course","Section","Status"};
            table = mkTable(cols); model = (DefaultTableModel) table.getModel();

            // Make status column editable with a styled combo
            JComboBox<String> statusEditor = mkCombo("Present","Absent","Late","Leave");
            table.getColumnModel().getColumn(4).setCellEditor(new DefaultCellEditor(statusEditor));
            table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable tb2, Object v,
                                                               boolean sel, boolean f, int r, int c) {
                    super.getTableCellRendererComponent(tb2, v, sel, f, r, c);
                    setForeground(statusColor(String.valueOf(v))); setFont(FH);
                    setBackground(sel ? new Color(99, 102, 241, 50) : r % 2 == 0 ? BG3 : BG2);
                    setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
                    return this;
                }
            });
            table.putClientProperty("terminateEditOnFocusLost", true);

            add(tb,              BorderLayout.NORTH);
            add(mkScroll(table), BorderLayout.CENTER);

            cbCourse.addActionListener(e -> updateSubjects());
            loadBtn.addActionListener(e -> loadStudents());
            saveBtn.addActionListener(e -> saveAttendance());
            reportBtn.addActionListener(e -> showReport());
            markAllP.addActionListener(e -> markAll("Present"));
            markAllA.addActionListener(e -> markAll("Absent"));
            refresh();
        }

        void updateSubjects() {
            cbSubject.removeAllItems();
            String c = (String) cbCourse.getSelectedItem();
            if (c == null) return;
            DS.get().subjects.stream()
                    .filter(s -> c.equals("All Courses") || s.course.equals(c))
                    .forEach(cbSubject::addItem);
        }

        void loadStudents() {
            if (table.isEditing()) table.getCellEditor().stopCellEditing();
            model.setRowCount(0); shownStudents.clear();
            String c = (String) cbCourse.getSelectedItem();
            if (c == null) c = "All Courses";
            Date date = (Date) datePicker.getValue();
            String dateStr = DF.format(date);
            final String course = c;
            List<Student> stList = DS.get().students.stream()
                    .filter(s -> course.equals("All Courses") || s.course.equals(course))
                    .collect(Collectors.toList());
            // FIX: subjectId is used consistently between load and save
            Subject subObj = (Subject) cbSubject.getSelectedItem();
            String subId = subObj != null ? subObj.id : "";
            for (Student s : stList) {
                shownStudents.add(s);
                // Look up existing attendance for this date and subject
                String status = DS.get().atts.stream()
                        .filter(a -> a.studentId.equals(s.id)
                                && DF.format(a.date).equals(dateStr)
                                && (subId.isEmpty() || a.subjectId.equals(subId)))
                        .map(a -> a.status)
                        .findFirst()
                        .orElse("Present");
                model.addRow(new Object[]{
                    s.rollNo, s.name(), s.course,
                    s.section.isEmpty() ? "A" : s.section, status
                });
            }
            if (shownStudents.isEmpty()) info("No students found for selected course.");
        }

        void markAll(String status) {
            if (table.isEditing()) table.getCellEditor().stopCellEditing();
            for (int i = 0; i < model.getRowCount(); i++)
                model.setValueAt(status, i, 4);
        }

        void saveAttendance() {
            if (shownStudents.isEmpty()) { info("Load students first."); return; }
            if (table.isEditing()) table.getCellEditor().stopCellEditing();
            Date date = (Date) datePicker.getValue();
            Subject subObj = (Subject) cbSubject.getSelectedItem();
            String subId = subObj != null ? subObj.id : "";
            DS ds = DS.get(); int saved = 0;
            for (int i = 0; i < shownStudents.size() && i < model.getRowCount(); i++) {
                String status = (String) model.getValueAt(i, 4);
                if (status == null) status = "Present";
                ds.setAtt(shownStudents.get(i).id, subId, date, status);
                saved++;
            }
            JOptionPane.showMessageDialog(MF,
                    "Attendance saved for " + saved + " students on " + DF.format(date),
                    "Saved", JOptionPane.INFORMATION_MESSAGE);
        }

        void showReport() {
            JDialog dlg = new JDialog(MF, "Attendance Report — All Students", true);
            dlg.setSize(720, 540); dlg.setLocationRelativeTo(MF);
            dlg.getContentPane().setBackground(BG3); dlg.setLayout(new BorderLayout(0, 0));

            JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 14));
            top.setBackground(BG3);
            top.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BDR));
            top.add(mkLbl("Attendance Summary Report", FT, TXT1));

            String[] cols2 = {"Roll No","Student Name","Course","Total Records","Present","Absent","Late","Att %"};
            DefaultTableModel rm = new DefaultTableModel(cols2, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
            JTable rt = mkTable(cols2); rt.setModel(rm);

            // Color Att% column
            rt.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable tb2, Object v,
                                                               boolean sel, boolean f, int r, int c) {
                    super.getTableCellRendererComponent(tb2, v, sel, f, r, c);
                    double pct = 0;
                    try { pct = Double.parseDouble(String.valueOf(v).replace("%", "")); }
                    catch (Exception ex) { /* leave 0 */ }
                    setForeground(pct >= 75 ? GREEN : pct >= 60 ? AMBER : RED); setFont(FH);
                    setBackground(sel ? new Color(99, 102, 241, 50) : r % 2 == 0 ? BG3 : BG2);
                    setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14)); return this;
                }
            });

            DS ds = DS.get();
            for (Student s : ds.students) {
                List<AttRecord> as = ds.attsOf(s.id);
                long pres = as.stream().filter(a -> "Present".equals(a.status) || "Late".equals(a.status)).count();
                long abs  = as.stream().filter(a -> "Absent".equals(a.status)).count();
                long late = as.stream().filter(a -> "Late".equals(a.status)).count();
                double pct = as.isEmpty() ? 0 : (pres * 100.0) / as.size();
                rm.addRow(new Object[]{
                    s.rollNo, s.name(), s.course,
                    as.size(), pres, abs, late,
                    String.format("%.1f%%", pct)
                });
            }

            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
            btnRow.setBackground(BG3);
            btnRow.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BDR));
            Btn close = new Btn("Close", BG4, TXT2, 7);
            close.addActionListener(e -> dlg.dispose());
            btnRow.add(close);

            dlg.add(top,         BorderLayout.NORTH);
            dlg.add(mkScroll(rt),BorderLayout.CENTER);
            dlg.add(btnRow,      BorderLayout.SOUTH);
            dlg.setVisible(true);
        }

        void refresh() {
            String sel = (String) cbCourse.getSelectedItem();
            cbCourse.removeAllItems();
            cbCourse.addItem("All Courses");
            DS.get().students.stream().map(s -> s.course).distinct().sorted()
                    .forEach(cbCourse::addItem);
            // FIX: Restore selection after rebuilding combo
            if (sel != null) cbCourse.setSelectedItem(sel);
            updateSubjects();
        }
    }

    // ── FEE PANEL ─────────────────────────────────────────────────
    static class FeePanel extends JPanel {
        DefaultTableModel model; JTable table;
        JComboBox<Student> cbStudent;   // FIX: typed properly
        JComboBox<String> cbStatusF;
        JLabel lblTotal, lblPaid, lblPending;
        List<Fee> shownFees = new ArrayList<>();
        boolean showingAll = false;   // FIX: track whether we're in "all students" mode

        FeePanel() {
            setBackground(BG2); setLayout(new BorderLayout(0, 0));
            cbStudent = new JComboBox<>();
            cbStudent.setBackground(BG4); cbStudent.setForeground(TXT1);
            cbStudent.setFont(FB); cbStudent.setPreferredSize(new Dimension(250, 36));
            cbStudent.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> l, Object v, int i,
                                                              boolean sel, boolean foc) {
                    super.getListCellRendererComponent(l, v, i, sel, foc);
                    setBackground(sel ? BG5 : BG4); setForeground(TXT1); setFont(FB);
                    setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8)); return this;
                }
            });
            cbStatusF = mkCombo("All","Pending","Paid","Overdue");

            Btn addBtn  = new Btn("+ Add Fee",   ACCENT,                      TXT1,  7);
            Btn payBtn  = new Btn("✓ Mark Paid", GREEN,                        TXT1,  7);
            Btn delBtn  = new Btn("⊗ Delete",    new Color(239, 68, 68, 45),  RED,   7);
            Btn allBtn  = new Btn("All Students", new Color(148,163,184, 30), TXT1,  7);
            lblTotal   = mkLbl("Total: Rs 0",   FB, TXT2);
            lblPaid    = mkLbl("Paid: Rs 0",    FB, GREEN);
            lblPending = mkLbl("Pending: Rs 0", FB, AMBER);

            JPanel tb = toolbar(
                    mkLbl("Student:", FB, TXT2), cbStudent,
                    mkLbl("Status:", FB, TXT2), cbStatusF, allBtn,
                    Box.createHorizontalStrut(6),
                    addBtn, payBtn, delBtn,
                    Box.createHorizontalStrut(18),
                    lblTotal, Box.createHorizontalStrut(12),
                    lblPaid,  Box.createHorizontalStrut(12), lblPending);

            String[] cols = {"Receipt No","Student Name","Fee Type","Amount (Rs)",
                             "Due Date","Paid Date","Status"};
            table = mkTable(cols); model = (DefaultTableModel) table.getModel();

            // Color status column
            table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable tb2, Object v,
                                                               boolean sel, boolean f, int r, int c) {
                    super.getTableCellRendererComponent(tb2, v, sel, f, r, c);
                    setForeground(statusColor(String.valueOf(v))); setFont(FH);
                    setBackground(sel ? new Color(99, 102, 241, 50) : r % 2 == 0 ? BG3 : BG2);
                    setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14)); return this;
                }
            });

            add(tb,              BorderLayout.NORTH);
            add(mkScroll(table), BorderLayout.CENTER);

            // FIX: Only trigger loadFees when a real Student is selected (not during population)
            cbStudent.addActionListener(e -> {
                if (!showingAll && cbStudent.getSelectedItem() instanceof Student)
                    loadFees();
            });
            cbStatusF.addActionListener(e -> {
                if (showingAll) loadAllFees(); else loadFees();
            });
            // FIX: allBtn clears selection properly and shows all fees
            allBtn.addActionListener(e -> { showingAll = true; loadAllFees(); });
            addBtn.addActionListener(e -> {
                Student sel = (Student) cbStudent.getSelectedItem();
                new AddFeeDlg(sel instanceof Student ? sel : null, this);
            });
            payBtn.addActionListener(e -> {
                int r = table.getSelectedRow();
                if (r < 0 || r >= shownFees.size()) { info("Select a fee record."); return; }
                Fee f = shownFees.get(r);
                if ("Paid".equals(f.status)) { info("This fee is already paid."); return; }
                DS.get().payFee(f.id);
                if (showingAll) loadAllFees(); else loadFees();
            });
            delBtn.addActionListener(e -> {
                int r = table.getSelectedRow();
                if (r < 0 || r >= shownFees.size()) { info("Select a fee record."); return; }
                if (confirm("Delete this fee record?")) {
                    DS.get().delFee(shownFees.get(r).id);
                    if (showingAll) loadAllFees(); else loadFees();
                }
            });
            refresh();
        }

        void loadFees() {
            Student s = (Student) cbStudent.getSelectedItem();
            if (!(s instanceof Student)) { loadAllFees(); return; }
            String sf = (String) cbStatusF.getSelectedItem();
            if (sf == null) sf = "All";
            final String fsf = sf;
            List<Fee> fees = DS.get().feesOf(s.id).stream()
                    .filter(f -> fsf.equals("All")
                            || (fsf.equals("Overdue") ? f.overdue() : f.status.equals(fsf)))
                    .collect(Collectors.toList());
            populateTable(fees);
        }

        void loadAllFees() {
            showingAll = true;
            String sf = (String) cbStatusF.getSelectedItem();
            if (sf == null) sf = "All";
            final String fsf = sf;
            List<Fee> fees = DS.get().fees.stream()
                    .filter(f -> fsf.equals("All")
                            || (fsf.equals("Overdue") ? f.overdue() : f.status.equals(fsf)))
                    .collect(Collectors.toList());
            populateTable(fees);
        }

        void populateTable(List<Fee> fees) {
            model.setRowCount(0); shownFees.clear();
            DS ds = DS.get();
            double total = 0, paid = 0, pending = 0;
            for (Fee f : fees) {
                shownFees.add(f);
                String sname = ds.student(f.studentId).map(Student::name).orElse("Unknown");
                String displayStatus = f.overdue() ? "Overdue" : f.status;
                model.addRow(new Object[]{
                    f.receiptNo, sname, f.feeType,
                    String.format("%.0f", f.amount),
                    f.dueDate  != null ? DTF.format(f.dueDate)  : "-",
                    f.paidDate != null ? DTF.format(f.paidDate) : "-",
                    displayStatus
                });
                total += f.amount;
                if ("Paid".equals(f.status)) paid += f.amount; else pending += f.amount;
            }
            lblTotal.setText(String.format("Total: Rs %.0f", total));
            lblPaid.setText(String.format("Paid: Rs %.0f", paid));
            lblPending.setText(String.format("Pending: Rs %.0f", pending));
        }

        void refresh() {
            Student prev = (Student) cbStudent.getSelectedItem();
            cbStudent.removeAllItems();
            for (Student s : DS.get().students) cbStudent.addItem(s);
            if (prev != null) cbStudent.setSelectedItem(prev);
            // FIX: After refresh always show all fees so panel isn't blank
            loadAllFees();
        }
    }

    static class AddFeeDlg extends JDialog {
        AddFeeDlg(Student preselect, FeePanel feePanel) {
            super(MF, "Add Fee Record", true);
            setSize(480, 320); setLocationRelativeTo(MF);
            getContentPane().setBackground(BG3); setLayout(new BorderLayout(0, 0));

            JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 14));
            top.setBackground(BG3);
            top.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BDR));
            top.add(mkLbl("New Fee Record", FT, TXT1));

            JPanel form = new JPanel(new GridLayout(0, 1, 0, 12));
            form.setBackground(BG3);
            form.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

            JComboBox<Student> cbSt = new JComboBox<>(DS.get().students.toArray(new Student[0]));
            cbSt.setBackground(BG4); cbSt.setForeground(TXT1); cbSt.setFont(FB);
            cbSt.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> l, Object v, int i,
                                                              boolean sel, boolean foc) {
                    super.getListCellRendererComponent(l, v, i, sel, foc);
                    setBackground(sel ? BG5 : BG4); setForeground(TXT1); setFont(FB);
                    setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8)); return this;
                }
            });
            if (preselect != null) cbSt.setSelectedItem(preselect);

            JComboBox<String> cbType = mkCombo("Tuition Fee","Hostel Fee","Library Fee",
                    "Exam Fee","Lab Fee","Sports Fee","Transport Fee","Other");
            JTextField tfAmt = mkField("Amount in Rs");
            JTextField tfDue = mkField("dd/MM/yyyy");
            tfDue.setText(DF.format(new Date()));

            form.add(fieldRow("Student *",       cbSt,   null,      null));
            form.add(fieldRow("Fee Type *",      cbType, "Amount (Rs) *", tfAmt));
            form.add(fieldRow("Due Date",        tfDue,  null,      null));

            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
            btnRow.setBackground(BG3);
            btnRow.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BDR));
            Btn save   = new Btn("Add Fee", ACCENT, TXT1, 7);
            Btn cancel = new Btn("Cancel",  BG4,    TXT2, 7);
            btnRow.add(cancel); btnRow.add(save);

            add(top,    BorderLayout.NORTH);
            add(form,   BorderLayout.CENTER);
            add(btnRow, BorderLayout.SOUTH);

            cancel.addActionListener(e -> dispose());
            save.addActionListener(e -> {
                Student s = (Student) cbSt.getSelectedItem();
                if (s == null) { warn("Select a student."); return; }
                try {
                    double amt = Double.parseDouble(tfAmt.getText().trim());
                    if (amt <= 0) { warn("Amount must be greater than zero."); return; }
                    Date due = new Date();
                    String dueStr = tfDue.getText().trim();
                    if (!dueStr.isEmpty()) due = DF.parse(dueStr);
                    DS.get().addFee(new Fee(s.id, (String) cbType.getSelectedItem(), amt, due));
                    feePanel.refresh();
                    dispose();
                } catch (NumberFormatException ex) {
                    warn("Enter a valid numeric amount.");
                } catch (ParseException ex) {
                    warn("Invalid date format. Use dd/MM/yyyy.");
                }
            });
            setVisible(true);
        }
    }

    // ── REPORT PANEL ──────────────────────────────────────────────
    static class ReportPanel extends JPanel {
        JTextArea textArea; JComboBox<String> cbType;
        // FIX: Track whether we've done the initial generate
        boolean initialised = false;

        ReportPanel() {
            setBackground(BG2); setLayout(new BorderLayout(0, 0));
            cbType = mkCombo(
                    "Student List Report",
                    "Grade Summary Report",
                    "Attendance Report",
                    "Fee Collection Report",
                    "Defaulter List (Low Attendance)",
                    "Academic Performance Report",
                    "Course-wise Statistics");
            cbType.setPreferredSize(new Dimension(260, 36));

            Btn genBtn = new Btn("▶ Generate Report", ACCENT,                     TXT1, 7);
            Btn csvBtn = new Btn("↓ Export CSV",       new Color(34, 197, 94, 45), GREEN, 7);
            Btn clrBtn = new Btn("Clear",              new Color(148,163,184, 30), TXT1, 7);

            JPanel tb = toolbar(mkLbl("Report Type:", FB, TXT2), cbType,
                    Box.createHorizontalStrut(6), genBtn, csvBtn, clrBtn);

            textArea = new JTextArea();
            textArea.setBackground(BG1); textArea.setForeground(TXT1);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            textArea.setEditable(false); textArea.setLineWrap(false);
            textArea.setCaretColor(TXT1);
            textArea.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

            JScrollPane sp = new JScrollPane(textArea);
            sp.setBorder(BorderFactory.createLineBorder(BDR));
            sp.getViewport().setBackground(BG1); sp.setBackground(BG1);
            sp.getVerticalScrollBar().setBackground(BG3);

            add(tb, BorderLayout.NORTH);
            add(sp, BorderLayout.CENTER);

            genBtn.addActionListener(e -> generateReport());
            csvBtn.addActionListener(e -> exportReport());
            // FIX: Clear also resets initialised flag so next refresh auto-generates
            clrBtn.addActionListener(e -> { textArea.setText(""); initialised = false; });
        }

        void generateReport() {
            String type = (String) cbType.getSelectedItem();
            DS ds = DS.get();
            StringBuilder sb = new StringBuilder();
            String line  = "=".repeat(90);
            String dline = "-".repeat(90);
            String ts = new SimpleDateFormat("dd MMM yyyy HH:mm:ss").format(new Date());

            sb.append(line).append("\n");
            sb.append("  STUDENT MANAGEMENT SYSTEM — ").append(type.toUpperCase()).append("\n");
            sb.append("  Generated: ").append(ts)
              .append("  |  Total Students: ").append(ds.total()).append("\n");
            sb.append(line).append("\n\n");

            if (type == null) type = "Student List Report";

            switch (type) {
                case "Student List Report": {
                    sb.append(String.format("%-12s %-22s %-10s %-10s %-8s %-8s %-8s %-8s%n",
                            "Roll No","Name","Course","Batch","Gender","Status","GPA","Att%"));
                    sb.append(dline).append("\n");
                    for (Student s : ds.students) {
                        sb.append(String.format("%-12s %-22s %-10s %-10s %-8s %-8s %-8.2f %-8.1f%%%n",
                                s.rollNo, s.name(), s.course, s.batch, s.gender, s.status,
                                ds.gpa(s.id), ds.attPct(s.id)));
                    }
                    sb.append(dline).append("\n");
                    sb.append(String.format(
                            "TOTAL: %d students | Active: %d | Inactive: %d | Graduated: %d%n",
                            ds.students.size(),
                            ds.students.stream().filter(s -> "Active".equals(s.status)).count(),
                            ds.students.stream().filter(s -> "Inactive".equals(s.status)).count(),
                            ds.students.stream().filter(s -> "Graduated".equals(s.status)).count()));
                    break;
                }
                case "Grade Summary Report": {
                    sb.append(String.format("%-12s %-22s %-10s %-8s %-8s %-6s %-6s%n",
                            "Roll No","Name","Course","GPA","Grades","Passed","Failed"));
                    sb.append(dline).append("\n");
                    for (Student s : ds.students) {
                        List<Grade> gs = ds.gradesOf(s.id);
                        long p = gs.stream().filter(Grade::passed).count();
                        long f = gs.size() - p;
                        sb.append(String.format("%-12s %-22s %-10s %-8.2f %-8d %-6d %-6d%n",
                                s.rollNo, s.name(), s.course, ds.gpa(s.id), gs.size(), p, f));
                    }
                    sb.append(dline).append("\n");
                    sb.append(String.format("Overall Pass Rate: %.1f%%  |  Total Grades Recorded: %d%n",
                            ds.passRate(), ds.grades.size()));
                    break;
                }
                case "Attendance Report": {
                    sb.append(String.format("%-12s %-22s %-10s %-8s %-8s %-8s %-8s%n",
                            "Roll No","Name","Course","Total","Present","Absent","Att%"));
                    sb.append(dline).append("\n");
                    for (Student s : ds.students) {
                        List<AttRecord> as = ds.attsOf(s.id);
                        long pres = as.stream()
                                .filter(a -> "Present".equals(a.status) || "Late".equals(a.status))
                                .count();
                        long abs  = as.stream().filter(a -> "Absent".equals(a.status)).count();
                        double pct = as.isEmpty() ? 0 : (pres * 100.0) / as.size();
                        String flag = pct < 75 ? " *** LOW ***" : "";
                        sb.append(String.format("%-12s %-22s %-10s %-8d %-8d %-8d %-8.1f%%%s%n",
                                s.rollNo, s.name(), s.course, as.size(), pres, abs, pct, flag));
                    }
                    break;
                }
                case "Fee Collection Report": {
                    sb.append(String.format("%-12s %-22s %-18s %-12s %-10s %-10s%n",
                            "Receipt","Student","Fee Type","Amount","Due Date","Status"));
                    sb.append(dline).append("\n");
                    double totalAmt = 0, paidAmt = 0, pendAmt = 0;
                    for (Fee f : ds.fees) {
                        String sname = ds.student(f.studentId).map(Student::name).orElse("Unknown");
                        String st = f.overdue() ? "OVERDUE" : f.status;
                        sb.append(String.format("%-12s %-22s %-18s %-12.0f %-10s %-10s%n",
                                f.receiptNo, sname, f.feeType, f.amount,
                                f.dueDate != null ? DTF.format(f.dueDate) : "-", st));
                        totalAmt += f.amount;
                        if ("Paid".equals(f.status)) paidAmt += f.amount; else pendAmt += f.amount;
                    }
                    sb.append(dline).append("\n");
                    sb.append(String.format(
                            "Total Fees: Rs %.0f  |  Collected: Rs %.0f  |  Pending: Rs %.0f%n",
                            totalAmt, paidAmt, pendAmt));
                    break;
                }
                case "Defaulter List (Low Attendance)": {
                    sb.append("Students with attendance below 75%:\n\n");
                    sb.append(String.format("%-12s %-22s %-10s %-10s %-10s%n",
                            "Roll No","Name","Course","Att%","Records"));
                    sb.append(dline).append("\n");
                    ds.students.stream().filter(s -> ds.attPct(s.id) < 75).forEach(s ->
                        sb.append(String.format("%-12s %-22s %-10s %-10.1f%% %-10d%n",
                                s.rollNo, s.name(), s.course,
                                ds.attPct(s.id), ds.attsOf(s.id).size()))
                    );
                    break;
                }
                case "Academic Performance Report": {
                    sb.append("Top Performers by GPA:\n\n");
                    sb.append(String.format("%-5s %-12s %-22s %-10s %-8s%n",
                            "Rank","Roll No","Name","Course","GPA"));
                    sb.append(dline).append("\n");
                    // FIX: Use an int array instead of anonymous class field to avoid lambda capture issue
                    int[] rank = {1};
                    ds.students.stream()
                            .filter(s -> ds.gpa(s.id) > 0)
                            .sorted((a, b) -> Double.compare(ds.gpa(b.id), ds.gpa(a.id)))
                            .limit(20)
                            .forEach(s -> sb.append(String.format("%-5d %-12s %-22s %-10s %-8.2f%n",
                                    rank[0]++, s.rollNo, s.name(), s.course, ds.gpa(s.id))));
                    break;
                }
                case "Course-wise Statistics": {
                    Map<String, List<Student>> byCourse = ds.students.stream()
                            .collect(Collectors.groupingBy(s -> s.course));
                    for (Map.Entry<String, List<Student>> entry : new TreeMap<>(byCourse).entrySet()) {
                        String course = entry.getKey();
                        List<Student> stList = entry.getValue();
                        long active  = stList.stream().filter(s -> "Active".equals(s.status)).count();
                        double avgGpa = stList.stream().mapToDouble(s -> ds.gpa(s.id)).average().orElse(0);
                        double avgAtt = stList.stream().mapToDouble(s -> ds.attPct(s.id)).average().orElse(0);
                        long subjects = ds.subjects.stream().filter(sub -> sub.course.equals(course)).count();
                        sb.append("Course: ").append(course).append("\n");
                        sb.append(String.format("  Total Students : %d  |  Active: %d%n", stList.size(), active));
                        sb.append(String.format("  Average GPA    : %.2f%n", avgGpa));
                        sb.append(String.format("  Avg Attendance : %.1f%%%n", avgAtt));
                        sb.append(String.format("  Subjects       : %d%n", subjects));
                        sb.append(dline).append("\n");
                    }
                    break;
                }
                default:
                    sb.append("Unknown report type.\n");
            }

            sb.append("\n").append(line).append("\n");
            sb.append("  END OF REPORT  —  Generated by Student Management System\n");
            sb.append(line).append("\n");
            textArea.setText(sb.toString());
            textArea.setCaretPosition(0);
            initialised = true;
        }

        void exportReport() {
            String text = textArea.getText();
            if (text.trim().isEmpty()) { info("Generate a report first."); return; }
            JFileChooser fc = new JFileChooser();
            String rtype = ((String) cbType.getSelectedItem())
                    .replaceAll("[^a-zA-Z0-9]", "_").toLowerCase();
            fc.setSelectedFile(new File(rtype + ".txt"));
            if (fc.showSaveDialog(MF) != JFileChooser.APPROVE_OPTION) return;
            try (PrintWriter pw = new PrintWriter(fc.getSelectedFile())) {
                pw.print(text);
                JOptionPane.showMessageDialog(MF,
                        "Report exported successfully!", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) { warn("Export failed: " + ex.getMessage()); }
        }

        // FIX: Only auto-generate once; subsequent calls to refresh() just re-generate with fresh data
        void refresh() {
            if (!initialised) generateReport();
        }
    }

    // ── MAIN ──────────────────────────────────────────────────────
    public static void main(String[] args) {
        // Dark theme UIManager defaults
        UIManager.put("OptionPane.background",        BG2);
        UIManager.put("Panel.background",              BG2);
        UIManager.put("OptionPane.messageForeground",  TXT1);
        UIManager.put("Button.background",             ACCENT);
        UIManager.put("Button.foreground",             TXT1);
        UIManager.put("Button.font",                   FB);
        UIManager.put("ComboBox.background",           BG4);
        UIManager.put("ComboBox.foreground",           TXT1);
        UIManager.put("ComboBox.selectionBackground",  BG5);
        UIManager.put("ComboBox.selectionForeground",  TXT1);
        UIManager.put("TextField.background",          BG4);
        UIManager.put("TextField.foreground",          TXT1);
        UIManager.put("TextField.caretForeground",     TXT1);
        UIManager.put("TextArea.background",           BG4);
        UIManager.put("TextArea.foreground",           TXT1);
        UIManager.put("ScrollPane.background",         BG2);
        UIManager.put("ScrollBar.background",          BG3);
        UIManager.put("ScrollBar.thumb",               BG5);
        UIManager.put("ScrollBar.thumbHighlight",      ACCENT);
        UIManager.put("Separator.foreground",          BDR);
        UIManager.put("Spinner.background",            BG4);
        UIManager.put("Spinner.foreground",            TXT1);
        UIManager.put("FormattedTextField.background", BG4);
        UIManager.put("FormattedTextField.foreground", TXT1);
        UIManager.put("ToolTip.background",            BG3);
        UIManager.put("ToolTip.foreground",            TXT1);
        UIManager.put("FileChooser.background",        BG2);
        UIManager.put("FileChooser.foreground",        TXT1);

        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ex) { ex.printStackTrace(); }

        // Re-apply after LAF (LAF resets UIManager defaults)
        UIManager.put("OptionPane.background",       BG2);
        UIManager.put("Panel.background",             BG2);
        UIManager.put("OptionPane.messageForeground", TXT1);

        SwingUtilities.invokeLater(() -> {
            JWindow splash = new JWindow();
            splash.setSize(400, 200); splash.setLocationRelativeTo(null);
            JPanel sp = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setPaint(new GradientPaint(0, 0, BG1,
                            getWidth(), getHeight(), new Color(20, 18, 55)));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(99, 102, 241, 25));
                    g2.fillOval(-50, -50, 220, 220);
                    g2.dispose();
                }
            };
            sp.setLayout(new GridBagLayout());
            JPanel inner = new JPanel(new GridLayout(0, 1, 0, 8));
            inner.setOpaque(false);
            JLabel ico = mkLbl("◉", new Font("SansSerif", Font.PLAIN, 52), ACCENT);
            ico.setHorizontalAlignment(SwingConstants.CENTER);
            JLabel t  = mkLbl("Student Management System",
                    new Font(FT.getFamily(), Font.BOLD, 18), TXT1);
            t.setHorizontalAlignment(SwingConstants.CENTER);
            JLabel s2 = mkLbl("Loading, please wait...", FS, TXT2);
            s2.setHorizontalAlignment(SwingConstants.CENTER);
            inner.add(ico); inner.add(t); inner.add(s2);
            sp.add(inner);
            splash.setContentPane(sp);
            splash.setVisible(true);

            javax.swing.Timer timer = new javax.swing.Timer(1400, e -> {
                splash.dispose();
                new LoginFrame().setVisible(true);
            });
            timer.setRepeats(false);
            timer.start();
        });
    }
}