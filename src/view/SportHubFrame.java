package view;

import controller.SportController;
import model.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.border.CompoundBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public final class SportHubFrame extends JFrame {
    private static final Color NAVY=new Color(17,32,49), TEAL=new Color(0,117,105),
        BG=new Color(244,247,250), INK=new Color(26,43,61), MUTED=new Color(93,110,129),
        LINE=new Color(220,228,235), WHITE=Color.WHITE, SOFT=new Color(229,246,240);
    private static final Font BODY=new Font(Font.SANS_SERIF,Font.PLAIN,13);
    private static final Font SMALL=BODY.deriveFont(12f);
    private JPanel screen, navigation;
    private int currentPage;
    private String[] pageNames;
    private final SportController controller;
    private Account user;
    private final DateTimeFormatter dateTime=DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    public SportHubFrame(SportController controller){
        super("UTeM SportHub");
        this.controller=controller;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        installTheme();
        setMinimumSize(new Dimension(1040,620));setSize(1220,760);setLocationRelativeTo(null);
        showLogin();
    }
    private void installTheme(){
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch(Exception ignored){}
        for(String key:new String[]{"Label.font","Button.font","TextField.font","PasswordField.font",
            "CheckBox.font","ComboBox.font","Table.font","TableHeader.font","OptionPane.messageFont"})
            UIManager.put(key,BODY);
        UIManager.put("Label.foreground",INK);
        UIManager.put("Panel.background",BG);
        UIManager.put("OptionPane.background",BG);
        UIManager.put("TextField.background",WHITE);
        UIManager.put("PasswordField.background",WHITE);
        UIManager.put("TextField.foreground",INK);
        UIManager.put("PasswordField.foreground",INK);
        UIManager.put("TextField.border",new CompoundBorder(new LineBorder(LINE),new EmptyBorder(8,10,8,10)));
        UIManager.put("PasswordField.border",new CompoundBorder(new LineBorder(LINE),new EmptyBorder(8,10,8,10)));
        SwingUtilities.updateComponentTreeUI(this);
    }
    private JPanel panel(LayoutManager layout){ JPanel p=new JPanel(layout);p.setBackground(BG);return p; }
    private JLabel label(String text,Color color,Font font){
        JLabel l=new JLabel(text);l.setForeground(color);l.setFont(font);return l;
    }
    private static class ModernButton extends JButton {
        private final Color normal,hover,foreground;
        ModernButton(String text,Color normal,Color hover,Color foreground){
            super(text);this.normal=normal;this.hover=hover;this.foreground=foreground;
            setFont(BODY.deriveFont(Font.BOLD));setForeground(foreground);
            setBorder(new EmptyBorder(9,13,9,13));setContentAreaFilled(false);
            setFocusPainted(false);setOpaque(false);setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        @Override protected void paintComponent(Graphics g){
            Graphics2D p=(Graphics2D)g.create();
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            p.setColor(getModel().isPressed()||getModel().isRollover()?hover:normal);
            p.fillRoundRect(0,0,getWidth(),getHeight(),12,12);
            if(isFocusOwner()){
                p.setColor(foreground);p.setStroke(new BasicStroke(1.5f));
                p.drawRoundRect(2,2,getWidth()-5,getHeight()-5,10,10);
            }
            p.dispose();super.paintComponent(g);
        }
    }
    private JButton button(String caption,Runnable action){
        boolean primary=caption.equals("Sign in")||caption.equals("Add")||caption.equals("Book selected");
        boolean danger=caption.equals("Cancel booking");
        Color bg=primary?TEAL:danger?new Color(254,235,235):new Color(230,236,242);
        Color hover=primary?new Color(0,93,85):danger?new Color(250,214,214):new Color(212,224,233);
        JButton b=new ModernButton(caption,bg,hover,primary?WHITE:danger?new Color(160,43,47):INK);
        b.addActionListener(e->run(action));return b;
    }
    private void run(Runnable action){try{action.run();}catch(RuntimeException ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"SportHub",JOptionPane.WARNING_MESSAGE);}}
    private void note(String message){JOptionPane.showMessageDialog(this,message,"SportHub",JOptionPane.INFORMATION_MESSAGE);}
    private boolean confirm(String message){return JOptionPane.showConfirmDialog(this,message,"Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;}
    private JLabel title(String text,int size){JLabel l=new JLabel(text);l.setFont(new Font(Font.SANS_SERIF,Font.BOLD,size));l.setForeground(INK);return l;}
    private JPanel fields(Object... entries){
        JPanel form=new JPanel(new GridLayout(0,2,10,9));
        for(int i=0;i<entries.length;i+=2){form.add(new JLabel(entries[i].toString()));form.add((Component)entries[i+1]);}
        return form;
    }
    private boolean form(String caption,JPanel form){return JOptionPane.showConfirmDialog(this,form,caption,JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION;}
    private void root(JPanel p){setContentPane(p);revalidate();repaint();}
    private void showLogin(){
        user=null;
        JPanel outer=new JPanel(new GridLayout(1,2));
        JPanel hero=new JPanel(new GridBagLayout());hero.setBackground(NAVY);
        JPanel intro=new JPanel();intro.setOpaque(false);intro.setLayout(new BoxLayout(intro,BoxLayout.Y_AXIS));
        intro.setBorder(new EmptyBorder(35,42,35,42));
        JLabel brand=label("UTeM SportHub",WHITE,BODY.deriveFont(Font.BOLD,36f));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);intro.add(brand);
        intro.add(Box.createVerticalStrut(18));
        JLabel headline=label("<html>Find your court.<br>Make time to play.</html>",new Color(164,233,215),BODY.deriveFont(Font.BOLD,29f));
        headline.setAlignmentX(Component.LEFT_ALIGNMENT);intro.add(headline);
        intro.add(Box.createVerticalStrut(18));
        JLabel info=label("<html>Browse facilities, reserve a sports slot<br>and manage your bookings in one place.</html>",new Color(190,206,220),BODY.deriveFont(15f));
        info.setAlignmentX(Component.LEFT_ALIGNMENT);intro.add(info);
        hero.add(intro);outer.add(hero);

        JPanel right=panel(new GridBagLayout());
        JPanel card=new JPanel();card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));card.setBackground(WHITE);
        card.setBorder(new CompoundBorder(new LineBorder(LINE),new EmptyBorder(30,35,30,35)));
        JLabel heading=title("Welcome back",29);heading.setAlignmentX(Component.LEFT_ALIGNMENT);card.add(heading);
        JLabel subtitle=label("Sign in to your SportHub account.",MUTED,BODY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);card.add(Box.createVerticalStrut(8));card.add(subtitle);
        card.add(Box.createVerticalStrut(24));
        JTextField id=new JTextField(23);JPasswordField password=new JPasswordField(23);
        addLoginField(card,"Student ID / Admin",id);
        card.add(Box.createVerticalStrut(14));
        addLoginField(card,"Password",password);
        card.add(Box.createVerticalStrut(20));
        JButton signIn=button("Sign in",()->{
            char[] chars=password.getPassword();
            try{user=controller.login(id.getText(),chars);showDashboard();}
            finally{Arrays.fill(chars,'\0');password.setText("");}
        });
        signIn.setAlignmentX(Component.LEFT_ALIGNMENT);signIn.setMaximumSize(new Dimension(Integer.MAX_VALUE,42));card.add(signIn);
        card.add(Box.createVerticalStrut(8));
        JButton register=button("Register student",this::register);
        register.setAlignmentX(Component.LEFT_ALIGNMENT);register.setMaximumSize(new Dimension(Integer.MAX_VALUE,42));card.add(register);
        card.add(Box.createVerticalStrut(18));
        JLabel demo = label(
        	    "<html><b>Demo access</b><br>"
        	    + "Student: DEMO001 / Student123!<br>"
        	    + "Admin: admin / Admin123!<br><br>"
        	    + "Database-connected sports facility booking system.</html>",
        	    MUTED, SMALL
        	);

        	demo.setAlignmentX(Component.LEFT_ALIGNMENT);
        	card.add(demo);
        right.add(card);outer.add(right);root(outer);getRootPane().setDefaultButton(signIn);
    }
    private void addLoginField(JPanel card,String caption,JTextField field){
        JLabel l=label(caption,INK,BODY.deriveFont(Font.BOLD));l.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));
        card.add(l);card.add(Box.createVerticalStrut(6));card.add(field);
    }
    private void register(){
        JTextField id=new JTextField(),name=new JTextField();JPasswordField password=new JPasswordField(),repeat=new JPasswordField();
        if(!form("Student registration",fields("Student ID",id,"Full name",name,"Password (min. 8 characters)",password,"Confirm password",repeat)))return;
        char[] p=password.getPassword(),r=repeat.getPassword();
        try{
            if(!Arrays.equals(p,r))throw new IllegalArgumentException("Passwords do not match.");
            controller.register(id.getText(),name.getText(),p);note("Registered successfully. You may sign in.");
        }finally{Arrays.fill(p,'\0');Arrays.fill(r,'\0');}
    }
    private boolean admin(){return user.role()==Account.Role.ADMIN;}
    private void showDashboard(){
        JPanel outer=panel(new BorderLayout());
        JPanel side=new JPanel(new BorderLayout());side.setBackground(NAVY);
        side.setPreferredSize(new Dimension(202,0));side.setBorder(new EmptyBorder(24,14,18,14));
        JPanel brand=new JPanel();brand.setOpaque(false);brand.setLayout(new BoxLayout(brand,BoxLayout.Y_AXIS));
        JLabel logo=label("UTeM",new Color(149,225,207),BODY.deriveFont(Font.BOLD,13f));logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel name=label("SportHub",WHITE,BODY.deriveFont(Font.BOLD,26f));name.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.add(logo);brand.add(name);brand.add(Box.createVerticalStrut(28));
        side.add(brand,BorderLayout.NORTH);
        navigation=new JPanel();navigation.setOpaque(false);navigation.setLayout(new BoxLayout(navigation,BoxLayout.Y_AXIS));
        side.add(navigation,BorderLayout.CENTER);
        JPanel bottom=new JPanel();bottom.setOpaque(false);bottom.setLayout(new BoxLayout(bottom,BoxLayout.Y_AXIS));
        JLabel identity=label(user.name(),WHITE,BODY.deriveFont(Font.BOLD));identity.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.add(identity);
        JLabel role=label(admin()?"Administrator":"Student account",new Color(170,190,207),SMALL);role.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.add(Box.createVerticalStrut(4));bottom.add(role);bottom.add(Box.createVerticalStrut(15));
        JButton logout=new ModernButton("Log out",new Color(43,64,84),new Color(62,85,107),WHITE);
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);logout.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));
        logout.addActionListener(e->showLogin());bottom.add(logout);side.add(bottom,BorderLayout.SOUTH);
        outer.add(side,BorderLayout.WEST);
        JPanel work=panel(new BorderLayout());
        screen=panel(new BorderLayout());work.add(screen,BorderLayout.CENTER);
        JLabel footer=label("UTeM SportHub • MySQL Database • Permanent Data Storage",MUTED,SMALL);
        footer.setBorder(new EmptyBorder(8,25,14,15));work.add(footer,BorderLayout.SOUTH);
        outer.add(work,BorderLayout.CENTER);
        pageNames=admin()?new String[]{"Overview","Facilities","Time slots","Bookings","Students"}:
            new String[]{"Find a slot","My bookings"};
        currentPage=0;renderPage(0);
        root(outer);getRootPane().setDefaultButton(null);
        
    }
    private void renderPage(int index){
        currentPage=index;navigation.removeAll();
        JLabel menu=label(admin()?"ADMIN WORKSPACE":"STUDENT WORKSPACE",new Color(155,178,196),SMALL.deriveFont(Font.BOLD));
        menu.setAlignmentX(Component.LEFT_ALIGNMENT);navigation.add(menu);navigation.add(Box.createVerticalStrut(12));
        for(int i=0;i<pageNames.length;i++){
            final int selected=i;
            JButton b=new ModernButton(pageNames[i],i==index?TEAL:NAVY,new Color(43,64,84),WHITE);
            b.setHorizontalAlignment(SwingConstants.LEFT);b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE,42));b.addActionListener(e->run(()->renderPage(selected)));
            navigation.add(b);navigation.add(Box.createVerticalStrut(6));
        }
        JPanel content;
        if(admin()) content=switch(index){
            case 0->overview();case 1->facilityPage();case 2->adminSlotPage();case 3->bookingPage();default->studentsPage();
        };else content=index==0?studentSlotPage():bookingPage();
        screen.removeAll();screen.add(content,BorderLayout.CENTER);
        screen.revalidate();screen.repaint();navigation.revalidate();navigation.repaint();
    }
    private void refresh(){renderPage(currentPage);}
    private JTable table(String... headers){
        JTable t=new JTable(new DefaultTableModel(headers,0){@Override public boolean isCellEditable(int r,int c){return false;}}){
            @Override protected void paintComponent(Graphics g){
                super.paintComponent(g);
                if(getRowCount()==0){
                    Graphics2D p=(Graphics2D)g.create();
                    p.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    p.setFont(BODY.deriveFont(Font.BOLD,16f));p.setColor(INK);
                    String msg="No records to display";
                    p.drawString(msg,Math.max(12,(getWidth()-p.getFontMetrics().stringWidth(msg))/2),Math.max(35,getHeight()/2-5));
                    p.setFont(BODY);p.setColor(MUTED);msg="Records matching your search will appear here.";
                    p.drawString(msg,Math.max(12,(getWidth()-p.getFontMetrics().stringWidth(msg))/2),Math.max(55,getHeight()/2+18));p.dispose();
                }
            }
        };
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);t.setAutoCreateRowSorter(true);t.setRowHeight(42);
        t.setFont(BODY);t.setBackground(WHITE);t.setForeground(INK);t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0,0));t.setSelectionBackground(new Color(212,238,231));t.setSelectionForeground(INK);
        t.getTableHeader().setReorderingAllowed(false);t.getTableHeader().setFont(SMALL.deriveFont(Font.BOLD));
        t.getTableHeader().setPreferredSize(new Dimension(0,40));
        t.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable table,Object v,boolean selected,boolean focus,int row,int col){
                super.getTableCellRendererComponent(table,v,selected,focus,row,col);
                setBackground(new Color(232,238,244));setForeground(MUTED);setFont(SMALL.deriveFont(Font.BOLD));
                setBorder(new EmptyBorder(0,9,0,5));
                setIcon(null);
                if(table.getRowSorter()!=null&&!table.getRowSorter().getSortKeys().isEmpty()){
                    var key=table.getRowSorter().getSortKeys().get(0);
                    if(key.getColumn()==table.convertColumnIndexToModel(col)){
                        if(key.getSortOrder()==SortOrder.ASCENDING)setIcon(UIManager.getIcon("Table.ascendingSortIcon"));
                        if(key.getSortOrder()==SortOrder.DESCENDING)setIcon(UIManager.getIcon("Table.descendingSortIcon"));
                    }
                }
                return this;
            }
        });
        
        t.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable table,Object v,boolean selected,boolean focus,int row,int col){
                super.getTableCellRendererComponent(table,v,selected,focus,row,col);
                setBorder(new EmptyBorder(0,9,0,5));setFont(BODY);
                setBackground(selected?new Color(212,238,231):row%2==0?WHITE:new Color(248,250,252));
                setForeground(INK);
                if("Status".equals(table.getColumnName(col))){
                    String st=String.valueOf(v).toLowerCase(Locale.ROOT);
                    setFont(SMALL.deriveFont(Font.BOLD));
                    setForeground(st.equals("active")||st.equals("available")||st.equals("confirmed")?new Color(0,113,88):
                        st.contains("cancel")||st.contains("booked")||st.contains("clash")?new Color(168,55,57):MUTED);
                }
                return this;
            }
        });
        int[] widths=headers.length==9?new int[]{78,90,155,95,62,62,90,145,90}:
            headers.length==7?new int[]{45,190,110,75,75,75,125}:new int[]{55,180,240,105};
        for(int i=0;i<headers.length;i++)t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        if(headers.length==9)t.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        t.setFillsViewportHeight(true);return t;
    }
    private void rows(JTable table,List<Object[]> rows){
        DefaultTableModel model=(DefaultTableModel)table.getModel();model.setRowCount(0);
        rows.forEach(model::addRow);
    }
    private int selected(JTable t){
        if(t.getSelectedRow()<0)throw new IllegalArgumentException("Select a row first.");
        return ((Number)t.getModel().getValueAt(t.convertRowIndexToModel(t.getSelectedRow()),0)).intValue();
    }
    private JPanel page(String heading,String subtitle,JTable table,JPanel tools){
        JPanel p=panel(new BorderLayout(0,12));p.setBorder(new EmptyBorder(28,25,12,25));
        JPanel north=panel(new BorderLayout(0,7));north.add(title(heading,29),BorderLayout.NORTH);
        north.add(label("<html>"+subtitle+"</html>",MUTED,BODY),BorderLayout.CENTER);north.add(tools,BorderLayout.SOUTH);
        p.add(north,BorderLayout.NORTH);
        JScrollPane scroll=new JScrollPane(table);scroll.setBorder(new LineBorder(LINE));
        scroll.getViewport().setBackground(WHITE);p.add(scroll,BorderLayout.CENTER);return p;
    }
    private JPanel tools(){return panel(new FlowLayout(FlowLayout.LEFT,6,8));}
    private boolean matches(String query,Object... values){
        String q=query.trim().toLowerCase(Locale.ROOT);
        return Arrays.stream(values).map(String::valueOf).anyMatch(v->v.toLowerCase(Locale.ROOT).contains(q));
    }
    private String status(boolean active){return active?"Active":"Inactive";}
    private void search(JTextField field,Runnable load){field.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
        public void insertUpdate(javax.swing.event.DocumentEvent e){load.run();}
        public void removeUpdate(javax.swing.event.DocumentEvent e){load.run();}
        public void changedUpdate(javax.swing.event.DocumentEvent e){load.run();}
    });}
    private JPanel overview(){
        var stats=controller.stats(user);
        JPanel p=panel(new BorderLayout(10,15));p.setBorder(new EmptyBorder(28,25,12,25));
        JPanel north=panel(new BorderLayout(0,15));north.add(title("Booking overview",29),BorderLayout.NORTH);
        JPanel cards=panel(new GridLayout(1,4,12,0));
        String[] labels={"All created slots","Confirmed bookings","Cancelled bookings","Slot utilisation"};
        String[] values={""+stats.totalSlots(),""+stats.confirmed(),""+stats.cancelled(),String.format("%.1f%%",stats.utilisation())};
        for(int i=0;i<labels.length;i++){
            JPanel c=new JPanel(new BorderLayout(5,5));c.setBackground(Color.WHITE);c.setBorder(new CompoundBorder(new LineBorder(LINE),new EmptyBorder(14,12,14,12)));
            c.add(label("<html>"+labels[i]+"</html>",MUTED,SMALL),BorderLayout.NORTH);c.add(label(values[i],i==1?TEAL:INK,BODY.deriveFont(Font.BOLD,32f)),BorderLayout.CENTER);cards.add(c);
        }
        north.add(cards,BorderLayout.CENTER);north.add(label("<html>Utilisation = confirmed bookings / all created slots (all dates, includes inactive slots).</html>",MUTED,SMALL),BorderLayout.SOUTH);
        p.add(north,BorderLayout.NORTH);
        JScrollPane chart=new JScrollPane(Charts.facilityChart(controller.facilityCounts(user)));
        chart.setBorder(new LineBorder(LINE));chart.getViewport().setBackground(WHITE);p.add(chart,BorderLayout.CENTER);
        return p;
    }
    
    private JPanel facilityPage(){
        JTable t=table("ID","Facility","Location","Status");JTextField q=new JTextField(16);
        Runnable load=()->rows(t,controller.facilities().stream().filter(f->matches(q.getText(),f.id(),f.name(),f.location(),status(f.active()))).map(f->new Object[]{f.id(),f.name(),f.location(),status(f.active())}).toList());
        JPanel tools=tools();tools.add(new JLabel("Search"));tools.add(q);search(q,load);
        tools.add(button("Add",()->facilityDialog(null)));tools.add(button("Edit",()->facilityDialog(controller.facility(selected(t)))));
        tools.add(button("Deactivate / restore",()->{
            Facility f=controller.facility(selected(t));
            if(confirm((f.active()?"Deactivate ":"Restore ")+f.name()+"?")){controller.saveFacility(user,f.id(),f.name(),f.location(),!f.active());refresh();}
        }));load.run();
        return page("Sports facilities","Manage facilities and retain inactive records.",t,tools);
    }
    private void facilityDialog(Facility f){
        JTextField name=new JTextField(f==null?"":f.name()),loc=new JTextField(f==null?"":f.location());
        if(form(f==null?"Add facility":"Edit facility",fields("Facility name",name,"Location",loc))){
            controller.saveFacility(user,f==null?0:f.id(),name.getText(),loc.getText(),f==null||f.active());refresh();
        }
    }
    private JComboBox<Facility> facilityChoices(Facility selected){
        List<Facility> all=controller.facilities().stream().filter(f->f.active()||selected!=null&&f.id()==selected.id()).toList();
        JComboBox<Facility> combo=new JComboBox<>(all.toArray(Facility[]::new));
        if(selected!=null)combo.setSelectedItem(selected);
        return combo;
    }
    private JPanel adminSlotPage(){
        JTable t=table("ID","Facility","Date","Start","End","Minutes","Status");
        JTextField q=new JTextField(16);Runnable load=()->rows(t,controller.slots().stream().filter(s->matches(q.getText(),s.id(),controller.facility(s.facilityId()).name(),s.date(),s.start(),s.end(),controller.slotStatus(s))).map(this::slotRow).toList());
        JPanel tools=tools();tools.add(new JLabel("Search"));tools.add(q);search(q,load);
        tools.add(button("Add",()->slotDialog(null)));tools.add(button("Edit",()->slotDialog(controller.slot(selected(t)))));
        tools.add(button("Deactivate / restore",()->{
            TimeSlot s=controller.slot(selected(t));
            if(confirm((s.active()?"Deactivate":"Restore")+" slot #"+s.id()+"?")){
                controller.saveSlot(user,s.id(),s.facilityId(),s.date(),s.start(),s.end(),!s.active());refresh();
            }
        }));load.run();
        return page("Time slots","Add or edit slots. The system rejects overlapping times for the same facility.",t,tools);
    }
    private Object[] slotRow(TimeSlot s){return new Object[]{s.id(),controller.facility(s.facilityId()).name(),s.date(),s.start(),s.end(),s.durationMinutes(),controller.slotStatus(s)};}
    private void slotDialog(TimeSlot s){
        JComboBox<Facility> facilities=facilityChoices(s==null?null:controller.facility(s.facilityId()));
        if(facilities.getItemCount()==0)throw new IllegalArgumentException("Create an active facility first.");
        JTextField date=new JTextField((s==null?controller.today().plusDays(1):s.date()).toString());
        JTextField start=new JTextField(s==null?"09:00":s.start().toString()),end=new JTextField(s==null?"10:00":s.end().toString());
        if(form(s==null?"Add time slot":"Edit time slot",fields("Facility",facilities,"Date (yyyy-MM-dd)",date,"Start (HH:mm)",start,"End (HH:mm)",end))){
            Facility f=(Facility)facilities.getSelectedItem();
            controller.saveSlot(user,s==null?0:s.id(),f.id(),LocalDate.parse(date.getText().trim()),LocalTime.parse(start.getText().trim()),LocalTime.parse(end.getText().trim()),s==null||s.active());refresh();
        }
    }
    private JPanel studentSlotPage(){
        JTable t=table("ID","Facility","Date","Start","End","Minutes","Status");
        JTextField q=new JTextField(10);JCheckBox only=new JCheckBox("Available only");only.setOpaque(false);
        Runnable load=()->rows(t,controller.slots().stream().filter(s->s.active()&&controller.facility(s.facilityId()).active())
            .filter(s->!controller.slotStatus(s).equals("Past / started"))
            .filter(s->!only.isSelected()||controller.canBook(user,s))
            .filter(s->matches(q.getText(),controller.facility(s.facilityId()).name(),s.date(),s.start(),s.end(),controller.slotStatus(s)))
            .sorted(Comparator.comparing(TimeSlot::startsAt)).map(s->{
                Object[] r=slotRow(s);if(controller.slotStatus(s).equals("Available")&&!controller.canBook(user,s))r[6]="Schedule clash";return r;
            }).toList());
        JPanel tools=tools();tools.add(new JLabel("Search"));tools.add(q);search(q,load);
        tools.add(only);only.addActionListener(e->load.run());
        tools.add(button("Book selected",()->{
            TimeSlot s=controller.slot(selected(t));
            if(!controller.canBook(user,s)){recommend(s);return;}
            book(s);
        }));
        tools.add(button("Alternatives",()->recommend(controller.slot(selected(t)))));
        load.run();return page("Find a sports slot","Choose a future slot. If unavailable, SportHub suggests the nearest available time for the same facility.",t,tools);
    }
    private void book(TimeSlot s){
        if(confirm("Book "+controller.facility(s.facilityId()).name()+" on "+s.date()+" at "+s.start()+" - "+s.end()+" ("+s.durationMinutes()+" minutes)?")){
            Booking b=controller.book(user,s.id());refresh();note("Booking #"+b.id()+" confirmed.");
        }
    }
    private void recommend(TimeSlot ref){
        List<TimeSlot> suggested=controller.recommend(user,ref.id());
        if(suggested.isEmpty()){note("No alternative future slot was found for this facility.");return;}
        String[] options=suggested.stream().map(s->s.date()+" | "+s.start()+" - "+s.end()+" | "+s.durationMinutes()+" min").toArray(String[]::new);
        String choice=(String)JOptionPane.showInputDialog(this,"Nearest available, clash-free alternatives for "+controller.facility(ref.facilityId()).name(),"Smart Slot Recommendation",JOptionPane.PLAIN_MESSAGE,null,options,options[0]);
        if(choice!=null)book(suggested.get(Arrays.asList(options).indexOf(choice)));
    }
    private JPanel bookingPage(){
        JTable t=table("Booking ID","Student","Facility","Date","Start","End","Duration (min)","Booked at","Status");
        JTextField q=new JTextField(18);
        Runnable load=()->rows(t,(admin()?controller.bookings():controller.myBookings(user)).stream().filter(b->{
            TimeSlot s=controller.slot(b.slotId());
            return matches(q.getText(),b.id(),controller.account(b.studentId()).name(),controller.account(b.studentId()).login(),controller.facility(s.facilityId()).name(),s.date(),b.status());
        }).map(b->{TimeSlot s=controller.slot(b.slotId());return new Object[]{b.id(),controller.account(b.studentId()).login(),controller.facility(s.facilityId()).name(),s.date(),s.start(),s.end(),s.durationMinutes(),b.bookedAt().format(dateTime),b.status()};}).toList());
        JPanel tools=tools();tools.add(new JLabel("Search"));tools.add(q);search(q,load);
        tools.add(button("Cancel booking",()->{
            int id=selected(t);if(confirm("Cancel booking #"+id+"?")){controller.cancel(user,id);refresh();note("Booking cancelled. Record retained.");}
        }));load.run();
        return page(admin()?"All bookings":"My bookings","Cancelled records remain available in booking history.",t,tools);
    }
    private JPanel studentsPage(){
        JTable t=table("ID","Student ID","Name","Status");JTextField q=new JTextField(16);
        Runnable load=()->rows(t,controller.students().stream().filter(a->matches(q.getText(),a.id(),a.login(),a.name(),status(a.active()))).map(a->new Object[]{a.id(),a.login(),a.name(),status(a.active())}).toList());
        JPanel tools=tools();tools.add(new JLabel("Search"));tools.add(q);search(q,load);
        tools.add(button("Edit name",()->{
            Account a=controller.account(selected(t));JTextField name=new JTextField(a.name());
            if(form("Edit student",fields("Full name",name))){controller.updateStudent(user,a.id(),name.getText(),a.active());refresh();}
        }));
        tools.add(button("Deactivate / restore",()->{
            Account a=controller.account(selected(t));
            if(confirm((a.active()?"Deactivate ":"Restore ")+a.name()+"?")){controller.updateStudent(user,a.id(),a.name(),!a.active());refresh();}
        }));load.run();return page("Students","Search, edit and deactivate student accounts.",t,tools);
    }
}