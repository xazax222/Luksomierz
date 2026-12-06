import pl.luksomierz.SolarEstimate;
import pl.luksomierz.LightSession;
public final class SolarEstimateTest {
 private static void eq(double a,double b){
  if(!Double.isFinite(a)||Math.abs(a-b)>0.0000001)throw new AssertionError(a+" != "+b);
 }
 public static void main(String[] args){
  SolarEstimate.Model[] models=SolarEstimate.Model.values();
  eq(models.length,3);
  eq(models[0].batteryDays,40);eq(models[1].batteryDays,28);eq(models[2].batteryDays,40);
  for(SolarEstimate.Model model:models){
   double daily=100.0/model.batteryDays;
   SolarEstimate.Result dark=SolarEstimate.estimate(model,8,0);
   eq(dark.consumptionPercent(),daily/3);eq(dark.netPercent(),-daily/3);
   SolarEstimate.Result office=SolarEstimate.estimate(model,8,500*8);
   eq(office.recoveredPercent(),daily*4000/150000);eq(office.netPercent(),daily*(4000.0/150000-1.0/3));
   eq(SolarEstimate.estimate(model,8,6250*8).netPercent(),0);
   eq(SolarEstimate.estimate(model,24,150000).netPercent(),0);
   eq(SolarEstimate.estimate(model,8,7600*8).netPercent(),daily*(60800.0/150000-1.0/3));
   eq(SolarEstimate.estimate(model,0,0).netPercent(),0);
   if(!Double.isNaN(SolarEstimate.estimate(model,8,Double.NaN).netPercent()))throw new AssertionError("Missing reading");
   if(!Double.isNaN(SolarEstimate.estimate(model,-1,50).netPercent()))throw new AssertionError("Negative duration");
   if(!Double.isNaN(SolarEstimate.estimate(model,1,-1).netPercent()))throw new AssertionError("Negative exposure");
   LightSession s=new LightSession();s.start();s.sample(500,1000);s.advance(3601000);
   s.sample(1500,3601000);s.advance(7201000);s.stop(7201000);
   eq(SolarEstimate.estimate(model,s.durationMillis()/3600000.0,s.dose()).netPercent(),daily*(2000.0/150000-2.0/24));
   eq(SolarEstimate.estimate(model,8,s.projected8Hours()).recoveredPercent(),daily*8000/150000);
  }
  System.out.println("SolarEstimate: all tests passed");
 }
}
