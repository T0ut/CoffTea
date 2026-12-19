import java.util.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** In-memory application model. Swing access takes place on the EDT. */
public final class Store {
    public static final String[] CATEGORIES = {"All", "Coffee", "Tea", "Cold", "Dessert"};
    public static final String[] SIZES = {"Small", "Medium", "Large"};
    public static final String[] MILKS = {"Regular", "Oat", "Almond", "None"};
    public static final String[] TEMPS = {"Hot", "Iced"};
    public static final String[] FLAVORS = {"None", "Vanilla", "Caramel", "Chocolate"};
    public static final String[] SUGARS = {"None", "Less", "Regular", "Extra"};
    public static final String[] PAYMENT_METHODS={"Cash","Card"};
    public static final String[] STATUSES = {"Received", "Preparing", "Ready"};
    public record Product(int id, String name, String category, double price, String description) {}
    public record Options(String size, String milk, String sugar, String temperature, String flavor, int shots) {
        public double extra() {
            return (size.equals("Small") ? -.50 : size.equals("Large") ? .75 : 0)
                + (milk.equals("Oat") || milk.equals("Almond") ? .50 : 0)
                + (flavor.equals("None") ? 0 : .50) + shots * .75;
        }
        public String label() {
            return size + " / " + milk + " / " + sugar + " sugar / " + temperature
                + (flavor.equals("None") ? "" : " / " + flavor) + (shots == 0 ? "" : " / +" + shots + " shot(s)");
        }
    }
    public static Options defaults(Product p) {
        return new Options("Medium", "Regular", "Regular", p.category().equals("Cold") ? "Iced" : "Hot", "None", 0);
    }
    public static final class User {
        public final String phone; public String name, password; public final boolean admin;
        public final Set<Integer> favorites = new HashSet<>();
        public final Map<Integer,Integer> ratings = new HashMap<>();
        public final List<CartItem> cart = new ArrayList<>();
        public int points;
        User(String phone, String name, String password, boolean admin) {
            this.phone=phone; this.name=name; this.password=password; this.admin=admin;
        }
    }
    public static final class CartItem {
        public final Product product; public final Options options; public int qty;
        CartItem(Product p, Options o, int q) { product=p; options=o; qty=q; }
        public double unit() { return moneyRound(Math.max(0, product.price() + (product.category().equals("Dessert") ? 0 : options.extra()))); }
        public double total() { return moneyRound(unit()*qty); }
        public String customization() { return product.category().equals("Dessert") ? "" : options.label(); }
    }
    public record Line(String name, String options, int qty, double unit) {}
    public static final class Order {
        public final int id; public final String owner, customer, type, payment;
        public final List<Line> lines; public final double total;
        public final LocalDateTime time = LocalDateTime.now();
        public int stage=0;
        long stageSince=System.nanoTime();
        Order(int id, User u, String type, List<Line> lines, double total, String payment) {
            this.payment=payment;this.id=id; owner=u.phone; customer=u.name; this.type=type; this.lines=List.copyOf(lines); this.total=total;
        }
    }
    public final List<Product> menu = new ArrayList<>(List.of(
        new Product(1, "Chai Latte", "Tea", 3.50, "Spiced black tea with steamed milk and a touch of honey."),
        new Product(2, "Matcha Latte", "Tea", 4.00, "Ceremonial matcha whisked with silky steamed milk."),
        new Product(3, "Red Eye Coffee", "Coffee", 3.75, "Fresh drip coffee with an extra shot of espresso."),
        new Product(4, "Espresso", "Coffee", 2.50, "A short, intense shot with a rich golden crema."),
        new Product(5, "Cappuccino", "Coffee", 3.80, "Equal parts espresso, steamed milk and velvety foam."),
        new Product(6, "Caramel Macchiato", "Coffee", 4.50, "Vanilla, steamed milk, espresso and a caramel drizzle."),
        new Product(7, "Iced Americano", "Cold", 3.20, "Espresso over ice and cold water. Clean and refreshing."),
        new Product(8, "Cold Brew", "Cold", 4.00, "Slow-steeped for 18 hours. Smooth, low acidity."),
        new Product(9, "Iced Mocha", "Cold", 4.60, "Espresso, chocolate and milk poured over ice."),
        new Product(10, "Chocolate Cake", "Dessert", 4.25, "Moist dark chocolate sponge with ganache."),
        new Product(11, "Butter Croissant", "Dessert", 2.90, "Flaky, golden and baked fresh every morning."),
        new Product(12, "Cheesecake", "Dessert", 4.75, "Creamy New York style on a biscuit base.")
    ));
    private final Map<String,User> users = new LinkedHashMap<>();
    private final List<Order> orders = new ArrayList<>();
    private int nextProduct=13, nextOrder=1001;
    public User current;
    // Fast, local demo fulfillment. Manager can switch to manual mode.
    private boolean autoFulfill=true;
    public boolean autoFulfill(){return autoFulfill;}
    public void setAutoFulfill(boolean enabled){
        admin();
        autoFulfill=enabled;
        if(enabled){long now=System.nanoTime(); for(Order o:orders) if(o.stage<2)o.stageSince=now;}
    }
    /** Called on Swing EDT. No network or actual cafe is involved. */
    public boolean tick(long now){
        if(!autoFulfill)return false;
        boolean changed=false;
        for(Order o:orders){
            while(o.stage<2){
                long delay=(o.stage==0?2L:4L)*1_000_000_000L;
                if(now-o.stageSince<delay)break;
                transition(o,o.stageSince+delay);changed=true;
            }
        }
        return changed;
    }
    private void transition(Order o,long now){
        if(o.stage>=2)return;
        o.stage++;
        o.stageSince=now;
        if(o.stage==2)users.get(o.owner).points+=(int)Math.floor(o.total*10);
    }
    public Store() {
        users.put("0770000000",new User("0770000000","William","1234",false));
        users.put("admin",new User("admin","Cafe manager","admin123",true));
    }
    public boolean login(String phone, String password) {
        User u=users.get(phone);
        if(u==null || !u.password.equals(password)) return false;
        current=u; return true;
    }
    public String register(String phone,String name,String password) {
        if(!phone.matches("[0-9]{10,11}")) return "phone";
        if(users.containsKey(phone)) return "duplicate";
        if(name.isBlank()) return "name";
        if(password.length()<4) return "password";
        current=new User(phone,name.trim(),password,false); users.put(phone,current); return "";
    }
    public void logout() { current=null; }
    private void customer() { if(current==null || current.admin) throw new IllegalStateException("Customer session required"); }
    private void admin() { if(current==null || !current.admin) throw new IllegalStateException("Manager session required"); }
    public List<CartItem> cart() { customer(); return current.cart; }
    public boolean add(Product p, Options options, int qty) {
        customer();
        if(!menu.contains(p) || qty<1 || qty>20) return false;
        if(p.category().equals("Dessert")) options=defaults(p);
        for(CartItem c:cart()) if(c.product.equals(p)&&c.options.equals(options)) {
            if(c.qty+qty>20) return false; c.qty+=qty; return true;
        }
        cart().add(new CartItem(p,options,qty)); return true;
    }
    public boolean validCart() { return cart().stream().allMatch(c->menu.contains(c.product)); }
    public int count() { return cart().stream().mapToInt(c->c.qty).sum(); }
    public double total() { return moneyRound(cart().stream().mapToDouble(CartItem::total).sum()); }
    public Order placeOrder(String type) {return placeOrder(type,"Cash");}
    public Order placeOrder(String type,String payment) {
        if("Card".equals(payment))throw new IllegalArgumentException("Card details required");
        return finishOrder(type,payment);
    }
    public Order placeCardOrder(String type,String name,String number,String expiry,char[] cvv){
        customer();
        String error=CardValidator.validate(name,number,expiry,cvv);
        if(!error.isEmpty())throw new IllegalArgumentException(error);
        return finishOrder(type,"Card");
    }
    private Order finishOrder(String type,String payment) {
        customer(); if(!Arrays.asList(PAYMENT_METHODS).contains(payment))throw new IllegalArgumentException("Unknown payment method"); if(cart().isEmpty() || !validCart()) throw new IllegalStateException("Cart unavailable");
        List<Line> lines=new ArrayList<>();
        for(CartItem c:cart()) lines.add(new Line(c.product.name(),c.customization(),c.qty,c.unit()));
        Order o=new Order(nextOrder++,current,type,lines,total(),payment); orders.add(o); cart().clear(); return o;
    }
    public List<Order> myOrders() { customer(); return orders.stream().filter(o->o.owner.equals(current.phone)).toList(); }
    public List<Order> allOrders() { admin(); return List.copyOf(orders); }
    public int customerCount() { admin(); return (int)users.values().stream().filter(u->!u.admin).count(); }
    public void advance(Order o) {
        admin(); if(!orders.contains(o)||o.stage>=2) return;
        transition(o,System.nanoTime());
    }
    /** A fixed loyalty reward; no coupon or discount code is used. */
    public Order redeem(String type) {
        customer();
        if(current.points<300) throw new IllegalStateException("Not enough points");
        Product reward=menu.stream().filter(p->p.id()==4 && p.category().equals("Coffee")).findFirst().orElseThrow(()->new IllegalStateException("Reward unavailable"));
        current.points-=300;
        Order o=new Order(nextOrder++,current,type,List.of(new Line(reward.name(),"Medium / Loyalty reward",1,0)),0,"Reward");
        orders.add(o);return o;
    }
    public boolean rewardAvailable() { return menu.stream().anyMatch(p->p.id()==4 && p.category().equals("Coffee")); }
    public void favorite(Product p) {
        customer(); if(!current.favorites.remove(p.id())) current.favorites.add(p.id());
    }
    public void rate(Product p,int n) { customer(); if(n>=1&&n<=5) current.ratings.put(p.id(),n); }
    public double rating(Product p) { return users.values().stream().filter(u->u.ratings.containsKey(p.id())).mapToInt(u->u.ratings.get(p.id())).average().orElse(0); }
    public long ratingCount(Product p) { return users.values().stream().filter(u->u.ratings.containsKey(p.id())).count(); }
    public Product saveProduct(Product old,String name,String cat,double price,String desc) {
        admin(); if(name.isBlank() || !Arrays.asList(CATEGORIES).subList(1,5).contains(cat) || !Double.isFinite(price) || price<.50 || price>999) throw new IllegalArgumentException("Invalid product");
        Product p=new Product(old==null?nextProduct++:old.id(),name.trim(),cat,moneyRound(price),desc.trim());
        if(old==null) menu.add(p); else menu.set(menu.indexOf(old),p);
        return p;
    }
    public void removeProduct(Product p) { admin(); menu.remove(p); }
    public static double moneyRound(double n) { return BigDecimal.valueOf(n).setScale(2,RoundingMode.HALF_UP).doubleValue(); }
}
