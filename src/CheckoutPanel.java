import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;
import java.util.Arrays;
public class CheckoutPanel extends JPanel {
    CheckoutPanel(App a){
        setLayout(new BorderLayout(10,10));setBackground(Theme.bg);setBorder(new EmptyBorder(12,14,14,14));
        JPanel top=Widgets.border();top.add(Widgets.button("‹ "+Theme.tr("Cart","السلة"),false,()->a.show("cart")),BorderLayout.WEST);top.add(Widgets.label(Theme.tr("Checkout","الدفع"),24,true),BorderLayout.CENTER);add(top,BorderLayout.NORTH);
        JPanel content=Widgets.col();
        content.add(Widgets.label(Theme.tr("Order type","نوع الطلب"),16,true));Widgets.gap(content,7);
        JPanel types=new JPanel(new GridLayout(1,2,8,0));types.setOpaque(false);
        for(String t:new String[]{"Dine in","Takeaway"})types.add(Widgets.button(Theme.word(t),t.equals(a.checkoutType),()->{a.checkoutType=t;a.show("checkout");}));
        content.add(types);Widgets.gap(content,8);content.add(Widgets.label(Theme.tr("Payment method","طريقة الدفع"),16,true));Widgets.gap(content,7);
        JPanel methods=new JPanel(new GridLayout(1,2,8,0));methods.setOpaque(false);
        for(String m:Store.PAYMENT_METHODS)methods.add(Widgets.button(paymentName(m),m.equals(a.checkoutPayment),()->{a.checkoutPayment=m;a.show("checkout");}));
        content.add(methods);Widgets.gap(content,8);
        JTextField name=Widgets.field(""),number=Widgets.field(""),expiry=Widgets.field("");JPasswordField cvv=Widgets.password();
        JLabel error=Widgets.label(" ",12,true);error.setForeground(new Color(0xE57373));error.setMaximumSize(new Dimension(Integer.MAX_VALUE,35));error.setVisible(false);
        if(a.checkoutPayment.equals("Card")){
            JPanel form=Widgets.card();form.add(Widgets.label(Theme.tr("Card details","معلومات البطاقة"),17,true));Widgets.gap(form,4);
            form.add(Widgets.muted(Theme.tr("Test card only · no charge","بطاقة اختبار فقط · بدون خصم")));Widgets.gap(form,4);
            compactForm(form,Theme.tr("Cardholder name","اسم حامل البطاقة"),name);
            compactForm(form,Theme.tr("Card number","رقم البطاقة"),number);
            number.setToolTipText("4242 4242 4242 4242");expiry.setToolTipText("MM/YY");
            JPanel fields=new JPanel(new GridLayout(1,2,8,0));fields.setOpaque(false);
            JPanel date=Widgets.col(),code=Widgets.col();compactForm(date,Theme.tr("Expiry (MM/YY)","انتهاء الصلاحية"),expiry);compactForm(code,"CVV",cvv);fields.add(date);fields.add(code);form.add(fields);content.add(form);
        }else{
            JPanel card=Widgets.card();card.add(Widgets.label(Theme.tr("Cash","نقداً"),17,true));Widgets.gap(card,7);card.add(Widgets.muted(Theme.tr("Pay at the cafe","ادفع في المقهى")));content.add(card);
        }
        add(Widgets.scroll(Widgets.wrap(content)),BorderLayout.CENTER);
        JPanel bottom=Widgets.card();JPanel amount=Widgets.border();amount.add(Widgets.label(Theme.tr("Total","المجموع"),15,true),BorderLayout.WEST);JLabel total=Widgets.label(Widgets.money(a.store.total()),24,true);total.setForeground(Theme.gold);amount.add(total,BorderLayout.EAST);bottom.add(amount);Widgets.gap(bottom,9);
        JButton confirm=Widgets.full(Theme.tr("Place order","إرسال الطلب"),true,()->{
            if(a.store.cart().isEmpty()||!a.store.validCart()){Widgets.message(this,Theme.tr("Check your cart first","تحقق من سلتك أولاً"));a.show("cart");return;}
            boolean card=a.checkoutPayment.equals("Card");char[] code=cvv.getPassword();
            try{
                if(card){
                    String invalid=CardValidator.validate(name.getText(),number.getText(),expiry.getText(),code);
                    if(!invalid.isEmpty()){error.setText("<html>"+errorText(invalid)+"</html>");error.setVisible(true);bottom.revalidate();return;}
                }
                if(Widgets.confirm(this,Theme.tr("Confirm order · ","تأكيد الطلب · ")+Widgets.money(a.store.total())+" · "+paymentName(a.checkoutPayment))){
                    Store.Order o=card?a.store.placeCardOrder(a.checkoutType,name.getText(),number.getText(),expiry.getText(),code):a.store.placeOrder(a.checkoutType,"Cash");
                    number.setText("");cvv.setText("");expiry.setText("");name.setText("");a.checkoutPayment="Cash";a.checkoutType="Dine in";a.order(o);
                }
            }finally{Arrays.fill(code,'\0');}
        });confirm.setEnabled(!a.store.cart().isEmpty()&&a.store.validCart());bottom.add(error);bottom.add(confirm);add(bottom,BorderLayout.SOUTH);
    }
    static void compactForm(JPanel parent,String label,JTextField field){
        parent.add(Widgets.muted(label));Widgets.gap(parent,3);
        field.setBorder(new EmptyBorder(5,10,5,10));field.setPreferredSize(new Dimension(150,34));field.setMaximumSize(new Dimension(Integer.MAX_VALUE,34));parent.add(field);Widgets.gap(parent,6);
    }
    static String errorText(String key){return switch(key){
        case "name"->Theme.tr("Enter a valid cardholder name.","أدخل اسم حامل البطاقة.");
        case "number"->Theme.tr("Invalid card number.","رقم البطاقة غير صالح.");
        case "test"->Theme.tr("Use a test card number.","استخدم رقم بطاقة اختبار.");
        case "expiry"->Theme.tr("Enter expiry as MM/YY.","أدخل تاريخ الصلاحية بالشكل MM/YY.");
        case "expired"->Theme.tr("This card has expired.","انتهت صلاحية البطاقة.");
        default->Theme.tr("Enter a 3-digit CVV.","أدخل رمز CVV من ٣ أرقام.");
    };}
    static String paymentName(String m){return switch(m){case "Cash"->Theme.tr("Cash","نقداً");case "Card"->Theme.tr("Card","بطاقة");default->Theme.tr("Loyalty reward","مكافأة الولاء");};}
    static String paymentStatus(String m){return switch(m){case "Cash"->Theme.tr("Pay at cafe","الدفع في المقهى");case "Reward"->Theme.tr("Redeemed","تم الاستبدال");default->Theme.tr("Card format checked","تم التحقق من صيغة البطاقة");};}
}
