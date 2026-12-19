import javax.swing.*;
import java.awt.*;
public class App {
    final Store store=new Store();
    float fade=0;
    final JPanel root=new JPanel(new BorderLayout()){
        @Override public void paint(Graphics g0){super.paint(g0);if(fade>0){Graphics2D g=(Graphics2D)g0.create();g.setComposite(AlphaComposite.SrcOver.derive(fade));g.setColor(Theme.bg);g.fillRect(0,0,getWidth(),getHeight());g.dispose();}}
    };
    JFrame frame;
    String screen="auth";
    boolean signup=false, favoritesOnly=false, orderDetails=false;
    String checkoutType="Dine in", checkoutPayment="Cash";
    String category="All", query="";
    Store.Product selected;
    Store.Options draftOptions; int draftQty=1;
    Store.Order viewed;
    String adminTab="orders";
    private Timer animation;
    private Timer fulfillment;
    public App() { Theme.update(); show("auth"); }
    public void show(String next) {
        if(store.current==null) next="auth";
        else if(store.current.admin) next="admin";
        else if(next.equals("admin")||next.equals("auth")) next="home";
        screen=next;
        if(animation!=null)animation.stop();
        root.removeAll(); root.setBackground(Theme.bg);
        if(screen.equals("auth")) root.add(new AuthPanel(this),BorderLayout.CENTER);
        else {
            root.add(header(),BorderLayout.NORTH);
            if(!store.current.admin)root.add(navigation(),BorderLayout.SOUTH);
            JPanel content=switch(screen) {
                case "details" -> new DetailsPanel(this,selected);
                case "cart" -> new CartPanel(this);
                case "checkout" -> new CheckoutPanel(this);
                case "orders" -> new OrdersPanel(this);
                case "profile" -> new ProfilePanel(this);
                case "admin" -> new AdminPanel(this);
                default -> new HomePanel(this);
            };
            root.add(content,BorderLayout.CENTER);
        }
        root.revalidate(); root.repaint();
        // Fade-in between screens; order status is never controlled by this timer.
        if(frame!=null){fade=.35f; animation=new Timer(15,e->{fade=Math.max(0,fade-.05f);root.repaint();if(fade==0)((Timer)e.getSource()).stop();});animation.start();}

    }
    void startFulfillment(){
        fulfillment=new Timer(200,e->{
            if(store.tick(System.nanoTime()) && (screen.equals("orders") || (screen.equals("admin")&&adminTab.equals("orders")))){
                JScrollPane old=findScroll(root);int y=old==null?0:old.getVerticalScrollBar().getValue();
                show(screen);
                SwingUtilities.invokeLater(()->{JScrollPane fresh=findScroll(root);if(fresh!=null)fresh.getVerticalScrollBar().setValue(y);});
            }
        });
        fulfillment.start();
    }
    void stopFulfillment(){if(fulfillment!=null)fulfillment.stop();}
    private static JScrollPane findScroll(Container c){
        for(Component v:c.getComponents()){
            if(v instanceof JScrollPane s)return s;
            if(v instanceof Container child){JScrollPane s=findScroll(child);if(s!=null)return s;}
        }return null;
    }
    JPanel header() {
        JPanel h=new JPanel(new BorderLayout(8,6)); h.setBackground(Theme.panel); h.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,Theme.line),BorderFactory.createEmptyBorder(10,18,10,18)));
        JPanel brand=Widgets.col(); brand.add(Widgets.label("CoffTea",20,true));brand.add(Widgets.muted(store.current.admin?Theme.tr("Cafe management","إدارة المقهى"):Theme.tr("Hi, ","مرحباً، ")+store.current.name)); h.add(brand,BorderLayout.WEST);
        JPanel options=Widgets.row();options.setLayout(new FlowLayout(FlowLayout.RIGHT,4,0));
        options.add(Widgets.button(Theme.dark?Theme.tr("Light","فاتح"):Theme.tr("Dark","داكن"),false,()->{Theme.dark=!Theme.dark;Theme.update();show(screen);}));
        options.add(Widgets.button(Theme.arabic?"EN":"عربي",false,()->{Theme.arabic=!Theme.arabic;show(screen);}));
        options.add(Widgets.button(Theme.tr("Exit","خروج"),false,()->{store.logout();signup=false;category="All";query="";favoritesOnly=false;viewed=null;orderDetails=false;checkoutType="Dine in";checkoutPayment="Cash";show("auth");}));
        h.add(options,BorderLayout.EAST);return h;
    }
    JPanel navigation(){
        JPanel nav=new JPanel(new GridLayout(1,5,3,0));nav.setBackground(Theme.panel);nav.setBorder(BorderFactory.createEmptyBorder(7,7,7,7));
        nav.add(navButton("Menu","قائمة",screen.equals("home")&&!favoritesOnly,()->{favoritesOnly=false;show("home");}));
        nav.add(navButton("Saved","مفضلة",screen.equals("home")&&favoritesOnly,()->{favoritesOnly=true;show("home");}));
        nav.add(navButton("Cart "+store.count(),"سلة "+store.count(),(screen.equals("cart")||screen.equals("checkout")),()->show("cart")));
        nav.add(navButton("Orders","طلبات",screen.equals("orders"),()->{viewed=null;orderDetails=false;show("orders");}));
        nav.add(navButton("Profile","حسابي",screen.equals("profile"),()->show("profile")));
        return nav;
    }
    JButton navButton(String en,String ar,boolean active,Runnable r){
        JButton b=Widgets.button(Theme.tr(en,ar),active,r);b.setFont(Theme.font(10,true));b.setBorder(BorderFactory.createEmptyBorder(7,2,7,2));
        String kind=en.startsWith("Cart")?"Cart":en;
        b.setIcon(new Widgets.NavIcon(kind,active?Theme.inverse:Theme.ink));b.setHorizontalTextPosition(SwingConstants.CENTER);b.setVerticalTextPosition(SwingConstants.BOTTOM);b.setIconTextGap(4);return b;
    }
    void details(Store.Product p) { selected=p;draftOptions=Store.defaults(p);draftQty=1;show("details"); }
    void order(Store.Order o) { viewed=o;orderDetails=false;show("orders"); }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(()->{
            try{UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());}catch(Exception ignored){}
            App app=new App(); app.frame=new JFrame("CoffTea");app.frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            app.frame.setContentPane(app.root); app.frame.setSize(420,820); app.frame.setMinimumSize(new Dimension(395,650)); app.frame.setResizable(false);app.frame.setLocationRelativeTo(null);app.frame.setVisible(true);app.startFulfillment();
        });
    }
}
