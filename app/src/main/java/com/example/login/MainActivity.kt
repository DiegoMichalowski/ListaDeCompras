package com.example.login

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.database.FirebaseDatabase
import java.math.BigInteger
import java.security.MessageDigest

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val database = FirebaseDatabase.getInstance().getReference("Usuarios")
        val logar = findViewById<Button>(R.id.btn_login)
        val editText_usuario = findViewById<EditText>(R.id.editText_usuario)
        val editText_senha = findViewById<EditText>(R.id.editText_senha)

        logar.setOnClickListener {
            val nome = editText_usuario.text.toString().trim()
            val senha = editText_senha.text.toString().trim()
            val senhaCriptografada = md5(senha)

            database.get().addOnSuccessListener { snapshot ->
                var loginValido = false

                for (usuario in snapshot.children) {
                    val nomeSalvo = usuario.child("nome").value?.toString()?.trim()
                    val senhaSalva = usuario.child("senha").value?.toString()?.trim()

                    if (nome == nomeSalvo && senhaCriptografada == senhaSalva) {
                        loginValido = true
                        break
                    }
                }

                if (loginValido) {
                    Toast.makeText(this, "Login OK", Toast.LENGTH_SHORT).show()
                    val telaLogado = Intent(this, logado::class.java)
                    telaLogado.putExtra("usuarioLogado", nome)
                    startActivity(telaLogado)
                } else {
                    Toast.makeText(this, "Usuário ou senha inválidos", Toast.LENGTH_SHORT).show()
                }
            }
        }

        val sobre = findViewById<Button>(R.id.btn_sobre)
        sobre.setOnClickListener {
            val telasobre = Intent(this, activity_sobre::class.java)
            startActivity(telasobre)
        }

        val registro = findViewById<Button>(R.id.btn_registro)
        registro.setOnClickListener {
            val telaRegistro = Intent(this, registrar::class.java)
            startActivity(telaRegistro)
        }
    }

    private fun md5(text: String): String {
        return BigInteger(1, MessageDigest.getInstance("MD5").digest(text.toByteArray()))
            .toString(16).padStart(32, '0')
    }
}