package com.example.login

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.database.FirebaseDatabase
import java.math.BigInteger
import java.security.MessageDigest

class registrar : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registrar)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val database = FirebaseDatabase.getInstance().getReference("Usuarios")
        val btn_registrar = findViewById<Button>(R.id.btn_criarConta)
        val edtText_usuarioCadastro = findViewById<EditText>(R.id.editText_usuario)
        val edtSenha = findViewById<EditText>(R.id.editTextText_senhaCadastro)

        btn_registrar.setOnClickListener {
            val nome = edtText_usuarioCadastro.text.toString()
            val senha = edtSenha.text.toString()
            val senhaCriptografada = md5(senha)


            database.get().addOnSuccessListener { snapshot ->
                var novoId = 1
                for (usuario in snapshot.children) {
                    val idExistente = usuario.child("id").value?.toString()?.toIntOrNull()
                    if (idExistente != null && idExistente >= novoId) {
                        novoId = idExistente + 1
                    }
                }

                val dados = mapOf(
                    "id" to novoId,
                    "nome" to nome,
                    "senha" to senhaCriptografada
                )

                database.push().setValue(dados)

                AlertDialog.Builder(this)
                    .setTitle("Aviso")
                    .setMessage("Cadastro realizado com sucesso!")
                    .setPositiveButton("OK") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .show()
            }
        }

        val home = findViewById<Button>(R.id.btn_voltarRegistrar)
        home.setOnClickListener {
            val voltar = Intent(this, MainActivity::class.java)
            startActivity(voltar)
        }
    }

    private fun md5(text: String): String {
        return BigInteger(1, MessageDigest.getInstance("MD5").digest(text.toByteArray()))
            .toString(16).padStart(32, '0')
    }
}