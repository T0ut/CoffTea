import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;
public class CartPanel extends JPanel {
    final App a; final JPanel list=Widgets.col(); final JLabel total=Widgets.label("",28,true); final JComboBox<String> type=Widgets.combo(new String[]{"Dine in","Takeaway"}); final JButton place,clear;
    CartPanel(App a){
        this.a=a;setLayout(new BorderLayout(18,18));setBackground(Theme.bg);setBorder(new EmptyBorder(12,14,14,14));
        JPanel title=Widgets.border();title.add(Widgets.label(Theme.tr("Your cart","سلة المشتريات"),23,true),BorderLayout.WEST);
        clear=Widgets.button(Theme.tr("Clear cart","تفريغ السلة"),false,()->{if(Widgets.confirm(this,Theme.tr("Remove all items?","حذف جميع العناصر؟"))){a.store.cart().clear();a.show("cart");}});title.add(clear,BorderLayout.EAST);add(title,BorderLayout.NORTH);
        add(Widgets.scroll(Widgets.wrap(list)),BorderLayout.CENTER);
        JPanel summary=Widgets.card();summary.add(Widgets.label(Theme.tr("Order summary","ملخص الطلب"),22,true));Widgets.gap(summary,6);
        summary.add(total);Widgets.gap(summary,6);
        place=Widgets.full(Theme.tr("Continue to checkout","متابعة الدفع"),true,()->{if(a.store.cart().isEmpty())return;if(!a.store.validCart()){Widgets.message(this,Theme.tr("Remove unavailable or changed items first.","احذف المنتجات غير المتاحة أو المعدلة أولاً."));return;}a.show("checkout");});summary.add(place);add(summary,BorderLayout.SOUTH);refresh();
    }
    void refresh(){
        list.removeAll();
        if(a.store.cart().isEmpty()){list.add(Widgets.label(Theme.tr("Your cart is empty","سلتك فارغة"),22,true));Widgets.gap(list,12);list.add(Widgets.button(Theme.tr("Browse menu","تصفح القائمة"),true,()->a.show("home")));}
        for(Store.CartItem it:a.store.cart()){
            JPanel c=Widgets.card();c.add(Widgets.label(Theme.product(it.product.name()),20,true));
            if(!a.store.menu.contains(it.product))c.add(Widgets.label(Theme.tr("Unavailable / changed — remove this item","متغير أو غير متاح — احذف العنصر"),14,true));
            if(!it.customization().isEmpty())c.add(Widgets.description(it.customization()));
            c.add(Widgets.muted(Widgets.money(it.unit())+" × "+it.qty+" = "+Widgets.money(it.total())));
            JPanel controls=Widgets.row();controls.add(Widgets.button("−",false,()->{if(it.qty>1)it.qty--;refresh();}));controls.add(Widgets.label(String.valueOf(it.qty),16,true));controls.add(Widgets.button("+",false,()->{if(it.qty<20)it.qty++;refresh();}));controls.add(Widgets.button(Theme.tr("Remove","حذف"),false,()->{a.store.cart().remove(it);refresh();}));c.add(controls);list.add(c);Widgets.gap(list,10);
        }
        total.setText(Widgets.money(a.store.total()));place.setEnabled(!a.store.cart().isEmpty()&&a.store.validCart());clear.setEnabled(!a.store.cart().isEmpty());list.revalidate();list.repaint();
        // Refresh the count in the navigation without resetting the selected order type.
        if(a.root.getComponentCount()>0){Component h=((BorderLayout)a.root.getLayout()).getLayoutComponent(BorderLayout.SOUTH);if(h!=null){a.root.remove(h);a.root.add(a.navigation(),BorderLayout.SOUTH);a.root.revalidate();a.root.repaint();}}
    }
}
