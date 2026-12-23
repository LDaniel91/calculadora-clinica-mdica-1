package com.ldsmartlab.medcalc;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.text.DecimalFormat;
import java.util.Random;

public class MainActivity extends Activity {

    private Spinner spinnerMenu;
    private LinearLayout panelAntropometria, panelRenal, panelPediatria, panelEmergencias, panelLicencias, panelLegal;

    // Panel 1
    private EditText et1Age, et1Weight, et1Height;
    private RadioGroup rg1Sex;
    private RadioButton rb1Male, rb1Female;
    private Button btn1Calc;
    private TextView tv1Results;

    // Panel 2
    private EditText et2Age, et2Weight, et2Creatinine, et2Sodium, et2Chloride, et2Bicarbonate, et2Calcium, et2Albumin;
    private RadioGroup rg2Sex;
    private RadioButton rb2Male, rb2Female;
    private Button btn2Calc;
    private TextView tv2Results;

    // Panel 3
    private EditText et3Age, et3Weight, et3Dose, et3Concentration;
    private RadioGroup rg3Unit;
    private RadioButton rb3Months, rb3Years;
    private Button btn3Calc;
    private TextView tv3Results;

    // Panel 4
    private EditText et4Fc, et4Pas, et4Pad, et4Qt, et4Weight, et4Scq;
    private Button btn4Calc;
    private TextView tv4Results;

    // Panel 5
    private TextView tv5Code, tv5Status;
    private EditText et5Key;
    private Button btn5Activate, btn5CopyCode, btn5CopySupport, btn5Whatsapp, btn5Email;

    private SharedPreferences prefs;
    private DecimalFormat df;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences("medcalc_prefs", MODE_PRIVATE);
        df = new DecimalFormat("#.00");

        spinnerMenu = findViewById(R.id.spinner_menu);
        panelAntropometria = findViewById(R.id.panel_antropometria);
        panelRenal = findViewById(R.id.panel_renal);
        panelPediatria = findViewById(R.id.panel_pediatria);
        panelEmergencias = findViewById(R.id.panel_emergencias);
        panelLicencias = findViewById(R.id.panel_licencias);
        panelLegal = findViewById(R.id.panel_legal);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this, R.array.menu_options, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMenu.setAdapter(adapter);
        spinnerMenu.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                showPanel(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        initPanel1();
        initPanel2();
        initPanel3();
        initPanel4();
        initPanel5();

        showPanel(0);
    }

    private void showPanel(int index) {
        panelAntropometria.setVisibility(View.GONE);
        panelRenal.setVisibility(View.GONE);
        panelPediatria.setVisibility(View.GONE);
        panelEmergencias.setVisibility(View.GONE);
        panelLicencias.setVisibility(View.GONE);
        panelLegal.setVisibility(View.GONE);

        switch (index) {
            case 0: panelAntropometria.setVisibility(View.VISIBLE); break;
            case 1: panelRenal.setVisibility(View.VISIBLE); break;
            case 2: panelPediatria.setVisibility(View.VISIBLE); break;
            case 3: panelEmergencias.setVisibility(View.VISIBLE); break;
            case 4: panelLicencias.setVisibility(View.VISIBLE); break;
            case 5: panelLegal.setVisibility(View.VISIBLE); break;
        }
    }

    private void initPanel1() {
        et1Age = findViewById(R.id.et1_age);
        et1Weight = findViewById(R.id.et1_weight);
        et1Height = findViewById(R.id.et1_height);
        rg1Sex = findViewById(R.id.rg1_sex);
        rb1Male = findViewById(R.id.rb1_male);
        rb1Female = findViewById(R.id.rb1_female);
        btn1Calc = findViewById(R.id.btn1_calc);
        tv1Results = findViewById(R.id.tv1_results);

        btn1Calc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculatePanel1();
            }
        });
    }

    private void calculatePanel1() {
        String ageStr = et1Age.getText().toString().trim();
        String weightStr = et1Weight.getText().toString().trim();
        String heightStr = et1Height.getText().toString().trim();

        if (ageStr.isEmpty() || weightStr.isEmpty() || heightStr.isEmpty()) {
            Toast.makeText(this, R.string.error_empty, Toast.LENGTH_SHORT).show();
            return;
        }

        double age, weight, height;
        try {
            age = Double.parseDouble(ageStr);
            weight = Double.parseDouble(weightStr);
            height = Double.parseDouble(heightStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.error_numeric, Toast.LENGTH_SHORT).show();
            return;
        }

        if (age <= 0 || weight <= 0 || height <= 0) {
            Toast.makeText(this, R.string.error_positive, Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isMale = rb1Male.isChecked();
        boolean isFemale = rb1Female.isChecked();
        if (!isMale && !isFemale) {
            Toast.makeText(this, "Seleccione el sexo", Toast.LENGTH_SHORT).show();
            return;
        }

        double heightM = height / 100.0;
        double imc = weight / (heightM * heightM);
        String imcClass;
        if (imc < 18.5) {
            imcClass = "Bajo peso";
        } else if (imc < 25.0) {
            imcClass = "Normal";
        } else if (imc < 30.0) {
            imcClass = "Sobrepeso";
        } else {
            imcClass = "Obesidad";
        }

        double mosteller = Math.sqrt((height * weight) / 3600.0);

        double inches = height / 2.54;
        double devine;
        if (isMale) {
            devine = 50.0 + 2.3 * (inches - 60.0);
        } else {
            devine = 45.5 + 2.3 * (inches - 60.0);
        }

        double fcMax = 220.0 - age;

        StringBuilder sb = new StringBuilder();
        sb.append("IMC: ").append(df.format(imc)).append(" kg/m² (").append(imcClass).append(")\n");
        sb.append("Superficie Corporal (Mosteller): ").append(df.format(mosteller)).append(" m²\n");
        sb.append("Peso Ideal (Devine): ").append(df.format(devine)).append(" kg\n");
        if (imc > 30.0) {
            double adjusted = devine + 0.25 * (weight - devine);
            sb.append("Peso Ajustado: ").append(df.format(adjusted)).append(" kg\n");
        }
        sb.append("FC Máxima: ").append(df.format(fcMax)).append(" lpm");

        tv1Results.setText(sb.toString());
    }

    private void initPanel2() {
        et2Age = findViewById(R.id.et2_age);
        et2Weight = findViewById(R.id.et2_weight);
        et2Creatinine = findViewById(R.id.et2_creatinine);
        et2Sodium = findViewById(R.id.et2_sodium);
        et2Chloride = findViewById(R.id.et2_chloride);
        et2Bicarbonate = findViewById(R.id.et2_bicarbonate);
        et2Calcium = findViewById(R.id.et2_calcium);
        et2Albumin = findViewById(R.id.et2_albumin);
        rg2Sex = findViewById(R.id.rg2_sex);
        rb2Male = findViewById(R.id.rb2_male);
        rb2Female = findViewById(R.id.rb2_female);
        btn2Calc = findViewById(R.id.btn2_calc);
        tv2Results = findViewById(R.id.tv2_results);

        btn2Calc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculatePanel2();
            }
        });
    }

    private void calculatePanel2() {
        String ageStr = et2Age.getText().toString().trim();
        String weightStr = et2Weight.getText().toString().trim();
        String creatStr = et2Creatinine.getText().toString().trim();

        if (ageStr.isEmpty() || weightStr.isEmpty() || creatStr.isEmpty()) {
            Toast.makeText(this, "Complete edad, peso y creatinina", Toast.LENGTH_SHORT).show();
            return;
        }

        double age, weight, creatinine;
        try {
            age = Double.parseDouble(ageStr);
            weight = Double.parseDouble(weightStr);
            creatinine = Double.parseDouble(creatStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.error_numeric, Toast.LENGTH_SHORT).show();
            return;
        }

        if (age <= 0 || weight <= 0 || creatinine <= 0) {
            Toast.makeText(this, R.string.error_positive, Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isMale = rb2Male.isChecked();
        boolean isFemale = rb2Female.isChecked();
        if (!isMale && !isFemale) {
            Toast.makeText(this, "Seleccione el sexo", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder sb = new StringBuilder();

        double crcl = ((140.0 - age) * weight) / (72.0 * creatinine);
        if (!isMale) {
            crcl *= 0.85;
        }
        String crclInterp;
        if (crcl >= 90.0) {
            crclInterp = "Normal";
        } else if (crcl >= 60.0) {
            crclInterp = "Leve";
        } else if (crcl >= 30.0) {
            crclInterp = "Moderado";
        } else if (crcl >= 15.0) {
            crclInterp = "Severo";
        } else {
            crclInterp = "Fallo renal";
        }
        sb.append("Cockcroft-Gault: ").append(df.format(crcl)).append(" mL/min (").append(crclInterp).append(")\n");

        double mdrd = 175.0 * Math.pow(creatinine, -1.154) * Math.pow(age, -0.203);
        if (!isMale) {
            mdrd *= 0.742;
        }
        sb.append("TFG MDRD-4: ").append(df.format(mdrd)).append(" mL/min/1.73m²\n");

        String sodStr = et2Sodium.getText().toString().trim();
        String cloStr = et2Chloride.getText().toString().trim();
        String bicStr = et2Bicarbonate.getText().toString().trim();

        if (!sodStr.isEmpty() && !cloStr.isEmpty() && !bicStr.isEmpty()) {
            try {
                double na = Double.parseDouble(sodStr);
                double cl = Double.parseDouble(cloStr);
                double bic = Double.parseDouble(bicStr);
                if (na > 0 && cl > 0 && bic > 0) {
                    double ag = na - (cl + bic);
                    sb.append("Anion Gap: ").append(df.format(ag)).append(" mEq/L (normal 8-12)\n");
                }
            } catch (NumberFormatException ignored) {
            }
        }

        String caStr = et2Calcium.getText().toString().trim();
        String albStr = et2Albumin.getText().toString().trim();

        if (!caStr.isEmpty() && !albStr.isEmpty()) {
            try {
                double ca = Double.parseDouble(caStr);
                double alb = Double.parseDouble(albStr);
                if (ca > 0 && alb > 0) {
                    double caCorr = ca + 0.8 * (4.0 - alb);
                    sb.append("Calcio corregido: ").append(df.format(caCorr)).append(" mg/dL\n");
                }
            } catch (NumberFormatException ignored) {
            }
        }

        tv2Results.setText(sb.toString().trim());
    }

    private void initPanel3() {
        et3Age = findViewById(R.id.et3_age);
        et3Weight = findViewById(R.id.et3_weight);
        et3Dose = findViewById(R.id.et3_dose);
        et3Concentration = findViewById(R.id.et3_concentration);
        rg3Unit = findViewById(R.id.rg3_unit);
        rb3Months = findViewById(R.id.rb3_months);
        rb3Years = findViewById(R.id.rb3_years);
        btn3Calc = findViewById(R.id.btn3_calc);
        tv3Results = findViewById(R.id.tv3_results);

        btn3Calc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculatePanel3();
            }
        });
    }

    private void calculatePanel3() {
        String ageStr = et3Age.getText().toString().trim();
        String weightStr = et3Weight.getText().toString().trim();
        String doseStr = et3Dose.getText().toString().trim();
        String concStr = et3Concentration.getText().toString().trim();

        if (ageStr.isEmpty() || weightStr.isEmpty() || doseStr.isEmpty() || concStr.isEmpty()) {
            Toast.makeText(this, R.string.error_empty, Toast.LENGTH_SHORT).show();
            return;
        }

        double age, weight, dose, concentration;
        try {
            age = Double.parseDouble(ageStr);
            weight = Double.parseDouble(weightStr);
            dose = Double.parseDouble(doseStr);
            concentration = Double.parseDouble(concStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.error_numeric, Toast.LENGTH_SHORT).show();
            return;
        }

        if (age < 0 || weight <= 0 || dose <= 0 || concentration <= 0) {
            Toast.makeText(this, R.string.error_positive, Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isMonths = rb3Months.isChecked();
        boolean isYears = rb3Years.isChecked();
        if (!isMonths && !isYears) {
            Toast.makeText(this, "Seleccione la unidad de edad", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder sb = new StringBuilder();

        if (isMonths) {
            if (age < 12) {
                double estWeight = (age / 2.0) + 4.0;
                sb.append("Peso estimado: ").append(df.format(estWeight)).append(" kg\n");
            } else {
                sb.append("Peso estimado: fórmula no aplicable para ≥12 meses\n");
            }
        } else {
            if (age >= 1.0 && age <= 10.0) {
                double estWeight = (age * 2.0) + 8.0;
                sb.append("Peso estimado: ").append(df.format(estWeight)).append(" kg\n");
            } else {
                sb.append("Peso estimado: fórmula no aplicable para >10 años\n");
            }
        }

        double fluids24;
        if (weight <= 10.0) {
            fluids24 = weight * 100.0;
        } else if (weight <= 20.0) {
            fluids24 = 1000.0 + (weight - 10.0) * 50.0;
        } else {
            fluids24 = 1500.0 + (weight - 20.0) * 20.0;
        }
        double fluidsHour = fluids24 / 24.0;
        double dropsMin = fluidsHour / 3.0;

        sb.append("Líquidos mantenimiento 24h: ").append(df.format(fluids24)).append(" mL\n");
        sb.append("Líquidos por hora: ").append(df.format(fluidsHour)).append(" mL/h\n");
        sb.append("Gotas por minuto: ").append(df.format(dropsMin)).append(" gtt/min\n");

        double totalDose = dose * weight;
        double volumeMl = totalDose / concentration;

        sb.append("Dosis total: ").append(df.format(totalDose)).append(" mg\n");
        sb.append("Volumen a administrar: ").append(df.format(volumeMl)).append(" mL");

        tv3Results.setText(sb.toString());
    }

    private void initPanel4() {
        et4Fc = findViewById(R.id.et4_fc);
        et4Pas = findViewById(R.id.et4_pas);
        et4Pad = findViewById(R.id.et4_pad);
        et4Qt = findViewById(R.id.et4_qt);
        et4Weight = findViewById(R.id.et4_weight);
        et4Scq = findViewById(R.id.et4_scq);
        btn4Calc = findViewById(R.id.btn4_calc);
        tv4Results = findViewById(R.id.tv4_results);

        btn4Calc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculatePanel4();
            }
        });
    }

    private void calculatePanel4() {
        String fcStr = et4Fc.getText().toString().trim();
        String pasStr = et4Pas.getText().toString().trim();
        String padStr = et4Pad.getText().toString().trim();
        String qtStr = et4Qt.getText().toString().trim();
        String weightStr = et4Weight.getText().toString().trim();
        String scqStr = et4Scq.getText().toString().trim();

        if (fcStr.isEmpty() || pasStr.isEmpty() || padStr.isEmpty() || qtStr.isEmpty() || weightStr.isEmpty() || scqStr.isEmpty()) {
            Toast.makeText(this, R.string.error_empty, Toast.LENGTH_SHORT).show();
            return;
        }

        double fc, pas, pad, qt, weight, scq;
        try {
            fc = Double.parseDouble(fcStr);
            pas = Double.parseDouble(pasStr);
            pad = Double.parseDouble(padStr);
            qt = Double.parseDouble(qtStr);
            weight = Double.parseDouble(weightStr);
            scq = Double.parseDouble(scqStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.error_numeric, Toast.LENGTH_SHORT).show();
            return;
        }

        if (fc <= 0 || pas <= 0 || pad <= 0 || qt <= 0 || weight <= 0 || scq <= 0) {
            Toast.makeText(this, R.string.error_positive, Toast.LENGTH_SHORT).show();
            return;
        }

        double pam = (pas + 2.0 * pad) / 3.0;
        String pamRef;
        if (pam < 65.0) {
            pamRef = "Hipoperfusión";
        } else if (pam <= 100.0) {
            pamRef = "Normal";
        } else {
            pamRef = "Elevada";
        }

        double shockIndex = fc / pas;
        String shockRef;
        if (shockIndex >= 1.0) {
            shockRef = "Alarma (≥1.0)";
        } else if (shockIndex >= 0.5) {
            shockRef = "Normal (0.5-0.7)";
        } else {
            shockRef = "Bajo";
        }

        double rr = 60.0 / fc;
        double qtc = qt / Math.sqrt(rr);
        String qtcRef;
        if (qtc >= 460.0) {
            qtcRef = "Prolongado";
        } else if (qtc >= 450.0) {
            qtcRef = "Límite superior";
        } else {
            qtcRef = "Normal";
        }

        double parklandTotal = 4.0 * weight * scq;
        double rate8h = (parklandTotal * 0.5) / 8.0;
        double rate16h = (parklandTotal * 0.5) / 16.0;

        StringBuilder sb = new StringBuilder();
        sb.append("PAM: ").append(df.format(pam)).append(" mmHg (").append(pamRef).append(")\n");
        sb.append("Índice de Choque: ").append(df.format(shockIndex)).append(" (").append(shockRef).append(")\n");
        sb.append("QTc (Bazett): ").append(df.format(qtc)).append(" ms (").append(qtcRef).append(")\n");
        sb.append("Parkland 24h total: ").append(df.format(parklandTotal)).append(" mL RL\n");
        sb.append("  Primeras 8h: ").append(df.format(rate8h)).append(" mL/h\n");
        sb.append("  Siguientes 16h: ").append(df.format(rate16h)).append(" mL/h");

        tv4Results.setText(sb.toString());
    }

    private void initPanel5() {
        tv5Code = findViewById(R.id.tv5_code);
        tv5Status = findViewById(R.id.tv5_status);
        et5Key = findViewById(R.id.et5_key);
        btn5Activate = findViewById(R.id.btn5_activate);
        btn5CopyCode = findViewById(R.id.btn5_copy_code);
        btn5CopySupport = findViewById(R.id.btn5_copy_support);
        btn5Whatsapp = findViewById(R.id.btn5_whatsapp);
        btn5Email = findViewById(R.id.btn5_email);

        loadLicenseData();

        btn5Activate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String key = et5Key.getText().toString().trim();
                if (key.isEmpty()) {
                    Toast.makeText(MainActivity.this, R.string.activated_empty, Toast.LENGTH_SHORT).show();
                } else {
                    prefs.edit().putString("activation_key", key).apply();
                    Toast.makeText(MainActivity.this, R.string.activated_ok, Toast.LENGTH_SHORT).show();
                }
            }
        });

        btn5CopyCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyToClipboard("Código de dispositivo", tv5Code.getText().toString());
            }
        });

        btn5CopySupport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String text = "Código: " + tv5Code.getText().toString()
                        + "\nPlan: Mensual · 300 CUP (30 días)"
                        + "\nContacto: WhatsApp 54693190 · luisdanielramoscorona@outlook.com"
                        + "\nLD SmartLab, Santiago de Cuba, Cuba";
                copyToClipboard("Datos de soporte", text);
            }
        });

        btn5Whatsapp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String message = "Hola, solicito soporte para Calculadora Clínica Médica.\nCódigo: " + tv5Code.getText().toString() + "\nPlan: Demostración";
                String url = "https://wa.me/5354693190?text=" + Uri.encode(message);
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(intent);
            }
        });

        btn5Email.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_SENDTO);
                intent.setData(Uri.parse("mailto:luisdanielramoscorona@outlook.com"));
                intent.putExtra(Intent.EXTRA_SUBJECT, "Soporte Calculadora Clínica Médica");
                intent.putExtra(Intent.EXTRA_TEXT, "Código de dispositivo: " + tv5Code.getText().toString() + "\n\nEscriba su consulta:");
                startActivity(intent);
            }
        });
    }

    private void loadLicenseData() {
        String code = prefs.getString("device_code", null);
        if (code == null) {
            code = generateDeviceCode();
            prefs.edit().putString("device_code", code).apply();
        }
        tv5Code.setText(code);

        String status = prefs.getString("license_status", null);
        if (status == null) {
            status = getString(R.string.p5_status_default);
            prefs.edit().putString("license_status", status).apply();
        }
        tv5Status.setText(status);
    }

    private String generateDeviceCode() {
        String chars = "0123456789ABCDEF";
        Random random = new Random();
        StringBuilder sb = new StringBuilder("LD-");
        for (int i = 0; i < 10; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    private void copyToClipboard(String label, String text) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (clipboard != null) {
            ClipData clip = ClipData.newPlainText(label, text);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show();
        }
    }
}
