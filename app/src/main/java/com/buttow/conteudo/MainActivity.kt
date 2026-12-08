package com.buttow.conteudo

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    private val banco = FirebaseDatabase.getInstance()
    private val conteudosRef = banco.getReference("conteudos")
    private val itens = mutableListOf<Conteudo>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val lista: ListView = findViewById(R.id.listaConteudos)
        val status: TextView = findViewById(R.id.textoStatus)
        val botaoNovo: Button = findViewById(R.id.botaoNovo)
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf<String>())
        lista.adapter = adapter

        botaoNovo.setOnClickListener {
            val destino: Intent = Intent(this, CadastroActivity::class.java)
            startActivity(destino)
        }

        lista.setOnItemClickListener { _, _, posicao, _ ->
            val escolhido: Conteudo = itens[posicao]
            startActivity(prepararIntentDetalhe(escolhido.id, escolhido.titulo))
        }

        conteudosRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                itens.clear()
                val titulos = mutableListOf<String>()
                for (filho in snapshot.children) {
                    val titulo = filho.child("titulo").getValue(String::class.java) ?: ""
                    val conteudo = Conteudo(
                        id = filho.key ?: "",
                        titulo = titulo,
                        categoria = filho.child("categoria").getValue(String::class.java) ?: "",
                        autor = filho.child("autor").getValue(String::class.java) ?: "",
                        corpo = filho.child("corpo").getValue(String::class.java) ?: "",
                        atualizadoEm = filho.child("atualizadoEm").getValue(Long::class.java) ?: 0L
                    )
                    itens.add(conteudo)
                    titulos.add(titulo)
                }
                adapter.clear()
                adapter.addAll(titulos)
                status.text = if (itens.isEmpty()) {
                    getString(R.string.vazio)
                } else {
                    "${itens.size} conteúdo(s) em /conteudos"
                }
            }

            override fun onCancelled(error: DatabaseError) {
                status.text = error.message
            }
        })
    }

    private fun prepararIntentDetalhe(id: String, tituloRecebido: String): Intent {
        val destino: Class<*> = DetalheActivity::class.java
        val chaveId: String = "conteudoId"
        val chaveTitulo: String = "titulo"
        val origem: String = "lista"
        val intent: Intent = Intent(this, destino)
        val extras: Bundle = Bundle()
        extras.putString(chaveId, id)
        extras.putString(chaveTitulo, tituloRecebido)
        extras.putString("origem", origem)
        intent.putExtras(extras)
        return intent
    }
}
