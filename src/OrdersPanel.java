import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;
import java.time.format.DateTimeFormatter;
import java.util.*;
public class OrdersPanel extends JPanel {
    OrdersPanel(App a){
        setLayout(new BorderLayout(12,12));setBackground(Theme.bg);setBorder(new EmptyBorder(12,14,14,14));add(Widgets.label(Theme.tr("Your orders","طلباتك"),24,true),BorderLayout.NORTH);
        java.util.List<Store.Order> orders=new ArrayList<>(a.store.myOrders());Collections.reverse(orders);
        if(a.viewed==null||!orders.contains(a.viewed))a.viewed=orders.isEmpty()?null:orders.get(0);
        JPanel content=Widgets.col();
        if(a.viewed==null){JPanel empty=Widgets.card();empty.add(new Widgets.Art(null,95));empty.add(Widgets.label(Theme.tr("No orders yet","لا توجد طلبات بعد"),19,true));Widgets.gap(empty,10);empty.add(Widgets.full(Theme.tr("Browse menu","تصفح القائمة"),true,()->a.show("home")));content.add(empty);}
        else {
            Store.Order o=a.viewed;
            JPanel card=tracking(o,a.store.autoFulfill());Widgets.gap(card,10);
            JPanel summary=Widgets.border();JPanel method=Widgets.col();method.add(Widgets.muted(CheckoutPanel.paymentName(o.payment)));method.add(Widgets.muted(CheckoutPanel.paymentStatus(o.payment)));summary.add(method,BorderLayout.WEST);JLabel sum=Widgets.label(Widgets.money(o.total),21,true);summary.add(sum,BorderLayout.EAST);card.add(summary);Widgets.gap(card,10);
            card.add(Widgets.full(a.orderDetails?Theme.tr("Hide receipt","إخفاء الفاتورة"):Theme.tr("View receipt","عرض الفاتورة"),false,()->{a.orderDetails=!a.orderDetails;a.show("orders");}));
            content.add(card);
            if(a.orderDetails){Widgets.gap(content,10);content.add(receipt(o));}
            if(orders.size()>1){Widgets.gap(content,18);content.add(Widgets.label(Theme.tr("Other orders","طلبات أخرى"),18,true));Widgets.gap(content,8);
                for(Store.Order past:orders){if(past==o)continue;JPanel row=Widgets.card();JPanel line=Widgets.border();JPanel text=Widgets.col();text.add(Widgets.label("#"+past.id+" · "+Widgets.money(past.total),16,true));text.add(Widgets.muted(Theme.word(Store.STATUSES[past.stage])+" · "+past.time.format(DateTimeFormatter.ofPattern("dd MMM, HH:mm"))));line.add(text,BorderLayout.CENTER);line.add(Widgets.button("›",false,()->a.order(past)),BorderLayout.EAST);row.add(line);content.add(row);Widgets.gap(content,7);}
            }
        }
        add(Widgets.scroll(Widgets.wrap(content)),BorderLayout.CENTER);
    }
    static JPanel tracking(Store.Order o, boolean automatic){
        JPanel c=Widgets.card();JPanel top=Widgets.border();top.add(Widgets.muted(Theme.tr("Order","الطلب")+" #"+o.id),BorderLayout.WEST);top.add(Widgets.muted(Theme.word(o.type)),BorderLayout.EAST);c.add(top);Widgets.gap(c,18);
        JLabel state=Widgets.label(switch(o.stage){case 0->Theme.tr("Order received","تم استلام الطلب");case 1->Theme.tr("Preparing your order","قيد تجهيز الطلب");default->Theme.tr("Ready for pickup!","طلبك جاهز!");},24,true);state.setForeground(Theme.gold);c.add(state);Widgets.gap(c,12);c.add(new Widgets.OrderTimeline(o.stage));Widgets.gap(c,4);
        if(automatic&&o.stage<2)c.add(Widgets.muted(Theme.tr("Demo preparation · automatic","تجهيز تلقائي تجريبي")));
        return c;
    }
    static JPanel receipt(Store.Order o){
        JPanel c=Widgets.card();c.add(Widgets.label(Theme.tr("Receipt","الفاتورة"),18,true));Widgets.gap(c,10);
        for(Store.Line l:o.lines){JPanel line=Widgets.border();line.add(Widgets.label("<html>"+Widgets.escape(l.qty()+" × "+Theme.product(l.name()))+"</html>",14,true),BorderLayout.CENTER);line.add(Widgets.label(Widgets.money(l.qty()*l.unit()),14,true),BorderLayout.EAST);c.add(line);if(!l.options().isBlank())c.add(Widgets.description(l.options()));Widgets.gap(c,10);}
        JSeparator sep=new JSeparator();sep.setForeground(Theme.line);c.add(sep);Widgets.gap(c,9);
        JPanel total=Widgets.border();total.add(Widgets.label(Theme.tr("Total","المجموع"),16,true),BorderLayout.WEST);JLabel val=Widgets.label(Widgets.money(o.total),21,true);val.setForeground(Theme.gold);total.add(val,BorderLayout.EAST);c.add(total);Widgets.gap(c,7);
        c.add(Widgets.muted(CheckoutPanel.paymentName(o.payment)+" · "+CheckoutPanel.paymentStatus(o.payment)));return c;
    }
    // Manager gets full receipt and customer identity.
    static JPanel orderCard(Store.Order o){JPanel c=tracking(o,false);c.add(Widgets.muted(o.customer));Widgets.gap(c,6);c.add(receipt(o));return c;}
}
