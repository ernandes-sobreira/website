package br.com.suavez;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

public final class MainActivity extends Activity {
    private static final int BG = Color.rgb(248, 249, 246);
    private static final int INK = Color.rgb(35, 54, 48);
    private static final int GREEN = Color.rgb(41, 93, 77);
    private static final int MUTED = Color.rgb(119, 133, 126);
    private static final int PERMISSION_CODE = 31;

    private TextView countText, unitText, dateText, noticeText, changeText;
    private Button mainButton;

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(28), dp(32), dp(28), dp(34));
        scroll.addView(root, new ScrollView.LayoutParams(-1, -1));

        TextView brand = text("suavez.", 33, GREEN, true);
        brand.setGravity(Gravity.CENTER);
        root.addView(brand);

        TextView tagline = text("seu lembrete, sem complicação", 13, MUTED, false);
        tagline.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tagLp = new LinearLayout.LayoutParams(-1, -2);
        tagLp.topMargin = dp(5);
        root.addView(tagline, tagLp);
        Button extras = new Button(this);
        extras.setText("Minha memória pessoal");
        extras.setAllCaps(false);
        root.addView(extras);
        extras.setOnClickListener(v -> personal());

        root.addView(spacer(), new LinearLayout.LayoutParams(1, 0, 1));

        TextView heading = text("PRÓXIMA APLICAÇÃO", 12, MUTED, true);
        heading.setLetterSpacing(0.18f);
        heading.setGravity(Gravity.CENTER);
        root.addView(heading);

        countText = text("—", 91, INK, true);
        countText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams countLp = new LinearLayout.LayoutParams(-1, -2);
        countLp.topMargin = dp(10);
        root.addView(countText, countLp);

        unitText = text("", 15, MUTED, false);
        unitText.setGravity(Gravity.CENTER);
        root.addView(unitText);

        dateText = text("", 22, INK, true);
        dateText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dateLp = new LinearLayout.LayoutParams(-1, -2);
        dateLp.topMargin = dp(25);
        root.addView(dateText, dateLp);

        root.addView(spacer(), new LinearLayout.LayoutParams(1, 0, 1));

        mainButton = new Button(this);
        mainButton.setAllCaps(false);
        mainButton.setTextSize(16);
        mainButton.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        mainButton.setTextColor(Color.WHITE);
        mainButton.setBackground(rounded(GREEN, 18));
        mainButton.setElevation(0);
        LinearLayout.LayoutParams buttonLp = new LinearLayout.LayoutParams(-1, dp(59));
        root.addView(mainButton, buttonLp);

        changeText = text("Alterar última data", 14, GREEN, false);
        changeText.setGravity(Gravity.CENTER);
        changeText.setPadding(dp(12), dp(17), dp(12), dp(15));
        LinearLayout.LayoutParams changeLp = new LinearLayout.LayoutParams(-1, -2);
        changeLp.topMargin = dp(8);
        root.addView(changeText, changeLp);

        TextView interval = text("A cada 10 dias  ·  aviso às 9h", 13, MUTED, false);
        interval.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams intervalLp = new LinearLayout.LayoutParams(-1, -2);
        intervalLp.topMargin = dp(18);
        root.addView(interval, intervalLp);

        noticeText = text("", 12, MUTED, false);
        noticeText.setGravity(Gravity.CENTER);
        noticeText.setPadding(0, dp(15), 0, 0);
        root.addView(noticeText);

        mainButton.setOnClickListener(view -> {
            if (LocalSettings.getLastApplication(this) == null) {
                chooseDate();
            } else {
                new AlertDialog.Builder(this)
                        .setTitle("Registrar aplicação hoje?")
                        .setMessage("O próximo lembrete será em 10 dias.")
                        .setNegativeButton("Cancelar", null)
                        .setPositiveButton("Registrar", (dialog, which) -> saveDate(LocalDate.now()))
                        .show();
            }
        });
        changeText.setOnClickListener(view -> chooseDate());
        noticeText.setOnClickListener(view -> requestNotificationPermission());

        setContentView(scroll);
        showState();
    }

    private android.content.SharedPreferences personalPrefs() {
        return getSharedPreferences("personal_v2", MODE_PRIVATE);
    }
    private void personal() {
        String[] tabs = {"Ciclo menstrual", "SESC", "Academia", "Outros lembretes", "Memória pessoal"};
        new AlertDialog.Builder(this).setTitle("Minha memória pessoal").setItems(tabs, (d,i) -> {
            if(i==0) cycle(); else if(i==4) memory(); else recurring(tabs[i]);
        }).show();
    }
    private android.widget.EditText field(LinearLayout box, String hint, String value, boolean number) {
        android.widget.EditText e = new android.widget.EditText(this);
        e.setHint(hint); e.setText(value);
        if(number) e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        box.addView(e); return e;
    }
    private LinearLayout formBox() {
        LinearLayout b = new LinearLayout(this); b.setOrientation(1); b.setPadding(dp(20),dp(8),dp(20),dp(8)); return b;
    }
    private void cycle() {
        LinearLayout b=formBox();
        android.widget.EditText start=field(b,"Início AAAA-MM-DD",personalPrefs().getString("cycle_start",""),false);
        android.widget.EditText end=field(b,"Fim AAAA-MM-DD",personalPrefs().getString("cycle_end",""),false);
        android.widget.EditText length=field(b,"Duração habitual em dias",personalPrefs().getString("cycle_length","28"),true);
        new AlertDialog.Builder(this).setTitle("Ciclo menstrual").setMessage("Registre somente com consentimento. Estimativas não servem como contracepção.").setView(b).setNegativeButton("Voltar",null).setPositiveButton("Salvar e calcular",(d,w)->{
            try {
                LocalDate a=LocalDate.parse(start.getText().toString()); int n=Integer.parseInt(length.getText().toString());
                String e=end.getText().toString(); if(n<15||n>90||a.isAfter(LocalDate.now())||(!e.isEmpty()&&LocalDate.parse(e).isBefore(a))) throw new IllegalArgumentException();
                LocalDate next=a.plusDays(n), ov=next.minusDays(14);
                personalPrefs().edit().putString("cycle_start",a.toString()).putString("cycle_end",e).putString("cycle_length",String.valueOf(n)).apply();
                new AlertDialog.Builder(this).setTitle("Estimativas").setMessage("Próxima menstruação: "+next+"\nJanela fértil estimada: "+ov.minusDays(5)+" a "+ov.plusDays(1)+"\nPode variar significativamente.").setPositiveButton("OK",null).show();
            } catch(Exception ex){ invalid(); }
        }).show();
    }
    private void invalid(){ android.widget.Toast.makeText(this,"Confira os dados informados.",android.widget.Toast.LENGTH_LONG).show(); }
    private void recurring(String key) {
        LinearLayout b=formBox();
        android.widget.EditText date=field(b,"Próximo vencimento AAAA-MM-DD",personalPrefs().getString(key+"_date",""),false);
        android.widget.EditText interval=field(b,"Intervalo em dias (0 = mensal)",personalPrefs().getString(key+"_interval","0"),true);
        android.widget.EditText note=field(b,"Descrição / valor",personalPrefs().getString(key+"_note",""),false);
        new AlertDialog.Builder(this).setTitle(key).setView(b).setNegativeButton("Voltar",null).setNeutralButton("Concluído hoje",(d,w)->{
            try { int n=Integer.parseInt(interval.getText().toString()); if(n<0)throw new IllegalArgumentException(); LocalDate today=LocalDate.now(); LocalDate next=n==0?today.plusMonths(1):today.plusDays(n); personalPrefs().edit().putString(key+"_date",next.toString()).putString(key+"_interval",String.valueOf(n)).putString(key+"_note",note.getText().toString()).putString(key+"_last",today.toString()).apply(); }catch(Exception ex){invalid();}
        }).setPositiveButton("Salvar",(d,w)->{
            try { LocalDate a=LocalDate.parse(date.getText().toString()); int n=Integer.parseInt(interval.getText().toString()); if(n<0)throw new IllegalArgumentException(); personalPrefs().edit().putString(key+"_date",a.toString()).putString(key+"_interval",String.valueOf(n)).putString(key+"_note",note.getText().toString()).apply(); }catch(Exception ex){invalid();}
        }).show();
    }
    private void memory(){
        LinearLayout b=formBox(); android.widget.EditText e=field(b,"Marcas, modelos, anotações",personalPrefs().getString("notes",""),false); e.setMinLines(5);
        new AlertDialog.Builder(this).setTitle("Memória pessoal").setView(b).setNegativeButton("Cancelar",null).setPositiveButton("Salvar",(d,w)->personalPrefs().edit().putString("notes",e.getText().toString()).apply()).show();
    }
    private View spacer() { return new View(this); }

    private TextView text(String value, int sp, int color, boolean bold) {
        TextView label = new TextView(this);
        label.setText(value);
        label.setTextSize(sp);
        label.setTextColor(color);
        label.setTypeface(Typeface.create(
                bold ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        return label;
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        return shape;
    }

    private void chooseDate() {
        LocalDate current = LocalSettings.getLastApplication(this);
        if (current == null) current = LocalDate.now();
        DatePickerDialog picker = new DatePickerDialog(this,
                (view, year, month, day) -> saveDate(LocalDate.of(year, month + 1, day)),
                current.getYear(), current.getMonthValue() - 1, current.getDayOfMonth());
        picker.getDatePicker().setMaxDate(System.currentTimeMillis());
        picker.setTitle("Data da última aplicação");
        picker.show();
    }

    private void saveDate(LocalDate day) {
        LocalSettings.setLastApplication(this, day);
        ReminderScheduler.schedule(this);
        showState();
        requestNotificationPermission();
    }

    private void showState() {
        LocalDate last = LocalSettings.getLastApplication(this);
        if (last == null) {
            countText.setText("—");
            countText.setTextSize(91);
            unitText.setText("Defina a última aplicação");
            dateText.setText("Sem data definida");
            mainButton.setText("Definir data");
            changeText.setVisibility(View.GONE);
            noticeText.setText("");
            return;
        }

        LocalDate today = LocalDate.now();
        LocalDate next = DateCycle.next(last, today);
        long days = ChronoUnit.DAYS.between(today, next);

        countText.setText(days == 0 ? "Hoje" : String.valueOf(days));
        countText.setTextSize(days == 0 ? 72 : 91);
        unitText.setText(days == 0 ? "é o dia programado" : days == 1 ? "dia restante" : "dias restantes");

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("d 'de' MMMM", new Locale("pt", "BR"));
        String when = next.format(fmt);
        if (next.getYear() != today.getYear()) when += " de " + next.getYear();
        dateText.setText(when);

        mainButton.setText("Apliquei hoje");
        changeText.setVisibility(View.VISIBLE);

        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            noticeText.setText("Avisos bloqueados · toque para permitir");
        } else {
            noticeText.setText("Notificações ativas no aparelho");
        }
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[] {Manifest.permission.POST_NOTIFICATIONS}, PERMISSION_CODE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        ReminderScheduler.schedule(this);
        if (countText != null) showState();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == PERMISSION_CODE) showState();
    }
}
