import java.awt.*;
import javax.swing.*;
public final class Theme {
    public static boolean dark=true, arabic=false;
    public static Color bg, panel, ink, muted, line, inverse, gold, brown, field;
    static { update(); }
    public static void update() {
        bg=new Color(dark?0x1B1512:0xF7EEE4);
        panel=new Color(dark?0x2A211C:0xFFF8EF);
        ink=new Color(dark?0xF3EBE3:0x32251D);
        muted=new Color(dark?0xA79A8F:0x756155);
        line=new Color(dark?0x49372D:0xE1D2C3);
        gold=new Color(dark?0xC8963E:0x9B6524);
        brown=new Color(dark?0x6B4F3F:0xEADBC8);
        field=new Color(dark?0x342923:0xEFE3D7);
        inverse=new Color(dark?0x1B1512:0xFFFFFF);
        UIManager.put("Panel.background",bg);
        UIManager.put("OptionPane.background",bg);
        UIManager.put("OptionPane.messageForeground",ink);
        UIManager.put("Label.foreground",ink);
        UIManager.put("TextField.background",panel);
        UIManager.put("TextField.foreground",ink);
        UIManager.put("PasswordField.background",panel);
        UIManager.put("PasswordField.foreground",ink);
        UIManager.put("ComboBox.background",panel);
        UIManager.put("ComboBox.foreground",ink);
        UIManager.put("Button.background",panel);
        UIManager.put("Button.foreground",ink);
    }
    public static String tr(String en,String ar) { return arabic?ar:en; }
    public static Font font(int size,boolean bold) { return new Font("SansSerif",bold?Font.BOLD:Font.PLAIN,size); }
    public static String product(String s) {
        if(!arabic)return s;
        return switch(s){
            case "Chai Latte" -> "تشاي لاتيه"; case "Matcha Latte" -> "ماتشا لاتيه"; case "Red Eye Coffee" -> "قهوة ريد آي"; case "Espresso" -> "إسبريسو";
            case "Cappuccino" -> "كابتشينو"; case "Caramel Macchiato" -> "كراميل ماكياتو"; case "Iced Americano" -> "أمريكانو مثلج"; case "Cold Brew" -> "قهوة كولد برو";
            case "Iced Mocha" -> "موكا مثلجة"; case "Chocolate Cake" -> "كيك الشوكولاتة"; case "Butter Croissant" -> "كرواسون بالزبدة"; case "Cheesecake" -> "تشيز كيك"; default->s;
        };
    }
    public static String description(Store.Product p){
        if(!arabic)return p.description();
        return switch(p.description()){
            case "Spiced black tea with steamed milk and a touch of honey." -> "شاي أسود متبل مع الحليب المبخر ولمسة من العسل.";
            case "Ceremonial matcha whisked with silky steamed milk." -> "ماتشا مخفوقة مع حليب مبخر ناعم.";
            case "Fresh drip coffee with an extra shot of espresso." -> "قهوة مقطرة طازجة مع جرعة إسبريسو إضافية.";
            case "A short, intense shot with a rich golden crema." -> "جرعة قهوة مركزة مع رغوة ذهبية.";
            case "Equal parts espresso, steamed milk and velvety foam." -> "إسبريسو وحليب مبخر ورغوة ناعمة.";
            case "Vanilla, steamed milk, espresso and a caramel drizzle." -> "فانيلا وحليب مبخر وإسبريسو مع الكراميل.";
            case "Espresso over ice and cold water. Clean and refreshing." -> "إسبريسو مع الثلج والماء البارد.";
            case "Slow-steeped for 18 hours. Smooth, low acidity." -> "قهوة منقوعة ببطء، ناعمة وقليلة الحموضة.";
            case "Espresso, chocolate and milk poured over ice." -> "إسبريسو وشوكولاتة وحليب فوق الثلج.";
            case "Moist dark chocolate sponge with ganache." -> "كيك شوكولاتة داكنة مع غاناش.";
            case "Flaky, golden and baked fresh every morning." -> "كرواسون ذهبي هش وطازج.";
            case "Creamy New York style on a biscuit base." -> "تشيز كيك كريمي على قاعدة بسكويت.";
            default->p.description();
        };
    }
    public static String word(String s) {
        if(!arabic) return s;
        return switch(s) {
            case "All" -> "الكل"; case "Coffee" -> "قهوة"; case "Tea" -> "شاي"; case "Cold" -> "بارد"; case "Dessert" -> "حلويات";
            case "Small" -> "صغير"; case "Medium" -> "وسط"; case "Large" -> "كبير";
            case "Regular" -> "عادي"; case "Oat" -> "شوفان"; case "Almond" -> "لوز"; case "None" -> "بدون";
            case "Less" -> "قليل"; case "Extra" -> "إضافي"; case "Hot" -> "ساخن"; case "Iced" -> "مثلج";
            case "Vanilla" -> "فانيلا"; case "Caramel" -> "كراميل"; case "Chocolate" -> "شوكولاتة";
            case "Dine in" -> "داخل المقهى"; case "Takeaway" -> "سفري";
            case "Received" -> "تم الاستلام"; case "Preparing" -> "قيد التحضير"; case "Ready" -> "جاهز";
            default -> s;
        };
    }
}
