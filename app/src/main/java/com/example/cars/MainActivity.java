package com.example.cars;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    public boolean Started = false;
    public boolean Finished = false;

    // Таймер для автоматического движения первой машины
    private Handler handler = new Handler();
    private Runnable runnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Убираем верхнюю панель
        try {
            if (getSupportActionBar() != null) {
                getSupportActionBar().hide();
            }
        } catch (NullPointerException e) {}
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);

        setContentView(R.layout.activity_main);
    }

    // Кнопка СТАРТ
    public void Start(View view) {
        Button buttonStart = findViewById(R.id.btnStart);
        TextView result = findViewById(R.id.tvResult);

        if (!Finished) {
            if (!Started) {
                buttonStart.setBackgroundColor(Color.parseColor("#FF9800"));
                buttonStart.setText("Пауза");
                Started = true;
                startAutoDrive(); // Запускаем бота
            } else {
                buttonStart.setBackgroundColor(Color.parseColor("#D32F2F"));
                buttonStart.setText("Старт");
                Started = false;
                handler.removeCallbacks(runnable); // Пауза для бота
            }
        } else {
            // Перезапуск игры: ставим машинки на место
            Finished = false;
            Started = false;
            buttonStart.setText("Start");
            buttonStart.setBackgroundColor(Color.parseColor("#D32F2F"));
            result.setText("Result Label");
            result.setTextColor(Color.parseColor("#212121"));

            View car1 = findViewById(R.id.Car1);
            ViewGroup.MarginLayoutParams margin1 = (ViewGroup.MarginLayoutParams) car1.getLayoutParams();
            margin1.leftMargin = 16;
            car1.requestLayout();

            View car2 = findViewById(R.id.Car2);
            ViewGroup.MarginLayoutParams margin2 = (ViewGroup.MarginLayoutParams) car2.getLayoutParams();
            margin2.leftMargin = 16;
            car2.requestLayout();
        }
    }

    // Движение машины-бота (Верхняя оранжевая машина)
    private void startAutoDrive() {
        runnable = new Runnable() {
            @Override
            public void run() {
                if (Started && !Finished) {
                    View car1 = findViewById(R.id.Car1);
                    TextView result = findViewById(R.id.tvResult);
                    Button buttonStart = findViewById(R.id.btnStart);

                    ViewGroup.MarginLayoutParams margin = (ViewGroup.MarginLayoutParams) car1.getLayoutParams();
                    margin.leftMargin += 15; // Скорость бота (можно менять)
                    car1.requestLayout();

                    // Проверяем, доехала ли машина до края экрана
                    int screenWidth = getResources().getDisplayMetrics().widthPixels;
                    if (margin.leftMargin >= screenWidth - 300) {
                        result.setText("Компьютер победил!");
                        result.setTextColor(Color.RED);
                        buttonStart.setText("Заново");
                        Finished = true;
                        Started = false;
                    } else {
                        handler.postDelayed(this, 100); // Повторяем движение каждые 100мс
                    }
                }
            }
        };
        handler.postDelayed(runnable, 100);
    }

    // Движение твоей машины по клику (Нижняя розовая машина)
    public void Drive(View view) {
        if (Started && !Finished) {
            View car2 = findViewById(R.id.Car2);
            TextView result = findViewById(R.id.tvResult);
            Button buttonStart = findViewById(R.id.btnStart);

            ViewGroup.MarginLayoutParams margin = (ViewGroup.MarginLayoutParams) car2.getLayoutParams();
            margin.leftMargin += 50; // Твоя скорость при клике
            car2.requestLayout();

            int screenWidth = getResources().getDisplayMetrics().widthPixels;
            if (margin.leftMargin >= screenWidth - 300) {
                result.setText("Игрок победил!");
                result.setTextColor(Color.parseColor("#4CAF50")); // Зеленый цвет
                buttonStart.setText("Заново");
                Finished = true;
                Started = false;
                handler.removeCallbacks(runnable); // Останавливаем бота
            }
        }
    }
}