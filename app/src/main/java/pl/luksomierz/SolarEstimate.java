package pl.luksomierz;

/**
 * Reference-only linear battery model, not an electrical measurement.
 * Garmin's published runtime and exposure reference are used for each model.
 * Real solar output may be lower (including zero under artificial lighting)
 * or differ from this reference. No per-model efficiency curve is available.
 */
public final class SolarEstimate {
 private SolarEstimate(){}
 public enum Model {
  INSTINCT_2X("Instinct 2X Solar (50 mm)",40),
  INSTINCT_3_45("Instinct 3 Solar (45 mm)",28),
  INSTINCT_3_50("Instinct 3 Solar (50 mm)",40);
  public final String label;
  public final int batteryDays;
  Model(String label,int batteryDays){this.label=label;this.batteryDays=batteryDays;}
  public double dailyConsumptionPercent(){return 100.0/batteryDays;}
 }
 public static final class Result {
  private final double consumption,recovered;
  private Result(double consumption,double recovered){this.consumption=consumption;this.recovered=recovered;}
  public double consumptionPercent(){return consumption;}
  public double recoveredPercent(){return recovered;}
  public double netPercent(){return recovered-consumption;}
 }
 public static Result estimate(Model model,double hours,double luxHours){
  if(model==null||!Double.isFinite(hours)||hours<0||!Double.isFinite(luxHours)||luxHours<0)
   return new Result(Double.NaN,Double.NaN);
  double daily=model.dailyConsumptionPercent();
  return new Result(daily*hours/24.0,daily*luxHours/LightSession.TARGET_LUX_HOURS);
 }
}
