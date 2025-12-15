package com.example.alarma_inteligente

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SetupActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_setup)

        val btnXiaomiStep = findViewById<Button>(R.id.btnXiaomiStep)
        val btnAlarmPermission = findViewById<Button>(R.id.btnAlarmPermission)
        val btnContinue = findViewById<Button>(R.id.btnContinue)

        // PASO 1: Ajustes de Xiaomi (AutoStart)
        btnXiaomiStep.setOnClickListener {
            openAutoStartSettings()
        }

        // PASO 2: Permiso de Alarma Exacta (Android 12+)
        btnAlarmPermission.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
                // Solo abrimos la configuración si NO tiene permiso
                if (!alarmManager.canScheduleExactAlarms()) {
                    val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                    startActivity(intent)
                } else {
                    Toast.makeText(this, "¡Ya tienes este permiso activado!", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "No es necesario en tu versión de Android", Toast.LENGTH_SHORT).show()
            }
        }

        // CONTINUAR
        btnContinue.setOnClickListener {
            // Verificación final opcional (para asegurar que dio los permisos)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
                if (!alarmManager.canScheduleExactAlarms()) {
                    Toast.makeText(this, "Por favor completa el Paso 2", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            saveSetupCompleted()
            goToMain()
        }
    }

    private fun openAutoStartSettings() {
        try {
            val intent = Intent()
            intent.component = android.content.ComponentName(
                "com.miui.securitycenter",
                "com.miui.permcenter.autostart.AutoStartManagementActivity"
            )
            startActivity(intent)
        } catch (e: Exception) {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            intent.data = Uri.parse("package:$packageName")
            startActivity(intent)
            Toast.makeText(this, "Activa 'Inicio Automático'", Toast.LENGTH_LONG).show()
        }
    }

    private fun saveSetupCompleted() {
        val prefs = getSharedPreferences("AppConfig", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("setup_done", true).apply()
    }

    private fun goToMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}