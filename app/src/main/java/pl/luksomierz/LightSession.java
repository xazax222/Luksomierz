package pl.luksomierz;
public final class LightSession {
 public static final double TARGET_LUX_HOURS=150_000.0;
 private double luxMillis,min=Double.NaN,max=Double.NaN,last=Double.NaN;
 private long millis,lastTime;
 private boolean active;
 public void start(){active=true;last=Double.NaN;}
 public void stop(long now){advance(now);active=false;last=Double.NaN;}
 public boolean isActive(){return active;}
 public boolean hasReading(){return active&&Double.isFinite(last);}
 public double current(){return last;}
 public void sample(double lux,long now){
 if(!active||!Double.isFinite(lux)||lux<0)return;
 if(hasReading()&&now<lastTime)return;
 advance(now);last=lux;lastTime=now;
 min=Double.isNaN(min)?lux:Math.min(min,lux);
 max=Double.isNaN(max)?lux:Math.max(max,lux);}
 public void advance(long now){if(!hasReading()||now<=lastTime)return;long delta=now-lastTime;luxMillis+=last*delta;millis+=delta;lastTime=now;}
 public void reset(long now){luxMillis=0;millis=0;min=hasReading()?last:Double.NaN;max=min;lastTime=now;}
 public double average(){return millis>0?luxMillis/millis:Double.NaN;}
 public double minimum(){return min;}
 public double maximum(){return max;}
 public long durationMillis(){return millis;}
 public double dose(){return luxMillis/3_600_000.0;}
 public double targetPercent(){return 100*dose()/TARGET_LUX_HOURS;}
 public double projected8Hours(){return average()*8;}
}
