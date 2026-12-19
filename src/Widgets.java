import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.awt.event.*;
public final class Widgets {
    public static JPanel col() { JPanel p=new JPanel(){ @Override protected void addImpl(Component c,Object constraints,int index){ if(c instanceof JComponent j)j.setAlignmentX(Component.LEFT_ALIGNMENT); super.addImpl(c,constraints,index); }}; p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS)); p.setOpaque(false); return p; }
    public static JPanel row() { JPanel p=new JPanel(new FlowLayout(FlowLayout.LEFT,8,4)); p.setOpaque(false); return p; }
    public static JPanel border() { JPanel p=new JPanel(new BorderLayout(12,12)); p.setOpaque(false); return p; }
    public static JPanel card() { JPanel p=new JPanel(){ @Override protected void addImpl(Component c,Object constraints,int index){if(c instanceof JComponent j)j.setAlignmentX(Component.LEFT_ALIGNMENT);super.addImpl(c,constraints,index);} @Override protected void paintComponent(Graphics g0){Graphics2D g=(Graphics2D)g0.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setColor(Theme.panel);g.fillRoundRect(0,0,getWidth(),getHeight(),24,24);g.setColor(Theme.line);g.drawRoundRect(0,0,getWidth()-1,getHeight()-1,24,24);g.dispose();super.paintComponent(g0);} };p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));p.setOpaque(false); p.setBorder(new CompoundBorder(new EmptyBorder(0,0,0,0),new EmptyBorder(10,10,10,10))); return p; }
    public static JLabel label(String s,int size,boolean bold) { JLabel l=new JLabel(s); l.setFont(Theme.font(size,bold)); l.setForeground(Theme.ink); l.setAlignmentX(Component.LEFT_ALIGNMENT); return l; }
    public static JLabel muted(String s) { JLabel l=label(s,12,false); l.setForeground(Theme.muted); return l; }
    public static JLabel description(String s) { return label("<html><body style='width:220px'>"+escape(s)+"</body></html>",13,false); }
    public static String escape(String s) { return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;"); }
    public static void gap(JPanel p,int n) { p.add(Box.createVerticalStrut(n)); }
    public static JButton button(String s,boolean primary,Runnable r) {
        JButton b=new JButton(s) {
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g=(Graphics2D)g0.create(); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON); g.setColor(primary&&isEnabled()?Theme.gold:Theme.brown); g.fillRoundRect(0,0,getWidth(),getHeight(),20,20);
                if(getModel().isRollover()) { g.setColor(new Color(Theme.dark?255:0,Theme.dark?255:0,Theme.dark?255:0,22)); g.fillRoundRect(0,0,getWidth(),getHeight(),20,20); }
                if(hasFocus()){g.setColor(Theme.gold);g.drawRoundRect(1,1,getWidth()-3,getHeight()-3,20,20);} g.dispose(); super.paintComponent(g0);
            }
        };
        b.setAlignmentX(Component.LEFT_ALIGNMENT); b.setContentAreaFilled(false); b.setBorderPainted(false); b.setOpaque(false); b.setFocusPainted(false);
        b.setForeground(primary?Theme.inverse:Theme.ink); b.setFont(Theme.font(13,true)); b.setBorder(new EmptyBorder(8,9,8,9)); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); b.addActionListener(e->r.run()); return b;
    }
    public static JTextField field(String s) { JTextField f=new JTextField(s){
        @Override protected void paintComponent(Graphics g0){
            Graphics2D g=(Graphics2D)g0.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setColor(Theme.field);g.fillRoundRect(0,0,getWidth(),getHeight(),17,17);g.setColor(hasFocus()?Theme.gold:Theme.line);g.drawRoundRect(0,0,getWidth()-1,getHeight()-1,17,17);g.dispose();super.paintComponent(g0);
        }
    }; styleField(f);f.setOpaque(false);f.setBorder(new EmptyBorder(10,13,10,13));return f; }
    public static JPasswordField password() { JPasswordField f=new JPasswordField(){
        @Override protected void paintComponent(Graphics g0){
            Graphics2D g=(Graphics2D)g0.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setColor(Theme.field);g.fillRoundRect(0,0,getWidth(),getHeight(),17,17);g.setColor(hasFocus()?Theme.gold:Theme.line);g.drawRoundRect(0,0,getWidth()-1,getHeight()-1,17,17);g.dispose();super.paintComponent(g0);
        }
    }; styleField(f);f.setOpaque(false);f.setBorder(new EmptyBorder(10,13,10,13));return f; }
    private static void styleField(JTextField f) { f.setBackground(Theme.field); f.setForeground(Theme.ink); f.setCaretColor(Theme.ink); f.setFont(Theme.font(14,false)); f.setBorder(new CompoundBorder(new LineBorder(Theme.line),new EmptyBorder(8,9,8,9))); f.setMaximumSize(new Dimension(Integer.MAX_VALUE,42)); }
    public static void styleSpinner(JSpinner spinner) {
        spinner.setFont(Theme.font(14,true)); spinner.setBorder(new LineBorder(Theme.line));
        if(spinner.getEditor() instanceof JSpinner.DefaultEditor ed)styleField(ed.getTextField());
    }
    public static JComboBox<String> combo(String[] values) {
        JComboBox<String> box=new JComboBox<>(values); box.setBackground(Theme.panel); box.setForeground(Theme.ink); box.setFont(Theme.font(13,false)); box.setMaximumSize(new Dimension(Integer.MAX_VALUE,38));
        box.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean selected,boolean focus) {
                JLabel c=(JLabel)super.getListCellRendererComponent(l,v,i,selected,focus);
                c.setText(v==null?"":Theme.word(v.toString())); c.setForeground(selected?Theme.bg:Theme.ink); c.setBackground(selected?Theme.ink:Theme.panel); return c;
            }
        }); return box;
    }
    public static JScrollPane scroll(Component p) {
        JScrollPane s=new JScrollPane(p); s.setBorder(null); s.getViewport().setBackground(Theme.bg); s.getVerticalScrollBar().setUnitIncrement(18);s.getVerticalScrollBar().setPreferredSize(new Dimension(7,0));
        s.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI(){
            @Override protected void configureScrollBarColors(){thumbColor=Theme.brown;trackColor=Theme.bg;}
            private JButton empty(){JButton b=new JButton();b.setPreferredSize(new Dimension(0,0));return b;}
            @Override protected JButton createDecreaseButton(int o){return empty();}
            @Override protected JButton createIncreaseButton(int o){return empty();}
            @Override protected void paintThumb(Graphics g,JComponent c,Rectangle r){if(r.isEmpty())return;g.setColor(Theme.brown);g.fillRoundRect(r.x,r.y,r.width,r.height,7,7);}
            @Override protected void paintTrack(Graphics g,JComponent c,Rectangle r){g.setColor(Theme.bg);g.fillRect(r.x,r.y,r.width,r.height);}
        }); s.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER); return s;
    }
    private static class WidthPanel extends JPanel implements Scrollable {
        WidthPanel(JPanel p){super(new BorderLayout());setOpaque(false);add(p,BorderLayout.NORTH);}
        public Dimension getPreferredScrollableViewportSize(){return getPreferredSize();}
        public int getScrollableUnitIncrement(Rectangle r,int o,int d){return 18;}
        public int getScrollableBlockIncrement(Rectangle r,int o,int d){return Math.max(18,r.height-30);}
        public boolean getScrollableTracksViewportWidth(){return true;}
        public boolean getScrollableTracksViewportHeight(){return false;}
    }
    public static JPanel wrap(JPanel p) { return new WidthPanel(p); }
    public static JButton full(String text,boolean primary,Runnable action){JButton b=button(text,primary,action);b.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));return b;}
    public static JLabel wrapped(String text){return label("<html><body style='width:225px'>"+escape(text)+"</body></html>",12,false);}

    public static String money(double n) { return String.format(Locale.US,"$%.2f",n); }
    public static void form(JPanel p,String label,JComponent field) { p.add(muted(label)); gap(p,5); field.setAlignmentX(Component.LEFT_ALIGNMENT); p.add(field); gap(p,12); }
    public static boolean confirm(Component p,String s) { return JOptionPane.showConfirmDialog(p,s,Theme.tr("Confirm","تأكيد"),JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION; }
    public static void message(Component p,String s) { JOptionPane.showMessageDialog(p,s); }
    public static final class NavIcon implements Icon {
        private final String kind;private final Color color;
        NavIcon(String kind,Color color){this.kind=kind;this.color=color;}
        public int getIconWidth(){return 22;}public int getIconHeight(){return 22;}
        public void paintIcon(Component c,Graphics g0,int x,int y){
            Graphics2D g=(Graphics2D)g0.create();g.translate(x,y);g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setColor(color);g.setStroke(new BasicStroke(1.8f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            switch(kind){
                case "Menu" -> {g.drawRoundRect(3,6,13,12,4,4);g.drawArc(14,8,6,7,-90,180);g.drawLine(2,20,19,20);g.drawLine(6,2,6,4);g.drawLine(11,2,11,4);}
                case "Saved" -> {Path2D p=new Path2D.Double();p.moveTo(11,19);p.curveTo(1,12,0,5,6,4);p.curveTo(9,3,11,7,11,7);p.curveTo(11,7,13,3,16,4);p.curveTo(22,5,21,12,11,19);g.draw(p);}
                case "Cart" -> {g.drawRoundRect(3,7,16,13,3,3);g.drawArc(7,2,8,10,0,180);}
                case "Orders" -> {g.drawRoundRect(4,2,14,18,3,3);g.drawLine(7,7,15,7);g.drawLine(7,11,15,11);g.drawLine(7,15,12,15);}
                default -> {g.drawOval(7,2,8,8);g.drawRoundRect(3,12,16,8,8,8);}
            }g.dispose();
        }
    }
    public static class OrderTimeline extends JComponent{
        private final int stage;
        OrderTimeline(int stage){this.stage=stage;setPreferredSize(new Dimension(280,66));setMaximumSize(new Dimension(Integer.MAX_VALUE,66));setMinimumSize(new Dimension(220,66));}
        @Override protected void paintComponent(Graphics g0){
            Graphics2D g=(Graphics2D)g0.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(), y=18;int[] xs={w/6,w/2,w*5/6};
            g.setStroke(new BasicStroke(3,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.setColor(Theme.line);g.drawLine(xs[0],y,xs[2],y);g.setColor(Theme.gold);g.drawLine(xs[0],y,xs[stage],y);
            for(int i=0;i<3;i++){int x=xs[i];g.setColor(i<=stage?Theme.gold:Theme.field);g.fillOval(x-12,y-12,24,24);g.setColor(i<=stage?Theme.gold:Theme.line);g.drawOval(x-12,y-12,24,24);
                g.setColor(i<=stage?Theme.inverse:Theme.muted);g.setFont(Theme.font(12,true));String n=""+(i+1);g.drawString(n,x-g.getFontMetrics().stringWidth(n)/2,y+4);
                String label=Theme.word(Store.STATUSES[i]);g.setFont(Theme.font(10,i==stage));g.setColor(i==stage?Theme.gold:Theme.muted);g.drawString(label,x-g.getFontMetrics().stringWidth(label)/2,y+30);
            }g.dispose();
        }
    }
    public static class Art extends JComponent {
        private final Store.Product product;
        private final Store.Options options;
        private static final int[] COLORS={0x6B4F3F,0xB5835A,0x7FA06A,0x6B3E26,0x4A2C1A,0x9A6B49,0xC08A4B,0x3D2B22,0x5A3A28,0x7B4B36,0x4B2A1E,0xD1A15B,0xE3C58E};
        public Art(Store.Product p,int h){this(p,h,null);}
        public Art(Store.Product p,int h,Store.Options o){product=p;options=o;setPreferredSize(new Dimension(100,h));setMinimumSize(new Dimension(60,h));setMaximumSize(new Dimension(Integer.MAX_VALUE,h));}
        @Override protected void paintComponent(Graphics g0){
            Graphics2D g=(Graphics2D)g0.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int s=Math.min(getWidth(),getHeight()),cx=getWidth()/2,top=(getHeight()-s)/2;
            int id=product==null?0:product.id();Color color=new Color(COLORS[Math.floorMod(id,COLORS.length)]);
            boolean dessert=product!=null&&product.category().equals("Dessert");
            boolean cold=options!=null?options.temperature().equals("Iced"):product!=null&&product.category().equals("Cold");
            if(product!=null){g.setColor(Theme.dark?new Color(0x362921):new Color(0xF0E3D4));g.fillOval(cx-(int)(s*.43),top+(int)(s*.04),(int)(s*.86),(int)(s*.86));}

            g.setColor(new Color(0,0,0,50));g.fillOval(cx-(int)(s*.30),top+(int)(s*.86),(int)(s*.60),(int)(s*.08));
            if(dessert){
                int pw=(int)(s*.82),ph=(int)(s*.17),py=top+(int)(s*.68);g.setColor(new Color(0xEADBC8));g.fillOval(cx-pw/2,py,pw,ph);
                int bw=(int)(s*.50),bh=(int)(s*.36),by=py-bh+ph/2;g.setColor(color);g.fillRoundRect(cx-bw/2,by,bw,bh,16,16);g.setColor(color.brighter());g.fillRoundRect(cx-bw/2,by,bw,bh/4,16,16);
            }else{
                double scale=options==null?1:options.size().equals("Small")?.82:options.size().equals("Large")?1.13:1;
                int cw=(int)(s*.46*scale),ch=(int)(s*.58*scale),x=cx-cw/2,y=top+(int)(s*.85)-ch,inset=Math.max(2,cw/9);
                g.setColor(new Color(0xF3EBE3));g.fillRoundRect(x-cw/12,y-(int)(s*.1),cw+cw/6,(int)(s*.1),8,8);
                g.setPaint(new GradientPaint(x,y,new Color(0xFFF2DE),x+cw,y,new Color(0xC5AC91)));g.fillPolygon(new int[]{x,x+cw,x+cw-inset,x+inset},new int[]{y,y,y+ch,y+ch},4);
                int y1=y+(int)(ch*.30),y2=y+(int)(ch*.78),l1=x+(int)(inset*.30),r1=x+cw-(int)(inset*.30),l2=x+(int)(inset*.78),r2=x+cw-(int)(inset*.78);
                g.setPaint(new GradientPaint(l1,y1,color.brighter(),r1,y1,color.darker()));g.fillPolygon(new int[]{l1,r1,r2,l2},new int[]{y1,y1,y2,y2},4);
                g.setColor(new Color(255,245,226,160));g.setStroke(new BasicStroke(1.5f));g.drawOval(cx-6,(y1+y2)/2-6,12,12);g.drawLine(cx-3,(y1+y2)/2,cx+3,(y1+y2)/2);
                if(cold){g.setColor(new Color(0xCFDCE2));g.setStroke(new BasicStroke(3));g.drawLine(cx+4,y-4,cx+18,y-14);}
            }g.dispose();
        }
    }
}
