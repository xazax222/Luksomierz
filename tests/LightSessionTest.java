import pl.luksomierz.LightSession;
public class LightSessionTest {
 static void eq(double a,double b){if(Math.abs(a-b)>0.00001||!Double.isFinite(a))throw new AssertionError(a+" != "+b);}
 public static void main(String[] args){
 LightSession s=new LightSession();
 s.start();s.advance(1000);eq(s.durationMillis(),0);
 s.sample(500,1000);s.advance(3601000);eq(s.dose(),500);eq(s.average(),500);eq(s.projected8Hours(),4000);
 s.sample(1500,3601000);s.advance(7201000);eq(s.dose(),2000);eq(s.average(),1000);eq(s.minimum(),500);eq(s.maximum(),1500);
 s.stop(7201000);s.advance(9000000);eq(s.dose(),2000);
 s.start();s.sample(50000,10000000);s.reset(10000000);s.advance(20800000);eq(s.dose(),150000);eq(s.targetPercent(),100);
 s.sample(Double.NaN,20800000);s.sample(-1,20800000);eq(s.current(),50000);
 s.stop(20800000);s.reset(30000000);eq(s.dose(),0);eq(s.durationMillis(),0);
 s.start();s.sample(0,30000000);s.advance(30001000);eq(s.average(),0);
 System.out.println("LightSession: wszystkie testy przeszly");}}
