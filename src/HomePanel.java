import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;
public class HomePanel extends JPanel {
    final App a; final JPanel grid=new JPanel(new GridLayout(0,2,10,10)); final JLabel results=Widgets.muted("");
    HomePanel(App a){
        this.a=a;setBackground(Theme.bg);setLayout(new BorderLayout(12,12));setBorder(new EmptyBorder(14,14,14,14));
        JPanel top=Widgets.col();top.add(Widgets.label(a.favoritesOnly?Theme.tr("Your favorites","مفضلتك"):Theme.tr("Menu","القائمة"),25,true));Widgets.gap(top,5);
        JTextField search=Widgets.field(a.query);search.setToolTipText(Theme.tr("Search products","ابحث عن منتج"));
        JPanel searchRow=Widgets.border();searchRow.add(search,BorderLayout.CENTER);searchRow.add(Widgets.button(Theme.tr("Clear","مسح"),false,()->search.setText("")),BorderLayout.EAST);
        top.add(Widgets.muted(Theme.tr("Search the menu","ابحث في القائمة")));Widgets.gap(top,4);top.add(searchRow);Widgets.gap(top,9);
        JPanel filters=new JPanel(new GridLayout(1,5,4,0));filters.setOpaque(false);
        for(String item:Store.CATEGORIES){
            JButton chip=Widgets.button(Theme.word(item),a.category.equals(item),()->{a.category=item;a.show("home");});chip.setFont(Theme.font(11,true));chip.setBorder(BorderFactory.createEmptyBorder(9,2,9,2));filters.add(chip);
        }
        top.add(filters);Widgets.gap(top,8);top.add(results);add(top,BorderLayout.NORTH);
        grid.setOpaque(false);add(Widgets.scroll(Widgets.wrap(grid)),BorderLayout.CENTER);
        search.getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){change();}public void removeUpdate(DocumentEvent e){change();}public void changedUpdate(DocumentEvent e){change();}void change(){a.query=search.getText();rebuild();}});
        rebuild();
    }
    void rebuild(){
        grid.removeAll();int n=0;
        String q=a.query.trim().toLowerCase(java.util.Locale.ROOT);
        for(Store.Product p:a.store.menu){
            if(a.favoritesOnly&&!a.store.current.favorites.contains(p.id()))continue;
            if(!a.category.equals("All")&&!a.category.equals(p.category()))continue;
            if(!q.isEmpty()&&!(p.name()+" "+Theme.product(p.name())+" "+p.description()+" "+Theme.description(p)+" "+Theme.word(p.category())).toLowerCase(java.util.Locale.ROOT).contains(q))continue;
            grid.add(product(p));n++;
        }
        if(n==0)grid.add(Widgets.label(Theme.tr("No matching products","لا توجد نتائج"),16,true));
        results.setText(n+" "+Theme.tr("products","منتج"));grid.revalidate();grid.repaint();
    }
    JPanel product(Store.Product p){
        JPanel c=Widgets.card();
        JPanel art=Widgets.border();art.add(new Widgets.Art(p,105),BorderLayout.CENTER);JButton heart=Widgets.button(a.store.current.favorites.contains(p.id())?"♥":"♡",false,()->{a.store.favorite(p);rebuild();});heart.setToolTipText(Theme.tr("Favorite","مفضلة"));heart.setFont(Theme.font(14,true));heart.setBorder(BorderFactory.createEmptyBorder(4,6,4,6));JPanel heartWrap=Widgets.col();heartWrap.add(heart);art.add(heartWrap,BorderLayout.EAST);c.add(art);
        Widgets.gap(c,4);c.add(Widgets.muted(Theme.word(p.category())));c.add(Widgets.label("<html>"+Widgets.escape(Theme.product(p.name()))+"</html>",15,true));Widgets.gap(c,5);
        JLabel price=Widgets.label(Widgets.money(p.price()),19,true);price.setForeground(Theme.gold);c.add(price);
        if(a.store.ratingCount(p)>0)c.add(Widgets.muted(String.format(java.util.Locale.US,"★ %.1f (%d)",a.store.rating(p),a.store.ratingCount(p))));
        else c.add(Widgets.muted(Theme.tr("Not rated","بلا تقييم")));
        Widgets.gap(c,8);
        JPanel action=Widgets.border();action.add(Widgets.button(Theme.tr("Details","تفاصيل"),false,()->a.details(p)),BorderLayout.CENTER);
        JButton plus=Widgets.button("+",true,()->{if(a.store.add(p,Store.defaults(p),1)){a.show("home");}else Widgets.message(this,Theme.tr("Maximum 20 per item","الحد الأقصى ٢٠ لكل عنصر"));});plus.setPreferredSize(new Dimension(40,35));plus.setToolTipText(Theme.tr("Add to cart","أضف للسلة"));action.add(plus,BorderLayout.EAST);c.add(action);
return c;
    }
}
