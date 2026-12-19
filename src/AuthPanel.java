import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;
public class AuthPanel extends JPanel {
    AuthPanel(App a) {
        setLayout(new BorderLayout(20,20)); setBackground(Theme.bg); setBorder(new EmptyBorder(12,20,12,20));
        JPanel col=Widgets.col();col.setBorder(new EmptyBorder(8,12,14,12));
        JPanel settings=Widgets.row(); settings.add(Widgets.button(Theme.dark?Theme.tr("Light","فاتح"):Theme.tr("Dark","داكن"),false,()->{Theme.dark=!Theme.dark;Theme.update();a.show("auth");}));settings.add(Widgets.button(Theme.arabic?"EN":"عربي",false,()->{Theme.arabic=!Theme.arabic;a.show("auth");}));col.add(settings);
        Widgets.gap(col,7);
        JPanel hero=Widgets.col();hero.add(new Widgets.Art(null,a.signup?75:130));
        JLabel brand=Widgets.label("CoffTea",20,true);brand.setForeground(Theme.gold);brand.setHorizontalAlignment(SwingConstants.CENTER);brand.setMaximumSize(new Dimension(Integer.MAX_VALUE,25));hero.add(brand);col.add(hero);
        Widgets.gap(col,18);
        JLabel title=Widgets.label(a.signup?Theme.tr("Sign Up","إنشاء حساب"):Theme.tr("Sign In","تسجيل الدخول"),30,true);title.setHorizontalAlignment(SwingConstants.CENTER);title.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));col.add(title);
        Widgets.gap(col,16);
        JTextField phone=Widgets.field(""),name=Widgets.field("");JPasswordField pass=Widgets.password(),confirm=Widgets.password();
        Widgets.form(col,Theme.tr("Phone number or username","رقم الهاتف أو اسم المستخدم"),phone);
        if(a.signup)Widgets.form(col,Theme.tr("Full name","الاسم الكامل"),name);
        Widgets.form(col,Theme.tr("Password","كلمة المرور"),pass);
        if(a.signup)Widgets.form(col,Theme.tr("Confirm password","تأكيد كلمة المرور"),confirm);
        JCheckBox visible=new JCheckBox(Theme.tr("Show password","إظهار كلمة المرور"));visible.setOpaque(false);visible.setForeground(Theme.ink); char echo=pass.getEchoChar();visible.addActionListener(e->{pass.setEchoChar(visible.isSelected()?0:echo);confirm.setEchoChar(visible.isSelected()?0:echo);});col.add(visible);
        JLabel status=Widgets.label(" ",13,false);status.setForeground(new Color(0xE57373)); Widgets.gap(col,8);
        Runnable submit=()->{
            String p=phone.getText().trim(), pw=new String(pass.getPassword());
            if(a.signup){
                if(!pw.equals(new String(confirm.getPassword()))){status.setText(Theme.tr("Passwords do not match","كلمتا المرور غير متطابقتين"));return;}
                String error=a.store.register(p,name.getText(),pw);
                if(!error.isEmpty()){status.setText(switch(error){case "phone"->Theme.tr("Enter 10–11 digits","أدخل ١٠ إلى ١١ رقماً");case "duplicate"->Theme.tr("Phone is already registered","الهاتف مسجل مسبقاً");case "name"->Theme.tr("Enter your name","أدخل اسمك");default->Theme.tr("Use at least 4 characters","استخدم أربعة أحرف على الأقل");});return;}
            }else if(!a.store.login(p,pw)){status.setText(Theme.tr("Incorrect phone or password","رقم الهاتف أو كلمة المرور غير صحيحة"));return;}
            a.show(a.store.current.admin?"admin":"home");
        };
        col.add(status);col.add(Widgets.full(a.signup?Theme.tr("Register","تسجيل"):Theme.tr("Sign in","دخول"),true,submit));
        pass.addActionListener(e->{if(a.signup)confirm.requestFocusInWindow();else submit.run();});confirm.addActionListener(e->submit.run());
        Widgets.gap(col,12);col.add(Widgets.full(a.signup?Theme.tr("Back to sign in","العودة للدخول"):Theme.tr("Create an account","إنشاء حساب"),false,()->{a.signup=!a.signup;a.show("auth");}));
        add(Widgets.scroll(Widgets.wrap(col)),BorderLayout.CENTER);
    }
}
