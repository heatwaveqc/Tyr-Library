package io.github.heatwaveqc.tyr.library.condition;

/** Numeric thresholds and inclusive cyclic windows with caller-selected period. */
public final class ConditionBounds {
    private ConditionBounds(){}
    public static double threshold(double value,double min,double max){
        if(!Double.isFinite(value)||value<min||value>max)throw new IllegalArgumentException("Invalid condition value");
        return value;
    }
    public record CyclicWindow(int start,int end,int period){
        public CyclicWindow{
            if(period<1||start<0||start>=period||end<0||end>=period)
                throw new IllegalArgumentException("Invalid time window");
        }
        public boolean contains(long time){
            long t=Math.floorMod(time,(long)period);
            return start<=end?t>=start&&t<=end:t>=start||t<=end;
        }
    }
}
