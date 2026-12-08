package com.buttow.conteudo

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import java.text.DateFormat
import java.util.Date

class DetalheActivity : AppCompatActivity() {

    private val banco = FirebaseDatabase.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalhe)

        val textoTitulo: TextView = findViewById(R.id.textoTitulo)
        val textoCategoria: TextView = findViewById(R.id.textoCategoria)
        val textoAutor: TextView = findViewById(R.id.textoAutor)
        val textoCorpo: TextView = findViewById(R.id.textoCorpo)
        val textoAtualizado: TextView = findViewById(R.id.textoAtualizado)

        val botaoCurtir: Button = findViewById(R.id.botaoCurtir)

        val conteudoId: String = intent.getStringExtra("conteudoId") ?: ""
        val tituloIntent: String = intent.getStringExtra("titulo") ?: "Conteúdo"
        textoTitulo.text = tituloIntent

        val referencia = banco.getReference("conteudos").child(conteudoId)
        botaoCurtir.setOnClickListener {
            referencia.child("curtidas").setValue(ServerValue.increment(1))
        }

        val botaoExcluir: Button = findViewById(R.id.botaoExcluir)
        botaoExcluir.setOnClickListener {
            AlertDialog.Builder(this)
                .setMessage("Excluir esta publicação? Não dá para desfazer.")
                .setPositiveButton("Excluir") { _, _ ->
                    referencia.removeValue()
                    finish()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }

        referencia.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val titulo: String = snapshot.child("titulo").getValue(String::class.java) ?: tituloIntent
                val categoria: String = snapshot.child("categoria").getValue(String::class.java) ?: ""
                val autor: String = snapshot.child("autor").getValue(String::class.java) ?: ""
                val corpo: String = snapshot.child("corpo").getValue(String::class.java) ?: ""
                val atualizadoEm: Long = snapshot.child("atualizadoEm").getValue(Long::class.java) ?: 0L

                textoTitulo.text = titulo
                textoCategoria.text = if (categoria.isEmpty()) "Sem categoria" else categoria
                textoAutor.text = if (autor.isEmpty()) "Autor não informado" else autor
                textoCorpo.text = corpo
                textoAtualizado.text = "Atualizado em ${DateFormat.getDateTimeInstance().format(Date(atualizadoEm))}"
                val curtidas: Long = snapshot.child("curtidas").getValue(Long::class.java) ?: 0L
                botaoCurtir.text = "♥ Curtir ($curtidas)"
            }

            override fun onCancelled(error: DatabaseError) {
                textoCorpo.text = error.message
            }
        })
    }
}
