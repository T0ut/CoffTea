import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;
public class DetailsPanel extends JPanel {
    final App a; final Store.Product p; final JComboBox<String> size=Widgets.combo(Store.SIZES),milk=Widgets.combo(Store.MILKS),sugar=Widgets.combo(Store.SUGARS),temp=Widgets.combo(Store.TEMPS),flavor=Widgets.combo(Store.FLAVORS);
    final JSpinner shots=new JSpinner(new SpinnerNumberModel(0,0,3,1)),qty=new JSpinner(new SpinnerNumberModel(1,1,20,1));
    final JPanel art=Widgets.border(); final JLabel total=Widgets.label("",26,true); final boolean dessert;
    DetailsPanel(App a,Store.Product p){
        this.a=a;this.p=p;dessert=p.category().equals("Dessert");setBackground(Theme.bg);setLayout(new BorderLayout(18,18));setBorder(new EmptyBorder(12,14,14,14));
        JPanel left=Widgets.col();left.add(Widgets.button(Theme.tr("Back to menu","العودة للقائمة"),false,()->a.show("home")));Widgets.gap(left,12);
        art.setMaximumSize(new Dimension(Integer.MAX_VALUE,105));art.setPreferredSize(new Dimension(320,105));left.add(art);Widgets.gap(left,14);left.add(Widgets.label("<html>"+Widgets.escape(Theme.product(p.name()))+"</html>",23,true));left.add(Widgets.muted(Theme.word(p.category())+" / "+Widgets.money(p.price())));Widgets.gap(left,12);left.add(Widgets.description(Theme.description(p)));Widgets.gap(left,12);
        JPanel rating=Widgets.row();JComboBox<String> score=Widgets.combo(new String[]{"1","2","3","4","5"});score.setSelectedItem(String.valueOf(a.store.current.ratings.getOrDefault(p.id(),5)));rating.add(Widgets.muted(Theme.tr("Rating","التقييم")));rating.add(score);rating.add(Widgets.button(Theme.tr("Save rating","حفظ التقييم"),false,()->{a.store.rate(p,Integer.parseInt((String)score.getSelectedItem()));Widgets.message(this,Theme.tr("Rating saved","تم حفظ التقييم"));}));JPanel feedback=Widgets.col();feedback.add(rating);feedback.add(Widgets.button(a.store.current.favorites.contains(p.id())?Theme.tr("Remove favorite","حذف من المفضلة"):Theme.tr("Add favorite","أضف للمفضلة"),false,()->{a.store.favorite(p);a.show("details");}));
        JPanel form=Widgets.card();form.add(Widgets.label(dessert?Theme.tr("Your selection","اختيارك"):Theme.tr("Make it yours","خصص مشروبك"),25,true));Widgets.gap(form,14);
        Widgets.styleSpinner(qty);Widgets.styleSpinner(shots);
        Store.Options draft=a.draftOptions==null?Store.defaults(p):a.draftOptions;
        size.setSelectedItem(draft.size());milk.setSelectedItem(draft.milk());sugar.setSelectedItem(draft.sugar());temp.setSelectedItem(draft.temperature());flavor.setSelectedItem(draft.flavor());shots.setValue(draft.shots());qty.setValue(a.draftQty);
        if(!dessert){
            JPanel fields=new JPanel(new GridLayout(0,2,12,6));fields.setOpaque(false);
            fields(fields,Theme.tr("Size","الحجم"),size);fields(fields,Theme.tr("Milk","الحليب"),milk);fields(fields,Theme.tr("Sugar","السكر"),sugar);fields(fields,Theme.tr("Temperature","الحرارة"),temp);fields(fields,Theme.tr("Flavor","النكهة"),flavor);fields(fields,Theme.tr("Extra espresso shots","جرعات إسبريسو إضافية"),shots);form.add(fields);
        }
        Widgets.form(form,Theme.tr("Quantity","الكمية"),qty);JPanel checkout=Widgets.card();checkout.add(total);checkout.add(Widgets.full(Theme.tr("Add to cart","إضافة للسلة"),true,()->{try{qty.commitEdit();shots.commitEdit();}catch(Exception ex){Widgets.message(this,Theme.tr("Invalid quantity","كمية غير صالحة"));return;}if(a.store.add(p,options(),(Integer)qty.getValue()))a.show("cart");else Widgets.message(this,Theme.tr("Maximum 20 per item","الحد الأقصى ٢٠ لكل عنصر"));}));Widgets.gap(left,10);left.add(form);Widgets.gap(left,10);left.add(feedback);add(Widgets.scroll(Widgets.wrap(left)),BorderLayout.CENTER);add(checkout,BorderLayout.SOUTH);
        for(JComboBox<String> b:java.util.List.of(size,milk,sugar,temp,flavor))b.addActionListener(e->sync());qty.addChangeListener(e->sync());shots.addChangeListener(e->sync());sync();
    }
    void fields(JPanel parent,String label,JComponent comp){JPanel f=Widgets.col();Widgets.form(f,label,comp);parent.add(f);}
    Store.Options options(){return dessert?Store.defaults(p):new Store.Options((String)size.getSelectedItem(),(String)milk.getSelectedItem(),(String)sugar.getSelectedItem(),(String)temp.getSelectedItem(),(String)flavor.getSelectedItem(),(Integer)shots.getValue());}
    void sync(){Store.Options o=options();a.draftOptions=o;a.draftQty=(Integer)qty.getValue();total.setText(Widgets.money(Math.max(0,p.price()+(dessert?0:o.extra()))*(Integer)qty.getValue()));art.removeAll();art.add(new Widgets.Art(p,105,o));art.revalidate();art.repaint();}
}
