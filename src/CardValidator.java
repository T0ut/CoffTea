import java.time.YearMonth;
import java.util.Set;

/** Offline format checks. This application accepts only public test card numbers. */
public final class CardValidator {
    private static final Set<String> TEST_NUMBERS=Set.of("4242424242424242","4111111111111111","5555555555554444");
    private CardValidator(){}
    public static String validate(String name,String number,String expiry,char[] cvv){
        if(name==null||name.trim().length()<2||!name.matches("[\\p{L} .'-]+"))return "name";
        if(number==null||!number.matches("[0-9 -]+"))return "number";
        String digits=number.replaceAll("[ -]","");
        if(digits.length()!=16||!luhn(digits))return "number";
        if(!TEST_NUMBERS.contains(digits))return "test";
        if(expiry==null||!expiry.trim().matches("(0[1-9]|1[0-2])/[0-9]{2}"))return "expiry";
        String[] date=expiry.trim().split("/");
        YearMonth month=YearMonth.of(2000+Integer.parseInt(date[1]),Integer.parseInt(date[0]));
        if(month.isBefore(YearMonth.now()))return "expired";
        if(cvv==null||cvv.length!=3)return "cvv";
        for(char c:cvv)if(c<'0'||c>'9')return "cvv";
        return "";
    }
    static boolean luhn(String digits){
        int sum=0;boolean twice=false;
        for(int i=digits.length()-1;i>=0;i--){char c=digits.charAt(i);if(c<'0'||c>'9')return false;int n=c-'0';if(twice){n*=2;if(n>9)n-=9;}sum+=n;twice=!twice;}
        return sum%10==0;
    }
}
