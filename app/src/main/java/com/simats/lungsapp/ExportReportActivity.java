package com.simats.lungsapp;

import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.activity.EdgeToEdge;

import com.simats.lungsapp.data.AppDatabase;
import com.simats.lungsapp.data.TrainingSessionEntity;
import com.simats.lungsapp.data.UserProfileEntity;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExportReportActivity extends AppCompatActivity {

    private UserProfileEntity profile;
    private List<TrainingSessionEntity> sessions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_export_report);

        View mainView = findViewById(R.id.export_report_main);
        int initialPaddingTop = mainView.getPaddingTop();
        int initialPaddingBottom = mainView.getPaddingBottom();
        int initialPaddingLeft = mainView.getPaddingLeft();
        int initialPaddingRight = mainView.getPaddingRight();

        ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(
                initialPaddingLeft + systemBars.left,
                initialPaddingTop + systemBars.top,
                initialPaddingRight + systemBars.right,
                initialPaddingBottom + systemBars.bottom
            );
            return insets;
        });

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        ImageView btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        // Load real data from Room DB
        android.content.SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        String username = prefs.getString("username", "");
        
        AppDatabase db = AppDatabase.getInstance(this);
        profile = db.userProfileDao().getProfileByUsername(username);
        sessions = db.trainingSessionDao().getAllSessions(username);

        // Populate preview stats
        int totalSessions = sessions.size();
        int totalDurationSec = 0;
        int totalScore = 0;

        for (TrainingSessionEntity session : sessions) {
            totalDurationSec += session.sessionDurationSec;
            if (session.totalCycles > 0) {
                totalScore += (int) (((float) session.completedCycles / session.totalCycles) * 100);
            }
        }

        int avgScore = totalSessions > 0 ? totalScore / totalSessions : 0;
        int totalMinutes = totalDurationSec / 60;

        TextView tvSessions = findViewById(R.id.tv_total_sessions);
        TextView tvMinutes = findViewById(R.id.tv_total_minutes);
        TextView tvScore = findViewById(R.id.tv_avg_score);

        tvSessions.setText(String.valueOf(totalSessions));
        tvMinutes.setText(String.valueOf(totalMinutes));
        tvScore.setText(avgScore + "%");

        // Export button
        findViewById(R.id.btn_export_pdf).setOnClickListener(v -> generateAndSharePdf());
    }

    private void generateAndSharePdf() {
        try {
            PdfDocument document = new PdfDocument();
            int pageWidth = 595;  // A4
            int pageHeight = 842; // A4

            // ============ PAGE 1: Profile & Summary ============
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create();
            PdfDocument.Page page = document.startPage(pageInfo);
            Canvas canvas = page.getCanvas();

            Paint titlePaint = new Paint();
            titlePaint.setColor(Color.parseColor("#0f172a"));
            titlePaint.setTextSize(22);
            titlePaint.setFakeBoldText(true);
            titlePaint.setAntiAlias(true);

            Paint headerPaint = new Paint();
            headerPaint.setColor(Color.parseColor("#10b981"));
            headerPaint.setTextSize(16);
            headerPaint.setFakeBoldText(true);
            headerPaint.setAntiAlias(true);

            Paint bodyPaint = new Paint();
            bodyPaint.setColor(Color.parseColor("#334155"));
            bodyPaint.setTextSize(12);
            bodyPaint.setAntiAlias(true);

            Paint labelPaint = new Paint();
            labelPaint.setColor(Color.parseColor("#64748b"));
            labelPaint.setTextSize(10);
            labelPaint.setAntiAlias(true);

            Paint linePaint = new Paint();
            linePaint.setColor(Color.parseColor("#e2e8f0"));
            linePaint.setStrokeWidth(1);

            Paint greenBg = new Paint();
            greenBg.setColor(Color.parseColor("#10b981"));

            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
            SimpleDateFormat dateSdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

            float y = 40;

            // Header bar
            canvas.drawRect(0, 0, pageWidth, 60, greenBg);
            Paint whitePaint = new Paint();
            whitePaint.setColor(Color.WHITE);
            whitePaint.setTextSize(20);
            whitePaint.setFakeBoldText(true);
            whitePaint.setAntiAlias(true);
            canvas.drawText("BreathSpiro - Training Progress Report", 30, 38, whitePaint);

            whitePaint.setTextSize(10);
            whitePaint.setFakeBoldText(false);
            canvas.drawText("Generated: " + sdf.format(new Date()), 30, 52, whitePaint);

            y = 90;

            // Patient Information Section
            headerPaint.setTextSize(15);
            canvas.drawText("PATIENT INFORMATION", 30, y, headerPaint);
            y += 5;
            canvas.drawLine(30, y, pageWidth - 30, y, linePaint);
            y += 20;

            if (profile != null) {
                drawLabelValue(canvas, labelPaint, bodyPaint, 30, y, "Name / Username", profile.username != null ? profile.username : "N/A");
                drawLabelValue(canvas, labelPaint, bodyPaint, 300, y, "Age", profile.age > 0 ? profile.age + " yrs" : "N/A");
                y += 35;
                drawLabelValue(canvas, labelPaint, bodyPaint, 30, y, "Gender", profile.gender != null ? profile.gender : "N/A");
                drawLabelValue(canvas, labelPaint, bodyPaint, 300, y, "Height / Weight",
                        (profile.height > 0 ? profile.height + " cm" : "N/A") + " / " +
                        (profile.weight > 0 ? profile.weight + " kg" : "N/A"));
                y += 35;
                drawLabelValue(canvas, labelPaint, bodyPaint, 30, y, "Condition", profile.condition != null ? profile.condition : "N/A");
                drawLabelValue(canvas, labelPaint, bodyPaint, 300, y, "Smoking Status", profile.smokingStatus != null ? profile.smokingStatus : "N/A");
                y += 35;
                drawLabelValue(canvas, labelPaint, bodyPaint, 30, y, "Respiratory Rate", profile.respiratoryRate > 0 ? profile.respiratoryRate + " bpm" : "N/A");
                drawLabelValue(canvas, labelPaint, bodyPaint, 300, y, "SpO2 Level", profile.spo2Level > 0 ? profile.spo2Level + "%" : "N/A");
                y += 35;
                drawLabelValue(canvas, labelPaint, bodyPaint, 30, y, "Dyspnea Score", profile.dyspneaScore != null ? profile.dyspneaScore : "N/A");
                drawLabelValue(canvas, labelPaint, bodyPaint, 300, y, "MIP Value", profile.mipValue > 0 ? profile.mipValue + " cmH₂O" : "N/A");
                y += 35;
                drawLabelValue(canvas, labelPaint, bodyPaint, 30, y, "MEP Value", profile.mepValue > 0 ? profile.mepValue + " cmH₂O" : "N/A");
                drawLabelValue(canvas, labelPaint, bodyPaint, 300, y, "Baseline Hold", profile.baselineHoldTimeSec > 0 ? profile.baselineHoldTimeSec + " sec" : "N/A");
            }

            y += 50;

            // Performance Summary Section
            canvas.drawText("PERFORMANCE SUMMARY", 30, y, headerPaint);
            y += 5;
            canvas.drawLine(30, y, pageWidth - 30, y, linePaint);
            y += 25;

            int totalSessions = sessions.size();
            int totalDuration = 0;
            int totalCyclesCompleted = 0;
            int totalCyclesTarget = 0;
            int totalScoreSum = 0;

            for (TrainingSessionEntity s : sessions) {
                totalDuration += s.sessionDurationSec;
                totalCyclesCompleted += s.completedCycles;
                totalCyclesTarget += s.totalCycles;
                if (s.totalCycles > 0) {
                    totalScoreSum += (int) (((float) s.completedCycles / s.totalCycles) * 100);
                }
            }

            // Pull goal volume for proxy calculation
            android.content.SharedPreferences trainPrefsSum = getSharedPreferences(
                    com.simats.lungsapp.TrainingSettingsActivity.PREFS_NAME, android.content.Context.MODE_PRIVATE);
            int targetVolumeMlSum = trainPrefsSum.getInt(com.simats.lungsapp.TrainingSettingsActivity.KEY_TARGET_VOLUME,
                    com.simats.lungsapp.TrainingSettingsActivity.DEFAULT_VOLUME);
            int goalCyclesSum = trainPrefsSum.getInt(com.simats.lungsapp.TrainingSettingsActivity.KEY_BREATHS,
                    com.simats.lungsapp.TrainingSettingsActivity.DEFAULT_BREATHS);
            float volPerCycleSum = (targetVolumeMlSum / 1000f) / (float)Math.max(1, goalCyclesSum);
            float totalVolumeL = totalCyclesCompleted * volPerCycleSum;

            // --- Layout and Paint Initialization for Stat Boxes ---
            int avgScoreVal = totalSessions > 0 ? (totalScoreSum / totalSessions) : 0;
            
            Paint boxPaint = new Paint();
            boxPaint.setColor(Color.parseColor("#f8fafc"));
            boxPaint.setStyle(Paint.Style.FILL);
            
            Paint boxBorder = new Paint();
            boxBorder.setColor(Color.parseColor("#e2e8f0"));
            boxBorder.setStyle(Paint.Style.STROKE);
            boxBorder.setStrokeWidth(1);
            
            Paint statNumPaint = new Paint();
            statNumPaint.setColor(Color.parseColor("#0f172a"));
            statNumPaint.setTextSize(18);
            statNumPaint.setFakeBoldText(true);
            statNumPaint.setTextAlign(Paint.Align.CENTER);
            statNumPaint.setAntiAlias(true);
            
            Paint statLabelPaint = new Paint();
            statLabelPaint.setColor(Color.parseColor("#64748b"));
            statLabelPaint.setTextSize(9);
            statLabelPaint.setFakeBoldText(true);
            statLabelPaint.setTextAlign(Paint.Align.CENTER);
            statLabelPaint.setAntiAlias(true);

            int boxW = (pageWidth - 60 - 30) / 4; // 4 boxes with gaps
            int boxH = 50;
            int gap = 10;
            int startX = 30;

            // Box 1: Sessions
            drawStatBox(canvas, boxPaint, boxBorder, statNumPaint, statLabelPaint, startX, y, boxW, boxH, String.valueOf(totalSessions), "Total Sessions");
            // Box 2: Minutes
            drawStatBox(canvas, boxPaint, boxBorder, statNumPaint, statLabelPaint, startX + boxW + gap, y, boxW, boxH, String.valueOf(totalDuration / 60), "Total Minutes");
            // Box 3: Volume (L)
            drawStatBox(canvas, boxPaint, boxBorder, statNumPaint, statLabelPaint, startX + 2 * (boxW + gap), y, boxW, boxH, String.format(Locale.getDefault(), "%.1f L", totalVolumeL), "Total Volume");
            // Box 4: Avg Score
            drawStatBox(canvas, boxPaint, boxBorder, statNumPaint, statLabelPaint, startX + 3 * (boxW + gap), y, boxW, boxH, avgScoreVal + "%", "Avg Score");

            y += boxH + 40;

            // Session History Table
            canvas.drawText("SESSION HISTORY", 30, y, headerPaint);
            y += 5;
            canvas.drawLine(30, y, pageWidth - 30, y, linePaint);
            y += 15;

            // Table Header
            Paint tableHeaderPaint = new Paint();
            tableHeaderPaint.setColor(Color.parseColor("#475569"));
            tableHeaderPaint.setTextSize(10);
            tableHeaderPaint.setFakeBoldText(true);
            tableHeaderPaint.setAntiAlias(true);

            Paint tableHeaderBg = new Paint();
            tableHeaderBg.setColor(Color.parseColor("#f1f5f9"));

            canvas.drawRect(30, y - 5, pageWidth - 30, y + 15, tableHeaderBg);
            canvas.drawText("#", 38, y + 10, tableHeaderPaint);
            canvas.drawText("Date", 65, y + 10, tableHeaderPaint);
            canvas.drawText("Cycles", 185, y + 10, tableHeaderPaint);
            canvas.drawText("Duration", 280, y + 10, tableHeaderPaint);
            canvas.drawText("Score", 365, y + 10, tableHeaderPaint);
            canvas.drawText("Remarks / Patient Notes", 440, y + 10, tableHeaderPaint);
            y += 25;

            Paint rowPaint = new Paint();
            rowPaint.setColor(Color.parseColor("#334155"));
            rowPaint.setTextSize(10);
            rowPaint.setAntiAlias(true);

            Paint scoreGreen = new Paint(rowPaint);
            scoreGreen.setColor(Color.parseColor("#10b981"));
            scoreGreen.setFakeBoldText(true);

            Paint scoreYellow = new Paint(rowPaint);
            scoreYellow.setColor(Color.parseColor("#f59e0b"));
            scoreYellow.setFakeBoldText(true);

            Paint scoreRed = new Paint(rowPaint);
            scoreRed.setColor(Color.parseColor("#ef4444"));
            scoreRed.setFakeBoldText(true);

            int maxRows = Math.min(sessions.size(), 20); // First 20 on page 1
            for (int i = 0; i < maxRows; i++) {
                if (y > pageHeight - 40) break; // Safety check

                TrainingSessionEntity s = sessions.get(i);
                int score = s.totalCycles > 0 ? (int) (((float) s.completedCycles / s.totalCycles) * 100) : 0;
                int durMin = s.sessionDurationSec / 60;
                int durSec = s.sessionDurationSec % 60;

                // Load volume proxy details
                android.content.SharedPreferences trainPrefs = getSharedPreferences(
                        com.simats.lungsapp.TrainingSettingsActivity.PREFS_NAME, MODE_PRIVATE);
                int targetVolumeMl = trainPrefs.getInt(com.simats.lungsapp.TrainingSettingsActivity.KEY_TARGET_VOLUME, 
                        com.simats.lungsapp.TrainingSettingsActivity.DEFAULT_VOLUME);
                int goalCycles = trainPrefs.getInt(com.simats.lungsapp.TrainingSettingsActivity.KEY_BREATHS, 
                        com.simats.lungsapp.TrainingSettingsActivity.DEFAULT_BREATHS);
                float volPerCycle = (targetVolumeMl / 1000f) / (float)Math.max(1, goalCycles);
                float litCycles = s.completedCycles * volPerCycle;

                // Alternate row background
                if (i % 2 == 0) {
                    Paint altBg = new Paint();
                    altBg.setColor(Color.parseColor("#fafafa"));
                    canvas.drawRect(30, y - 10, pageWidth - 30, y + 10, altBg);
                }

                canvas.drawText(String.valueOf(i + 1), 38, y + 4, rowPaint);
                canvas.drawText(dateSdf.format(new Date(s.timestamp)), 65, y + 4, rowPaint);
                canvas.drawText(String.format(Locale.getDefault(), "%.1f L", litCycles), 185, y + 4, rowPaint);
                canvas.drawText(durMin + "m " + durSec + "s", 280, y + 4, rowPaint);

                Paint scoreP = (s.totalCycles > 0 && s.completedCycles * 100 / s.totalCycles >= 80) ? scoreGreen : 
                               ((s.totalCycles > 0 && s.completedCycles * 100 / s.totalCycles >= 50) ? scoreYellow : scoreRed);
                canvas.drawText(score + "%", 365, y + 4, scoreP);
                
                // Draw Notes (truncated)
                String note = s.notes != null ? s.notes : "-";
                // More space for notes since Cycles column is smaller now
                if (note.length() > 30) note = note.substring(0, 27) + "...";
                canvas.drawText(note, 440, y + 4, rowPaint);

                canvas.drawLine(30, y + 12, pageWidth - 30, y + 12, linePaint);
                y += 22;
            }

            // Footer
            y = pageHeight - 30;
            Paint footerPaint = new Paint();
            footerPaint.setColor(Color.parseColor("#94a3b8"));
            footerPaint.setTextSize(8);
            footerPaint.setAntiAlias(true);
            canvas.drawLine(30, y - 10, pageWidth - 30, y - 10, linePaint);
            canvas.drawText("Generated by BreathSpiro • " + sdf.format(new Date()) + " • For medical reference only.", 30, y, footerPaint);

            document.finishPage(page);

            // ============ Save PDF ============
            File pdfDir = new File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "BreathSpiro");
            if (!pdfDir.exists()) pdfDir.mkdirs();

            String fileName = "BreathSpiro_Report_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date()) + ".pdf";
            File pdfFile = new File(pdfDir, fileName);

            FileOutputStream fos = new FileOutputStream(pdfFile);
            document.writeTo(fos);
            fos.close();
            document.close();

            // Share via Intent
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", pdfFile);
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("application/pdf");
            shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "BreathSpiro Training Report");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Here is my respiratory training progress report from BreathSpiro.");
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(shareIntent, "Share PDF Report"));

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error generating PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void drawLabelValue(Canvas canvas, Paint labelPaint, Paint valuePaint, float x, float y, String label, String value) {
        canvas.drawText(label.toUpperCase(), x, y, labelPaint);
        valuePaint.setTextSize(13);
        canvas.drawText(value, x, y + 16, valuePaint);
    }

    private void drawStatBox(Canvas canvas, Paint bgPaint, Paint borderPaint, Paint numPaint, Paint labelPaint, float x, float y, int w, int h, String num, String label) {
        canvas.drawRect(x, y, x + w, y + h, bgPaint);
        canvas.drawRect(x, y, x + w, y + h, borderPaint);
        canvas.drawText(num, x + w / 2f, y + 28, numPaint);
        canvas.drawText(label, x + w / 2f, y + h - 8, labelPaint);
    }
}
