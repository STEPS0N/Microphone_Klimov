package com.example.microphone_klimov.presentations;

import android.Manifest;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.microphone_klimov.R;
import com.example.microphone_klimov.datas.permissions.PermissionHelper;
import com.example.microphone_klimov.datas.players.PlayerHelper;
import com.example.microphone_klimov.datas.records.RecordHelper;

import java.io.File;

public class MainActivity extends AppCompatActivity {

    PlayerHelper play;
    RecordHelper record;
    String PathRecords;

    View btnRecords;
    View btnRecordIcon;
    View btnPlay;
    View btnRename;
    ImageView btnPause;
    ImageView btnPlayIcon;
    TextView textRename;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        btnRecords = findViewById(R.id.btnRecord);
        btnRecordIcon = findViewById(R.id.btnRecordIcon);
        btnPause = findViewById(R.id.btnPause);
        btnPlay = findViewById(R.id.btnPlay);
        btnPlayIcon = findViewById(R.id.btnPlayIcon);
        textRename = findViewById(R.id.textRename);
        btnRename = findViewById(R.id.btnRename);

        play = new PlayerHelper();
        record = new RecordHelper();

        PathRecords = String.valueOf(getExternalFilesDir(Environment.DIRECTORY_MUSIC));
        File RecordingsDirectory = new File(PathRecords);
        if (!RecordingsDirectory.exists())
            RecordingsDirectory.mkdirs();
        btnRecords.setOnClickListener(v -> {
            if (record.MediaRecord != null) {
                if (record.isPause == true) {
                    record.ResumeRecord();
                    btnPause.setColorFilter(getColor(R.color.black));
                }
                else {
                    record.StopRecord();
                    btnPause.setVisibility(View.INVISIBLE);
                }
                ChangeColorBtn(record.isPause);
            }
            else {
                if (PermissionHelper.CheckPermission(this)) StartRecord();
                else {
                    requestPermissions(new String[] {
                            Manifest.permission.RECORD_AUDIO
                    }, 100);
                }
            }
        });

        btnPause.setOnClickListener(v -> {
            record.PauseRecord();
            btnPause.setColorFilter(Color.parseColor("#868686"));
            ChangeColorBtn(false);
        });

        btnPlay.setOnClickListener(v -> {
            if (play.MediaPlayer == null) {
                play.StartPlay(PathRecords + "/record.3gpp");
                play.MediaPlayer.setOnCompletionListener(EndPlay);
                btnPlayIcon.setImageResource(R.drawable.pause);
            }
            else {
                play.StopPlay();
                btnPlayIcon.setImageResource(R.drawable.play);
            }
        });

        btnRename.setOnClickListener(v -> {
            showRenameDialog();
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void showRenameDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Переименование");

        View dialogRename = LayoutInflater.from(this).inflate(R.layout.dialog, null);
        EditText input = dialogRename.findViewById(R.id.editText);
        input.setHint("Введите текст");
        builder.setView(dialogRename);

        builder.setPositiveButton("Сохранить", (dialog, which) -> {
            String newText = input.getText().toString();
            if (!newText.isEmpty()) {
                textRename.setText(newText);
            }
        });

        builder.setNegativeButton("Отмена", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    MediaPlayer.OnCompletionListener EndPlay = new MediaPlayer.OnCompletionListener() {
        @Override
        public void onCompletion(MediaPlayer mp) {
            btnPlayIcon.setImageResource(R.drawable.play);
        }
    };

    void StartRecord() {
        record.StartRecord(PathRecords + "/record.3gpp");
        btnPause.setVisibility(View.VISIBLE);
        ChangeColorBtn(true);
    }

    void ChangeColorBtn(boolean state) {
        int color = Color.parseColor("#EA4E4F");
        if (state) color = Color.parseColor("#F6F6F6");

        btnRecordIcon.setBackgroundTintList(ColorStateList.valueOf(color));
    }
}