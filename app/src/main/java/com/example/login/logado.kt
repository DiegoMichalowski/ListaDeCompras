package com.example.login

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.database.FirebaseDatabase

class logado : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_logado)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val nome = intent.getStringExtra("usuarioLogado")
        findViewById<TextView>(R.id.textView_usuarioLogado).text = "Olá, $nome!"

        val adicionar = findViewById<Button>(R.id.btn_adicionarProduto)
        adicionar.setOnClickListener {
            val telaAdicionar = Intent(this, AdicionarProdutos::class.java)
            telaAdicionar.putExtra("usuarioLogado", nome)
            startActivity(telaAdicionar)
        }

        val voltar = findViewById<Button>(R.id.btn_voltarLogado)
        voltar.setOnClickListener {
            val voltar = Intent(this, MainActivity::class.java)
            startActivity(voltar)
        }

        val listView = findViewById<ListView>(R.id.listView_Produtos)
        val lista = ArrayList<String>()
        val chaves = ArrayList<String>()
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_single_choice, lista)
        listView.adapter = adapter
        listView.choiceMode = ListView.CHOICE_MODE_SINGLE

        val database = FirebaseDatabase.getInstance().getReference("Produtos")
        var itemSelecionadoKey: String? = null

        // Carrega apenas os produtos do usuário logado
        database.get().addOnSuccessListener { snapshot ->
            lista.clear()
            chaves.clear()
            for (item in snapshot.children) {
                val nomeProduto = item.child("nome").value.toString()
                val qtd = item.child("quantidade").value.toString()
                val user = item.child("user").value.toString()

                if (user == nome) {
                    lista.add("$nomeProduto :          $qtd")
                    chaves.add(item.key!!)
                }
            }
            adapter.notifyDataSetChanged()
        }

        listView.setOnItemClickListener { _, _, position, _ ->
            itemSelecionadoKey = chaves[position]
            listView.setItemChecked(position, true)
        }

        val removerSelecionado = findViewById<Button>(R.id.btn_removerItem)
        removerSelecionado.setOnClickListener {
            if (itemSelecionadoKey != null) {
                database.child(itemSelecionadoKey!!).removeValue()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Item removido com sucesso!", Toast.LENGTH_SHORT).show()
                        recreate()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Erro ao remover item.", Toast.LENGTH_SHORT).show()
                    }
            } else {
                Toast.makeText(this, "Selecione um item primeiro.", Toast.LENGTH_SHORT).show()
            }
        }

        val limparLista = findViewById<Button>(R.id.btn_limparLista)
        limparLista.setOnClickListener {
            // Remove apenas os produtos do usuário logado
            database.get().addOnSuccessListener { snapshot ->
                for (item in snapshot.children) {
                    val user = item.child("user").value.toString()
                    if (user == nome) {
                        database.child(item.key!!).removeValue()
                    }
                }
                Toast.makeText(this, "Lista limpa com sucesso!", Toast.LENGTH_SHORT).show()
                recreate()
            }
        }
    }
}