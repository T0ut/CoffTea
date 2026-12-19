import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;
import java.util.*;
public class AdminPanel extends JPanel {
    final App a;
    AdminPanel(App a){
        this.a=a;setBackground(Theme.bg);setLayout(new BorderLayout(18,18));setBorder(new EmptyBorder(12,14,14,14));
        JPanel top=Widgets.col();top.add(Widgets.label(Theme.tr("Cafe management","إدارة المقهى"),23,true));
        java.util.List<Store.Order> orders=a.store.allOrders();long active=orders.stream().filter(o->o.stage<2).count();double revenue=orders.stream().filter(o->o.stage==2).mapToDouble(o->o.total).sum();
        JPanel stats=new JPanel(new GridLayout(2,2,8,8));stats.setOpaque(false);stats.add(metric(Theme.tr("Orders","الطلبات"),orders.size()+""));stats.add(metric(Theme.tr("Active","نشطة"),active+""));stats.add(metric(Theme.tr("Completed sales","المبيعات المكتملة"),Widgets.money(revenue)));stats.add(metric(Theme.tr("Customers","الزبائن"),a.store.customerCount()+""));Widgets.gap(top,12);top.add(stats);Widgets.gap(top,8);
        JPanel tabs=Widgets.row();tabs.add(Widgets.button(Theme.tr("Manage orders","إدارة الطلبات"),a.adminTab.equals("orders"),()->{a.adminTab="orders";a.show("admin");}));tabs.add(Widgets.button(Theme.tr("Manage menu","إدارة القائمة"),a.adminTab.equals("menu"),()->{a.adminTab="menu";a.show("admin");}));top.add(tabs);
        JPanel content=Widgets.col();
        if(a.adminTab.equals("orders")){
            JPanel mode=Widgets.card();
            JCheckBox automatic=new JCheckBox(Theme.tr("Automatic demo preparation","تجهيز تجريبي تلقائي"),a.store.autoFulfill());automatic.setOpaque(false);automatic.setForeground(Theme.ink);automatic.setFont(Theme.font(13,true));automatic.addActionListener(e->{a.store.setAutoFulfill(automatic.isSelected());a.show("admin");});mode.add(automatic);
            mode.add(Widgets.wrapped(Theme.tr(a.store.autoFulfill()?"Orders ready in about 6 seconds.":"Manager updates orders manually.",a.store.autoFulfill()?"الطلبات تجهز في نحو ٦ ثوانٍ.":"المدير يحدث حالة الطلب يدوياً.")));content.add(mode);Widgets.gap(content,10);
            if(orders.isEmpty())content.add(Widgets.label(Theme.tr("No orders received","لم تصل طلبات بعد"),20,true));
            ArrayList<Store.Order> sorted=new ArrayList<>(orders);Collections.reverse(sorted);
            for(Store.Order o:sorted){
                JPanel c=OrdersPanel.orderCard(o);if(o.stage<2)c.add(Widgets.button(o.stage==0?Theme.tr("Start preparing","بدء التحضير"):Theme.tr("Mark ready","تحديد كجاهز"),true,()->{a.store.advance(o);a.show("admin");}));content.add(c);Widgets.gap(content,12);
            }
        }else{
            content.add(Widgets.button(Theme.tr("Add product","إضافة منتج"),true,()->edit(null)));Widgets.gap(content,12);
            for(Store.Product p:a.store.menu){
                JPanel c=Widgets.card();c.add(Widgets.label(p.name()+"  ·  "+Widgets.money(p.price()),19,true));c.add(Widgets.wrapped(Theme.word(p.category())+" / "+p.description()));JPanel buttons=Widgets.row();buttons.add(Widgets.button(Theme.tr("Edit","تعديل"),false,()->edit(p)));buttons.add(Widgets.button(Theme.tr("Remove","حذف"),false,()->{if(Widgets.confirm(this,Theme.tr("Remove this product?","حذف هذا المنتج؟"))){a.store.removeProduct(p);a.show("admin");}}));c.add(buttons);content.add(c);Widgets.gap(content,8);
            }
        }
        Widgets.gap(top,9);top.add(content);add(Widgets.scroll(Widgets.wrap(top)),BorderLayout.CENTER);
    }
    JPanel metric(String name,String val){JPanel p=Widgets.card();p.add(Widgets.muted(name));p.add(Widgets.label(val,25,true));return p;}
    void edit(Store.Product p){
        JPanel form=Widgets.col();JTextField name=Widgets.field(p==null?"":p.name()),price=Widgets.field(p==null?"":String.valueOf(p.price())),desc=Widgets.field(p==null?"":p.description());
        JComboBox<String> category=Widgets.combo(Arrays.copyOfRange(Store.CATEGORIES,1,5));if(p!=null)category.setSelectedItem(p.category());
        Widgets.form(form,Theme.tr("Product name","اسم المنتج"),name);Widgets.form(form,Theme.tr("Category","التصنيف"),category);Widgets.form(form,Theme.tr("Price ($)","السعر"),price);Widgets.form(form,Theme.tr("Description","الوصف"),desc);
        if(JOptionPane.showConfirmDialog(this,form,Theme.tr("Product editor","محرر المنتج"),JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            try{a.store.saveProduct(p,name.getText(),(String)category.getSelectedItem(),Double.parseDouble(price.getText()),desc.getText());a.show("admin");}
            catch(IllegalArgumentException ex){Widgets.message(this,Theme.tr("Enter a name and a price from $0.50 to $999.","أدخل اسماً وسعراً بين ٠٫٥ و٩٩٩ دولاراً."));}
        }
    }
}
