package com.example.alarma_inteligente

import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private val selectedCalendar = Calendar.getInstance()
    private lateinit var tvSelectedDate: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // --- 1. VERIFICACIÓN DE PRIMERA VEZ (ONBOARDING) ---
        // Revisamos si el usuario ya pasó por la configuración inicial
        val prefs = getSharedPreferences("AppConfig", Context.MODE_PRIVATE)
        val setupDone = prefs.getBoolean("setup_done", false)

        if (!setupDone) {
            // Si NO ha hecho el setup, lo mandamos a la pantalla de Bienvenida
            val intent = Intent(this, SetupActivity::class.java)
            startActivity(intent)
            finish() // Cerramos esta pantalla para que no se vea el fondo
            return // Detenemos la ejecución aquí
        }
        // ---------------------------------------------------

        setContentView(R.layout.activity_main)

        // Referencias
        tvSelectedDate = findViewById(R.id.tvSelectedDate)
        val btnPickDate = findViewById<Button>(R.id.btnPickDate)
        val btnPickTime = findViewById<Button>(R.id.btnPickTime)
        val btnEndOfMonth = findViewById<Button>(R.id.btnEndOfMonth)
        val btnEndOfYear = findViewById<Button>(R.id.btnEndOfYear)
        val btnSetAlarm = findViewById<Button>(R.id.btnSetAlarm)
        val etAlarmTitle = findViewById<EditText>(R.id.etAlarmTitle)

        // NOTA: Aquí ya NO buscamos el botón de Xiaomi, porque ya lo hicimos al inicio.

        updateDateDisplay()

        // --- SELECTORES DE FECHA Y HORA ---
        btnPickDate.setOnClickListener {
            val datePicker = DatePickerDialog(this, { _, year, month, day ->
                selectedCalendar.set(Calendar.YEAR, year)
                selectedCalendar.set(Calendar.MONTH, month)
                selectedCalendar.set(Calendar.DAY_OF_MONTH, day)
                updateDateDisplay()
            }, selectedCalendar.get(Calendar.YEAR), selectedCalendar.get(Calendar.MONTH), selectedCalendar.get(Calendar.DAY_OF_MONTH))
            datePicker.show()
        }

        btnPickTime.setOnClickListener {
            val timePicker = TimePickerDialog(this, { _, hour, minute ->
                selectedCalendar.set(Calendar.HOUR_OF_DAY, hour)
                selectedCalendar.set(Calendar.MINUTE, minute)
                selectedCalendar.set(Calendar.SECOND, 0)
                updateDateDisplay()
            }, selectedCalendar.get(Calendar.HOUR_OF_DAY), selectedCalendar.get(Calendar.MINUTE), true)
            timePicker.show()
        }

        // --- ATAJOS ---
        btnEndOfMonth.setOnClickListener {
            val lastDay = selectedCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)
            selectedCalendar.set(Calendar.DAY_OF_MONTH, lastDay)
            selectedCalendar.set(Calendar.HOUR_OF_DAY, 8)
            selectedCalendar.set(Calendar.MINUTE, 0)
            updateDateDisplay()
        }

        btnEndOfYear.setOnClickListener {
            selectedCalendar.set(Calendar.MONTH, Calendar.DECEMBER)
            selectedCalendar.set(Calendar.DAY_OF_MONTH, 31)
            selectedCalendar.set(Calendar.HOUR_OF_DAY, 23)
            selectedCalendar.set(Calendar.MINUTE, 59)
            updateDateDisplay()
        }

        // --- PROGRAMAR ---
        btnSetAlarm.setOnClickListener {
            if (selectedCalendar.timeInMillis < System.currentTimeMillis()) {
                Toast.makeText(this, "¡La fecha ya pasó!", Toast.LENGTH_SHORT).show()
            } else {
                scheduleExactAlarm(selectedCalendar.timeInMillis)
                Toast.makeText(this, "Programado: ${etAlarmTitle.text}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun updateDateDisplay() {
        val format = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        tvSelectedDate.text = format.format(selectedCalendar.time)
    }

    private fun scheduleExactAlarm(timeInMillis: Long) {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // YA NO PREGUNTAMOS AQUÍ, PORQUE LO HICIMOS EN LA BIENVENIDA.
        // Solo preparamos la alarma.

        val intent = Intent(this, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        try {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                timeInMillis,
                pendingIntent
            )
        } catch (e: SecurityException) {
            // Si el usuario revocó el permiso manualmente después del setup
            Toast.makeText(this, "Error: Falta permiso de Alarma Exacta", Toast.LENGTH_LONG).show()
        }
    }
}