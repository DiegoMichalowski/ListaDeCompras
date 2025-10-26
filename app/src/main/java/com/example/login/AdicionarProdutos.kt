package com.example.login

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.database.FirebaseDatabase

class AdicionarProdutos : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_adicionar_produtos)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val voltar = findViewById<Button>(R.id.btn_voltarDeAdicionar)
        voltar.setOnClickListener {

            val telaLogado = Intent(this, logado::class.java)
            val nome = intent.getStringExtra("usuarioLogado")
            findViewById<TextView>(R.id.textView_usuarioLogado).text = "Olá, $nome!"
            telaLogado.putExtra("usuarioLogado", nome)
            startActivity(telaLogado)

        }
        val database = FirebaseDatabase.getInstance().getReference("Produtos")
        val adiconar = findViewById<Button>(R.id.btn_adicionarItem)
        val editText_nomeProduto = findViewById<EditText>(R.id.editText_nomeProduto)
        val editText_quantidadeProduto = findViewById<EditText>(R.id.editText_qtdeProduto)

        adiconar.setOnClickListener {
            val user = intent.getStringExtra("usuarioLogado")
            val nome = editText_nomeProduto.text.toString()
            val quantidade = editText_quantidadeProduto.text.toString()
            val dados = mapOf("nome" to nome, "quantidade" to quantidade, "user" to user)

            database.push().setValue(dados)
            AlertDialog.Builder(this)
                .setTitle("Aviso")
                .setMessage("Produto adicionado com sucesso!")
                .setPositiveButton("OK") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
            editText_nomeProduto.text.clear()
            editText_quantidadeProduto.text.clear()

        }
    }
}