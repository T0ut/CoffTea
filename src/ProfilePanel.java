import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;
public class ProfilePanel extends JPanel {
    final App a;
    ProfilePanel(App a){
        this.a=a;setLayout(new BorderLayout());setBackground(Theme.bg);setBorder(new EmptyBorder(12,14,14,14));
        JPanel col=Widgets.col();col.add(Widgets.label(Theme.tr("My account","حسابي"),24,true));Widgets.gap(col,8);
        Store.User user=a.store.current;JPanel identity=Widgets.card();JPanel person=Widgets.border();
        JComponent avatar=new JComponent(){
            {setPreferredSize(new Dimension(66,66));}
            @Override protected void paintComponent(Graphics g0){Graphics2D g=(Graphics2D)g0.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setColor(Theme.brown);g.fillOval(3,3,60,60);g.setColor(Theme.gold);g.drawOval(3,3,59,59);g.setFont(Theme.font(27,true));String initial=user.name.isBlank()?"?":user.name.substring(0,user.name.offsetByCodePoints(0,1)).toUpperCase();g.setColor(Theme.ink);g.drawString(initial,33-g.getFontMetrics().stringWidth(initial)/2,42);g.dispose();}
        };
        person.add(avatar,BorderLayout.WEST);JPanel who=Widgets.col();Widgets.gap(who,8);who.add(Widgets.label("<html>"+Widgets.escape(user.name)+"</html>",20,true));Widgets.gap(who,3);who.add(Widgets.muted(user.phone));person.add(who,BorderLayout.CENTER);identity.add(person);col.add(identity);Widgets.gap(col,8);
        JPanel stats=new JPanel(new GridLayout(1,2,8,0));stats.setOpaque(false);
        stats.add(stat(Theme.tr("Orders","الطلبات"),a.store.myOrders().size(),()->{a.viewed=null;a.orderDetails=false;a.show("orders");}));
        stats.add(stat(Theme.tr("Favorites","المفضلة"),(int)a.store.menu.stream().filter(p->user.favorites.contains(p.id())).count(),()->{a.favoritesOnly=true;a.query="";a.category="All";a.show("home");}));
        col.add(stats);Widgets.gap(col,8);
        JPanel reward=Widgets.card();JPanel heading=Widgets.border();heading.add(Widgets.label(Theme.tr("Loyalty rewards","مكافآت الولاء"),16,true),BorderLayout.WEST);heading.add(Widgets.label("★",23,true),BorderLayout.EAST);reward.add(heading);Widgets.gap(reward,7);
        JPanel points=Widgets.border();JLabel count=Widgets.label(String.valueOf(user.points),34,true);count.setForeground(Theme.gold);points.add(count,BorderLayout.WEST);points.add(Widgets.muted(Theme.tr("of 300 points","من ٣٠٠ نقطة")),BorderLayout.EAST);reward.add(points);Widgets.gap(reward,5);
        JComponent bar=new JComponent(){
            {setPreferredSize(new Dimension(260,9));setMaximumSize(new Dimension(Integer.MAX_VALUE,9));}
            @Override protected void paintComponent(Graphics g0){Graphics2D g=(Graphics2D)g0.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setColor(Theme.field);g.fillRoundRect(0,0,getWidth(),9,9,9);g.setColor(Theme.gold);g.fillRoundRect(0,0,(int)(getWidth()*Math.min(1,user.points/300.0)),9,9,9);g.dispose();}
        };reward.add(bar);Widgets.gap(reward,5);
        reward.add(Widgets.muted(user.points>=300?Theme.tr("Espresso reward unlocked","مكافأة إسبريسو متاحة"):Theme.tr((300-user.points)+" points to a free Espresso","متبقي "+(300-user.points)+" نقطة لإسبريسو مجاني")));Widgets.gap(reward,5);
        JButton redeem=Widgets.full(Theme.tr("Redeem Espresso","استبدال بإسبريسو"),true,()->{
            JComboBox<String> type=Widgets.combo(new String[]{"Dine in","Takeaway"});
            if(JOptionPane.showConfirmDialog(this,type,Theme.tr("Redeem 300 points?","استبدال ٣٠٠ نقطة؟"),JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){try{a.order(a.store.redeem((String)type.getSelectedItem()));}catch(IllegalStateException e){Widgets.message(this,Theme.tr("Reward unavailable","المكافأة غير متاحة"));}}
        });redeem.setEnabled(user.points>=300&&a.store.rewardAvailable());reward.add(redeem);col.add(reward);Widgets.gap(col,8);
        col.add(Widgets.label(Theme.tr("Account settings","إعدادات الحساب"),18,true));Widgets.gap(col,7);JPanel settings=Widgets.card();settings.add(setting(Theme.tr("Edit profile","تعديل الملف الشخصي"),()->editName()));Widgets.gap(settings,6);settings.add(setting(Theme.tr("Change password","تغيير كلمة المرور"),()->changePassword()));col.add(settings);
        add(Widgets.scroll(Widgets.wrap(col)),BorderLayout.CENTER);
    }
    JPanel stat(String name,int n,Runnable action){JPanel c=Widgets.card();c.add(Widgets.label(String.valueOf(n),25,true));JButton b=Widgets.full(name+"  ›",false,action);b.setFont(Theme.font(12,true));c.add(b);return c;}
    JButton setting(String label,Runnable r){return Widgets.full(label+"  ›",false,r);}
    void editName(){
        JPanel form=Widgets.col();JTextField name=Widgets.field(a.store.current.name);Widgets.form(form,Theme.tr("Display name","الاسم"),name);
        if(JOptionPane.showConfirmDialog(this,form,Theme.tr("Edit profile","تعديل الملف الشخصي"),JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            String n=name.getText().trim();if(n.isEmpty()){Widgets.message(this,Theme.tr("Name is required","الاسم مطلوب"));return;}a.store.current.name=n;a.show("profile");
        }
    }
    void changePassword(){
        JPanel form=Widgets.col();JPasswordField old=Widgets.password(),pw=Widgets.password(),again=Widgets.password();Widgets.form(form,Theme.tr("Current password","كلمة المرور الحالية"),old);Widgets.form(form,Theme.tr("New password","كلمة مرور جديدة"),pw);Widgets.form(form,Theme.tr("Confirm password","تأكيد كلمة المرور"),again);
        if(JOptionPane.showConfirmDialog(this,form,Theme.tr("Change password","تغيير كلمة المرور"),JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            String p=new String(pw.getPassword());if(!a.store.current.password.equals(new String(old.getPassword()))||p.length()<4||!p.equals(new String(again.getPassword()))){Widgets.message(this,Theme.tr("Check your password and confirmation (4+ characters).","تحقق من كلمة المرور والتأكيد (٤ أحرف على الأقل)."));return;}a.store.current.password=p;Widgets.message(this,Theme.tr("Password changed","تم تغيير كلمة المرور"));
        }
    }
}
