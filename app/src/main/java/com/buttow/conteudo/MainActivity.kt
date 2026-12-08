package com.buttow.conteudo

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.core.widget.doAfterTextChanged
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    private val banco = FirebaseDatabase.getInstance()
    private val conteudosRef = banco.getReference("conteudos")
    private val itens = mutableListOf<Conteudo>()
    private val visiveis = mutableListOf<Conteudo>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val lista: ListView = findViewById(R.id.listaConteudos)
        val status: TextView = findViewById(R.id.textoStatus)
        val botaoNovo: Button = findViewById(R.id.botaoNovo)
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf<String>())
        lista.adapter = adapter

        val campoBusca: EditText = findViewById(R.id.campoBusca)

        fun filtrar() {
            val termo: String = campoBusca.text.toString().trim()
            visiveis.clear()
            visiveis.addAll(itens.filter {
                "${it.titulo} ${it.categoria} ${it.autor}".contains(termo, ignoreCase = true)
            })
            adapter.clear()
            adapter.addAll(visiveis.map {
                "${it.titulo}\n${it.categoria.ifEmpty { "Geral" }} · ♥ ${it.curtidas}"
            })
        }
        campoBusca.doAfterTextChanged { filtrar() }

        botaoNovo.setOnClickListener {
            val destino: Intent = Intent(this, CadastroActivity::class.java)
            startActivity(destino)
        }

        lista.setOnItemClickListener { _, _, posicao, _ ->
            val escolhido: Conteudo = visiveis[posicao]
            startActivity(prepararIntentDetalhe(escolhido.id, escolhido.titulo))
        }

        conteudosRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                itens.clear()
                for (filho in snapshot.children) {
                    val titulo = filho.child("titulo").getValue(String::class.java) ?: ""
                    val conteudo = Conteudo(
                        id = filho.key ?: "",
                        titulo = titulo,
                        categoria = filho.child("categoria").getValue(String::class.java) ?: "",
                        autor = filho.child("autor").getValue(String::class.java) ?: "",
                        corpo = filho.child("corpo").getValue(String::class.java) ?: "",
                        atualizadoEm = filho.child("atualizadoEm").getValue(Long::class.java) ?: 0L,
                        curtidas = filho.child("curtidas").getValue(Long::class.java) ?: 0L
                    )
                    itens.add(conteudo)
                }
                itens.sortByDescending { it.atualizadoEm }
                filtrar()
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
