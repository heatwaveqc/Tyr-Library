package io.github.heatwaveqc.tyr.library.transaction;

/** Floating native payment evidence. No currency, unit conversion or award authority. */
public final class MeasuredPayment {
    private MeasuredPayment(){}
    public static boolean positive(double x){return Double.isFinite(x)&&x>0;}
    public static boolean bounded(double actual,double quoted){return positive(actual)&&positive(quoted)&&actual<=quoted+1e-6;}
    public static boolean fullyFunded(double actual,double quoted){return bounded(actual,quoted)&&Math.abs(actual-quoted)<=1e-6;}
    public static double delta(double before,double after){
        if(!Double.isFinite(before)||!Double.isFinite(after)||before<0||after<0||after>=before)return 0;
        return before-after;
    }
    public static double proven(double before,double after,double reported,double requested){
        if(!positive(reported)||!positive(requested))return 0;
        return Math.min(requested,Math.min(reported,delta(before,after)));
    }
    public static boolean funded(double actual,double price){
        return positive(actual)&&positive(price)&&Math.abs(actual-price)<=Math.max(1e-6,Math.ulp(price)*8);
    }
    public static double credited(double actual,double price){return funded(actual,price)?price:0;}
    /** Personal overdraft is not evidence of real funds; reserve must remain nonnegative. */
    public static double measured(double beforePersonal,double afterPersonal,double beforeReserve,double afterReserve,double quote){
        if(!Double.isFinite(beforePersonal)||!Double.isFinite(afterPersonal)||!Double.isFinite(beforeReserve)||
            !Double.isFinite(afterReserve)||!Double.isFinite(quote)||quote<=0||
            beforePersonal<0||beforeReserve<0||afterReserve<0)return 0;
        double personal=Math.max(0,beforePersonal-Math.max(0,afterPersonal));
        double reserve=Math.max(0,beforeReserve-afterReserve);
        double actual=personal+reserve;
        return actual>0&&actual<=quote+1e-6?actual:0;
    }
}
