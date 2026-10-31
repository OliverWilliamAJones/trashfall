package org.binfinite.trashfall.fx;

/** A bounded decorative field. Its time is supplied by the existing presentation clock. */
final class SnowField {
    static final int MAX_PARTICLES=24;
    private final int[] x=new int[MAX_PARTICLES],y=new int[MAX_PARTICLES];
    private int count;
    static int countForWidth(double width) {return width<620?20:24;}
    void position(double width,double height,double seconds) {
        if(!Double.isFinite(width) || !Double.isFinite(height) || !Double.isFinite(seconds)
                || width<0 || height<0 || seconds<0)throw new IllegalArgumentException("Invalid snow viewport/time");
        count=countForWidth(width);int columns=count/4;
        for(int i=0;i<count;i++) {
            int size=size(i),row=i/columns,col=i%columns;
            double start=(row+.15+.7*fraction(i,11))/4*height;
            double span=height+size,distance=start+size+seconds*speed(i);
            long cycle=(long)Math.floor(distance/span);
            y[i]=(int)Math.floor(distance-cycle*span-size);
            // Each particle changes its horizontal jitter only while recycling off the top.
            double across=(col+.15+.7*fraction(i,cycle*31+17))/columns*width;
            x[i]=(int)Math.floor(Math.clamp(across+Math.sin(seconds*.45+i)*1.5,4,Math.max(4,width-size-4)));
        }
    }
    private static double fraction(int index,long salt) {
        long value=(index+1)*0x9e3779b9L+salt*0x85ebca6bL;
        value=(value^(value>>>16))*0x45d9f3bL;value^=value>>>16;
        return (value&65535)/65536.0;
    }
    int count() {return count;}
    int x(int index) {return x[index];}
    int y(int index) {return y[index];}
    int size(int index) {return index%5==0 ? (index%2==0?9:7) : 3;}
    double speed(int index) {return 40+Math.floor(fraction(index,71)*16);}
}
