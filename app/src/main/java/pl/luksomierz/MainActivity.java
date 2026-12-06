package pl.luksomierz;
import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.widget.Spinner;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.NumberFormat;
import java.util.Locale;
public final class MainActivity extends Activity implements SensorEventListener {
 private static final int BG=0xff10161b,PANEL=0xff1d2830,WHITE=0xfff4f7f9,MUTED=0xffb5c3cd,GOLD=0xfff5c45a;
 private final LightSession session=new LightSession();
 private final Handler handler=new Handler(Looper.getMainLooper());
 private final NumberFormat number=NumberFormat.getNumberInstance(new Locale("pl","PL"));
 private final NumberFormat batteryNumber=NumberFormat.getNumberInstance(new Locale("pl","PL"));
 private SolarEstimate.Model solarModel=SolarEstimate.Model.INSTINCT_2X;
 private TextView batterySession,batteryForecast,modelInfo;
 private SensorManager manager; private Sensor light;
 private boolean pausedByUser,listening;
 private TextView reading,description,avg,min,max,duration,dose,percent,projection,status,sensorInfo;
 private ProgressBar bar; private Button toggle;
 private final Runnable ticker=new Runnable(){public void run(){session.advance(SystemClock.elapsedRealtime());render();if(listening)handler.postDelayed(this,250);}};
 @Override public void onCreate(Bundle state){super.onCreate(state);number.setMaximumFractionDigits(1);batteryNumber.setMinimumFractionDigits(2);batteryNumber.setMaximumFractionDigits(2);
 try{solarModel=SolarEstimate.Model.valueOf(getPreferences(MODE_PRIVATE).getString("garmin_model",SolarEstimate.Model.INSTINCT_2X.name()));}catch(IllegalArgumentException ignored){}
 manager=(SensorManager)getSystemService(Context.SENSOR_SERVICE);light=manager==null?null:manager.getDefaultSensor(Sensor.TYPE_LIGHT);buildUi();render();}
 private int dp(float x){return Math.round(x*getResources().getDisplayMetrics().density);}
 private GradientDrawable rounded(int c,int radius){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(radius));return d;}
 private TextView text(String value,int sp,int c,boolean bold){TextView t=new TextView(this);t.setText(value);t.setTextSize(sp);t.setTextColor(c);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
 private LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
 private void space(LinearLayout l,int h){l.addView(new View(this),new LinearLayout.LayoutParams(1,dp(h)));}
 private LinearLayout panel(LinearLayout parent){LinearLayout l=vertical();l.setBackground(rounded(PANEL,18));l.setPadding(dp(16),dp(15),dp(16),dp(15));parent.addView(l,new LinearLayout.LayoutParams(-1,-2));return l;}
 private TextView metric(LinearLayout row,String label){LinearLayout col=vertical();col.setPadding(0,0,dp(6),0);row.addView(col,new LinearLayout.LayoutParams(0,-2,1));col.addView(text(label,12,MUTED,false));space(col,4);TextView val=text("—",19,WHITE,true);col.addView(val);return val;}
 private Button button(String name,boolean primary){Button b=new Button(this);b.setText(name);b.setAllCaps(false);b.setTextSize(15);b.setTextColor(primary?BG:WHITE);b.setBackgroundTintList(ColorStateList.valueOf(primary?GOLD:PANEL));b.setMinHeight(dp(48));return b;}
 private void buildUi(){
 ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(BG);
 LinearLayout root=vertical();root.setPadding(dp(18),dp(14),dp(18),dp(20));scroll.addView(root);
 scroll.setOnApplyWindowInsetsListener((v,insets)->{
 if(android.os.Build.VERSION.SDK_INT>=30){android.graphics.Insets i=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());root.setPadding(dp(18)+i.left,dp(14)+i.top,dp(18)+i.right,dp(20)+i.bottom);}
 else{root.setPadding(dp(18)+insets.getSystemWindowInsetLeft(),dp(14)+insets.getSystemWindowInsetTop(),dp(18)+insets.getSystemWindowInsetRight(),dp(20)+insets.getSystemWindowInsetBottom());}
 return android.os.Build.VERSION.SDK_INT>=30?WindowInsets.CONSUMED:insets.consumeSystemWindowInsets();});
 getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
 root.addView(text("Luksomierz 1.1",29,WHITE,true));root.addView(text("Pomiar światła • tryb Garmin Solar",14,MUTED,false));space(root,14);
 LinearLayout live=panel(root);live.addView(text("NATĘŻENIE ŚWIATŁA",12,MUTED,true));space(live,5);
 reading=text("— lx",49,GOLD,true);live.addView(reading);reading.setGravity(Gravity.CENTER_HORIZONTAL);
 description=text("Oczekiwanie na czujnik",14,MUTED,false);description.setGravity(Gravity.CENTER_HORIZONTAL);live.addView(description);space(root,10);
 LinearLayout stats=panel(root);stats.addView(text("Bieżąca sesja",17,WHITE,true));space(stats,12);
 LinearLayout r=new LinearLayout(this);stats.addView(r);avg=metric(r,"Średnia (lx)");min=metric(r,"Min (lx)");max=metric(r,"Max (lx)");space(stats,10);
 duration=text("Czas pomiaru: 00:00:00",14,MUTED,false);stats.addView(duration);space(root,10);
 LinearLayout solar=panel(root);solar.addView(text("Garmin Solar",17,WHITE,true));space(solar,8);
 dose=text("0 lx·h",28,GOLD,true);solar.addView(dose);percent=text("0% z 150 000 lx·h",14,MUTED,false);solar.addView(percent);space(solar,6);
 bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(1000);bar.setProgressTintList(ColorStateList.valueOf(GOLD));bar.setProgressBackgroundTintList(ColorStateList.valueOf(0xff45545f));solar.addView(bar,new LinearLayout.LayoutParams(-1,dp(12)));space(solar,9);
 projection=text("Prognoza dla 8 h: —",14,WHITE,true);solar.addView(projection);space(solar,6);
 solar.addView(text("Cel referencyjny: 3 h × 50 000 lx. To porównanie ekspozycji na światło, nie procent ładowania baterii.",12,MUTED,false));space(root,12);
 LinearLayout buttons=new LinearLayout(this);root.addView(buttons);toggle=button("Wstrzymaj",true);buttons.addView(toggle,new LinearLayout.LayoutParams(0,-2,1));View gap=new View(this);buttons.addView(gap,new LinearLayout.LayoutParams(dp(8),1));Button reset=button("Wyzeruj",false);buttons.addView(reset,new LinearLayout.LayoutParams(0,-2,1));
 toggle.setOnClickListener(v->{pausedByUser=listening;if(pausedByUser)stopMeasurement();else startMeasurement();render();});reset.setOnClickListener(v->{session.reset(SystemClock.elapsedRealtime());render();});toggle.setEnabled(light!=null);reset.setEnabled(light!=null);space(root,8);
 status=text("",13,GOLD,false);root.addView(status);space(root,12);
 LinearLayout batteryPanel=panel(root);
 batteryPanel.addView(text("Bilans baterii Garmin",17,WHITE,true));space(batteryPanel,8);
 batteryPanel.addView(text("Model zegarka",12,MUTED,false));
 Spinner modelSpinner=new Spinner(this,Spinner.MODE_DROPDOWN);
 SolarEstimate.Model[] models=SolarEstimate.Model.values();
 String[] labels=new String[models.length];
 for(int i=0;i<models.length;i++)labels[i]=models[i].label;
 ArrayAdapter<String> modelAdapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,labels);
 modelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
 modelSpinner.setAdapter(modelAdapter);modelSpinner.setSelection(solarModel.ordinal());
 batteryPanel.addView(modelSpinner,new LinearLayout.LayoutParams(-1,dp(48)));
 modelInfo=text("",13,MUTED,false);batteryPanel.addView(modelInfo);space(batteryPanel,10);
 batteryPanel.addView(text("Zmierzona sesja",14,WHITE,true));space(batteryPanel,4);
 batterySession=text("Oczekiwanie na pomiar…",14,WHITE,false);batteryPanel.addView(batterySession);space(batteryPanel,12);
 batteryPanel.addView(text("Prognoza dla 8 godzin pracy",14,WHITE,true));space(batteryPanel,4);
 batteryForecast=text("Oczekiwanie na pomiar…",15,GOLD,false);batteryPanel.addView(batteryForecast);space(batteryPanel,10);
 batteryPanel.addView(text("Zużycie: deklarowany tryb zegarka bez GPS. Odzysk i bilans: wyłącznie liniowy scenariusz referencyjny dla światła dziennego (3 h × 50 000 lx na dobę), nie pomiar prądu ani gwarancja ładowania. Przy lampach biurowych odzysk może wynosić 0. Garmin nie podaje dokładnych krzywych ładowania dla tych modeli.",12,MUTED,false));space(root,10);
 modelSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
 @Override public void onItemSelected(AdapterView<?> parent,View view,int position,long id){
 solarModel=models[position];getPreferences(MODE_PRIVATE).edit().putString("garmin_model",solarModel.name()).apply();renderBattery();}
 @Override public void onNothingSelected(AdapterView<?> parent){}
 });
 sensorInfo=text(light==null?"Brak dostępnego czujnika TYPE_LIGHT.":"Czujnik: "+light.getName()+"\nZakres deklarowany: "+fmt(light.getMaximumRange())+" lx",12,MUTED,false);root.addView(sensorInfo);space(root,8);
 root.addView(text("Połóż telefon ekranem do góry w miejscu pomiaru. Nie zasłaniaj czujnika. Aplikacja nie używa aparatu ani internetu. Pomiar działa tylko przy otwartym ekranie aplikacji.",12,MUTED,false));setContentView(scroll);}
 private String batteryPct(double value,boolean signed){if(!Double.isFinite(value))return "—";if(Math.abs(value)<0.005)value=0;return (signed&&value>0?"+":"")+batteryNumber.format(value)+" p.p.";}
 private String batteryText(SolarEstimate.Result result){
 if(!Double.isFinite(result.netPercent()))return "Oczekiwanie na pomiar…";
 return "Bez solar: "+batteryPct(-result.consumptionPercent(),true)+"\nOdzysk referencyjny: "+batteryPct(result.recoveredPercent(),true)+"\nBilans referencyjny: "+batteryPct(result.netPercent(),true);
 }
 private void renderBattery(){
 if(batterySession==null||batteryForecast==null||modelInfo==null)return;
 modelInfo.setText("Do "+solarModel.batteryDays+" dni bez solar • zużycie "+batteryPct(solarModel.dailyConsumptionPercent(),false)+" / dobę");
 batterySession.setText(batteryText(SolarEstimate.estimate(solarModel,session.durationMillis()/3_600_000.0,session.dose())));
 batteryForecast.setText(batteryText(SolarEstimate.estimate(solarModel,8,session.projected8Hours())));
 }
 private String fmt(double v){return Double.isFinite(v)?number.format(v):"—";}
 private String category(double x){if(!Double.isFinite(x))return "Brak aktualnego odczytu";if(light!=null&&light.getMaximumRange()>0&&x>=light.getMaximumRange())return "Osiągnięto deklarowany limit czujnika";if(x<100)return "Słabe oświetlenie";if(x<300)return "Wnętrze";if(x<1000)return "Typowe oświetlenie biurowe";if(x<10000)return "Jasne wnętrze lub dzień w cieniu";if(x<50000)return "Jasne światło dzienne";return "Co najmniej 50 000 lx";}
 private void render(){if(reading==null)return;reading.setText(fmt(session.current())+" lx");description.setText(category(session.current()));avg.setText(fmt(session.average()));min.setText(fmt(session.minimum()));max.setText(fmt(session.maximum()));long t=session.durationMillis()/1000;duration.setText(String.format(Locale.ROOT,"Czas pomiaru: %02d:%02d:%02d",t/3600,t/60%60,t%60));dose.setText(fmt(session.dose())+" lx·h");percent.setText(fmt(session.targetPercent())+"% z 150 000 lx·h");bar.setProgress((int)Math.min(1000,Math.round(session.targetPercent()*10)));double p=session.projected8Hours();projection.setText(Double.isFinite(p)?"Prognoza dla 8 h: "+fmt(p)+" lx·h ("+fmt(p/LightSession.TARGET_LUX_HOURS*100)+"%)":"Prognoza dla 8 h: —");toggle.setText(listening?"Wstrzymaj":"Wznów");status.setText(light==null?"Brak obsługi czujnika":listening?(session.hasReading()?"● Pomiar aktywny":"Oczekiwanie na pierwszy odczyt…"):pausedByUser?"Pomiar wstrzymany":"Pomiar nieaktywny");renderBattery();}
 private void startMeasurement(){if(light==null||listening||pausedByUser)return;session.start();listening=manager.registerListener(this,light,SensorManager.SENSOR_DELAY_NORMAL);if(!listening){session.stop(SystemClock.elapsedRealtime());return;}getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);handler.removeCallbacks(ticker);handler.post(ticker);}
 private void stopMeasurement(){if(listening)manager.unregisterListener(this);listening=false;session.stop(SystemClock.elapsedRealtime());handler.removeCallbacks(ticker);getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);}
 @Override protected void onResume(){super.onResume();if(!pausedByUser)startMeasurement();render();}
 @Override protected void onPause(){stopMeasurement();super.onPause();}
 @Override public void onSensorChanged(SensorEvent event){if(listening&&event.sensor.getType()==Sensor.TYPE_LIGHT&&event.values.length>0){session.sample(event.values[0],SystemClock.elapsedRealtime());render();}}
 @Override public void onAccuracyChanged(Sensor sensor,int accuracy){}
}
